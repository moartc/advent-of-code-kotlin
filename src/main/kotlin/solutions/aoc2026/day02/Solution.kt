package solutions.aoc2026.day02

import utils.Resources
import utils.collections.CircularList
import utils.collections.extensions.toFrequencyMap

val day = (object {}).javaClass.packageName.takeLast(2).toInt()

fun main() {

    val inputLines = Resources.getLines(2026, day)

    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}

fun part1(inputLines: List<String>): Long {

    val inp = inputLines[0]
    var currC = 'r'
    var totalDist = 0L
    inp.forEach {
        totalDist += calcDistance(currC, it)
        currC = it
    }

    return totalDist
}

fun part2(inputLines: List<String>): Long {

    // order should be as follows: r v b g y o
    var newInp = ""
    val freqMap = inputLines[0].toList().toFrequencyMap()
    "rvbgyo".forEach { c ->
        repeat(freqMap[c]?.toInt() ?: 0) {
            newInp += c
        }
    }
    return part1(listOf(newInp))

}

fun calcDistance(from: Char, to: Char): Long {
    val cl = CircularList("roygbv".toList())
    var pos = 0
    while (cl[pos] != from) {
        pos++
    }
    var dist = 1L
    pos++
    while (cl[pos] != to) {
        pos++
        dist++
    }
    return dist
}
