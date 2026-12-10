package me.peckb.aoc._2026.calendar.day10

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import java.util.PriorityQueue
import kotlin.math.max
import kotlin.text.isEmpty

class Day10 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).read { input ->
    val regions = mutableListOf<Array<CharArray>>()

    val latestRegion = mutableListOf<String>()
    input.forEach reader@{ line ->
      if(line.isEmpty()) {
        regions.add(latestRegion.map { it.toCharArray() }.toTypedArray())
        latestRegion.clear()
      } else {
        latestRegion.add(line)
      }
    }
    regions.add(latestRegion.map { it.toCharArray() }.toTypedArray())
    latestRegion.clear()

    regions.fold(1L) { acc, region ->
      val borders = (0 .. region[0].lastIndex).filter { xIndex ->
        region.all { row -> row[xIndex] == '#' }
      }
      val areas = borders.windowed(2).map { (startIndex, endIndex) ->
        region.map { row -> row.copyOfRange(startIndex, endIndex + 1) }.toTypedArray()
      }
      val pathTotals = areas.sumOf { shortestPath(it) ?: throw IllegalStateException("No Route Found") }
      acc * pathTotals
    }
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).read { input ->
    val regions = mutableListOf<Array<CharArray>>()

    val latestRegion = mutableListOf<String>()
    input.forEach reader@{ line ->
      if(line.isEmpty()) {
        regions.add(latestRegion.map { it.toCharArray() }.toTypedArray())
        latestRegion.clear()
      } else {
        latestRegion.add(line)
      }
    }
    regions.add(latestRegion.map { it.toCharArray() }.toTypedArray())
    latestRegion.clear()

    regions.fold(1L) { acc, region ->
      val pathTotals = solveBroadcastMaze(region) ?: throw IllegalStateException("No Pathing Found")
      acc * pathTotals
    }
  }

  fun shortestPath(grid: Array<CharArray>): Int? {
    val rows = grid.size
    val cols = grid[0].size
    var start = Pair(0, 0)
    var target = Pair(0, 0)

    // Locate '@' and 'S'
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        when (grid[r][c]) {
          '@' -> start = Pair(r, c)
          'S' -> target = Pair(r, c)
        }
      }
    }

    val queue = ArrayDeque<Triple<Int, Int, Int>>() // (y, x, moves)
    val visited = Array(rows) { BooleanArray(cols) }

    queue.add(Triple(start.first, start.second, 0))
    visited[start.first][start.second] = true

    val directions = listOf(
      Pair(-1, 0), // Up
      Pair(1, 0),  // Down
      Pair(0, -1), // Left
      Pair(0, 1)   // Right
    )

    while (queue.isNotEmpty()) {
      val (y, x, moves) = queue.removeFirst()

      if (y == target.first && x == target.second) {
        return moves
      }

      for ((dy, dx) in directions) {
        val newY = y + dy
        val newX = x + dx

        if (newY in 0 until rows && newX in 0 until cols &&
          grid[newY][newX] != '#' && !visited[newY][newX]
        ) {
          visited[newY][newX] = true
          queue.add(Triple(newY, newX, moves + 1))
        }
      }
    }

    return null
  }

  fun solveBroadcastMaze(grid: Array<CharArray>): Int? {
    val rows = grid.size
    val cols = grid[0].size

    val starts = mutableListOf<Point>()
    val goals = mutableListOf<Point>()

    // 1. Identify column ranges separated by full vertical walls of '#'
    val ranges = (0 .. grid[0].lastIndex)
      .filter { xIndex -> grid.all { row -> row[xIndex] == '#' } }
      .windowed(2)
      .map { (startIndex, endIndex) -> startIndex + 1..< endIndex }

    // 2. Find '@' and 'S' inside each column-bounded box
    for (colRange in ranges) {
      var startPt: Point? = null
      var goalPt: Point? = null

      for (y in 0 until rows) {
        for (x in colRange) {
          when (grid[y][x]) {
            '@' -> startPt = Point(y, x)
            'S' -> goalPt = Point(y, x)
          }
        }
      }

      if (startPt != null && goalPt != null) {
        starts.add(startPt)
        goals.add(goalPt)
      }
    }

    val uniqueAreas = starts.size

    // 3. Precompute exact BFS distances from each box's 'S' for an admissible heuristic
    val distToGoal = Array(uniqueAreas) { Array(rows) { IntArray(cols) { Int.MAX_VALUE } } }
    for (i in 0 until uniqueAreas) {
      val goal = goals[i]
      val queue = ArrayDeque<Point>()
      distToGoal[i][goal.y][goal.x] = 0
      queue.add(goal)
      while (queue.isNotEmpty()) {
        val curr = queue.removeFirst()
        val dCurr = distToGoal[i][curr.y][curr.x]
        for (d in Dir.entries) {
          val newY = curr.y + d.dy
          val newX = curr.x + d.dx
          if (newY in 0 until rows && newX in 0 until cols &&
            grid[newY][newX] != '#' && distToGoal[i][newY][newX] == Int.MAX_VALUE
          ) {
            distToGoal[i][newY][newX] = dCurr + 1
            queue.add(Point(newY, newX))
          }
        }
      }
    }

    // Heuristic: Maximum remaining shortest-path distance across all agents.
    // Since 1 broadcast move reduces each agent's distance by at most 1, max() is admissible & consistent.
    fun heuristic(positions: List<Point>): Int {
      var maxDist = 0
      for (i in 0 until uniqueAreas) {
        val (y, x) = positions[i]
        maxDist = max(maxDist, distToGoal[i][y][x])
      }
      return maxDist
    }

    // State wrapper with structural equality for HashMap/HashSet
    data class State(val pos: List<Point>)

    class Node(val state: State, val g: Int, val heuristicCost: Int) : Comparable<Node> {
      override fun compareTo(other: Node): Int = this.heuristicCost.compareTo(other.heuristicCost)
    }

    val startState = State(starts)
    val goalState = State(goals)

    val openSet = PriorityQueue<Node>()
    val gScore = HashMap<State, Int>()
    val cameFrom = HashMap<State, Pair<State, Dir>>()

    gScore[startState] = 0
    openSet.add(Node(startState, 0, heuristic(starts)))

    // 4. A* Search
    while (openSet.isNotEmpty()) {
      val current = openSet.poll()

      if (current.state == goalState) {
        // Reconstruct path
        val path = mutableListOf<Dir>()
        var curr = current.state
        while (cameFrom.containsKey(curr)) {
          val (prev, dir) = cameFrom[curr]!!
          path.add(dir)
          curr = prev
        }
        return path.size
      }

      if (current.g > (gScore[current.state] ?: Int.MAX_VALUE)) continue

      for (dir in Dir.entries) {
        val nextPos = mutableListOf<Point>()
        for (i in 0 until uniqueAreas) {
          val currCell = current.state.pos[i]
          val (y, x) = current.state.pos[i]
          val newY = y + dir.dy
          val newX = x + dir.dx

          val next = if (newY in 0 until rows && newX in 0 until cols && grid[newY][newX] != '#') {
            Point(newY, newX)
          } else {
            currCell // Blocked by wall, stay in place
          }
          nextPos.add(next)
        }

        val nextState = State(nextPos)
        val tentativeG = current.g + 1

        if (tentativeG < (gScore[nextState] ?: Int.MAX_VALUE)) {
          cameFrom[nextState] = current.state to dir
          gScore[nextState] = tentativeG
          openSet.add(Node(nextState, tentativeG, tentativeG + heuristic(nextPos)))
        }
      }
    }

    return null
  }
}

data class Point(val y: Int, val x: Int)

enum class Dir(val dy: Int, val dx: Int) {
  UP(-1, 0),
  DOWN(1, 0),
  LEFT(0, -1),
  RIGHT(0, 1)
}