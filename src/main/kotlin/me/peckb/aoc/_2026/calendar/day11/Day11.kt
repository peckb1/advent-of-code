package me.peckb.aoc._2026.calendar.day11

import java.math.BigInteger
import javax.inject.Inject
import me.peckb.aoc._2026.calendar.day11.Condition.Companion.check
import me.peckb.aoc._2026.calendar.day11.Condition.Companion.falseGuard
import me.peckb.aoc._2026.calendar.day11.Condition.Companion.trueGuard
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import java.math.BigInteger.ONE
import kotlin.Long.Companion.MAX_VALUE
import kotlin.Long.Companion.MIN_VALUE

data class BigInterval(
  val start: BigInteger,
  val end: BigInteger,
) {
  fun count(): BigInteger = end - start + ONE

  fun shift(delta: BigInteger): BigInterval = BigInterval(start + delta, end + delta)

  fun intersect(other: BigInterval): BigInterval? {
    val lo = start.max(other.start)
    val hi = end.min(other.end)
    return if (lo <= hi) BigInterval(lo, hi) else null
  }
}

class Day11 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  private val PATTERN = Regex(
    """^acc\s*=\s*(?<left>[+-]?\d+|acc)\s*(?<op>[+-])\s*(?<right>[+-]?\d+|acc)(?:\s+if\s+acc\s*(?<comp>[<>]=?|==|!=)\s*(?<cond>[+-]?\d+|acc))?$"""
  )

  fun partOne(filename: String) = generatorFactory.forFile(filename).readAs(::instruction) { instructions ->
    var acc = 2026L
    instructions.forEach {
      if (it.condition.check(acc)) acc = it.applyFunction(acc)
    }
    acc
  }

  fun partTwo(filename: String): BigInteger = generatorFactory.forFile(filename).readAs(::instruction) { instructions ->
    var intervals: List<BigInterval> = listOf(BigInterval(BigInteger.valueOf(2026), BigInteger.valueOf(2026)))

    instructions.toList().reversed().forEach { instruction ->
      val nextIntervals = ArrayList<BigInterval>()
      for (interval in intervals) {
        nextIntervals.addAll(instruction.previousIntervals(interval))
      }
      intervals = normalizeIntervals(nextIntervals)
    }

    intervals.sumOf { it.count() }
  }

  private fun normalizeIntervals(intervals: List<BigInterval>): List<BigInterval> {
    if (intervals.isEmpty()) return emptyList()
    val sorted = intervals.sortedBy { it.start }

    val merged = ArrayList<BigInterval>(sorted.size)
    var current = sorted.first()

    for (next in sorted.drop(1)) {
      if (next.start <= current.end + ONE) {
        current = BigInterval(current.start, current.end.max(next.end))
      } else {
        merged += current
        current = next
      }
    }
    merged += current
    return merged
  }

  private fun instruction(line: String): Instruction {
    val match = PATTERN.matchEntire(line) ?: throw IllegalArgumentException("Unable to parse: $line")
    val groups = match.groups

    val leftSide = groups["left"]?.value!!
    val operator: (Long, Long) -> Long = when (val operation = groups["op"]?.value) {
      "+" -> Long::plus
      "-" -> Long::minus
      else -> throw IllegalArgumentException("Illegal Operator: $operation")
    }
    val rightSide = groups["right"]?.value!!
    val comparator: Condition? = when (val comparison = groups["comp"]?.value) {
      null -> null
      "<" -> Condition({ a, b -> a < b }, groups["cond"]?.value?.toLong()!!)
      ">" -> Condition({ a, b -> a > b }, groups["cond"]?.value?.toLong()!!)
      else -> throw IllegalArgumentException("Illegal comparison: $comparison")
    }

    return Instruction(leftSide, operator, rightSide, comparator)
  }
}

data class Instruction(
  val leftSide: String,
  val operator: (Long, Long) -> Long,
  val rightSide: String,
  val condition: Condition?
) {
  val applyFunction: (Long) -> Long
  init {
    if (leftSide == "acc") {
      val rightSideLong = rightSide.toLong()
      applyFunction = { a -> operator(a, rightSideLong) }
    } else {
      val leftSideLong = leftSide.toLong()
      applyFunction = { a -> operator(leftSideLong, a) }
    }
  }

  private val isPlus: Boolean = operator(0L, 5L) == 5L

  /**
   * Given a range of possible acc values after an instruction runs (after),
   * find the range of acc values that could have existed before that instruction ran
   * if the arithmetic operation was performed.
   */
  fun invertInterval(after: BigInterval): BigInterval {
    return when {
      leftSide == "acc" -> {
        val k = BigInteger.valueOf(rightSide.toLong())
        if (isPlus) after.shift(k.negate()) else after.shift(k)
      }
      else -> {
        val k = BigInteger.valueOf(leftSide.toLong())
        if (isPlus) after.shift(k.negate()) else BigInterval(k - after.end, k - after.start)
      }
    }
  }

  fun previousIntervals(after: BigInterval): List<BigInterval> {
    val out = ArrayList<BigInterval>(2)

    val inverted = invertInterval(after)
    val guard = condition.trueGuard()
    val filtered = if (guard != null) inverted.intersect(guard) else inverted
    if (filtered != null) out += filtered

    val skippedGuard = condition.falseGuard()
    if (skippedGuard != null) {
      after.intersect(skippedGuard)?.also { out += it }
    }

    return out
  }
}

data class Condition(val comparator: (Long, Long) -> Boolean, val value: Long) {
  private val bound = BigInteger.valueOf(value)
  private val isLessThan    = comparator(value - 1L, value) && !comparator(value + 1L, value)
  private val isGreaterThan = comparator(value + 1L, value) && !comparator(value - 1L, value)

  companion object {
    fun Condition?.check(a: Long) = this?.comparator(a, value) ?: true

    fun Condition?.trueGuard(): BigInterval? {
      if (this == null) return null
      return when {
        isLessThan    -> BigInterval(BigInteger.valueOf(MIN_VALUE), bound - ONE)
        isGreaterThan -> BigInterval(bound + ONE, BigInteger.valueOf(MAX_VALUE))
        else -> null
      }
    }

    fun Condition?.falseGuard(): BigInterval? {
      if (this == null) return null
      return when {
        isLessThan    -> BigInterval(bound, BigInteger.valueOf(MAX_VALUE))
        isGreaterThan -> BigInterval(BigInteger.valueOf(MIN_VALUE), bound)
        else -> null
      }
    }
  }
}
