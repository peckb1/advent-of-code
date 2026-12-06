package me.peckb.aoc._2026.calendar.day06

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import kotlin.collections.component1
import kotlin.collections.component2

class Day06 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).readAs(::connection) { connections ->
    val connectionMap = createMapOfNeighbors(connections)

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
    val connectionMap = createMapOfNeighbors(connections)

    val edges = connectionMap.filter { it.value.size == 3 || it.value.size == 1 }
    val corners = connectionMap.filter { it.value.size == 2 }
    val randomOuterCorner = corners.entries.first()

    val gridSize = (edges.size / 4) + 2
    val grid = Array(gridSize) { Array(gridSize) { "" } }

    grid[0][0] = randomOuterCorner.key
    randomOuterCorner.value.also { entries ->
      val (a, b) = entries.toList()
      grid[0][1] = a
      grid[1][0] = b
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

        val rightsNeighbors = connectionMap[alreadyFilledToRight]
        val bottomsNeighbors = connectionMap[alreadyFilledBelow]?.toSet()
        val diagonalNeighbor = rightsNeighbors?.intersect(bottomsNeighbors!!)?.minus(me)?.first()!!
        grid[y+1][x+1] = diagonalNeighbor

        if (y == 0) {
          // top row, so we need to fill it out
          rightsNeighbors.minus(diagonalNeighbor).minus(me).firstOrNull()?.also {
            grid[y][x + 2] = it
          }
        }
        if (x + 2 == grid[y].lastIndex && y != 0) {
          rightsNeighbors.minus(diagonalNeighbor).minus(me).minus(grid[y-1][x+1]).firstOrNull()?.also {
            grid[y][x + 2] = it
          }
        }

        if (y + 1 != grid.lastIndex) {
          val possibleNextNeighborDown = bottomsNeighbors.minus(diagonalNeighbor).minus(me)
          if (possibleNextNeighborDown.size == 1 && bottomsNeighbors.contains(diagonalNeighbor)) {
            grid[y + 2][x] = possibleNextNeighborDown.first()
          } else if (possibleNextNeighborDown.size == 2) {
            val actual = possibleNextNeighborDown.minus(grid[y + 1][x - 1])
            grid[y + 2][x] = actual.first()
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

    // if you wanted to optimize, technically there is math to just rotate points around an origin
    // so you shouldn't actually need top rotate the entire grid and find the points over again
    while(!found) {
      grid.indices.forEach row@{ y ->
        grid[y].indices.forEach column@{ x ->
          if (grid[y][x] == "1") { x1 = x; y1 = y }
          if (grid[y][x] == "2") { x2 = x; y2 = y }
          if (grid[y][x] == "3") { x3 = x; y3 = y }
        }
      }

      found = y1 - 18 == y2 && x1 + 29 == x2 &&
              y2 + 27 == y3 && x2 - 24 == x3 &&
              y3 - 9 == y1 && x3 - 5 == x1

      if (!found) {
        rotateClockwise90(grid)
      }
    }

    // now that we've rotated and 1, 2, 3 are in the right "spots" (distances from eachother in the x,y at least)
    // we can grab our 2026 node
    var N2026x = -1
    var n2026y = -1
    grid.indices.forEach row@{ y ->
      grid[y].indices.forEach column@{ x ->
        if (grid[y][x] == "2026") { N2026x = x; n2026y = y }
      }
    }

    // then knowing the "actual" x,y for "1" (47,30)
    // find the difference between it and the "real" x,y for "1"
    // and apply that difference to our "2026" node
    "${n2026y + (47 - y1)},${N2026x + (30 - x1)}"
  }

  private fun connection(line: String) : Pair<String, List<String>> {
    val (source, destinationStr) = line.split("-")
    val destinations = destinationStr.split(",")

    return source to destinations
  }


  private fun createMapOfNeighbors(connections: Sequence<Pair<String, List<String>>>): MutableMap<String, MutableList<String>> {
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

    return connectionMap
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
