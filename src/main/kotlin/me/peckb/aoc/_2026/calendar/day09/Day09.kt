package me.peckb.aoc._2026.calendar.day09

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory

class Day09 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  private val UP_ALLOWS_US    = setOf('.', '|', 'F', '7')
  private val RIGHT_ALLOWS_US = setOf('.', '-', '7', 'J')
  private val DOWN_ALLOWS_US  = setOf('.', '|', 'J', 'L')
  private val LEFT_ALLOWS_US  = setOf('.', '-', 'L', 'F')

  private val UP_TOUCHES_US    = setOf('|', 'F', '7')
  private val RIGHT_TOUCHES_US = setOf('-', '7', 'J')
  private val DOWN_TOUCHES_US  = setOf('|', 'J', 'L')
  private val LEFT_TOUCHES_US  = setOf('-', 'L', 'F')

  private val PIPES = mapOf(
    'L' to setOf(Direction.UP,    Direction.RIGHT),
    '|' to setOf(Direction.UP,    Direction.DOWN),
    'J' to setOf(Direction.UP,    Direction.LEFT),
    'F' to setOf(Direction.RIGHT, Direction.DOWN),
    '-' to setOf(Direction.RIGHT, Direction.LEFT),
    '7' to setOf(Direction.LEFT,  Direction.DOWN)
  )

  fun partOne(filename: String) = generatorFactory.forFile(filename).read { boardData ->
    val grid = boardData.map { it.toMutableList() }.toList()
    fillGuaranteed(grid)
    findCost(grid)
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).read { boardData ->
    val grid = boardData.map { it.toMutableList() }.toList()
    fillGuaranteed(grid)
    fillRemaining(grid)
    findCost(grid)
  }

  private fun List<List<Char>>.get(y: Int, x: Int): Char {
    if (y in indices && x in this[y].indices) return this[y][x]

    return '#'
  }

  private fun fillGuaranteed(grid: List<MutableList<Char>>) {
    do {
      var canFindMore = false
      grid.forEachIndexed yLoop@{ y, row ->
        row.forEachIndexed xLoop@{ x, ch ->
          if (ch != '.') return@xLoop

          var u = grid.get(y - 1, x).takeIf { it in UP_ALLOWS_US }
          var r = grid.get(y, x + 1).takeIf { it in RIGHT_ALLOWS_US }
          var d = grid.get(y + 1, x).takeIf { it in DOWN_ALLOWS_US }
          var l = grid.get(y, x - 1).takeIf { it in LEFT_ALLOWS_US }

          fun setData() {
            canFindMore = true
            when {
              u != null && r != null -> grid[y][x] = 'L'
              u != null && d != null -> grid[y][x] = '|'
              u != null && l != null -> grid[y][x] = 'J'
              r != null && d != null -> grid[y][x] = 'F'
              r != null && l != null -> grid[y][x] = '-'
              d != null && l != null -> grid[y][x] = '7'
              else -> throw IllegalStateException("Unknown Shape [$u, $r, $d, $l] at [$y][$x]")
            }
          }

          val options = listOfNotNull(u, r, d, l)
          val optionsWithoutWildcards by lazy { options.filterNot { it == '.' } }

          if (options.size == 2) {
            setData()
          } else if (optionsWithoutWildcards.size == 2) {
            if (u == '.') u = null
            if (r == '.') r = null
            if (d == '.') d = null
            if (l == '.') l = null
            setData()
          }
        }
      }
    } while (canFindMore)
  }

  private fun fillRemaining(grid: List<MutableList<Char>>) {
    val unknownTraces = mutableSetOf<Pair<Int, Int>>()

    grid.forEachIndexed yLoop@{ y, row ->
      row.forEachIndexed xLoop@{ x, ch ->
        if (ch == '.') unknownTraces.add(y to x)
      }
    }

    if (!fillRemaining(grid, unknownTraces)) {
      throw IllegalStateException("Unable too find Mapping")
    }
  }

  private fun fillRemaining(
    grid: List<MutableList<Char>>,
    unknownTraces: MutableSet<Pair<Int, Int>>,
    spacesFilled: MutableSet<Pair<Int, Int>> = mutableSetOf(),
    lastItemChanged: Pair<Int, Int>? = null
  ) : Boolean {
    val itemsNotFilled = unknownTraces - spacesFilled
    if (itemsNotFilled.isEmpty()) return true

    val (y, x) = if (lastItemChanged != null) {
      listOf(-1 to 0, 0 to 1, 1 to 0, 0 to -1)
        .map { (dy, dx) -> lastItemChanged.first + dy to lastItemChanged.second + dx }
        .firstOrNull { neighbor -> neighbor !in spacesFilled && unknownTraces.contains(neighbor) }
        ?: itemsNotFilled.first()
    } else {
      itemsNotFilled.first()
    }

    val u = grid.get(y - 1, x)
    val r = grid.get(y, x + 1)
    val d = grid.get(y + 1, x)
    val l = grid.get(y, x - 1)

    val allowed = buildSet {
      if (u in UP_ALLOWS_US)    add(Direction.UP)
      if (r in RIGHT_ALLOWS_US) add(Direction.RIGHT)
      if (d in DOWN_ALLOWS_US)  add(Direction.DOWN)
      if (l in LEFT_ALLOWS_US)  add(Direction.LEFT)
    }

    val required = buildSet {
      if (u in UP_TOUCHES_US)    add(Direction.UP)
      if (r in RIGHT_TOUCHES_US) add(Direction.RIGHT)
      if (d in DOWN_TOUCHES_US)  add(Direction.DOWN)
      if (l in LEFT_TOUCHES_US)  add(Direction.LEFT)
    }

    val options = PIPES.filterValues { directions ->
      directions.containsAll(required) && allowed.containsAll(directions)
    }.keys

    return options.any { option ->
      grid[y][x] = option
      val pair = y to x
      spacesFilled.add(pair)
      val result = !hasBadLoop(pair, grid, unknownTraces) && fillRemaining(grid, unknownTraces, spacesFilled, pair)
      if (!result) {
        spacesFilled.remove(pair)
        grid[y][x] = '.'
      }
      result
    }
  }

  private fun hasBadLoop(
    option: Pair<Int, Int>,
    grid: List<MutableList<Char>>,
    group: MutableSet<Pair<Int, Int>>,
  ): Boolean {
    val itemsChecked = findConnectedSet(option, grid) ?: return false

    // we hit a loop - make sure it contains every item
    return ((group - itemsChecked).isNotEmpty())
  }

  private fun findConnectedSet(option: Pair<Int, Int>, grid: List<MutableList<Char>>): Set<Pair<Int, Int>>? {
    val startNeighbors = getValidNeighbors(option, grid)
    if (startNeighbors.size != 2) return null

    val itemsChecked = mutableSetOf(option)
    var previous = option
    var next = startNeighbors.first()

    do {
      itemsChecked.add(next)
      val neighbors = getValidNeighbors(next, grid).filterNot { it == previous }
      if (neighbors.size != 1) return null

      previous = next
      next = neighbors.first()
    } while (next != option)

    return itemsChecked
  }

  private fun getValidNeighbors(pos: Pair<Int, Int>, grid: List<MutableList<Char>>): List<Pair<Int, Int>> {
    val (y, x) = pos
    val u = (y - 1 to x).takeIf { grid.get(it.first, it.second) in UP_TOUCHES_US }
    val r = (y to x + 1).takeIf { grid.get(it.first, it.second) in RIGHT_TOUCHES_US }
    val d = (y + 1 to x).takeIf { grid.get(it.first, it.second) in DOWN_TOUCHES_US }
    val l = (y to x - 1).takeIf { grid.get(it.first, it.second) in LEFT_TOUCHES_US }
    return listOfNotNull(u, r, d, l)
  }

  private fun findCost(grid: List<MutableList<Char>>): Long {
    var cost = 0L

    grid.forEachIndexed { y, row ->
      row.forEachIndexed { x, ch ->
        val nodeCost = when (ch) {
          '|' -> 2
          '-' -> 3
          'F' -> 5
          '7' -> 7
          'L' -> 11
          'J' -> 13
          else -> 0
        }
        cost += (nodeCost * (1 + y + (x * 1000)))
      }
    }

    return cost
  }
}

enum class Direction { UP, RIGHT, DOWN, LEFT }