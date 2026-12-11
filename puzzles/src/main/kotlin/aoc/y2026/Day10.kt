package aoc.y2026

import aoc.Answer
import aoc.Day
import aoc.blocks
import aoc.trimmedLines
import java.util.PriorityQueue

class Day10 : Day {
    override fun part1(input: String): Answer =
        Answer(input.blocks().map(::region).map(Region::fewestInstructions).fold(1L, Long::times))

    override fun part2(input: String): Answer =
        Answer(
            input.blocks().parallelStream().map { region(it).fewestBroadcasts() }.toList()
                .fold(1L) { product, moves -> product * moves })
}

private val steps = listOf(Point(1, 0), Point(-1, 0), Point(0, 1), Point(0, -1))

private data class Plan(val cost: Long, val shelters: List<Int>)

private class Region(private val open: Set<Point>, private val robots: List<Point>, private val shelters: List<Point>) {
    init {
        require(robots.size == shelters.size) { "${robots.size} robots need exactly ${robots.size} shelters, not ${shelters.size}." }
        require(robots.size < Int.SIZE_BITS) { "Too many robots to track shelters in a bitmask: ${robots.size}." }
    }

    private val distances = robots.map { distancesFrom(it, open) }

    fun fewestInstructions(): Long {
        val [cost, chosen] = cheapestPlan()
        val target = { robot: Int -> shelters[chosen[robot]] }
        val scheduled = schedule(robots, robots.indices.toSet(), 0L, target)
        check(scheduled == cost) { "Robots block each other, so $cost is only a lower bound." }
        return cost
    }

    fun fewestBroadcasts(): Int {
        val walkers = robots.map { Walker(it, open, shelters.toSet()) }
        val tiles = walkers.flatMap { it.tiles }
        check(tiles.size == tiles.toSet().size) { "Robots can reach each other here, and broadcast collisions are not modelled." }
        return fewestBroadcasts(walkers)
    }

    private fun cheapestPlan(): Plan =
        robots.indices.fold(mapOf(0 to Plan(0, emptyList()))) { plans, robot ->
            plans.flatMap { [taken, plan] ->
                shelters.indices.filter { taken shr it and 1 == 0 }.mapNotNull { shelter ->
                    distances[robot][shelters[shelter]]?.let { steps ->
                        (taken or (1 shl shelter)) to Plan(plan.cost + steps, plan.shelters + shelter)
                    }
                }
            }.groupBy({ it.first }, { it.second }).mapValues { it.value.minBy(Plan::cost) }
        }[(1 shl robots.size) - 1] ?: error("The robots cannot each reach a shelter of their own.")

    private tailrec fun schedule(
        positions: List<Point>,
        waiting: Set<Int>,
        moved: Long,
        target: (Int) -> Point
    ): Long? {
        if (waiting.isEmpty()) return moved
        val ready = waiting.firstOrNull { robot ->
            val others = positions.filterIndexed { other, _ -> other != robot }.toSet()
            distancesFrom(positions[robot], open - others)[target(robot)] == distances[robot][target(robot)]
        } ?: return null
        val travelled = distances[ready].getValue(target(ready))
        return schedule(
            positions.mapIndexed { robot, at -> if (robot == ready) target(robot) else at },
            waiting - ready,
            moved + travelled,
            target
        )
    }
}

private fun distancesFrom(start: Point, open: Set<Point>): Map<Point, Int> {
    tailrec fun spread(reached: Map<Point, Int>, frontier: Set<Point>, distance: Int): Map<Point, Int> {
        if (frontier.isEmpty()) return reached
        val next = frontier.flatMap { at -> steps.map { at + it } }.filter { it in open && it !in reached }.toSet()
        return spread(reached + next.associateWith { distance + 1 }, next, distance + 1)
    }
    return spread(mapOf(start to 0), setOf(start), 0)
}

