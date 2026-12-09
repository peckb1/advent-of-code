package me.peckb.aoc._2026.calendar.day09

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory

class Day09 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).read { boardData ->
    val grid = boardData.map { it.toMutableList() }.toList()
    fillGuaranteed(grid)
    findCost(grid)
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).read { boardData ->
    val grid = boardData.map { it.toMutableList() }.toList()
    fillGuaranteed(grid)
    printGrid(grid)
    println()
    fillRemaining(grid)
    printGrid(grid)
    findCost(grid)
  }

  private fun printGrid(grid: List<MutableList<Char>>) {
    grid.forEach { row ->
      println(row.joinToString(""))
    }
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

          var u = grid.get(y - 1, x).takeIf { it == '.' || it == '|' || it == 'F' || it == '7' }
          var r = grid.get(y, x + 1).takeIf { it == '.' || it == '-' || it == 'J' || it == '7' }
          var d = grid.get(y + 1, x).takeIf { it == '.' || it == '|' || it == 'J' || it == 'L' }
          var l = grid.get(y, x - 1).takeIf { it == '.' || it == '-' || it == 'F' || it == 'L' }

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
    val foundTraces = mutableSetOf<Pair<Int, Int>>()

    grid.forEachIndexed yLoop@{ y, row ->
      row.forEachIndexed xLoop@{ x, ch ->
        if (ch == '.') foundTraces.add(y to x)

//        if (ch != '.') return@xLoop
//        if (foundTraces.contains(y to x)) return@xLoop
//
//        // find grouping
//        val group = mutableSetOf<Pair<Int, Int>>()
//        val toMark = mutableListOf(y to x)
//        while (toMark.isNotEmpty()) {
//          val next = toMark.removeFirst()
//          group.add(next)
//
//          listOf(
//            -1 to  0,
//             0 to  1,
//             1 to  0,
//             0 to -1
//          ).forEach { (dy, dx) ->
//            val (y1, x1) = (next.first + dy) to (next.second + dx)
//            grid.get(y1, x1).also {
//              if (it == '.' && !group.contains(y1 to x1)) {
//                toMark.add(y1 to x1)
//              }
//            }
//          }
//        }
//
//        if (fillGroup(grid, group)) {
//          foundTraces.addAll(group)
//        } else {
//          throw IllegalStateException("Unable too find Mapping for group $group")
//        }
      }
    }

    if (!fillGroup(grid, foundTraces)) {
      throw IllegalStateException("Unable too find Mapping")
    }
  }

  private fun fillGroup(
    grid: List<MutableList<Char>>,
    group: MutableSet<Pair<Int, Int>>,
    spacesFilled: MutableSet<Pair<Int, Int>> = mutableSetOf()
  ) : Boolean {
    val itemsNotFilled = group - spacesFilled
    if (itemsNotFilled.isEmpty()) {
      var stop = false
      var first :Pair<Int, Int> = Pair(-1, -1)
      grid.forEachIndexed yLoop@{ y, row ->
        if (stop) return@yLoop

        row.forEachIndexed xLoop@{ x, ch ->
          if (ch != '#') {
            first = y to x
            stop = true
            return@yLoop
          }
        }
      }

      val itemsChecked = mutableSetOf<Pair<Int, Int>>(first)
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
      return (group - itemsChecked).isEmpty()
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
      val result = !hasBadLoop(y to x, grid, group) && fillGroup(grid, group, spacesFilled)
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

    val itemsChecked = mutableSetOf<Pair<Int, Int>>(option)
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
    return ((group - itemsChecked).isNotEmpty()).also { if (it) println("found bad loop early") }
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


/*
F7F-.....7
|||F..|L..
..||FJL-..
...LJF-..J
L..7#L..-7
F..JF-.F7|
|F7#L..|||
|||F...JLJ
||||..---7
LJLJL----J

F7F-7F7F-7
|||FJ||L7|
||||FJL-J|
|LJLJF---J
L--7#L---7
F--JF-7F7|
|F7#L7||||
|||F7|LJLJ
|||||L---7
LJLJL----J

F7F-.....7
|||F..|L..
..||FJL-..
...LJF-..J
L..7#L..-7
F..JF-.F7|
|F7#L..|||
|||F...JLJ
||||..---7
LJLJL----J

F7F---7F-7
|||F-7|L-J
LJ||FJL--7
F-JLJF---J
L--7#L---7
F--JF-7F7|
|F7#L7||||
|||F7|LJLJ
|||||L---7
LJLJL----J
 */