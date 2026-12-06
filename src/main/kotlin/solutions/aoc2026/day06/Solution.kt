package solutions.aoc2026.day06

import utils.Resources
import java.util.*
import kotlin.math.abs
import kotlin.math.max

val day = (object {}).javaClass.packageName.takeLast(2).toInt()

fun main() {

    val inputLines = Resources.getLines(2026, day)
    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}

fun part2(inputLines: List<String>): Pair<Int, Int> {

    inputLines.log()
    val map = mutableMapOf<Int, MutableList<Int>>()
    inputLines.forEach { line ->
        val split1 = line.split('-')
        val main = split1.first().toInt()
        val right = split1.last()
        val rights = right.split(",").map { it.toInt() }.toMutableList()
        val currList = map.getOrDefault(main, mutableListOf())
        currList.addAll(rights)
        map[main] = currList
        for (i in rights) {
            val l = map.getOrDefault(i, mutableListOf())
            l.add(main)
            map[i] = l
        }
    }

    val nodeToCoor = mutableMapOf<Int, Pair<Int, Int>>()
    nodeToCoor[1] = Pair(47, 30)
    nodeToCoor[2] = Pair(29, 59)
    nodeToCoor[3] = Pair(56, 35)
    val allToAllDist = mutableMapOf<Int, Map<Int, Int>>()

    map.keys.forEach { k1 ->
        val dist = calcDist(k1, map)
        allToAllDist.put(k1, dist)
    }

    val alreadyCalc = mutableSetOf<Int>()
    nodeToCoor.keys.forEach { k -> alreadyCalc.add(k) }
    var notCalcSet = mutableSetOf<Int>()
    map.keys.filter { it !in alreadyCalc }.forEach { notCalcSet.add(it) }

    ex@ while (notCalcSet.isNotEmpty()) {
        for (notCalc in notCalcSet) {
            var possibleCoords: MutableSet<Pair<Int, Int>> = mutableSetOf()
            nodeToCoor.entries.forEach { entry ->
                val nodeWithCoords = entry.key
                val nodeWithCoordsCoords = entry.value
                val actualDist = allToAllDist[nodeWithCoords]!![notCalc]
                val allPossibleToOne = mutableSetOf<Pair<Int, Int>>()
                for (y in 0..100) {
                    for (x in 0..100) {
                        val calcDist = abs(nodeWithCoordsCoords.first - y) + abs(nodeWithCoordsCoords.second - x)
                        if (calcDist == actualDist) {
                            allPossibleToOne.add(Pair(y, x))
                        }
                    }
                }
                if (possibleCoords.isEmpty()) {
                    possibleCoords.addAll(allPossibleToOne)
                } else {
                    possibleCoords.retainAll(allPossibleToOne)
                }
            }
            if (possibleCoords.size == 1) {
                val found = possibleCoords.first()
                println("found for $notCalc, found $found")
                if (notCalc == 2026) {
                    return found
                }
                nodeToCoor[notCalc] = found
                var newNotCalc = mutableListOf<Int>()
                newNotCalc.addAll(notCalcSet)
                newNotCalc.remove(notCalc)
                notCalcSet = newNotCalc.toMutableSet()
                continue@ex
            }
        }
    }
    // shouldn\'t happen
    return Pair(-1, -1)
}

fun calcDist(it: Int, map: MutableMap<Int, MutableList<Int>>): Map<Int, Int> {
    val visited = mutableSetOf<Int>()
    val q: Queue<Pair<Int, Int>> = LinkedList()
    val distToNode = mutableMapOf<Int, Int>()
    q.add(Pair(it, 0))
    while (!q.isEmpty()) {
        val curr = q.poll()
        val currL = curr.first
        val currDist = curr.second
        distToNode.put(currL, currDist)
        visited.add(currL)
        map[currL]!!.forEach { n ->
            if (visited.add(n)) {
                q.add(Pair(n, currDist + 1))
            }
        }
    }
    return distToNode
}


/*
since that's a square: the middle light should have the smallest longest distance to any other light.
The longest dist from the middle is to the light in the corner(s).
I can calc all distances for all lights and take the one with min max
 */
fun part1(inputLines: List<String>): Long {

    inputLines.log()
    val map = mutableMapOf<Int, MutableList<Int>>()
    inputLines.forEach { line ->
        val split1 = line.split('-')
        val main = split1.first().toInt()
        val right = split1.last()
        val rights = right.split(",").map { it.toInt() }.toMutableList()
        val currList = map.getOrDefault(main, mutableListOf())
        currList.addAll(rights)
        map[main] = currList
        for (i in rights) {
            val l = map.getOrDefault(i, mutableListOf())
            l.add(main)
            map[i] = l
        }
    }

    var minMax = Int.MAX_VALUE
    var nodWithMin = -1
    map.keys.forEach { k ->
        val visited = mutableSetOf<Int>()
        val q: Queue<Pair<Int, Int>> = LinkedList()
        q.add(Pair(k, 0))
        var maxFound = -1
        while (!q.isEmpty()) {
            val curr = q.poll()
            val currL = curr.first
            val currDist = curr.second
            visited.add(currL)
            maxFound = max(maxFound, currDist)
            map[currL]!!.forEach { n ->
                if (visited.add(n)) {
                    q.add(Pair(n, currDist + 1))
                }
            }
        }
        if (maxFound < minMax) {
            minMax = maxFound
            nodWithMin = k
        }
        maxFound.log("min max for k = $nodWithMin")
    }
    return nodWithMin.toLong()
}

// 1523 not right, 1656 - not right, 1506 - not right

private fun <T> T.log(): T = also { println("%s".format(this)) }
private fun <T> T.log(comment: String): T = also { println("%s: %s".format(comment, this)) }
