package aoc.cli

import aoc.Part
import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

/** The site's reply to a submitted answer, reduced to the part a person needs to read. */
internal sealed interface Verdict {
    val message: String

    data class Correct(override val message: String) : Verdict
    data class Wrong(override val message: String) : Verdict
    data class AlreadySolved(override val message: String) : Verdict
    data class Refused(override val message: String) : Verdict
}

/**
 * The two Advent of Code endpoints:
 *
 *     GET  /<year>/day/<day>/input     the day's input as plain text
 *     POST /<year>/day/<day>/answer    level=1|2&answer=… → an HTML page with the verdict
 *
 * Both authenticate with the `session` cookie. There is no JSON API, so [parseAnswerPage]
 * reads the article the site writes in reply.
 */
internal class Api(
    private val config: Config,
    private val site: String = "https://adventofcode.com",
    private val http: HttpClient = HttpClient.newBuilder()
        .connectTimeout(TIMEOUT.toJavaDuration())
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build(),
) {

    fun input(day: DayId): String {
        val request = request("/${day.year}/day/${day.day}/input").GET().build()
        val response = send(request, "GET ${request.uri().path}")
        if (response.statusCode() != 200) {
            fail("GET ${request.uri().path}: HTTP ${response.statusCode()}. ${excerpt(response.body())}")
        }
        return response.body()
    }

    fun submit(day: DayId, part: Part, answer: String): Verdict {
        val form = "level=${part.number}&answer=${URLEncoder.encode(answer, Charsets.UTF_8)}"
        val request = request("/${day.year}/day/${day.day}/answer")
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(form))
            .build()
        val response = send(request, "POST ${request.uri().path}")
        if (response.statusCode() != 200) {
            fail("POST ${request.uri().path}: HTTP ${response.statusCode()}. ${excerpt(response.body())}")
        }
        return parseAnswerPage(response.body())
    }

    private fun request(path: String): HttpRequest.Builder =
        HttpRequest.newBuilder(URI(site + path))
            .timeout(TIMEOUT.toJavaDuration())
            .header("User-Agent", config.userAgent)
            .header("Cookie", "session=${config.session}")

    private fun send(request: HttpRequest, what: String): HttpResponse<String> =
        try {
            http.send(request, HttpResponse.BodyHandlers.ofString())
        } catch (e: IOException) {
            fail("$what: ${e.message ?: e::class.simpleName}")
        }

    private companion object {
        val TIMEOUT: Duration = 30.seconds
    }
}

/**
 * Reads the `<article>` on an answer page. The site's wording is stable; the checks run
 * most-specific first so a wrong answer that mentions "already" can't be read as solved.
 */
internal fun parseAnswerPage(html: String): Verdict {
    val text = articleText(html)
    val shown = text.ifEmpty { excerpt(html) }
    return when {
        "That's the right answer" in text -> Verdict.Correct(shown)
        "Did you already complete it" in text || "already completed this puzzle" in text ->
            Verdict.AlreadySolved(shown)
        "That's not the right answer" in text || "That's the wrong answer" in text ->
            Verdict.Wrong(shown)
        else -> Verdict.Refused(shown)
    }
}

/** The first article's text, tags removed and entities decoded. Empty when there is no article. */
internal fun articleText(html: String): String {
    val article = Regex("""<article>(.*?)</article>""", RegexOption.DOT_MATCHES_ALL)
        .find(html)?.groupValues?.get(1) ?: return ""
    return decodeEntities(article.replace(Regex("""<[^>]+>"""), " "))
        .replace(Regex("""\s+"""), " ")
        .trim()
}

/** The handful of entities the site uses, plus numeric ones. */
internal fun decodeEntities(text: String): String {
    val named = mapOf(
        "&amp;" to "&",
        "&lt;" to "<",
        "&gt;" to ">",
        "&quot;" to "\"",
        "&apos;" to "'",
        "&#39;" to "'",
        "&nbsp;" to " ",
    )
    var out = text
    for ([entity, value] in named) out = out.replace(entity, value)
    return Regex("""&#(\d+);""").replace(out) { match ->
        match.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: match.value
    }
}

/** A short single-line view of a response, for error messages. */
internal fun excerpt(text: String, limit: Int = 240): String {
    val plain = decodeEntities(text.replace(Regex("""<[^>]+>"""), " "))
        .replace(Regex("""\s+"""), " ")
        .trim()
    return if (plain.length <= limit) plain else plain.take(limit) + "…"
}
