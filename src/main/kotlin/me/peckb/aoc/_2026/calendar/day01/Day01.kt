package me.peckb.aoc._2026.calendar.day01

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import kotlin.collections.Map.Entry
import kotlin.collections.fold

class Day01 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).readAs(::id) { idList ->
    boxCounts(idList, compareByDescending { entry -> entry.value })
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).readAs(::id) { idList ->
      boxCounts(idList, compareBy { entry -> entry.value })
  }

    private fun boxCounts(
        idList: Sequence<Int>,
        comparator: Comparator<Entry<Int, Int>>
    ): Long = idList.groupingBy { it }
        .eachCount()
        .entries
        .sortedWith(comparator)
        .take(3)
        .fold(1L) { acc, entry -> acc * entry.key }

  private fun id(line: String) = line.toInt()
}
