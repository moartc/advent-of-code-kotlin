package solutions.aoc2026.day06

import utils.Resources
import utils.parser.getInts
import java.util.*
import kotlin.math.abs
import kotlin.math.max

val day = (object {}).javaClass.packageName.takeLast(2).toInt()

fun main() {

    val inputLines = Resources.getLines(2026, day)
    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}

/*
since that's a square, the middle light should have the smallest longest distance to any other light.
The longest dist from the middle is to the light in the corner(s).
I can calc all distances for every light and take the one with min max
 */
fun part1(inputLines: List<String>): Int {

    val adjacencyList = mutableMapOf<Int, MutableList<Int>>()
    inputLines.forEach { line ->
        val split = line.split('-')
        val leftNode = split.first().toInt()
        val rightPart = split.last()
        val rightNodes = rightPart.getInts()
        val currList = adjacencyList.getOrDefault(leftNode, mutableListOf())
        currList.addAll(rightNodes)
        adjacencyList[leftNode] = currList
        for (i in rightNodes) {
            val l = adjacencyList.getOrDefault(i, mutableListOf())
            l.add(leftNode)
            adjacencyList[i] = l
        }
    }

    var minMax = Int.MAX_VALUE
    var nodWithMin = -1
    adjacencyList.keys.forEach { k ->
        val visited = mutableSetOf<Int>()
        val queue: Queue<Pair<Int, Int>> = LinkedList()
        queue.add(Pair(k, 0))
        var maxFound = -1
        while (!queue.isEmpty()) {
            val currNodeToDist = queue.poll()
            val currNode = currNodeToDist.first
            val currDist = currNodeToDist.second
            visited.add(currNode)
            maxFound = max(maxFound, currDist)
            adjacencyList[currNode]!!.forEach { n ->
                if (visited.add(n)) {
                    queue.add(Pair(n, currDist + 1))
                }
            }
        }
        if (maxFound < minMax) {
            minMax = maxFound
            nodWithMin = k
        }
    }
    return nodWithMin
}

fun part2(inputLines: List<String>): Pair<Int, Int> {

    val adjacencyList = mutableMapOf<Int, MutableList<Int>>()
    inputLines.forEach { line ->
        val split = line.split('-')
        val leftNode = split.first().toInt()
        val rightPart = split.last()
        val rightNodes = rightPart.getInts()
        val currList = adjacencyList.getOrDefault(leftNode, mutableListOf())
        currList.addAll(rightNodes)
        adjacencyList[leftNode] = currList
        for (i in rightNodes) {
            val l = adjacencyList.getOrDefault(i, mutableListOf())
            l.add(leftNode)
            adjacencyList[i] = l
        }
    }

    val nodeToCoordinates = mutableMapOf<Int, Pair<Int, Int>>()
    nodeToCoordinates[1] = Pair(47, 30)
    nodeToCoordinates[2] = Pair(29, 59)
    nodeToCoordinates[3] = Pair(56, 35)
    val allToAllDist = mutableMapOf<Int, Map<Int, Int>>()
    adjacencyList.keys.forEach { key ->
        allToAllDist[key] = calcAllDistancesFromNode(key, adjacencyList)
    }

    val alreadyCalculated = mutableSetOf<Int>()
    nodeToCoordinates.keys.forEach { k -> alreadyCalculated.add(k) }
    val notCalculatedYet = mutableSetOf<Int>()
    adjacencyList.keys.filter { it !in alreadyCalculated }.forEach { notCalculatedYet.add(it) }

    while (notCalculatedYet.isNotEmpty()) {
        for (nodeToCalcId in notCalculatedYet) {
            val possibleCoords: MutableSet<Pair<Int, Int>> = mutableSetOf()
            nodeToCoordinates.forEach { entry ->
                val nodeWithCoordsId = entry.key
                val nodeWithCoordsCoords = entry.value
                val actualDist = allToAllDist[nodeWithCoordsId]!![nodeToCalcId]
                val allPossibleToOne = mutableSetOf<Pair<Int, Int>>()
                for (y in 0..100) {
                    for (x in 0..100) {
                        val calculatedDistance = abs(nodeWithCoordsCoords.first - y) + abs(nodeWithCoordsCoords.second - x)
                        if (calculatedDistance == actualDist) {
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
                if (nodeToCalcId == 2026) {
                    return found
                }
                nodeToCoordinates[nodeToCalcId] = found
                notCalculatedYet.remove(nodeToCalcId)
                break
            }
        }
    }
    // shouldn't happen
    return Pair(-1, -1)
}

fun calcAllDistancesFromNode(node: Int, adjacencyList: MutableMap<Int, MutableList<Int>>): Map<Int, Int> {
    val visited = mutableSetOf<Int>()
    val queue: Queue<Pair<Int, Int>> = LinkedList()
    val distToNode = mutableMapOf<Int, Int>()
    queue.add(Pair(node, 0))
    while (!queue.isEmpty()) {
        val nodeDist = queue.poll()
        val currentNode = nodeDist.first
        val currentDist = nodeDist.second
        distToNode[currentNode] = currentDist
        visited.add(currentNode)
        adjacencyList[currentNode]!!.forEach { n ->
            if (visited.add(n)) {
                queue.add(Pair(n, currentDist + 1))
            }
        }
    }
    return distToNode
}
