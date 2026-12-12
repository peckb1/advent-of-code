package me.peckb.aoc._2026.calendar.day12

import me.peckb.aoc._2026.calendar.day12.Day12.Side.EAST
import me.peckb.aoc._2026.calendar.day12.Day12.Side.NORTH
import me.peckb.aoc._2026.calendar.day12.Day12.Side.SOUTH
import me.peckb.aoc._2026.calendar.day12.Day12.Side.WEST
import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import java.math.BigInteger

class Day12 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  enum class Side {
    NORTH, EAST, SOUTH, WEST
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
    // Sample Schematic for 'T':
    //  92tt9
    //  2929t
    //  TTt2T
    //  ttt29
    //  99t9t
    val schematicsById = mutableMapOf<Char, Array<CharArray>>()
    // Sample Mundane for 'T':
    //  ##.##
    //  ##..#
    //  ..#..
    //  #...#
    //  ##.##
    val mundaneById = mutableMapOf<Char, Array<CharArray>>()
    // Sample Exits for 'T'
    // NORTH -> [EAST -> 4, SOUTH -> 6, WEST -> 8]
    // EAST  -> [SOUTH -> 4, WEST -> 6, NORTH -> 4]
    // SOUTH -> [WEST -> 4, NORTH -> 6, EAST -> 4]
    // WEST  -> [NORTH -> 8, EAST -> 6, SOUTH -> 4]
    val exitsForRoom = mutableMapOf<Char, MutableMap<Side, Map<Side, Int>>>()

    val inputLines = input.toList()
    val firstRoomStartIndex = 0
    val secondRoomStartIndex = (1..inputLines.lastIndex).first { inputLines[it].startsWith("Room") }
    val chunks = inputLines.chunked(secondRoomStartIndex - firstRoomStartIndex)

    val lastRoomData = chunks.last()
    val emptyRows = lastRoomData.indices.filter { lastRoomData[it].isEmpty() }
    val roomSize = (emptyRows[1] - emptyRows[0] - 1)

    chunks.forEach { chunk ->
      fillMaps(schematicsById, mundaneById, exitsForRoom, chunk, roomSize)
    }

    val recursions = 8
    val startRoomId = 'T'

    shortestSideToSideSteps(
      entrySide = WEST,
      exitSide = EAST,
      recursions = recursions,
      roomSize = roomSize,
      roomId = startRoomId,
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
      WEST  -> for (by in 0 until roomSize) relax(0, by, WEST, 0L)
      EAST  -> for (by in 0 until roomSize) relax(roomSize - 1, by, EAST, 0L)
      NORTH -> for (bx in 0 until roomSize) relax(bx, 0, NORTH, 0L)
      SOUTH -> for (bx in 0 until roomSize) relax(bx, roomSize - 1, SOUTH, 0L)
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
          EAST  -> cur.bx == roomSize - 1 && outSide == EAST
          WEST  -> cur.bx == 0 && outSide == WEST
          NORTH -> cur.by == 0 && outSide == NORTH
          SOUTH -> cur.by == roomSize - 1 && outSide == SOUTH
        }
        if (reachesTarget && total < best) {
          best = total
        }

