package me.peckb.aoc._2026.calendar.day03

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import kotlin.math.max
import kotlin.math.min

class Day03 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).read { lines ->
    val forest = mutableListOf<String>()

    lines.forEach { line -> forest.add(line.trim()) }

    var counts = 0

    forest.forEachIndexed { y, row ->
      row.forEachIndexed { x, c ->
        if (c == '#') {
          // check for squares
          val squaresUsingThis = (1 .. min(forest.size - y - 1, row.length - x - 1)).count { delta ->
            forest[y + delta][x] == '#' && forest[y][x + delta] == '#' && forest[y + delta][x + delta] == '#'
          }

          counts += squaresUsingThis
        }
      }
    }

    counts
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).read { lines: Sequence<String> ->
    val forest = mutableListOf<CharArray>().apply {
      lines.forEach { line -> add(line.toCharArray()) }
    }

    var counts = 0

    forest.forEachIndexed { y1, row ->
      row.forEachIndexed { x1, c ->
        if (c == '#') {
          val maxDistanceToWall = max(forest.size - y1 - 1, row.size - x1 - 1)
          (maxDistanceToWall downTo 1).forEach { firstWalk ->
            (0..maxDistanceToWall).forEach { secondWalk ->
              val y2 = y1 + secondWalk
              val x2 = x1 + firstWalk

              val y3 = y2 + firstWalk
              val x3 = x2 - secondWalk

              val y4 = y3 - secondWalk
              val x4 = x3 - firstWalk

              if (x2 in forest[0].indices && y3 in forest.indices && x4 in forest[0].indices &&
                forest[y2][x2] == '#' && forest[y3][x3] == '#' && forest[y4][x4] == '#'
              ) {
                counts++
              }
            }
          }
        }
      }
    }

    counts
  }
}
