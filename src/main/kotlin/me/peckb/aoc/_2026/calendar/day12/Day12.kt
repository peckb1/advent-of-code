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
    val exitsForRoom = mutableMapOf<Char, MutableMap<Side, Map<Side, Int>>>()

    val inputLines = input.toList()
    val firstRoomStartIndex = 0
    val secondRoomStartIndex = (1..inputLines.lastIndex).first { inputLines[it].startsWith("Room") }
    val chunks = inputLines.chunked(secondRoomStartIndex - firstRoomStartIndex)

    val lastRoomData = chunks.last()
    val emptyRows = lastRoomData.indices.filter { lastRoomData[it].isEmpty() }
    val roomSize = emptyRows[1] - emptyRows[0] - 1

    chunks.forEach { chunk ->
      fillMaps(schematicsById, exitsForRoom, chunk, roomSize)
    }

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
        queue.add(k)
      }
    }

    when (entrySide) {
      WEST  -> relax(0, mid, WEST, 0L)
      EAST  -> relax(roomSize - 1, mid, EAST, 0L)
      NORTH -> relax(mid, 0, NORTH, 0L)
      SOUTH -> relax(mid, roomSize - 1, SOUTH, 0L)
    }

    var best = Long.MAX_VALUE

    while (queue.isNotEmpty()) {
      val cur = queue.removeFirst()
      val curSteps = dist.getValue(cur)
      if (curSteps >= best) continue

      val subRoomId = schematic[cur.by][cur.bx]
      val exits = exitsForRoom[subRoomId]?.get(cur.side) ?: continue

      for ((outSide, stepCost) in exits) {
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
        if (insideCost < 0L) continue

        val total = curSteps + insideCost

        val reachesTarget = when (exitSide) {
          EAST  -> cur.bx == roomSize - 1 && cur.by == mid && outSide == EAST
          WEST  -> cur.bx == 0 && cur.by == mid && outSide == WEST
          NORTH -> cur.by == 0 && cur.bx == mid && outSide == NORTH
          SOUTH -> cur.by == roomSize - 1 && cur.bx == mid && outSide == SOUTH
        }
        if (reachesTarget && total < best) {
          best = total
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
    exitsForRoom: MutableMap<Char, MutableMap<Side, Map<Side, Int>>>,
    chunk: List<String>,
    roomSize: Int
  ) {
    val roomId = chunk[0].split('"')[1][0]

    val schematic = chunk.subList(2, 2 + roomSize)
      .map { it.toCharArray() }.toTypedArray()
    val mundane = chunk.subList(2 + roomSize + 1, 2 + roomSize + 1 + roomSize)
      .map { it.toCharArray() }.toTypedArray()

    schematicsById[roomId] = schematic
    exitsForRoom[roomId] = mutableMapOf()

    Side.entries.forEach { startSide ->
      exitsForRoom.getValue(roomId)[startSide] = reachableSidesWithSteps(mundane, startSide)
    }
  }

  fun reachableSidesWithSteps(
    grid: Array<CharArray>,
    entrySide: Side
  ): Map<Side, Int> {
    val rows = grid.size
    val cols = grid[0].size
    val midRow = rows / 2
    val midCol = cols / 2

    fun centerSideOf(r: Int, c: Int): Side? = when {
      r == 0        && c == midCol -> NORTH
      r == rows - 1 && c == midCol -> SOUTH
      c == 0        && r == midRow -> WEST
      c == cols - 1 && r == midRow -> EAST
      else -> null
    }

    val dist = Array(rows) { IntArray(cols) { -1 } }
    val queue = ArrayDeque<Pair<Int, Int>>()

    val (startR, startC) = when (entrySide) {
      NORTH -> 0 to midCol
      SOUTH -> (rows - 1) to midCol
      WEST  -> midRow to 0
      EAST  -> midRow to (cols - 1)
    }
    dist[startR][startC] = 0
    queue.add(startR to startC)

    val dirs = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    val sideSteps = mutableMapOf<Side, Int>()

    while (queue.isNotEmpty()) {
      val (r, c) = queue.removeFirst()
      val steps = dist[r][c]

      centerSideOf(r, c)?.let { borderSide ->
        if (borderSide != entrySide) {
          val currentBest = sideSteps[borderSide]
          if (currentBest == null || steps < currentBest) {
            sideSteps[borderSide] = steps
          }
        }
      }

      for ((dr, dc) in dirs) {
        val nr = r + dr
        val nc = c + dc
        if (nr in 0 until rows && nc in 0 until cols && grid[nr][nc] == '.' && dist[nr][nc] == -1) {
          dist[nr][nc] = steps + 1
          queue.add(nr to nc)
        }
      }
    }

    return sideSteps
  }
}
