package solutions.aoc2026.day03

import utils.Resources
import utils.grid.Point

val day = (object {}).javaClass.packageName.takeLast(2).toInt()

fun main() {

    val inputLines = Resources.getLines(2026, day)
    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}

fun part1(inputLines: List<String>): Long {

    var total = 0L
    for ((y, element) in inputLines.withIndex()) {
        for (x in element.indices) {
            if (inputLines[y][x] != '#') {
                continue
            }
            var dist = 1
            while (y + dist < inputLines.size && x + dist < inputLines[0].length) {
                if (inputLines[y + dist][x] == '#' && inputLines[y][x + dist] == '#' && inputLines[y + dist][x + dist] == '#') {
                    total++
                }
                dist++
            }
        }
    }
    return total
}

fun part2(inputLines: List<String>): Long {

    val allPoints = mutableSetOf<Point>()

    for ((y, element) in inputLines.withIndex()) {
        for ((x, element1) in element.withIndex()) {
            if (element1 == '#') {
                allPoints.add(Point(y, x))
            }
        }
    }

    var ctr = 0L
    /*
     match it only with the point on the right and not above
     this should give me a unique solutions
     */
    for ((y1, x1) in allPoints) {
        for ((y2, x2) in allPoints) {
            if (inputLines[y1][x1] != '#' || inputLines[y2][x2] != '#') {
                continue
            }
            if (y2 <= y1 || x2 < x1) {
                continue
            }

            val verticalDist = y2 - y1
            val horizontalDist = x2 - x1

            val point1 = Point(y1 - horizontalDist, x1 + verticalDist)
            val point2 = Point(y2 - horizontalDist, x2 + verticalDist)
            if (point1.y >= 0 && point1.x < inputLines[0].length
                && point2.y >= 0 && point2.x < inputLines[0].length
                && inputLines[point1.y][point1.x] == '#' && inputLines[point2.y][point2.x] == '#'
            ) {
                ctr++
            }
        }
    }
    return ctr
}

private fun <T> T.log(): T = also { println("%s".format(this)) }
private fun <T> T.log(comment: String): T = also { println("%s: %s".format(comment, this)) }
