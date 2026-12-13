package solutions.aoc2026.day11

import utils.Resources
import kotlin.math.min

val day = (object {}).javaClass.packageName.takeLast(2).toInt()
// todo cleanup
fun main() {

    val inputLines =
        Resources.getLines(2026, day)
//        Resources.getLinesExample(2026, day)

//    println("part1 = ${part1(inputLines)}")
    valCheck(inputLines)
    println("part2 = ${part2(inputLines)}")
}


/*
all values for example at each line:
acc = acc + 48 if acc < 460: [412, 415, 416, 421, 422, 423, 424, 429, 430, 433, 438, 441, 442, 447, 448, 449, 450, 455, 456, 459, 460, 463, 464, 469, 470, 471, 472, 477, 478, 481, 486, 489, 490, 495, 496, 497, 498, 503, 504, 507]
acc = 1538 - acc: [460, 463, 464, 469, 470, 471, 472, 477, 478, 481, 486, 489, 490, 495, 496, 497, 498, 503, 504, 507]
acc = 2109 - acc if acc > 1055: [1078, 1075, 1074, 1069, 1068, 1067, 1066, 1061, 1060, 1057, 1052, 1049, 1048, 1043, 1042, 1041, 1040, 1035, 1034, 1031]
acc = acc + 513: [1031, 1034, 1035, 1040, 1041, 1042, 1043, 1048, 1049, 1052]
acc = acc + -8 if acc > 1554: [1544, 1547, 1548, 1553, 1554, 1555, 1556, 1561, 1562, 1565]
acc = 3937 - acc: [1544, 1547, 1548, 1553, 1554, 1557]
acc = 4773 - acc if acc > 2385: [2393, 2390, 2389, 2384, 2383, 2380]
acc = acc + 1 if acc > 2380: [2380, 2383, 2384]
acc = 4765 - acc if acc < 2382: [2380, 2384, 2385]
acc = acc + -1 if acc < 2384: [2385, 2384]
acc = 4769 - acc if acc < 2385: [2385, 2384]
acc = acc + -359: [2385]

reverse it and try to process

set of long is too big and it gets slower, trying ranges
 */

