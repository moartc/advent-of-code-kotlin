package solutions.aoc2026.day09

import utils.Resources
import utils.grid.Point

val day = (object {}).javaClass.packageName.takeLast(2).toInt()


val UP = 0
val RIGHT = 1
val DOWN = 2
val LEFT = 3

fun main() {

    val inputLines = Resources.getLines(2026, day)
//        Resources.getLinesExample(2026, day)

    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}


fun part2(inputLines: List<String>): Long {


    val grid = inputLines.map { line -> line.toMutableList() }.toMutableList()

    // do part 1 since it's correct
    var wasChange = true
    ex@ while (wasChange) {
        wasChange = false
        for ((y, element) in grid.withIndex()) {
            for (x in grid[0].indices) {
                val shape = getShape(y, x, grid)
                if (shape != null) {
                    element[x] = shape
                    wasChange = true
                    continue@ex
                }
            }
        }
    }
//    for ((index, chars) in grid.withIndex()) {
//        println(chars)
//    }

    // last list: up right down left, 0 - no, 1 - yes , 2 - unknown
    val nodeConnections = Array(grid.size) { Array(grid[0].size) { IntArray(4) { 2 } } }
    for ((y, element) in grid.withIndex()) {
        for (x in grid[0].indices) {
            val curr = grid[y][x]
            if (x == 0) {
                nodeConnections[y][x][LEFT] = 0
            } else if (x == grid[0].lastIndex) {
                nodeConnections[y][x][RIGHT] = 0
            }
            if (y == 0) {
                nodeConnections[y][x][UP] = 0
            } else if (y == grid.lastIndex) {
                nodeConnections[y][x][DOWN] = 0
            }
            setConnection(y, x, nodeConnections, curr)
        }
    }


    while (true) {

        var changed = true
        while (changed) {
            changed = false
            for (y in grid.indices) {
                for (x in grid[0].indices) {
                    if (grid[y][x] == '#') continue
                    val c = nodeConnections[y][x]
                    val setToTrue = c.count { it == 1 }
                    val unknown = c.count { it == 2 }

                    if (setToTrue > 2 || setToTrue + unknown < 2) {
                        error("error for y=$y x=$x")
                    }
                    if (unknown > 0 && setToTrue == 2) {
                        for ((index, i) in c.withIndex()) {
                            if (i == 2) {
                                // set unknown to No
                                setEdge(y, x, index, 0, nodeConnections)
                            }
                        }
                        changed = true
                    }
                    if (unknown > 0 && setToTrue + unknown == 2) {
                        // set unknown to true
                        for ((index, i) in c.withIndex()) {
                            if (i == 2) {
                                // set unknown to True
                                setEdge(y, x, index, 1, nodeConnections)
                            }
                        }
                        changed = true
                    }
                }
            }
        }

        val endToEndParts = mutableMapOf<Point, Point>()

        for (y in 0 until nodeConnections.size) {
            for (x in 0 until nodeConnections[0].size) {
                val oneCtr = nodeConnections[y][x].count { it == 1 }
                if (oneCtr == 1) { // i should start here
                    val visited = mutableSetOf<Point>()
                    var curr: Point? = Point(y, x)
                    var prev: Point? = null
                    visited.add(curr!!)
                    while (curr != null) {
                        // check all neighbours
                        prev = curr
                        curr = null
                        for (i in 0..3) {
                            if (nodeConnections[prev!!.y][prev!!.x][i] == 1) {
                                val nY = dy[i] + prev.y
                                val nX = dx[i] + prev.x
                                if (nY in nodeConnections.indices && nX in nodeConnections[0].indices && visited.add(Point(nY, nX))) {
                                    curr = Point(nY, nX)
                                }
                            }
                        }
                    }
                    val p = Point(y, x)
                    endToEndParts[p] = prev!!
                    endToEndParts[prev] = p
                }

            }
        }
        var blocked = false
        for ((end, other) in endToEndParts) {
            for (d in 0..3) {
                if (nodeConnections[end.y][end.x][d] != 2) {
                    continue
                }
                val neighbour = Point(end.y + dy[d], end.x + dx[d])
                if (neighbour == other) { // loop
                    setEdge(end.y, end.x, d, 0, nodeConnections)
                    blocked = true
                }
            }
        }
        if (!blocked) {
            break
        }
    }
    // set chars in the main grid
    for (y in 0 until grid.size) {
        for (x in 0 until grid[0].size) {
            if (grid[y][x] == '.') {
                val edges = nodeConnections[y][x] // up right down left
                if (edges[0] == 0 && edges[1] == 0 && edges[2] == 1 && edges[3] == 1) {
                    grid[y][x] = '7'
                } else if (edges[0] == 0 && edges[1] == 1 && edges[2] == 0 && edges[3] == 1) {
                    grid[y][x] = '-'
                } else if (edges[0] == 1 && edges[1] == 0 && edges[2] == 0 && edges[3] == 1) {
                    grid[y][x] = 'J'
                } else if (edges[0] == 0 && edges[1] == 1 && edges[2] == 1 && edges[3] == 0) {
                    grid[y][x] = 'F'
                } else if (edges[0] == 1 && edges[1] == 0 && edges[2] == 1 && edges[3] == 0) {
                    grid[y][x] = '|'
                } else if (edges[0] == 1 && edges[1] == 1 && edges[2] == 0 && edges[3] == 0) {
                    grid[y][x] = 'L'
                } else {
                    error("unknown edge")

                }
            }
        }
    }


    // cost from part 1
    val printCost = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )

    var cost = 0L
    for (y in 0 until grid.size) {
        for (x in 0 until grid[0].size) {
            if (printCost.containsKey(grid[y][x])) {
                val factorCost = x * 1000 + y
                cost += printCost[grid[y][x]]!! * (factorCost + 1)
            }
        }
    }

    return cost
}

