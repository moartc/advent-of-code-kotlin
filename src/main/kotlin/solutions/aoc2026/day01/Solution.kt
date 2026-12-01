package solutions.aoc2026.day01

import utils.Resources
import utils.collections.extensions.product
import utils.collections.extensions.toFrequencyMap

val day = (object {}).javaClass.packageName.takeLast(2).toInt()

fun main() {

    val inputLines = Resources.getLines(2026, day)

    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}

fun part1(inputLines: List<String>): Long {

    return inputLines.map { it.toLong() }
        .toFrequencyMap().entries.sortedByDescending { it.value }
        .map { x -> x.key }
        .take(3)
        .product()

}

fun part2(inputLines: List<String>): Long {

    return inputLines.map { it.toLong() }
        .toFrequencyMap().entries.sortedBy { it.value }
        .map { x -> x.key }
        .take(3)
        .product()
}


private fun <T> T.log(): T = also { println("%s".format(this)) }
private fun <T> T.log(comment: String): T = also { println("%s: %s".format(comment, this)) }