fun part2(inputLines: List<String>): Long {

    val lineToAllValues = mutableMapOf<String, MutableSet<Long>>()
//    var valuesFromTheLastLine = mutableSetOf<Long>()
//    valuesFromTheLastLine.add(2026L)

    var rangesFromTheLastLine = mutableListOf<LongRange>()
    rangesFromTheLastLine.add(LongRange(2026, 2026))

    inputLines.reversed().forEach { line ->

//        val newSet = mutableSetOf<Long>()
        val newRangeList = mutableListOf<LongRange>()

        line.log(">>>>>>> current line ")
        val split = line.split(" ")
        if (split.size == 5) {
            val left = split[2].trim()
            val sign = split[3].trim()
            val right = split[4].trim()
            val accLeft = left == "acc"
            val nonAccVal = if (left == "acc") right.toLong() else left.toLong()

//            for (accVal in valuesFromTheLastLine) {
//                if (sign == "+") {
//                    val accVal = accVal - nonAccVal
//                    newSet.add(accVal)
//                } else {
//                    if (accLeft) {
//                        val accVal = nonAccVal + accVal
//                        newSet.add(accVal)
//                    } else {
//                        val accVal = nonAccVal - accVal
//                        newSet.add(accVal)
//                    }
//                }
//            }
            for (range in rangesFromTheLastLine) {
                if (sign == "+") {
                    val lowRange = range.first - nonAccVal
                    val highRange = range.last - nonAccVal
                    newRangeList.add(LongRange(lowRange, highRange))
                } else {
                    if (accLeft) {
                        val lowRange = nonAccVal + range.first
                        val highRange = nonAccVal + range.last
                        newRangeList.add(LongRange(lowRange, highRange))
                    } else {
                        val lowRange = nonAccVal - range.last
                        val highRange = nonAccVal - range.first
                        newRangeList.add(LongRange(lowRange,highRange))
                    }
                }
            }

        } else if (split.size == 9) {
            val left = split[2].trim()
            val sign = split[3].trim()
            val right = split[4].trim()
            val ifChar = split[7].trim()
            val ifVal = split[8].trim().toLong()

            val accLeft = left == "acc"
            val nonAccVal = if (left == "acc") right.toLong() else left.toLong()

//            for (accVal in valuesFromTheLastLine) {
//                if (ifChar == ">") {
//                    if (accVal > ifVal) {
//                    } else { // condition not true for the previous value, keep it
//                        newSet.add(accVal)
//                    }
//                    if (sign == "+") {
//                        val expectedValueInAcc = accVal - nonAccVal
//                        if (expectedValueInAcc > ifVal) {
//                            newSet.add(expectedValueInAcc)
//                        }
//                    } else {
//                        // acc - 123 or 123 - acc
//                        if (accLeft) {
//                            val expectedValueInAcc = accVal + nonAccVal
//                            if (expectedValueInAcc > ifVal) {
//                                newSet.add(expectedValueInAcc)
//                            }
//                        } else {
//                            val expectedValueInAcc = nonAccVal - accVal
//                            if (expectedValueInAcc > ifVal) {
//                                newSet.add(expectedValueInAcc)
//                            }
//                        }
//                    }
//                } else {  // <
//                    if (accVal < ifVal) {
//
//                    } else { // condition not true for the previous value, keep it
//                        newSet.add(accVal)
//                    }
//                    // check the if content and check what the value in if should be
//                    if (sign == "+") {
//                        val expectedValueInAcc = accVal - nonAccVal
//                        if (expectedValueInAcc < ifVal) {
//                            newSet.add(expectedValueInAcc)
//                        }
//                    } else {
//                        if (accLeft) {
//                            val expectedValueInAcc = accVal + nonAccVal
//                            if (expectedValueInAcc < ifVal) {
//                                newSet.add(expectedValueInAcc)
//                            }
//                        } else {
//                            val expectedValueInAcc = nonAccVal - accVal
//                            if (expectedValueInAcc < ifVal) {
//                                newSet.add(expectedValueInAcc)
//                            }
//                        }
//                    }
//                }
//            }
            for (accRange in rangesFromTheLastLine) {
                accRange.log("current range in if")
                if (ifChar == ">") {
                    if (accRange.first > ifVal) {
                    } else if (accRange.last <= ifVal) { // condition not true for the previous value, keep it
                        newRangeList.add(accRange)
                    } else {
                        newRangeList.add(LongRange(accRange.first, ifVal))
                    }
                    if (sign == "+") {
                        val expectedLowRange = accRange.first - nonAccVal
                        val expectedHighRange = accRange.last - nonAccVal

                        val firstRange = maxOf(ifVal+1, expectedLowRange)
                        val lastRange =  expectedHighRange
                        val range = LongRange(firstRange,lastRange)
                        if(range.first <= firstRange) {
                            newRangeList.add(range)
                        }
                    } else {
                        // acc - 123 or 123 - acc
                        if (accLeft) {
                            val expectedValueInAcc = accRange + nonAccVal
//                            if (expectedValueInAcc > ifVal) {
//                                newSet.add(expectedValueInAcc)
//                            }
                            println(1)

                        } else {
                            val expLow = nonAccVal - accRange.last
                            val expHigh = nonAccVal - accRange.first
                            val firstRange = maxOf(ifVal+1, expLow)
                            val lastRange =  expHigh
                            val range = LongRange(firstRange,lastRange)
                            if(range.first <= firstRange) {
                                newRangeList.add(range)
                            }
                            println("x")
//                            val expectedValueInAcc = nonAccVal - accRange
//                            if (expectedValueInAcc > ifVal) {
//                                newSet.add(expectedValueInAcc)
//                            }
                        }
                    }
                } else {  // <
                    if (accRange.last < ifVal) {
                    } else if(accRange.first >= ifVal) {
                        // the whole range is outside
                        newRangeList.add(accRange)
                    } else {
                        newRangeList.add(LongRange(ifVal, accRange.last))
                        println(2)
                    }
                    // check the if content and check what the value in if should be
                    if (sign == "+") {
                        val expFirstVal = accRange.first - nonAccVal
                        val expLastVal = accRange.last - nonAccVal
                        val expFirst = expFirstVal // maybe minOf
                        val expLast =  minOf(expLastVal, ifVal-1)
                        val range = LongRange(expFirst, expLast)
                        if(range.first <= range.last) {
                            newRangeList.add(range)
                        }
                    } else {
                        if (accLeft) {
//                            val expectedValueInAcc = accRange + nonAccVal
//                            if (expectedValueInAcc < ifVal) {
//                                newSet.add(expectedValueInAcc)
//                            }
                            println(2)
                        } else {
                            val expectedLowRange = nonAccVal - accRange.last
                            val expectedHighRange = nonAccVal - accRange.first
                            val expMin = expectedLowRange
                            val expMax = minOf(expectedHighRange, ifVal-1)
                            val range = LongRange(expMin, expMax)
                            if(range.first <= range.last) {
                                newRangeList.add(LongRange(expMin, expMax))
                            }
                            println(3)
                        }
                    }
                }
            }

        } else {
            error("weird size")
        }
//        println("new mapping: $newSet\n------------------------------")
//        valuesFromTheLastLine = newSet
        rangesFromTheLastLine = mergeRanges(newRangeList)

//        val allValsFromRanges = mutableSetOf<Long>()
//        rangesFromTheLastLine.forEach { r ->
//            for (lng in r) {
//                allValsFromRanges.add(lng)
//            }
//        }
//        if (allValsFromRanges == valuesFromTheLastLine) {
//            println("!!!!!!!!!!! RANGES ARE OK")
//        } else {
//            println("!!!!!!!!!!! DIFF missing=${(valuesFromTheLastLine - allValsFromRanges).sorted()} unexpected =${(allValsFromRanges - valuesFromTheLastLine).sorted()}")
//        }


//        newSet.size.log("current size")
        println("------------------")
    }

    var ctr = 0L
    for (range in rangesFromTheLastLine) {
        val rangeSize  = range.last - range.first+1
        ctr += rangeSize
    }

    println("NEW ANSWER FROM RANGES ctr=$ctr")

//    println("AT THE END ${valuesFromTheLastLine.sorted()}")
//    println("size = ${valuesFromTheLastLine.size}")

    // ------------------
    for ((key, value) in lineToAllValues.entries) {
        println("$key: $value")
    }

    return 12
}

