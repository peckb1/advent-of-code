package me.peckb.aoc._2026.calendar.day05

import me.peckb.aoc._2026.calendar.day05.Button.Append
import me.peckb.aoc._2026.calendar.day05.Button.Backspace
import me.peckb.aoc._2026.calendar.day05.Button.Divide
import me.peckb.aoc._2026.calendar.day05.Button.Multiply
import me.peckb.aoc._2026.calendar.day05.Button.Octal
import me.peckb.aoc._2026.calendar.day05.Button.Replace
import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import me.peckb.aoc.generators.PermutationGenerator
import kotlin.Int

class Day05 @Inject constructor(
  private val permutationGenerator: PermutationGenerator,
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).readOne { buttonLine ->
    val buttons = parseButtons(buttonLine).toTypedArray()
    val availableDisplays = mutableSetOf(0L)

    pressButton(buttons, availableDisplays, pressesRemaining = 3)

    availableDisplays.sumOf { it }
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).readOne { buttonLine ->
    val buttons = parseButtons(buttonLine).toTypedArray()
    val availableDisplays = mutableSetOf(0L)

    pressButton(buttons, availableDisplays, pressesRemaining = Int.MAX_VALUE, lengthCap = 4)

    availableDisplays.sumOf { it }
  }

  private tailrec fun pressButton(
    buttons: Array<Button>,
    availableDisplays: MutableSet<Long>,
    pressesRemaining: Int,
    lengthCap: Int = Int.MAX_VALUE
  ) {
    if (pressesRemaining == 0) return

    val currentDisplayCount = availableDisplays.size
    val currentButtons = availableDisplays.toList()

    currentButtons.forEach {
      var displayToEdit = it
      buttons.forEach { press ->
        val newDisplay: Long = when (press) {
          is Append   -> displayToEdit * 10L + press.number
          is Divide   -> displayToEdit / press.number
          is Multiply -> displayToEdit * press.number
          is Replace  -> displayToEdit.toString().replace(press.original, press.new).toLong()
          Backspace   -> displayToEdit / 10L
          Octal       -> displayToEdit.toString(8).toLong()
        }
        
        if (newDisplay.toString().length <= lengthCap) {
          availableDisplays.add(newDisplay)
        } else {
          displayToEdit = it
        }
      }
    }

    if (currentDisplayCount == availableDisplays.size) return

    return pressButton(buttons, availableDisplays, pressesRemaining - 1, lengthCap)
  }

  private fun parseButtons(buttonLine: String) : List<Button> {
    return buttonLine.split(" ").map { buttonString ->
      when {
        buttonString.contains("*") -> Multiply(buttonString.substring(2, buttonString.lastIndex).toInt())
        buttonString.contains("/") -> Divide(buttonString.substring(2, buttonString.lastIndex).toInt())
        buttonString.contains("->") -> {
          val (original, new) = buttonString.substring(1, buttonString.lastIndex).split("->")
          Replace(original, new)
        }
        buttonString.contains("oct") -> Octal
        buttonString.contains("bksp") -> Backspace

        else -> Append(buttonString.substring(1, buttonString.lastIndex).toInt())
      }
    }
  }
}

sealed interface Button {
  data class Append(val number: Int) : Button
  data class Multiply(val number: Int) : Button
  data class Divide(val number: Int) : Button
  data class Replace(val original: String, val new: String) : Button
  data object Octal : Button
  data object Backspace : Button
}
