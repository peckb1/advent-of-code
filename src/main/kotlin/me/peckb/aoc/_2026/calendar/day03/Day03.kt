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
    val forest = mutableListOf<String>()

    lines.forEach { line -> forest.add(line.trim()) }

    var counts = 0

    forest.forEachIndexed { y, row ->
      row.forEachIndexed { x, c ->
        if (c == '#') {
          val maxDistanceToWall = max(forest.size - y - 1, row.length - x - 1)
          (maxDistanceToWall downTo 1).forEach { firstLeg ->
            (0..maxDistanceToWall).forEach { secondLeg ->
              val twoIndicies = y + secondLeg to x + firstLeg
              val threeIndicies = twoIndicies.first + firstLeg to twoIndicies.second - secondLeg
              val fourIndicies = threeIndicies.first - secondLeg to threeIndicies.second - firstLeg

              val twoIsTree = twoIndicies.first in forest.indices && twoIndicies.second in forest[0].indices && forest[twoIndicies.first][twoIndicies.second] == '#'
              val threeIsTree = threeIndicies.first in forest.indices && threeIndicies.second in forest[0].indices && forest[threeIndicies.first][threeIndicies.second] == '#'
              val fourIsTree = fourIndicies.first in forest.indices && fourIndicies.second in forest[0].indices && forest[fourIndicies.first][fourIndicies.second] == '#'

              if (twoIsTree && threeIsTree && fourIsTree) {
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
