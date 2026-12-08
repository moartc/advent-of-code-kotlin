package solutions.aoc2026.day07

import com.google.ortools.Loader
import com.google.ortools.linearsolver.MPSolver
import com.google.ortools.linearsolver.MPVariable
import utils.Resources
import utils.grid.Point
import java.util.*
import kotlin.math.roundToLong

val day = (object {}).javaClass.packageName.takeLast(2).toInt()

fun main() {
    val inputLines = Resources.getLines(2026, day)
    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}


fun part1(inputLines: List<String>): String {

    val knownCoords = mutableMapOf<String, Point>()
    val allData = mutableListOf<Data>()
    inputLines.forEach { line ->
        val split = line.split(" ")
        val name = split[0]
        val type = split[2].trim()
        when (type) {
            "at" -> {
                val pos = split[3].split(",")
                val y = pos[0].toInt()
                val x = pos[1].toInt()
                allData.add(Data(name, 0, y, x, "", ""))
            }

            "between" -> {
                val between1 = split[3].trim()
                val between2 = split[5].trim()
                allData.add(Data(name, 2, 0, 0, between1, between2))
            }

            else -> { // from
                val pos = split[2].trim().split(",")
                val yFrom = pos[0].toInt()
                val xFrom = pos[1].toInt()
                allData.add(Data(name, 1, yFrom, xFrom, split[4].trim(), ""))
            }
        }
    }

    val queue = LinkedList<Data>()
    allData.forEach { queue.add(it) }

    while (!queue.isEmpty() && !knownCoords.containsKey("SHOVEL")) {
        val point: Data = queue.poll()

        if (point.type == 0) {
            knownCoords[point.name] = Point(point.y, point.x)
            continue
        } else if (point.type == 1) {
            val fromEl = point.between1OrFrom
            val yFrom = point.y
            val xFrom = point.x
            if (knownCoords.containsKey(fromEl)) {
                val ref = knownCoords[fromEl]!!
                val newY = ref.y + yFrom
                val newX = ref.x + xFrom
                knownCoords[point.name] = Point(newY, newX)
                continue
            }
        } else { // type 2
            if (knownCoords.containsKey(point.between1OrFrom) && knownCoords.containsKey(point.between2)) {
                val pos1 = knownCoords[point.between1OrFrom]!!
                val pos2 = knownCoords[point.between2]!!
                val yPos = (pos1.y + pos2.y) / 2
                val xPos = (pos1.x + pos2.x) / 2
                knownCoords[point.name] = Point(yPos, xPos)
                continue
            }
        }
        // couldn't handle - add back
        queue.add(point)
    }
    val answer = knownCoords["SHOVEL"]!!
    return "${answer.y},${answer.x}"
}


fun part2(inputLines: List<String>): String {

    val min = -100_0000.0
    val max = 100_0000.0

    // all previous approaches failed, I'm using the same lib as in the 2025 day 10 solution
    Loader.loadNativeLibraries()
    val nameToY = mutableMapOf<String, MPVariable>()
    val nameToX = mutableMapOf<String, MPVariable>()
    val mySolver = MPSolver.createSolver("GLOP")
    inputLines.forEach { line ->
        val split = line.split(" ")
        val name = split[0]
        val type = split[2].trim()
        when (type) {
            "at" -> {
                val pos = split[3].split(",")
                val y = pos[0].toDouble()
                val x = pos[1].toDouble()
                val yV = nameToY.getOrPut(name) { mySolver.makeNumVar(min, max, name + "y") }
                val xV = nameToX.getOrPut(name) { mySolver.makeNumVar(min, max, name + "y") }
                yV.setBounds(y, y)
                xV.setBounds(x, x)
            }

            "between" -> {

                val yV = nameToY.getOrPut(name) { mySolver.makeNumVar(min, max, name + "y") }
                val xV = nameToX.getOrPut(name) { mySolver.makeNumVar(min, max, name + "x") }

                val between1 = split[3].trim()
                val between2 = split[5].trim()

                val between1YV = nameToY.getOrPut(between1) { mySolver.makeNumVar(min, max, between1 + "y") }
                val between1XV = nameToX.getOrPut(between1) { mySolver.makeNumVar(min, max, between1 + "x") }

                val between2YV = nameToY.getOrPut(between2) { mySolver.makeNumVar(min, max, between2 + "y") }
                val between2XV = nameToX.getOrPut(between2) { mySolver.makeNumVar(min, max, between2 + "x") }

                // A = (B + C) / 2 -> 2A == B + C -> B + C -2A == 0
                val constraintForY = mySolver.makeConstraint(0.0, 0.0)
                constraintForY.setCoefficient(yV, -2.0)
                constraintForY.setCoefficient(between1YV, 1.0)
                constraintForY.setCoefficient(between2YV, 1.0)

                val constraintForX = mySolver.makeConstraint(0.0, 0.0)
                constraintForX.setCoefficient(xV, -2.0)
                constraintForX.setCoefficient(between1XV, 1.0)
                constraintForX.setCoefficient(between2XV, 1.0)
            }

            else -> { // from
                val pos = split[2].trim().split(",")
                val yFrom = pos[0].toLong()
                val xFrom = pos[1].toLong()
                val fromName = split[4].trim()

                val yV = nameToY.getOrPut(name) { mySolver.makeNumVar(min, max, name + "y") }
                val xV = nameToX.getOrPut(name) { mySolver.makeNumVar(min, max, name + "x") }
                val fromYV = nameToY.getOrPut(fromName) { mySolver.makeNumVar(min, max, fromName + "y") }
                val fromXV = nameToX.getOrPut(fromName) { mySolver.makeNumVar(min, max, fromName + "x") }

                // A is y x from B
                // Ay - y == By -> Ay - By == y
                // Ax - x == Bx -> Ax - Bx == x
                val cForY = mySolver.makeConstraint(yFrom.toDouble(), yFrom.toDouble())
                cForY.setCoefficient(yV, 1.0)
                cForY.setCoefficient(fromYV, -1.0)
                val cForX = mySolver.makeConstraint(xFrom.toDouble(), xFrom.toDouble())
                cForX.setCoefficient(xV, 1.0)
                cForX.setCoefficient(fromXV, -1.0)
            }
        }
    }

    mySolver.solve()
    val y = nameToY["X"]!!.solutionValue().roundToLong()
    val x = nameToX["X"]!!.solutionValue().roundToLong()
    return "$y,$x"
}

// type: 0 - at, 1 - from, 2 between,
class Data(val name: String, val type: Int, val y: Int, val x: Int, val between1OrFrom: String, val between2: String) {
    override fun toString(): String {
        return "Data(name='$name', type=$type, y=$y, x=$x, between1OrFrom='$between1OrFrom', between2='$between2')"
    }
}
//    val y = nameToY.get("SHOVEL")!!.solutionValue().roundToLong()
//    val x = nameToX.get("SHOVEL")!!.solutionValue().roundToLong()
// 13141,15290 wrong
// 13142,15290 wrong