val dy = intArrayOf(-1, 0, 1, 0)   // UP RIGHT DOWN LEFT
val dx = intArrayOf(0, 1, 0, -1)
fun setEdge(y: Int, x: Int, d: Int, v: Int, nc: Array<Array<IntArray>>) {
    nc[y][x][d] = v
    val newY = y + dy[d]
    val newX = x + dx[d]
    if (newY in nc.indices && newX in nc[0].indices) {
        nc[newY][newX][(d + 2) % 4] = v
    }
}

fun setConnection(y: Int, x: Int, nodeConnections: Array<Array<IntArray>>, c: Char) {

    if (c == '.') {
        if (y == 0) nodeConnections[y][x][UP] = 0
        if (x == nodeConnections[0].lastIndex) nodeConnections[y][x][RIGHT] = 0
        if (y == nodeConnections.lastIndex) nodeConnections[y][x][DOWN] = 0
        if (x == 0) nodeConnections[y][x][LEFT] = 0

    } else if (c == '|') {
        nodeConnections[y][x][UP] = 1
        nodeConnections[y][x][RIGHT] = 0
        nodeConnections[y][x][DOWN] = 1
        nodeConnections[y][x][LEFT] = 0

        if (y > 0) nodeConnections[y - 1][x][DOWN] = 1
        if (x < nodeConnections[0].lastIndex) nodeConnections[y][x + 1][LEFT] = 0
        if (y < nodeConnections.lastIndex) nodeConnections[y + 1][x][UP] = 1
        if (x > 0) nodeConnections[y][x - 1][RIGHT] = 0
    } else if (c == '-') {
        nodeConnections[y][x][UP] = 0
        nodeConnections[y][x][RIGHT] = 1
        nodeConnections[y][x][DOWN] = 0
        nodeConnections[y][x][LEFT] = 1

        if (y > 0) nodeConnections[y - 1][x][DOWN] = 0
        if (x < nodeConnections.lastIndex) nodeConnections[y][x + 1][LEFT] = 1
        if (y < nodeConnections.lastIndex) nodeConnections[y + 1][x][UP] = 0
        nodeConnections[y][x - 1][RIGHT] = 1
    } else if (c == 'F') {
        nodeConnections[y][x][UP] = 0
        nodeConnections[y][x][RIGHT] = 1
        nodeConnections[y][x][DOWN] = 1
        nodeConnections[y][x][LEFT] = 0

        if (y > 0) nodeConnections[y - 1][x][DOWN] = 0
        if (x < nodeConnections.lastIndex) nodeConnections[y][x + 1][LEFT] = 1
        if (y < nodeConnections.lastIndex) nodeConnections[y + 1][x][UP] = 1
        if (x > 0) nodeConnections[y][x - 1][RIGHT] = 0
    } else if (c == '7') {
        nodeConnections[y][x][UP] = 0
        nodeConnections[y][x][RIGHT] = 0
        nodeConnections[y][x][DOWN] = 1
        nodeConnections[y][x][LEFT] = 1

        if (y > 0) nodeConnections[y - 1][x][DOWN] = 0
        if (x < nodeConnections[0].lastIndex) nodeConnections[y][x + 1][LEFT] = 0
        if (y < nodeConnections.lastIndex) nodeConnections[y + 1][x][UP] = 1
        nodeConnections[y][x - 1][RIGHT] = 1
    } else if (c == 'L') {
        nodeConnections[y][x][UP] = 1
        nodeConnections[y][x][RIGHT] = 1
        nodeConnections[y][x][DOWN] = 0
        nodeConnections[y][x][LEFT] = 0

        if (y > 0) nodeConnections[y - 1][x][DOWN] = 1
        if (x < nodeConnections.lastIndex) nodeConnections[y][x + 1][LEFT] = 1
        if (y < nodeConnections.lastIndex) nodeConnections[y + 1][x][UP] = 0
        if (x > 0) nodeConnections[y][x - 1][RIGHT] = 0
    } else if (c == 'J') {
        nodeConnections[y][x][UP] = 1
        nodeConnections[y][x][RIGHT] = 0
        nodeConnections[y][x][DOWN] = 0
        nodeConnections[y][x][LEFT] = 1

        if (y > 0) nodeConnections[y - 1][x][DOWN] = 1
        if (x < nodeConnections[0].lastIndex) nodeConnections[y][x + 1][LEFT] = 0
        if (y < nodeConnections.lastIndex) nodeConnections[y + 1][x][UP] = 0
        nodeConnections[y][x - 1][RIGHT] = 1
    } else if (c == '#') {
        nodeConnections[y][x][UP] = 0
        nodeConnections[y][x][RIGHT] = 0
        nodeConnections[y][x][DOWN] = 0
        nodeConnections[y][x][LEFT] = 0

        if (y > 0) nodeConnections[y - 1][x][DOWN] = 0
        if (x < nodeConnections[0].lastIndex) nodeConnections[y][x + 1][LEFT] = 0
        if (y < nodeConnections.lastIndex) nodeConnections[y + 1][x][UP] = 0
        if (x > 0) nodeConnections[y][x - 1][RIGHT] = 0
    } else {
        error("unknown char = $c")
    }


}

