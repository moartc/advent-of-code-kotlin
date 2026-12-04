package solutions.aoc2026.day04

import utils.Resources

val day = (object {}).javaClass.packageName.takeLast(2).toInt()

fun main() {

    val inputLines = Resources.getLines(2026, day)

    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}

fun part1(inputLines: List<String>): Long {
    return inputLines.sumOf { line -> getLowestSize(line) }
}

fun part2(inputLines: List<String>): Long {
    return getLowestSize(inputLines.joinToString(""))
}

/*
since all these instructions are very short
I can check each size from 1 to the instruction's length
 ABCABCABC
 */

fun getLowestSize(s: String): Long {
    ex@ for (sizeToCheck in 1..s.length) {
        for (startingPoint in 0..sizeToCheck) {
            if (s.filterIndexed { index, ch -> (index + startingPoint) % sizeToCheck == 0 && ch != '?' }.toSet().size > 1) {
                continue@ex
            }
        }
        return sizeToCheck.toLong()
    }
    return s.length.toLong()
}
