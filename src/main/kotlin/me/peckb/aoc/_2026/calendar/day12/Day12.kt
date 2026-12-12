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
      entrySide = Side.WEST,
      exitSide = Side.EAST,
      recursions = recursions,
      roomSize = roomSize,
      roomId = startRoomId,
      schematicsById = schematicsById,
      exitsForRoom = exitsForRoom
    )
  }

  private data class BlockEdgePos(
    val bx: Int,
    val by: Int,
    val side: Side,
    val pos: BigInteger
  )

  fun shortestSideToSideSteps(
    entrySide: Side,
    exitSide: Side,
    recursions: Int,
    roomSize: Int,
    roomId: Char,
    schematicsById: Map<Char, Array<CharArray>>,
    exitsForRoom: Map<Char, Map<Side, Map<Side, Int>>>,
    cache: HashMap<StepCacheKey, BigInteger> = HashMap()
  ): BigInteger {
    val cacheKey = StepCacheKey(roomId, recursions, entrySide, exitSide)
    cache[cacheKey]?.let { return it }

    val schematic = schematicsById.getValue(roomId)
    val subSpan = powBigInt(roomSize, recursions)
//    val subSpanInt = subSpan.intValueExact()
    val edgeLen = subSpan.multiply(BigInteger.valueOf(roomSize.toLong()))
    val dist = HashMap<BlockEdgePos, BigInteger>()
    val queue = ArrayDeque<BlockEdgePos>()

    fun relax(bx: Int, by: Int, side: Side, pos: BigInteger, steps: BigInteger) {
      if (bx !in 0 until roomSize || by !in 0 until roomSize) return
      if (pos < BigInteger.ZERO || pos >= subSpan) return
      val k = BlockEdgePos(bx, by, side, pos)
      val prev = dist[k]
      if (prev == null || steps < prev) {
        dist[k] = steps
        queue.add(k)
      }
    }

    val two = BigInteger.valueOf(2L)
    val centerOffset = edgeLen.divide(two)
    val centerBy = centerOffset.divide(subSpan).intValueExact() // bx/by is 0 until roomSize
    val centerPos = centerOffset.mod(subSpan)

    when (entrySide) {
      Side.WEST  -> relax(0, centerBy, Side.WEST, centerPos, BigInteger.ZERO)
      Side.EAST  -> relax(roomSize - 1, centerBy, Side.EAST, centerPos, BigInteger.ZERO)
      Side.NORTH -> relax(centerBy, 0, Side.NORTH, centerPos, BigInteger.ZERO)
      Side.SOUTH -> relax(centerBy, roomSize - 1, Side.SOUTH, centerPos, BigInteger.ZERO)
    }

    var best: BigInteger? = null

    while (queue.isNotEmpty()) {
      val cur = queue.removeFirst()
      val curSteps = dist.getValue(cur)
      if (best != null && curSteps >= best) continue

      val subRoomId = schematic[cur.by][cur.bx]
      val exits = exitsForRoom[subRoomId]?.get(cur.side) ?: continue

      for ((outSide, stepCost) in exits) {
        val insideCost = if (recursions == 0) {
          BigInteger.valueOf(stepCost.toLong())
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
        if (insideCost < BigInteger.ZERO) continue

        val total = curSteps.add(insideCost)

        val reachesTarget = when (exitSide) {
          Side.EAST  -> cur.bx == roomSize - 1 && outSide == Side.EAST
          Side.WEST  -> cur.bx == 0 && outSide == Side.WEST
          Side.NORTH -> cur.by == 0 && outSide == Side.NORTH
          Side.SOUTH -> cur.by == roomSize - 1 && outSide == Side.SOUTH
        }
        if (reachesTarget && (best == null || total < best)) {
          best = total
        }

        val nextSteps = total.add(BigInteger.ONE)
        when (outSide) {
          Side.EAST  -> relax(cur.bx + 1, cur.by, Side.WEST, cur.pos, nextSteps)
          Side.WEST  -> relax(cur.bx - 1, cur.by, Side.EAST, cur.pos, nextSteps)
          Side.NORTH -> relax(cur.bx, cur.by - 1, Side.SOUTH, cur.pos, nextSteps)
          Side.SOUTH -> relax(cur.bx, cur.by + 1, Side.NORTH, cur.pos, nextSteps)
        }
      }
    }

    val result = best ?: BigInteger.valueOf(-1L)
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

    Side.entries.map { startSide ->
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


  private fun powBigInt(base: Int, exp: Int): BigInteger =
    BigInteger.valueOf(base.toLong()).pow(exp)

  fun exactBfsSteps(
    entrySide: Side,
    exitSide: Side,
    recursions: Int,
    roomSize: Int,
    roomId: Char,
    schematicsById: Map<Char, Array<CharArray>>,
    mundaneById: Map<Char, Array<CharArray>>
  ): Int {
    require(recursions >= 0) { "recursions must be >= 0, got $recursions" }

    val size = powInt(roomSize, recursions + 2)
    fun isWalkable(x: Int, y: Int): Boolean =
      x in 0 until size && y in 0 until size &&
        recursiveFloorAt(x, y, recursions, roomSize, roomId, schematicsById, mundaneById) == '.'

    fun isExit(x: Int, y: Int): Boolean = when (exitSide) {
      Side.NORTH -> y == 0
      Side.SOUTH -> y == size - 1
      Side.WEST  -> x == 0
      Side.EAST  -> x == size - 1
    }

    val queue = ArrayDeque<Triple<Int, Int, Int>>()
    val visited = HashSet<Long>()

    fun key(x: Int, y: Int): Long =
      (y.toLong() shl 32) or (x.toLong() and 0xffffffffL)

    fun seed(x: Int, y: Int) {
      if (isWalkable(x, y)) {
        val k = key(x, y)
        if (visited.add(k)) {
          queue.add(Triple(x, y, 0))
        }
      }
    }

    when (entrySide) {
      Side.NORTH -> for (x in 0 until size) seed(x, 0)
      Side.SOUTH -> for (x in 0 until size) seed(x, size - 1)
      Side.WEST  -> for (y in 0 until size) seed(0, y)
      Side.EAST  -> for (y in 0 until size) seed(size - 1, y)
    }

    val dirs = arrayOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)

    while (queue.isNotEmpty()) {
      val (x, y, steps) = queue.removeFirst()
      if (isExit(x, y)) return steps

      for ((dx, dy) in dirs) {
        val nx = x + dx
        val ny = y + dy
        if (isWalkable(nx, ny)) {
          val k = key(nx, ny)
          if (visited.add(k)) {
            queue.add(Triple(nx, ny, steps + 1))
          }
        }
      }
    }

    return -1
  }
}
/*
Room "T":

92tt9
2929t
TTt2T
ttt29
99t9t

##.##
##..#
..#..
#...#
##.##
 */

/*


9 2 t t 9
2 9 2 9 t
T T t 2 T
t t t 2 9
9 9 t 9 t


##.## ##.## ##.## ##.## ##.##
##..# #...# ##..# ##..# ##..#
..#.. ..#.. ..#.. ..#.. ..#..
#...# #...# #...# #...# #...#
##.## ##.## ##.## ##.## ##.##

##.## ##.## ##.## ##.## ##.##
#...# ##..# #...# ##..# ##..#
..#.. ..#.. ..#.. ..#.. ..#..
#...# #...# #...# #...# #...#
##.## ##.## ##.## ##.## ##.##

##.## ##.## ##.## ##.## ##.##
##..# ##..# ##..# #...# ##..#
..#.. ..#.. ..#.. ..#.. ..#..
#...# #...# #...# #...# #...#
##.## ##.## ##.## ##.## ##.##

##.## ##.## ##.## ##.## ##.##
##..# ##..# ##..# #...# ##..#
..#.. ..#.. ..#.. ..#.. ..#..
#...# #...# #...# #...# #...#
##.## ##.## ##.## ##.## ##.##

##.## ##.## ##.## ##.## ##.##
##..# ##..# ##..# ##..# ##..#
..#.. ..#.. ..#.. ..#.. ..#..
#...# #...# #...# #...# #...#
##.## ##.## ##.## ##.## ##.##



 */