package me.peckb.aoc._2026.calendar.day05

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
    val availableDisplays = mutableSetOf("0")

    pressButton(buttons, availableDisplays, pressesRemaining = 3)

    availableDisplays.sumOf { it.toLong() }
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).readOne { buttonLine ->
    val buttons = parseButtons(buttonLine).toTypedArray()
    val availableDisplays = mutableSetOf("0")

    pressButton(buttons, availableDisplays, pressesRemaining = Int.MAX_VALUE, lengthCap = 4)

    availableDisplays.sumOf { it.toLong() }
  }

  private tailrec fun pressButton(
    buttons: Array<Button>,
    availableDisplays: MutableSet<String>,
    pressesRemaining: Int,
    lengthCap: Int = Int.MAX_VALUE
  ) {
    if (pressesRemaining == 0) return

    val currentDisplayCount = availableDisplays.size
    val baseForRun = availableDisplays.toList()
    baseForRun.forEach {
      var displayToEdit = it
      buttons.forEach { press ->
        val newDisplay = when (press) {
          is Button.Append -> { if (displayToEdit == "0") { press.number.toString() } else { displayToEdit + press.number } }
          Button.Backspace -> (displayToEdit.dropLast(1)).let { display -> display.ifEmpty { "0" } }
          is Button.Divide -> (displayToEdit.toLong() / press.number).toString()
          is Button.Multiply -> (displayToEdit.toLong() * press.number).toString()
          Button.Octal -> (displayToEdit.toLong().toString(8))
          is Button.Replace -> (displayToEdit.replace(press.original, press.new))
        }
        if (newDisplay.length <= lengthCap) {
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
        buttonString.contains("*") -> Button.Multiply(buttonString.substring(2, buttonString.lastIndex).toInt())
        buttonString.contains("/") -> Button.Divide(buttonString.substring(2, buttonString.lastIndex).toInt())
        buttonString.contains("->") -> {
          val (original, new) = buttonString.substring(1, buttonString.lastIndex).split("->")
          Button.Replace(original, new)
        }
        buttonString.contains("oct") -> Button.Octal
        buttonString.contains("bksp") -> Button.Backspace

        else -> Button.Append(buttonString.substring(1, buttonString.lastIndex).toInt())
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
