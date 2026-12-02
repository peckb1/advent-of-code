package me.peckb.aoc._2026.calendar.day02

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import kotlin.text.forEach

class Day02 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  private val PATTERN = "roygbv"
  private val INDEX_MAP = PATTERN.withIndex().associate { (index, char) -> char to index }

  fun partOne(filename: String) = generatorFactory.forFile(filename).readOne { program : String ->
    findMoves(program)
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).readOne { program: String ->
    val programCounts = program.groupingBy { it }.eachCount()
    val firstChar = PATTERN.take(1)
    val furthestDistancePattern = PATTERN.drop(1).plus(firstChar).reversed()

    val newProgram = buildString(program.length) {
      furthestDistancePattern.forEach { furthestChar ->
        repeat(programCounts[furthestChar] ?: 0) { append(furthestChar) }
      }
    }

    findMoves(newProgram)
  }

  private fun findMoves(program: String): Int {
    var currentIndex = 0
    var moves = 0
    program.forEach { nextWaypointChar ->
      val targetIndex = INDEX_MAP[nextWaypointChar]!!
      moves += (targetIndex - currentIndex + PATTERN.length - 1) % PATTERN.length + 1
      currentIndex = targetIndex
    }

    return moves
  }
}
