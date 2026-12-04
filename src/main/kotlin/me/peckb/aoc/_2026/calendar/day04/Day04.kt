package me.peckb.aoc._2026.calendar.day04

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory

class Day04 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).read { barcodes: Sequence<String> ->
    barcodes.sumOf { barcode -> findMinRepeatingSize(barcode) }
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).read { barcodes: Sequence<String> ->
    findMinRepeatingSize(barcodes.joinToString(""))
  }

  private fun findMinRepeatingSize(barcode: String): Int {
    var depth = 1
    var found: Boolean

    do {
      val chunks = barcode.chunked(depth) { it.padEnd(depth, '?') }
      found = (0 until depth).all { index ->
        val patterns = chunks.groupBy { it[index] }
        patterns.size == 1 || (patterns.size == 2 && patterns.containsKey('?'))
      }
    } while (!found && ++depth < barcode.length)

    return depth
  }
}
