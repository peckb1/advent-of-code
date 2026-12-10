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
    spacesFilled: MutableSet<Pair<Int, Int>> = mutableSetOf()
  ) : Boolean {
    val itemsNotFilled = unknownTraces - spacesFilled
    if (itemsNotFilled.isEmpty()) {
      var first = -1 to -1
      for (y in grid.indices) {
        val row = grid[y]
        for (x in row.indices) {
          if (row[x] != '#') {
            first = y to x
            break
          }
        }
        if (first.first != -1) break
      }

      val itemsChecked = mutableSetOf(first)
      // grab a random neighbor to start
      val (startY, startX) = first
      val u = (startY - 1 to startX).takeIf { (y1, x1) -> val u = grid.get(y1, x1); u == '|' || u == 'F' || u == '7' }
      val r = (startY to startX + 1).takeIf { (y1, x1) -> val r = grid.get(y1, x1); r == '-' || r == '7' || r == 'J' }
      val d = (startY + 1 to startX).takeIf { (y1, x1) -> val d = grid.get(y1, x1); d == '|' || d == 'J' || d == 'L' }
      val l = (startY to startX - 1).takeIf { (y1, x1) -> val l = grid.get(y1, x1); l == '-' || l == 'L' || l == 'F' }

      val neighbors = listOfNotNull(u, r, d, l)
      if (neighbors.size != 2) throw IllegalStateException("Too many neighbors")
      var previous = first
      var next = neighbors.first()

      // now keep going taking the neighbor that wasn't "next" before until we hit "first"
      do {
        itemsChecked.add(next)
        val (nextY, nextX) = next
        val u = (nextY - 1 to nextX).takeIf { (y1, x1) -> val u = grid.get(y1, x1); u == '|' || u == 'F' || u == '7' }
        val r = (nextY to nextX + 1).takeIf { (y1, x1) -> val r = grid.get(y1, x1); r == '-' || r == '7' || r == 'J' }
        val d = (nextY + 1 to nextX).takeIf { (y1, x1) -> val d = grid.get(y1, x1); d == '|' || d == 'J' || d == 'L' }
        val l = (nextY to nextX - 1).takeIf { (y1, x1) -> val l = grid.get(y1, x1); l == '-' || l == 'L' || l == 'F' }

        val neighbors = listOfNotNull(u, r, d, l).filterNot { it == previous }
        if (neighbors.size != 1) {
          throw IllegalStateException("Too many neighbors??")
        }
        previous = next
        next = neighbors.first()
      } while(next != first)

      // we hit a loop - make sure it contains every item
      return (unknownTraces - itemsChecked).isEmpty()
    }

    val (y, x) = itemsNotFilled.first()

    val u = grid.get(y - 1, x)
    val r = grid.get(y, x + 1)
    val d = grid.get(y + 1, x)
    val l = grid.get(y, x - 1)

    val options = mutableSetOf<Char>()

    val upCanPointToUs = (u == '.' || u == '|' || u == 'F' || u == '7')
    val rightCanPointToUs = (r == '.' || r == '-' || r == 'J' || r == '7')
    val downCanPointToUs = (d == '.' || d == '|' || d == 'J' || d == 'L')
    val leftCanPointToUs = (l == '.' || l == '-' || l == 'F' || l == 'L')

    val upMustPointToUs = (u == '|' || u == 'F' || u == '7')
    val rightMustPointToUs = (r == '-' || r == 'J' || r == '7')
    val downMustPointToUs = (d == '|' || d == 'J' || d == 'L')
    val leftMustPointToUs = (l == '-' || l == 'F' || l == 'L')

    if (upCanPointToUs && rightCanPointToUs && !leftMustPointToUs && !downMustPointToUs) options.add('L')
    if (upCanPointToUs && downCanPointToUs && !leftMustPointToUs && !rightMustPointToUs) options.add('|')
    if (upCanPointToUs && leftCanPointToUs && !rightMustPointToUs && !downMustPointToUs) options.add('J')
    if (rightCanPointToUs && downCanPointToUs && !leftMustPointToUs && !upCanPointToUs) options.add('F')
    if (rightCanPointToUs && leftCanPointToUs && !upMustPointToUs && !downMustPointToUs) options.add('-')
    if (leftCanPointToUs && downCanPointToUs && !upMustPointToUs && !rightMustPointToUs) options.add('7')

    return options.any { option ->
      grid[y][x] = option
      spacesFilled.add(y to x)
      val result = !hasBadLoop(y to x, grid, unknownTraces) && fillRemaining(grid, unknownTraces, spacesFilled)
      if (!result) {
        spacesFilled.remove(y to x)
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

    val itemsChecked = mutableSetOf(option)
    // grab a random neighbor to start
    val (startY, startX) = option
    val u = (startY - 1 to startX).takeIf { (y1, x1) -> val u = grid.get(y1, x1); u == '|' || u == 'F' || u == '7' }
    val r = (startY to startX + 1).takeIf { (y1, x1) -> val r = grid.get(y1, x1); r == '-' || r == '7' || r == 'J' }
    val d = (startY + 1 to startX).takeIf { (y1, x1) -> val d = grid.get(y1, x1); d == '|' || d == 'J' || d == 'L' }
    val l = (startY to startX - 1).takeIf { (y1, x1) -> val l = grid.get(y1, x1); l == '-' || l == 'L' || l == 'F' }

    val neighbors = listOfNotNull(u, r, d, l)
    if (neighbors.size != 2) {
      return false
    }
    var previous = option
    var next = neighbors.first()

    // now keep going taking the neighbor that wasn't "next" before until we hit "first"
    do {
      itemsChecked.add(next)
      val (nextY, nextX) = next
      val u = (nextY - 1 to nextX).takeIf { (y1, x1) -> val u = grid.get(y1, x1); u == '|' || u == 'F' || u == '7' }
      val r = (nextY to nextX + 1).takeIf { (y1, x1) -> val r = grid.get(y1, x1); r == '-' || r == '7' || r == 'J' }
      val d = (nextY + 1 to nextX).takeIf { (y1, x1) -> val d = grid.get(y1, x1); d == '|' || d == 'J' || d == 'L' }
      val l = (nextY to nextX - 1).takeIf { (y1, x1) -> val l = grid.get(y1, x1); l == '-' || l == 'L' || l == 'F' }

      val neighbors = listOfNotNull(u, r, d, l).filterNot { it == previous }
      if (neighbors.size != 1) {
        return false
      }
      previous = next
      next = neighbors.first()
    } while(next != option)

    // we hit a loop - make sure it contains every item
    return ((group - itemsChecked).isNotEmpty())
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
