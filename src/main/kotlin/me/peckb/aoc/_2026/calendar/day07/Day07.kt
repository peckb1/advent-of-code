package me.peckb.aoc._2026.calendar.day07

import com.microsoft.z3.ArithExpr
import com.microsoft.z3.Context
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.RealSort
import com.microsoft.z3.Status
import me.peckb.aoc._2026.calendar.day07.Location.Between
import me.peckb.aoc._2026.calendar.day07.Location.Exact
import me.peckb.aoc._2026.calendar.day07.Location.Relative
import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import kotlin.sequences.forEach

class Day07 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).readAs(::location) { locations ->
    z3Solve(locations, "SHOVEL")
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).readAs(::location) { locations ->
    z3Solve(locations, "X")
  }

  private fun z3Solve(locations: Sequence<Location>, id: String): String {
    Context().use { ctx ->
      val solver = ctx.mkSolver()

      // constants
      val TWO = ctx.mkReal(2)

      // == methods
      infix fun RealExpr.equalTo(t: Int) = ctx.mkEq(this, ctx.mkReal(t))
      infix fun RealExpr.equalTo(t: ArithExpr<RealSort>) = ctx.mkEq(this, t)
      infix fun ArithExpr<RealSort>.equalTo(t: ArithExpr<RealSort>) = ctx.mkEq(this, t)

      // + methods
      operator fun ArithExpr<RealSort>.plus(t: RatNum) = ctx.mkAdd(this, t)
      operator fun ArithExpr<RealSort>.plus(t: RealExpr) = ctx.mkAdd(this, t)
      operator fun RealExpr.plus(t: Int) = ctx.mkAdd(this, ctx.mkReal(t))

      // * methods
      operator fun RealExpr.times(t: RatNum) = ctx.mkMul(this, t)

      // helper for making all the variables
      val vars = mutableMapOf<String, Pair<RealExpr, RealExpr>>()
      fun getVars(id: String): Pair<RealExpr, RealExpr> {
        return vars.getOrPut(id) {
          ctx.mkRealConst("${id}_x") to ctx.mkRealConst("${id}_y")
        }
      }

      with(solver) {
        locations.forEach { location ->
          when (location) {
            is Exact -> {
              val (x, y) = getVars(location.id)
              add(x equalTo location.x)
              add(y equalTo location.y)
            }

            is Relative -> {
              val (x, y) = getVars(location.id)
              val (refX, refY) = getVars(location.sourceId)

              add(x equalTo refX + location.dx)
              add(y equalTo refY + location.dy)
            }

            is Between -> {
              val (x, y) = getVars(location.id)
              val (x1, y1) = getVars(location.startId)
              val (x2, y2) = getVars(location.endId)

              add(x * TWO equalTo x1 + x2)
              add(y * TWO equalTo y1 + y2)
            }
          }
        }
      }

      check(solver.check() == Status.SATISFIABLE) {
        "No valid solution exists for the given constraints."
      }

      val model = solver.model
      val (xVar, yVar) = getVars(id)

      return "${model.eval(yVar, true)},${model.eval(xVar, false)}"
    }
  }

  private fun location(line: String): Location {
    return if (line.contains("at")) {
      val data = line.split(" is at ")
      val id = data[0]
      val (y, x) = data[1].split(",").map(String::toInt)
      Exact(id, x, y)

    } else if (line.contains("from")) {
      val data01 = line.split(" from ")
      val data02 = data01[0].split(" is ")
      val id = data02[0]
      val (dy, dx) = data02[1].split(",").map(String::toInt)
      val source = data01[1]
      Relative(id, dx,  dy, source)

    } else if (line.contains("between")) {
      val data01 = line.split(" is between ")
      val id = data01[0]
      val (startId, endId) = data01[1].split(" and ")
      Between(id, startId, endId)

    } else {
      throw IllegalArgumentException("Unknown location information $line")
    }
  }
}

sealed class Location(val id: String) {
  data class Exact(private val _id: String, val x: Int, val y: Int) : Location(_id)
  data class Relative(private val _id: String, val dx: Int, val dy: Int, val sourceId: String) : Location(_id)
  data class Between(private val _id: String, val startId: String, val endId: String) : Location(_id)
}