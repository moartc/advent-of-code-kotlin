package solutions.aoc2026.day08

import utils.Resources
import utils.parser.getInts

val day = (object {}).javaClass.packageName.takeLast(2).toInt()

fun main() {

    val inputLines =
        Resources.getLines(2026, day)
//        Resources.getLinesExample(2026, day)

    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}

fun part2(inputLines: List<String>): Long {

    val seed = inputLines[0].split(" ").last().trim()
    val passwordStart = 100000000000000 + inputLines[1].getInts().first()
    val passwordLength = inputLines[2].getInts().first()//100000000000000


    // check how much I have to go, at which step the string will have the length of 100000000000000
    var stepNeeded = 1L
    var l = seed.length.toLong()

    while (l <= passwordStart + passwordLength + 1) {
        l += stepNeeded
//        println("$stepNeeded steps gives length = $l")
        stepNeeded++
    }

    stepNeeded--
    println("I need $stepNeeded steps that gives me l = $l")
    // 14143226

    val sb = StringBuilder(seed)
    var step = 1
    var maxStringLength = seed
    while (sb.length <= stepNeeded + stepNeeded) {
        val app = sb.substring(step - 1, step - 1 + step)
        sb.append(app.reversed())
        step++
    }
//    sb.log("fulls")

    step = 1
    l = seed.length.toLong()
    while (step <= stepNeeded) {

        if (step.toLong() == stepNeeded) {
            val missing = passwordStart - l
            val ss = sb.substring(step - 1, step + step)
            val answer = ss.reversed().substring(missing.toInt(), missing.toInt() + passwordLength)
            answer.log("answer")
        }
        l += step

//        sub.log("x")
        step++

    }

//
    return 12
}

fun part1(inputLines: List<String>): Long {

    val seed = inputLines[0].split(" ").last().trim()
    val passwordStart = inputLines[1].getInts().first()
    val passwordLength = inputLines[2].getInts().first()


    val sb = StringBuilder(seed)
    var step = 1
    while (sb.length < passwordStart + passwordStart + passwordLength + 1) {
        val app = sb.substring(step - 1, step - 1 + step)
        sb.append(app.reversed())
        sb.log("after append")
        step.log("appending = $app")
        println("------")
        step++
    }

    sb.substring(passwordStart - 1, passwordStart + passwordLength - 1).log("answer")

    return 12
}


private fun <T> T.log(): T = also { println("%s".format(this)) }
private fun <T> T.log(comment: String): T = also { println("%s: %s".format(comment, this)) }
