package solutions.aoc2026.day08

import utils.Resources
import utils.parser.getInts

val day = (object {}).javaClass.packageName.takeLast(2).toInt()

fun main() {

    val inputLines = Resources.getLines(2026, day)
    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}


fun part1(inputLines: List<String>): String {

    val seed = inputLines[0].split(" ").last().trim()
    val passwordStart = inputLines[1].getInts().first()
    val passwordLength = inputLines[2].getInts().first()
    val sb = StringBuilder(seed)
    var step = 1
    while (sb.length < passwordStart + passwordStart + passwordLength + 1) {
        val app = sb.substring(step - 1, step - 1 + step)
        sb.append(app.reversed())
        step++
    }
    return sb.substring(passwordStart - 1, passwordStart + passwordLength - 1)
}

fun part2(inputLines: List<String>): String {

    val seed = inputLines[0].split(" ").last().trim()
    val passwordStart = 100000000000000 + inputLines[1].getInts().first()
    val passwordLength = inputLines[2].getInts().first()

    // check how far I have to go, at which step the string will have a length of 100000000000000
    var stepNeeded = 1L
    var currentStringLength = seed.length.toLong()
    while (currentStringLength <= passwordStart + passwordLength + 1) {
        currentStringLength += stepNeeded
        stepNeeded++
    }
    stepNeeded--
    val sb = StringBuilder(seed)
    var step = 1
    while (sb.length <= stepNeeded + stepNeeded) {
        val app = sb.substring(step - 1, step - 1 + step)
        sb.append(app.reversed())
        step++
    }

    step = 1
    currentStringLength = seed.length.toLong()
    while (step <= stepNeeded) {
        if (step.toLong() == stepNeeded) {
            val lengthFromThePreviousStepUntilTheStart = passwordStart - currentStringLength
            val stepSubstring = sb.substring(step - 1, step + step)
            return stepSubstring.reversed()
                .substring(lengthFromThePreviousStepUntilTheStart.toInt(), lengthFromThePreviousStepUntilTheStart.toInt() + passwordLength)
        }
        currentStringLength += step
        step++
    }
    // shouldn't happen
    return ""
}

