package me.peckb.aoc._2026.calendar.day08

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import kotlin.math.sqrt

class Day08 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).read { input ->
    password(parseInput(input))
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).read { input ->
    password(parseInput(input).let { it.copy(start = it.start + 100_000_000_000_000) })
  }

  data class Params(val seed: String, val start: Long, val length: Int)

  fun password(params: Params): String {
    val seedLength = params.seed.length.toLong()

    // Total string length after `step` extensions: seedLength + step * (step + 1) / 2
    fun lengthAfterStep(step: Long): Long = seedLength + step * (step + 1) / 2

    // Finds the exact extension step containing `targetIndex` in O(1) time.
    // Solves: seedLength + step * (step + 1) / 2 > targetIndex
    fun findStepForIndex(targetIndex: Long): Long {
      val extraCharsNeeded = targetIndex - seedLength + 1
      // Quadratic root of: step^2 + step - 2 * extraCharsNeeded >= 0
      var estimatedStep = ((-1.0 + sqrt(1.0 + 8.0 * extraCharsNeeded)) / 2.0).toLong()

      // Adjust for potential floating-point precision drift on large Longs
      while (lengthAfterStep(estimatedStep) <= targetIndex) {
        estimatedStep++
      }
      while (estimatedStep > 1 && lengthAfterStep(estimatedStep - 1) > targetIndex) {
        estimatedStep--
      }
      return estimatedStep
    }

    /**
     * Here is an example of the string `ABC` trying to find the character at index 10 using string building
     * abc       |
     * ^         |
     * abca      |
     *  ^^       |
     * abcacb    |
     *   ^^^     |
     * abcacbcac |
     *    ^^^^   |
     * abcacbcaccbca <-- length passes index 10 - spot is a `b`
     *
     * Or by using the maths below
     *
     * Call 1: resolveCharAt(10)
     *   ├── 10 >= 3 (Not in seed yet)
     *   ├── step = 4 (Step 4 covers indices 9..12)
     *   ├── offsetInStep = 10 - 9 = 1
     *   └── sourceIndex = 2 * (4) - 2 - 1 = 5  ──┐
     *                                            │
     * Call 2: resolveCharAt(5) <─────────────────┘
     *   ├── 5 >= 3 (Not in seed yet)
     *   ├── step = 2 (Step 2 covers indices 4..5)
     *   ├── offsetInStep = 5 - 4 = 1
     *   └── sourceIndex = 2 * (2) - 2 - 1 = 1  ──┐
     *                                            │
     * Call 3: resolveCharAt(1) <─────────────────┘
     *   └── 1 < 3 (Inside seed!) ──> Returns seed[1] = 'b'
     */
    tailrec fun resolveCharAt(currentIndex: Long): Char {
      if (currentIndex < seedLength) {
        return params.seed[currentIndex.toInt()]
      }
      val step = findStepForIndex(currentIndex)
      val previousLength = lengthAfterStep(step - 1)
      val offsetInStep = currentIndex - previousLength
      val sourceIndex = 2 * step - 2 - offsetInStep

      return resolveCharAt(sourceIndex)
    }

    // Pre-allocate StringBuilder to avoid intermediate List<Char> boxing/allocations
    val resultBuilder = StringBuilder(params.length)
    for (offset in 0 until params.length) {
      val targetIndex = params.start - 1 + offset
      resultBuilder.append(resolveCharAt(targetIndex))
    }

    return resultBuilder.toString()
  }

  private fun parseInput(input: Sequence<String>): Params {
    val inputList = input.toList()
    val seed = inputList[0].split(": ")[1]
    val startIndex = inputList[1].split(": ")[1].toLong()
    val length = inputList[2].split(": ")[1].toInt()

    return Params(seed, startIndex, length)
  }
}
