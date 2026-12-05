package solutions.aoc2026.day05

import utils.Resources
import utils.parser.isLong

val day = (object {}).javaClass.packageName.takeLast(2).toInt()

fun main() {
    val inputLines = Resources.getLines(2026, day)
    println("part1 = ${part1(inputLines)}")
    // run with -Xss64m -Xmx4g
    println("part2 = ${part2(inputLines)}")
}

fun part1(inputLines: List<String>): Long {

    val allOp = inputLines[0].split(" ")
    val allOpExtracted = mutableListOf<String>()
    for (op in allOp.indices) {
        val full = allOp[op]
        val opExtracted = full.substring(1, full.length - 1)
        allOpExtracted.add(opExtracted)
    }

    val allNum = mutableSetOf<Long>()
    for (op1 in allOpExtracted) {
        var currNum1 = 0L
        currNum1 = doOp(currNum1, op1)
        allNum.add(currNum1)
        for (op2 in allOpExtracted) {
            val currNum2 = doOp(currNum1, op2)
            allNum.add(currNum2)
            for (op3 in allOpExtracted) {
                val currNum3 = doOp(currNum2, op3)
                allNum.add(currNum3)
            }
        }
    }
    return allNum.sum()
}

fun part2(inputLines: List<String>): Long {

    val allOp = inputLines[0].split(" ")
    val allOpExtracted = mutableListOf<String>()
    for (op in allOp.indices) {
        val full = allOp[op]
        val opExtracted = full.substring(1, full.length - 1)
        allOpExtracted.add(opExtracted)
    }

    val allNum = mutableSetOf<Long>()
    calcRec(0L, allOpExtracted, allNum)
    return allNum.sum()
}

fun calcRec(curr: Long, allOps: MutableList<String>, allFound: MutableSet<Long>) {
    if (curr > 9999) {
        return
    }
    if (!allFound.add(curr)) {
        return
    }
    allOps.forEach {
        calcRec(doOp(curr, it), allOps, allFound)
    }

}

fun doOp(i: Long, op: String): Long {
    if (op.isLong()) {
        if (i == 0L) {
            return op.toLong()
        } else {
            return (i.toString() + op).toLong()
        }
    }
    if (op.startsWith('*')) {
        return i * op.substring(1).toLong()
    } else if (op.startsWith('/')) {
        return i / op.substring(1).toLong()
    } else if (op.contains("->")) {
        val firstSec = op.split("->")
        val fI = firstSec.first().first()
        val sI = firstSec.last().first()
        val after = i.toString().replace(fI, sI).toLong()
        return after
    } else if (op.contains("oct")) {
        return i.toString(8).toLong()
    } else if (op.contains("bksp")) {
        if (i < 10) {
            return 0
        } else {
            val asString = i.toString()
            val afterBackspace = asString.substring(0, asString.length - 1)
            return afterBackspace.toLong()
        }
    } else {
        error("cannot parse")
    }
}