private fun region(text: String): Region {
    val tiles = text.trimmedLines().flatMapIndexed { y, row -> row.mapIndexed { x, tile -> Point(x, y) to tile } }
    fun all(tile: Char) = tiles.filter { it.second == tile }.map { it.first }
    return Region(tiles.filter { it.second != '#' }.map { it.first }.toSet(), all('@'), all('S'))
}

private class Walker(start: Point, open: Set<Point>, shelters: Set<Point>) {
    val tiles: List<Point> = distancesFrom(start, open).keys.sortedBy { it != start }
    private val index = tiles.withIndex().associate { [at, tile] -> tile to at }
    val moves: List<List<Int>> = tiles.map { tile -> steps.map { index[tile + it] ?: index.getValue(tile) } }
    val origins: List<Array<IntArray>> = steps.indices.map { step ->
        val byTarget = tiles.indices.groupBy { moves[it][step] }
        Array(tiles.size) { target -> byTarget[target].orEmpty().toIntArray() }
    }
    val home: List<Boolean> = tiles.map { it in shelters }
}

private fun fewestBroadcasts(walkers: List<Walker>): Int {
    val groups = if (walkers.size == 1) listOf(listOf(0)) else walkers.indices.flatMap { a ->
        (a + 1 until walkers.size).map { b ->
            listOf(
                a,
                b
            )
        }
    }
    val tables = groups.map { group -> group to homeDistances(group.map(walkers::get)) }
    fun estimate(state: List<Int>): Int? = tables.maxOf { [group, table] ->
        table[encode(group.map(state::get), group.map { walkers[it].tiles.size })].takeIf { it >= 0 } ?: return null
    }

    val start = walkers.map { 0 }
    val best = mutableMapOf(start to 0)
    val queue = PriorityQueue<Triple<Int, Int, List<Int>>>(compareBy { it.first })
    queue.add(Triple(estimate(start) ?: error("The robots can never all be home together."), 0, start))
    while (queue.isNotEmpty()) {
        val [_, cost, state] = queue.poll()
        if (cost > best.getValue(state)) continue
        if (state.indices.all { walkers[it].home[state[it]] }) return cost
        steps.indices.forEach { step ->
            val next = state.mapIndexed { robot, tile -> walkers[robot].moves[tile][step] }
            val remaining = estimate(next)
            if (remaining != null && cost + 1 < (best[next] ?: Int.MAX_VALUE)) {
                best[next] = cost + 1
                queue.add(Triple(cost + 1 + remaining, cost + 1, next))
            }
        }
    }
    error("The robots can never all be home together.")
}

private fun homeDistances(group: List<Walker>): IntArray {
    val sizes = group.map { it.tiles.size }
    val strides = sizes.indices.map { member -> sizes.drop(member + 1).fold(1, Math::multiplyExact) }
    val distance = IntArray(sizes.fold(1, Math::multiplyExact)) { -1 }
    val queue = IntArray(distance.size)
    var tail = 0
    combinations(group.map { walker -> walker.tiles.indices.filter { walker.home[it] } }).forEach { home ->
        distance[encode(home, sizes)] = 0
        queue[tail++] = encode(home, sizes)
    }
    var head = 0
    while (head < tail) {
        val code = queue[head++]
        val next = distance[code] + 1
        steps.indices.forEach { step ->
            fun visit(member: Int, prefix: Int) {
                if (member == group.size) {
                    if (distance[prefix] < 0) {
                        distance[prefix] = next
                        queue[tail++] = prefix
                    }
                    return
                }
                group[member].origins[step][code / strides[member] % sizes[member]].forEach {
                    visit(
                        member + 1,
                        prefix * sizes[member] + it
                    )
                }
            }
            visit(0, 0)
        }
    }
    return distance
}

private fun encode(tiles: List<Int>, sizes: List<Int>): Int =
    tiles.indices.fold(0) { code, at -> code * sizes[at] + tiles[at] }

private fun combinations(options: List<List<Int>>): List<List<Int>> =
    options.fold(listOf(emptyList())) { prefixes, choices -> prefixes.flatMap { prefix -> choices.map { prefix + it } } }
