package me.peckb.aoc._2026.calendar.day06

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import kotlin.collections.component1
import kotlin.collections.component2

class Day06 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).readAs(::connection) { connections ->
    val connectionMap = mutableMapOf<String, MutableList<String>>()

    connections.forEach { (source, destinations) ->
      destinations.forEach { destination ->
        connectionMap.merge(source, mutableListOf(destination)) { originalList, newList ->
          originalList.also { it.addAll(newList) }
        }
        connectionMap.merge(destination, mutableListOf(source)) { originalList, newList ->
          originalList.also { it.addAll(newList) }
        }
      }
    }

    while (connectionMap.size > 1) {
      val walls = connectionMap.filter { it.value.size != 4 }

      walls.forEach { (source, destinations) ->
        connectionMap.remove(source)
        destinations.forEach { destination ->
          connectionMap[destination]?.also { it.remove(source) }
        }
      }
    }

    connectionMap.keys.first()
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).readAs(::connection) { connections ->
    val nodesById = mutableMapOf<String, Node>()
    val nodesMap = mutableMapOf<Node, MutableList<Node>>()

    connections.forEach { (source, destinations) ->
      val sourceNode = nodesById[source] ?: Node(source, -1, -1)
      nodesById.putIfAbsent(source, sourceNode)

      destinations.forEach { destination ->
        val destinationNode = nodesById[destination] ?: Node(destination, -1, -1)
        nodesById.putIfAbsent(destination, destinationNode)

        nodesMap.merge(sourceNode, mutableListOf(destinationNode)) { originalList, newList ->
          originalList.also { it.addAll(newList) }
        }
        nodesMap.merge(destinationNode, mutableListOf(sourceNode)) { originalList, newList ->
          originalList.also { it.addAll(newList) }
        }
      }
    }

    val edges = nodesMap.filter { it.value.size == 3 || it.value.size == 1 }
    val corners = nodesMap.filter { it.value.size == 2 }
    val randomOuterCorner = corners.entries.first()

    val gridSize = (edges.size / 4) + 2
    val grid = Array(gridSize) { Array(gridSize) { Node("-1", -1, -1) } }

    grid[0][0] = randomOuterCorner.key.also { it.x = 0; it.y = 0 }
    randomOuterCorner.value.also { entries ->
      val (a, b) = entries.toList()
      grid[0][1] = a.also { it.x = 1; it.y = 0 }
      grid[1][0] = b.also { it.x = 0; it.y = 1 }
    }

    grid.indices.forEach row@{ y ->
      val lastRow = y == grid.lastIndex
      if (lastRow) return@row

      grid[y].indices.forEach column@{ x ->
        val lastColumn = x == grid[y].lastIndex
        if (lastColumn) return@column

        val me = grid[y][x]
        val alreadyFilledToRight = grid[y][x+1]
        val alreadyFilledBelow = grid[y+1][x]

        val rightsNeighbors = nodesMap[alreadyFilledToRight]!!
        val bottomsNeighbors = nodesMap[alreadyFilledBelow]!!
        val diagonalNeighbor = rightsNeighbors.intersect(bottomsNeighbors).minus(me).firstOrNull()
        grid[y+1][x+1] = diagonalNeighbor!!.also { it.x = x+1; it.y = y+1 }

        if (y == 0) {
          // top row, so we need to fill it out
          rightsNeighbors.minus(diagonalNeighbor).minus(me).firstOrNull()?.also {
            grid[y][x + 2] = it.also { it.x = x+2; it.y = y }
          }
        }
        if (x + 2 == grid[y].lastIndex && y != 0) {
          rightsNeighbors.minus(diagonalNeighbor).minus(me).minus(grid[y-1][x+1]).firstOrNull()?.also {
            grid[y][x + 2] = it.also { it.x = x+2; it.y = y }
          }
        }

        if (y + 1 != grid.lastIndex) {
          val possibleNextNeighborDown = bottomsNeighbors.minus(diagonalNeighbor).minus(me)
          if (possibleNextNeighborDown.size == 1 && bottomsNeighbors.contains(diagonalNeighbor)) {
            grid[y + 2][x] = possibleNextNeighborDown.first().also { it.x = x; it.y = y+2 }
          } else if (possibleNextNeighborDown.size == 2) {
            val actual = possibleNextNeighborDown.minus(grid[y + 1][x - 1])
            grid[y + 2][x] = actual.first().also { it.x = x; it.y = y+2 }
          }
        }
      }
    }

    var found = false
    var x1 = -1
    var y1 = -1
    var x2 = -1
    var y2 = -1
    var x3 = -1
    var y3 = -1

    while(!found) {
      grid.indices.forEach row@{ y ->
        grid[y].indices.forEach column@{ x ->
          if (grid[y][x].id == "1") { x1 = x; y1 = y }
          if (grid[y][x].id == "2") { x2 = x; y2 = y }
          if (grid[y][x].id == "3") { x3 = x; y3 = y }
        }
      }

      found = y1 - 18 == y2 && x1 + 29 == x2 &&
              y2 + 27 == y3 && x2 - 24 == x3 &&
              y3 - 9 == y1 && x3 - 5 == x1
      if (!found) {
        rotateClockwise90(grid)
      }
    }

    var N2026x = -1
    var n2026y = -1
    grid.indices.forEach row@{ y ->
      grid[y].indices.forEach column@{ x ->
        if (grid[y][x].id == "2026") { N2026x = x; n2026y = y }
      }
    }

    "${n2026y + (47 - y1)},${N2026x + (30 - x1)}"
  }

  private fun connection(line: String) : Pair<String, List<String>> {
    val (source, destinationStr) = line.split("-")
    val destinations = destinationStr.split(",")

    return source to destinations
  }

  fun <T> rotateClockwise90(matrix: Array<Array<T>>) {
    val n = matrix.size
    if (n <= 1) return

    // 1. Transpose the matrix (swap matrix[i][j] with matrix[j][i])
    for (i in 0 until n) {
      for (j in i + 1 until n) {
        val temp = matrix[i][j]
        matrix[i][j] = matrix[j][i]
        matrix[j][i] = temp
      }
    }

    // 2. Reverse each row
    for (i in 0 until n) {
      matrix[i].reverse()
    }
  }

}

data class Node(val id: String, var x: Int, var y: Int) {
  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (javaClass != other?.javaClass) return false

    other as Node

    return id == other.id
  }

  override fun hashCode(): Int {
    return id.hashCode()
  }

  override fun toString(): String {
    return id.padEnd(5, ' ')
  }
}