fun part1(inputLines: List<String>): Long {

    val grid = inputLines.map { line -> line.toMutableList() }.toMutableList()

    var wasChange = true
    ex@ while (wasChange) {
        wasChange = false
        for (y in 0 until grid.size) {
            for (x in 0 until grid[0].size) {
                val shape = getShape(y, x, grid)
                if (shape != null) {
                    grid[y][x] = shape
                    wasChange = true
                    continue@ex
                }
            }
        }
    }

    val printCost = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )

    var cost = 0L
    for ((y, element) in grid.withIndex()) {
        for (x in grid[0].indices) {
            if (printCost.containsKey(element[x])) {
                val factorCost = x * 1000 + y
                cost += printCost[element[x]]!! * (factorCost + 1)
            }
        }
    }

    return cost
}

fun getShape(y: Int, x: Int, grid: MutableList<MutableList<Char>>): Char? {

    val currChar = grid[y][x]
    if (currChar != '.') {
        return null
    }
    if (y == 0 && x == 0) { // corners
        return 'F'
    } else if (y == grid.lastIndex && x == 0) {
        return 'L'
    } else if (y == 0 && x == grid[0].lastIndex) {
        return '7'
    } else if (y == grid.lastIndex && x == grid[0].lastIndex) {
        return 'J'
    }

    val blockTop = y == 0 || grid[y - 1][x] == '#' || grid[y - 1][x] == 'J' || grid[y - 1][x] == 'L' || grid[y - 1][x] == '-'
    val blockBottom =
        y == grid.lastIndex || grid[y + 1][x] == '#' || grid[y + 1][x] == '7' || grid[y + 1][x] == 'F' || grid[y + 1][x] == '-'
    val blockLeft = x == 0 || grid[y][x - 1] == '#' || grid[y][x - 1] == '7' || grid[y][x - 1] == 'J' || grid[y][x - 1] == '|'
    val blockRight =
        x == grid[0].lastIndex || grid[y][x + 1] == '#' || grid[y][x + 1] == 'F' || grid[y][x + 1] == 'L' || grid[y][x + 1] == '|'

    if (blockBottom && blockLeft) {
        return 'L'
    }
    if (blockBottom && blockRight) {
        return 'J'
    }
    if (blockTop && blockLeft) {
        return 'F'
    }
    if (blockTop && blockRight) {
        return '7'
    }

    val connectTop = y != 0 && (grid[y - 1][x] == '|' || grid[y - 1][x] == '7' || grid[y - 1][x] == 'F')
    val connectBottom = y != grid.lastIndex && (grid[y + 1][x] == '|' || grid[y + 1][x] == 'J' || grid[y + 1][x] == 'L')
    val connectLeft = x != 0 && (grid[y][x - 1] == '-' || grid[y][x - 1] == 'L' || grid[y][x - 1] == 'F')
    val connectRight = x != grid[0].lastIndex && (grid[y][x + 1] == '-' || grid[y][x + 1] == '7' || grid[y][x + 1] == 'J')


    if (connectBottom && connectTop) {
        return '|'
    }
    if (connectLeft && connectRight) {
        return '-'
    }

    // blocks on both sides and connect
    if (connectTop && blockRight && blockLeft) {
        return '|'
    }
    if (connectBottom && blockRight && blockLeft) {
        return '|'
    }

    if (connectLeft && blockTop && blockBottom) {
        return '-'
    }
    if (connectRight && blockTop && blockBottom) {
        return '-'
    }

    if (connectLeft && connectBottom) {
        return '7'
    }
    if (connectLeft && connectTop) {
        return 'J'
    }
    if (connectRight && connectBottom) {
        return 'F'
    }
    if (connectRight && connectTop) {
        return 'L'
    }


    if (!blockBottom && !blockTop && blockLeft && blockRight) {
        return '|'
    }
    if (!blockLeft && !blockRight && blockTop && blockBottom) {
        return '-'
    }
    return null
}


private fun <T> T.log(): T = also { println("%s".format(this)) }
private fun <T> T.log(comment: String): T = also { println("%s: %s".format(comment, this)) }