fun mergeRanges(ranges: List<LongRange>): MutableList<LongRange> {
    val res = mutableListOf<LongRange>()
    for (r in ranges.sortedBy { it.first }) {
        val last = res.lastOrNull()
        if (last != null && r.first <= last.last + 1) {
            res[res.lastIndex] = last.first..maxOf(last.last, r.last)
        } else {
            res.add(r)
        }
    }
    return res
}

fun valCheck(inputLines: List<String>): Long {


    listOf(2380, 2384, 2383).forEach {
        var accVal = it.toLong()
        inputLines.forEach { line ->
            val split = line.split(" ")
            if (split.size == 5) {

                val left = split[2].trim()
                val sign = split[3].trim()
                val right = split[4].trim()

                val leftV = if (left == "acc") accVal else left.toLong()
                val rightV = if (right == "acc") accVal else right.toLong()

                if (sign == "+") {
                    accVal = leftV + rightV
                } else {
                    accVal = leftV - rightV
                }
            } else if (split.size == 9) {
                val left = split[2].trim()
                val sign = split[3].trim()
                val right = split[4].trim()
                val ifChar = split[7].trim()
                val ifVal = split[8].trim().toLong()

                val leftV = if (left == "acc") accVal else left.toLong()
                val rightV = if (right == "acc") accVal else right.toLong()

                if (ifChar == ">") {
                    if (accVal > ifVal) {
                        if (sign == "+") {
                            accVal = leftV + rightV
                        } else {
                            accVal = leftV - rightV
                        }
                    }
                } else {  // <
                    if (accVal < ifVal) {
                        if (sign == "+") {
                            accVal = leftV + rightV
                        } else {
                            accVal = leftV - rightV
                        }
                    }
                }
            } else {
                error("weird size")
            }
        }
        accVal.log("answer")
    }



    return 12
}


fun part1(inputLines: List<String>): Long {

    var accVal = 2026L

    inputLines.forEach { line ->
        val split = line.split(" ")
        if (split.size == 5) {

            val left = split[2].trim()
            val sign = split[3].trim()
            val right = split[4].trim()

            val leftV = if (left == "acc") accVal else left.toLong()
            val rightV = if (right == "acc") accVal else right.toLong()

            if (sign == "+") {
                accVal = leftV + rightV
            } else {
                accVal = leftV - rightV
            }


        } else if (split.size == 9) {
            val left = split[2].trim()
            val sign = split[3].trim()
            val right = split[4].trim()
            val ifChar = split[7].trim()
            val ifVal = split[8].trim().toLong()

            val leftV = if (left == "acc") accVal else left.toLong()
            val rightV = if (right == "acc") accVal else right.toLong()

            println("will do  $leftV $sign $rightV")

            if (ifChar == ">") {
                if (accVal > ifVal) {
                    if (sign == "+") {
                        accVal = leftV + rightV
                    } else {
                        accVal = leftV - rightV
                    }
                }
            } else {  // <
                if (accVal < ifVal) {
                    if (sign == "+") {
                        accVal = leftV + rightV
                    } else {
                        accVal = leftV - rightV
                    }
                }
            }
        } else {
            error("weird size")
        }
    }

    return accVal
}


private fun <T> T.log(): T = also { println("%s".format(this)) }
private fun <T> T.log(comment: String): T = also { println("%s: %s".format(comment, this)) }
