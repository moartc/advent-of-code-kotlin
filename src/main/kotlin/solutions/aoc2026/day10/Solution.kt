package solutions.aoc2026.day10

import utils.Resources
import utils.algorithms.DIRECTIONS_4
import utils.collections.extensions.splitOnEmpty
import utils.grid.Point
import java.util.LinkedList
import java.util.PriorityQueue

val day = (object {}).javaClass.packageName.takeLast(2).toInt()
// todo refactoring
fun main() {

    val inputLines =
        Resources.getLines(2026, day)
//        Resources.getLinesExample(2026, day)

//    println("part1 = ${part1(inputLines)}")
    println("part2 = ${part2(inputLines)}")
}




var cache = mutableMapOf<List<Point>, Int>()
fun part2(inputLines: List<String>): Long {

    var totRes = 1L
    val singleBoard = inputLines.splitOnEmpty()

/*
simple (with cache) bfs
ANSWER!!!!!!!!!!!!!!!: 30  1
ANSWER!!!!!!!!!!!!!!!: 31  3
ANSWER!!!!!!!!!!!!!!!: 70  4
ANSWER!!!!!!!!!!!!!!!: 505  5

cannot calc board 2
 */

    ex@for ((index, grid) in singleBoard.withIndex()) {

        val robots = mutableListOf<Point>()
        val starts = mutableListOf<Point>()
        for (y in 0 until grid.size) {
            for (x in 0 until grid[0].length) {
                if(grid[y][x] == '@') {
                    robots.add(Point(y,x))
                } else if(grid[y][x] == 'S') {
                    starts.add(Point(y,x))
                }
            }
        }

        val costs = Array(grid.size){IntArray(grid[0].length){-1} }

        val queueCost = LinkedList<Pair<Point, Int>>()
        starts.forEach { s->
             queueCost.add(s to 0)
        }

        while(!queueCost.isEmpty()) {
            val posCost = queueCost.poll()
            val y = posCost.first.y
            val x = posCost.first.x
            val cost = posCost.second
//            if(costs[y][x] != -1 ) {
//                continue
//            }
            costs[y][x] = cost
            for ((moveY, moveX) in DIRECTIONS_4) {
                val newY = y + moveY
                val newX = x + moveX
                if((grid[newY][newX] == '@' ||grid[newY][newX] == '.') && costs[newY][newX] == -1) {
                    queueCost.add(Point(newY, newX) to cost+1)
                }
            }
        }

        val queueMain = PriorityQueue<Triple<MutableList<Point>, Int, Int>>(compareBy { x -> x!!.third })

        var currCost = -1
        for ((y, x) in robots) {
            currCost  = Math.max(currCost, costs[y][x])
        }

        queueMain.add(Triple(robots, 0 , currCost))
        cache.put(robots, 0)
        while(!queueMain.isEmpty()) {
            val currPositions = queueMain.poll()
            val robPositions = currPositions.first
            val currCost = currPositions.second
            val currPriority = currPositions.third

            var allInShelter = true
            for ((y, x) in robPositions) {
                if(grid[y][x] != 'S') {
                    allInShelter = false
                    break
                }
            }
            if(allInShelter) {
                totRes *= currCost
                currCost.log("ANSWER!!!!!!!!!!!!!!!")
                continue@ex
            }

            for ((moveY, moveX) in DIRECTIONS_4) {
                val newPos = mutableListOf<Point>()
                for (curr in robPositions) {
                    val newY = curr.y + moveY
                    val newX = curr.x + moveX
                    if(grid[newY][newX] != '#') {
                        newPos.add(Point(newY, newX))
                    } else {
                        newPos.add(curr)
                    }
                }
                if(cache.getOrDefault(newPos, Int.MAX_VALUE) > currCost+1) {
                    cache.put(newPos,currCost+1)
                    var priority = -1
                    for ((y, x) in newPos) {
                        priority = Math.max(priority, costs[y][x])
                    }
                    queueMain.add(Triple(newPos, currCost+1,currCost+1+priority))
                }

            }
        }

    }
    totRes.log("answer")
    return 12L
}


// wrong 328755000, 624634500


fun findTheBestRes (i : Int, robToSheltersAndCost: MutableList<MutableList<Pair<Point, Int>>>, taken : MutableSet<Point>) : Int {

    if(i > robToSheltersAndCost.lastIndex) {
        return 0
    }

    val pairs = robToSheltersAndCost[i]

    var best = Int.MAX_VALUE
    for ((shelter, cost) in pairs) {

        taken.add(shelter)
        val costFromOther =  findTheBestRes(i+1, robToSheltersAndCost, taken)
        taken.remove(shelter)
        if(costFromOther != Int.MAX_VALUE) {
            best = Math.min(best, cost + costFromOther)
        }
    }
    return best
}

fun findShelters(p : Point, grid: List<String>) : MutableList<Pair<Point, Int>> {

    val visited = mutableSetOf<Point>()
    val queue = LinkedList<Pair<Point, Int>>()
    visited.add(p)
    queue.add(p to 0)

    val foundShelters = mutableListOf<Pair<Point, Int>>()

    while(!queue.isEmpty()) {

        val (currPos, currCost) = queue.poll()
        val cY =currPos.y
        val cX = currPos.x
        if(grid[cY][cX] == 'S') {
            foundShelters.add(currPos to currCost)
            continue
        }


        for ((y, x) in DIRECTIONS_4) {
            val newY = cY  +y
            val newX = cX  +x
            if(newY >=0 && newY < grid.size && newX >= 0 && newX < grid[0].length) {
                // I don't think robots can dead lock themselves, so I can ignore robot at any pos
                val canVisit = grid[newY][newX] != '#'
                val nP = Point(newY, newX)
                if(canVisit && !visited.contains(nP)) {
                    visited.add(nP)
                    queue.add(nP to currCost+1)
                }
            }
        }
    }
    return foundShelters


}


/*
  I can find all shelters for each robot and then find the best way
  of assigning each robot to only 1 shelter
 */
fun part1(inputLines: List<String>): Long {

    var totRes = 1L
    val singleBoard = inputLines.splitOnEmpty()
    singleBoard.forEach { board ->
        val robots = mutableListOf<Point>()
        for (y in 0 until board.size) {
            for (x in 0 until board[0].length) {
                if(board[y][x] == '@') {
                    robots.add(Point(y,x))
                }
            }
        }
        val robToSheltersAndCost = mutableListOf<MutableList<Pair<Point, Int>>>()
        for (rIdx in 0 until robots.size) {
            val robPos = robots[rIdx]

            val findShelters = findShelters(robPos, board)
            robToSheltersAndCost.add( findShelters)
            println("for robot $rIdx on pos $robPos found = $findShelters")

        }
        // now find the best
        var bestRes = Int.MAX_VALUE
        val best = findTheBestRes(0, robToSheltersAndCost, mutableSetOf())
        totRes *= best

        best.log("best found ")

    }
    totRes.log("answer")
    return 12
}

private fun <T> T.log(): T = also { println("%s".format(this)) }
private fun <T> T.log(comment: String): T = also { println("%s: %s".format(comment, this)) }