        val nextSteps = total + 1L
        when (outSide) {
          EAST  -> relax(cur.bx + 1, cur.by, WEST, nextSteps)
          WEST  -> relax(cur.bx - 1, cur.by, EAST, nextSteps)
          NORTH -> relax(cur.bx, cur.by - 1, SOUTH, nextSteps)
          SOUTH -> relax(cur.bx, cur.by + 1, NORTH, nextSteps)
        }
      }
    }

    val result = if (best == Long.MAX_VALUE) -1L else best
    cache[cacheKey] = result
    return result
  }

  private fun fillMaps(
    schematicsById: MutableMap<Char, Array<CharArray>>,
    mundaneById: MutableMap<Char, Array<CharArray>>,
    exitsForRoom: MutableMap<Char, MutableMap<Side, Map<Side, Int>>>,
    chunk: List<String>,
    roomSize: Int
  ) {
    val roomId = chunk[0].split('"')[1][0]

    val schematic = chunk.subList(2, 2 + roomSize)
    val mundane = chunk.subList(2 + roomSize + 1, 2 + roomSize + 1 + roomSize)

    schematicsById[roomId] = schematic.map { it.toCharArray() }.toTypedArray()
    mundaneById[roomId]    = mundane.map { it.toCharArray() }.toTypedArray()

    exitsForRoom[roomId] = mutableMapOf()

    Side.entries.forEach { startSide ->
      val reachable = reachableSidesWithSteps(mundaneById[roomId]!!, startSide)
      exitsForRoom[roomId]!![startSide] = reachable
    }
  }

  fun reachableSidesWithSteps(
    grid: Array<CharArray>,
    entrySide: Side,
    includeEntrySide: Boolean = false
  ): Map<Side, Int> {
    val rows = grid.size
    val cols = grid[0].size

    fun isWalkable(r: Int, c: Int): Boolean =
      r in 0 until rows && c in 0 until cols && grid[r][c] == '.'

    fun sideOf(r: Int, c: Int): Side? = when {
      r == 0        -> NORTH
      r == rows - 1 -> SOUTH
      c == 0        -> WEST
      c == cols - 1 -> EAST
      else -> null
    }

    val dist = Array(rows) { IntArray(cols) { -1 } }
    val queue = ArrayDeque<Pair<Int, Int>>()

    fun seed(r: Int, c: Int) {
      if (isWalkable(r, c) && dist[r][c] == -1) {
        dist[r][c] = 0
        queue.add(r to c)
      }
    }

    when (entrySide) {
      NORTH -> for (c in 0 until cols) seed(0, c)
      SOUTH -> for (c in 0 until cols) seed(rows - 1, c)
      WEST  -> for (r in 0 until rows) seed(r, 0)
      EAST  -> for (r in 0 until rows) seed(r, cols - 1)
    }

    val dirs = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    val sideSteps = mutableMapOf<Side, Int>()

    while (queue.isNotEmpty()) {
      val (r, c) = queue.removeFirst()
      val steps = dist[r][c]

      sideOf(r, c)?.let { borderSide ->
        if (includeEntrySide || borderSide != entrySide) {
          val currentBest = sideSteps[borderSide]
          if (currentBest == null || steps < currentBest) {
            sideSteps[borderSide] = steps
          }
        }
      }

      for ((dr, dc) in dirs) {
        val nr = r + dr
        val nc = c + dc
        if (isWalkable(nr, nc) && dist[nr][nc] == -1) {
          dist[nr][nc] = steps + 1
          queue.add(nr to nc)
        }
      }
    }

    return sideSteps
  }

  fun recursiveFloorAt(
    x: Int,
    y: Int,
    recursions: Int,
    roomSize: Int,
    roomId: Char,
    schematicsById: Map<Char, Array<CharArray>>,
    mundaneById: Map<Char, Array<CharArray>>
  ): Char {
    require(recursions >= 0) { "recursions must be >= 0, got $recursions" }

    if (recursions == 0) {
      val schematic = schematicsById.getValue(roomId)
      val subRoomId = schematic[y / roomSize][x / roomSize]
      val mundane = mundaneById.getValue(subRoomId)
      return mundane[y % roomSize][x % roomSize]
    }

    val blockSize = powInt(roomSize, recursions + 1)
    val schematic = schematicsById.getValue(roomId)
    val cellX = x / blockSize
    val cellY = y / blockSize
    val nextRoomId = schematic[cellY][cellX]

    return recursiveFloorAt(
      x = x % blockSize,
      y = y % blockSize,
      recursions = recursions - 1,
      roomSize = roomSize,
      roomId = nextRoomId,
      schematicsById = schematicsById,
      mundaneById = mundaneById
    )
  }

  private fun powInt(base: Int, exp: Int): Int {
    var result = 1
    repeat(exp) { result *= base }
    return result
  }
}
