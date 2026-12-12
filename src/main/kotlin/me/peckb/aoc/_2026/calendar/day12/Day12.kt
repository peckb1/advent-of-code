package me.peckb.aoc._2026.calendar.day12

import me.peckb.aoc._2026.calendar.day12.Day12.Side.EAST
import me.peckb.aoc._2026.calendar.day12.Day12.Side.NORTH
import me.peckb.aoc._2026.calendar.day12.Day12.Side.SOUTH
import me.peckb.aoc._2026.calendar.day12.Day12.Side.WEST
import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory

class Day12 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  enum class Side {
    NORTH, EAST, SOUTH, WEST;

    fun opposite(): Side = when (this) {
      NORTH -> SOUTH
      SOUTH -> NORTH
      EAST  -> WEST
      WEST  -> EAST
    }
  }

  data class StepCacheKey(
    val roomId: Char,
    val recursions: Int,
    val entrySide: Side,
    val exitSide: Side
  )

  private data class BlockSide(
    val bx: Int,
    val by: Int,
    val side: Side
  )

  fun partOne(filename: String) = generatorFactory.forFile(filename).read { input ->
    val schematicsById = mutableMapOf<Char, Array<CharArray>>()
    val exitsForRoom = mutableMapOf<Char, Map<Side, Map<Side, Int>>>()

    val inputLines = input.toList()
    val secondRoomStartIndex = (1..inputLines.lastIndex).first { inputLines[it].startsWith("Room") }
    val chunks = inputLines.chunked(secondRoomStartIndex)

    val lastRoomData = chunks.last()
    val emptyRows = lastRoomData.indices.filter { lastRoomData[it].isEmpty() }
    val roomSize = emptyRows[1] - emptyRows[0] - 1

    chunks.forEach { fillMaps(schematicsById, exitsForRoom, it, roomSize) }

    shortestSideToSideSteps(
      entrySide = WEST,
      exitSide = EAST,
      recursions = 8,
      roomSize = roomSize,
      roomId = 'T',
      schematicsById = schematicsById,
      exitsForRoom = exitsForRoom
    )
  }

  fun shortestSideToSideSteps(
    entrySide: Side,
    exitSide: Side,
    recursions: Int,
    roomSize: Int,
    roomId: Char,
    schematicsById: Map<Char, Array<CharArray>>,
    exitsForRoom: Map<Char, Map<Side, Map<Side, Int>>>,
    cache: HashMap<StepCacheKey, Long> = HashMap()
  ): Long {
    val cacheKey = StepCacheKey(roomId, recursions, entrySide, exitSide)
    cache[cacheKey]?.let { return it }

    val schematic = schematicsById.getValue(roomId)
    val mid = roomSize / 2
    val dist = HashMap<BlockSide, Long>()
    val queue = ArrayDeque<BlockSide>()

    fun relax(bx: Int, by: Int, side: Side, steps: Long) {
      if (bx !in 0 until roomSize || by !in 0 until roomSize) return
      val k = BlockSide(bx, by, side)
      val prev = dist[k]
      if (prev == null || steps < prev) {
        dist[k] = steps
        queue.addLast(k)
      }
    }

    when (entrySide) {
      WEST  -> relax(0, mid, WEST, 0L)
      EAST  -> relax(roomSize - 1, mid, EAST, 0L)
      NORTH -> relax(mid, 0, NORTH, 0L)
      SOUTH -> relax(mid, roomSize - 1, SOUTH, 0L)
    }

    var best = Long.MAX_VALUE

    searchQueue@ while (queue.isNotEmpty()) {
      val cur = queue.removeFirst()
      val curSteps = dist.getValue(cur)
      if (curSteps >= best) continue@searchQueue

      val subRoomId = schematic[cur.by][cur.bx]
      val exits = exitsForRoom[subRoomId]?.get(cur.side) ?: continue@searchQueue

      eachExit@ for ((outSide, stepCost) in exits) {
        val insideCost = if (recursions == 0) {
          stepCost.toLong()
        } else {
          shortestSideToSideSteps(
            entrySide = cur.side,
            exitSide = outSide,
            recursions = recursions - 1,
            roomSize = roomSize,
            roomId = subRoomId,
            schematicsById = schematicsById,
            exitsForRoom = exitsForRoom,
            cache = cache
          )
        }
        if (insideCost < 0L) continue@eachExit

        val total = curSteps + insideCost

        val reachesTarget = when (exitSide) {
          EAST  -> cur.bx == roomSize - 1 && cur.by == mid && outSide == EAST
          WEST  -> cur.bx == 0            && cur.by == mid && outSide == WEST
          NORTH -> cur.by == 0            && cur.bx == mid && outSide == NORTH
          SOUTH -> cur.by == roomSize - 1 && cur.bx == mid && outSide == SOUTH
        }
        if (reachesTarget) {
          best = minOf(best, total)
        }

        val nextSteps = total + 1L
        when (outSide) {
          EAST  -> relax(cur.bx + 1, cur.by, outSide.opposite(), nextSteps)
          WEST  -> relax(cur.bx - 1, cur.by, outSide.opposite(), nextSteps)
          NORTH -> relax(cur.bx, cur.by - 1, outSide.opposite(), nextSteps)
          SOUTH -> relax(cur.bx, cur.by + 1, outSide.opposite(), nextSteps)
        }
      }
    }

    val result = if (best == Long.MAX_VALUE) -1L else best
    cache[cacheKey] = result
    return result
  }

  private fun fillMaps(
    schematicsById: MutableMap<Char, Array<CharArray>>,
    exitsForRoom: MutableMap<Char, Map<Side, Map<Side, Int>>>,
    chunk: List<String>,
    roomSize: Int
  ) {
    val roomId = chunk[0].split('"')[1][0]

    val schematic = chunk.subList(2, 2 + roomSize)
      .map { it.toCharArray() }
      .toTypedArray()
    val mundane = chunk.subList(2 + roomSize + 1, 2 + roomSize + 1 + roomSize)
      .map { it.toCharArray() }
      .toTypedArray()

    schematicsById[roomId] = schematic
    exitsForRoom[roomId] = Side.entries.associateWith { startSide ->
      reachableSidesWithSteps(mundane, startSide)
    }
  }

  fun reachableSidesWithSteps(
    grid: Array<CharArray>,
    entrySide: Side
  ): Map<Side, Int> {
    val rows = grid.size
    val cols = grid[0].size
    val midX = cols / 2
    val midY = rows / 2

    fun centerSideOf(x: Int, y: Int): Side? = when {
      y == 0        && x == midX -> NORTH
      y == rows - 1 && x == midX -> SOUTH
      x == 0        && y == midY -> WEST
      x == cols - 1 && y == midY -> EAST
      else -> null
    }

    val dist = Array(rows) { IntArray(cols) { -1 } }
    val queue = ArrayDeque<Pair<Int, Int>>()

    val (startX, startY) = when (entrySide) {
      NORTH -> midX to 0
      SOUTH -> midX to (rows - 1)
      WEST  -> 0 to midY
      EAST  -> (cols - 1) to midY
    }
    dist[startY][startX] = 0
    queue.addLast(startX to startY)

    val dirs = arrayOf(0 to -1, 0 to 1, -1 to 0, 1 to 0)
    val sideSteps = mutableMapOf<Side, Int>()

    bfsQueue@ while (queue.isNotEmpty()) {
      val (x, y) = queue.removeFirst()
      val steps = dist[y][x]

      centerSideOf(x, y)?.let { borderSide ->
        if (borderSide != entrySide) {
          sideSteps[borderSide] = minOf(sideSteps[borderSide] ?: Int.MAX_VALUE, steps)
        }
      }

      dirs.forEach { (dx, dy) ->
        val nx = x + dx
        val ny = y + dy
        if (ny in grid.indices && nx in grid[ny].indices && grid[ny][nx] == '.' && dist[ny][nx] == -1) {
          dist[ny][nx] = steps + 1
          queue.addLast(nx to ny)
        }
      }
    }

    return sideSteps
  }
}
