package me.peckb.aoc._2026.calendar.day07

import javax.inject.Inject
import me.peckb.aoc.generators.InputGenerator.InputGeneratorFactory
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import kotlin.io.path.writeLines

class Day07 @Inject constructor(
  private val generatorFactory: InputGeneratorFactory,
) {
  fun partOne(filename: String) = generatorFactory.forFile(filename).readAs(::location) { locations ->
//    val locationsById = mutableMapOf<String, MutableList<Location>>()
//
//    locations.forEach { locationList ->
//      locationList.forEach { location ->
//        locationsById.merge(location.id, mutableListOf(location)) { old, new ->
//          old.also { old.addAll(new) }
//        }
//      }
//    }
//
//    locationsById["SHOVEL"]!!.map { it.getPosition(locationsById, mutableSetOf()) }
  }

  fun partTwo(filename: String) = generatorFactory.forFile(filename).readAs(::location) { locations ->
    val locationsById = mutableMapOf<String, MutableSet<Location>>()
    locations.forEach { locationList ->
      locationList.forEach { location ->
        locationsById.merge(location.id, mutableSetOf(location)) { old, new ->
          old.also { old.addAll(new) }
        }
      }
    }

    do {
      var keepGoing = false
      val entryList = locationsById.entries.toList()
      (0 until entryList.lastIndex).forEach { index ->
        val source = entryList[index]
        (index + 1 until entryList.lastIndex).forEach { nextIndex ->
          val dest = entryList[nextIndex]

          val intersect = source.value.intersect(dest.value)
          val union = source.value.union(dest.value)

          if (intersect.isNotEmpty() && intersect.size < union.size) {
            source.value.addAll(union.map {  it.copy(source.key) })
            dest.value.addAll(union.map {  it.copy(dest.key) })
            keepGoing = true
          }
        }
      }
    } while (keepGoing)

    val knownLocations = mutableMapOf<String, Pair<Int, Int>>()

    locationsById.values.flatten()
      .filterIsInstance<Location.Exact>()
      .forEach { location ->
        val pos = location.getPosition(knownLocations)
        knownLocations[location.id] = pos
      }

    repeat(100) {
      do {
        var keepGoing = false
        locationsById.values.flatten()
          .filterIsInstance<Location.Relative>()
          .filterNot { knownLocations.contains(it.id) }
          .filter { knownLocations.contains(it.sourceId) }
          .forEach { location ->
            val pos = location.getPosition(knownLocations)
            knownLocations[location.id] = pos
            keepGoing = true
          }
      } while (keepGoing)

      do {
        var keepGoing = false
        locationsById.values.flatten()
          .filterIsInstance<Location.Between>()
          .filterNot { knownLocations.contains(it.id) }
          .filter { knownLocations.contains(it.startId) && knownLocations.contains(it.endId) }
          .forEach { location ->
            val pos = location.getPosition(knownLocations)
            knownLocations[location.id] = pos
            keepGoing = true
          }
      } while (keepGoing)

      do {
        var keepGoing = false
        locationsById.values.flatten()
          .filterIsInstance<Location.ExtendFrom>()
          .filterNot { knownLocations.contains(it.id) }
          .filter { knownLocations.contains(it.startId) && knownLocations.contains(it.endId) }
          .forEach { location ->
            val pos = location.getPosition(knownLocations)
            knownLocations[location.id] = pos
            keepGoing = true
          }
      } while (keepGoing)

      println(knownLocations.size)
    }

    val relativesWithNothing = locationsById.values.flatten()
      .filterIsInstance<Location.Relative>()
      .filterNot { knownLocations.contains(it.id) }
      .filter { knownLocations.contains(it.sourceId) }

    val betweenersWithJustStart = locationsById.values.flatten()
      .filterIsInstance<Location.Between>()
      .filterNot { knownLocations.contains(it.id) }
      .filter { knownLocations.contains(it.startId) }

    val betweenersWithJustEnd = locationsById.values.flatten()
      .filterIsInstance<Location.Between>()
      .filterNot { knownLocations.contains(it.id) }
      .filter { knownLocations.contains(it.endId) }


    val minX = knownLocations.minOf { it.value.second }
    val maxX = knownLocations.maxOf { it.value.second }

    val minY = knownLocations.minOf { it.value.first }
    val maxY = knownLocations.maxOf { it.value.first }

    val rangeX = maxX - minX
    val rangeY = maxY - minY

    val grid = Array(rangeY + 1) { Array(rangeX + 1) { "." } }

    knownLocations.forEach { (_, point) ->
      val (y, x) = point
      grid[y - minY][x - minX] = "#"
    }

    val path = Path.of("output.txt")

//    // Overwrites the file by default
//    path.writeLines(lines)

//    // Optional: Append to an existing file instead of overwriting
//    path.writeLines(lines, options = arrayOf(StandardOpenOption.APPEND))

    path.writeLines(grid.map { it.joinToString("") })
//      row.forEach { c -> print(c) }
//      println()


    -1


//
//    locations.forEach { locationList ->
//      locationList.forEach { location ->
//        locationsById.merge(location.id, mutableListOf(location)) { old, new ->
//          old.also { old.addAll(new) }
//        }
//      }
//    }

//    locationsById["X"]!!.map { it.getPosition(locationsById, mutableSetOf()) }

//    val locationsFound = mutableSetOf<String>()
//
//    repeat(100) {
//      locationsById.forEach { _, locations ->
//        locations.forEach { location ->
//          (location as? Location.Exact)?.also {
//            it.getPosition(locationsById, mutableSetOf())
//            locationsFound.add(it.id)
//          }
//        }
//      }
//
//      -1
//
//      do {
//        var keepGoing = false
//        locationsById.forEach { _, locations ->
//          locations.forEach { location ->
//            if (!locationsFound.contains(location.id)) {
//              (location as? Location.Relative)?.also {
//                if (locationsFound.contains(location.sourceId)) {
//                  println("new item $location.id")
//                  it.getPosition(locationsById, mutableSetOf())
//                  locationsFound.add(it.id)
//                  keepGoing = true
//                }
//              }
//            }
//          }
//        }
//      } while (keepGoing)
//
//      -1
//
//      do {
//        var keepGoing = false
//        locationsById.forEach { _, locations ->
//          locations.forEach { location ->
//            if (!locationsFound.contains(location.id)) {
//              (location as? Location.Between)?.also {
//                if (locationsFound.contains(location.startId) && locationsFound.contains(location.endId)) {
//                  println("new item $location.id")
//                  it.getPosition(locationsById, mutableSetOf())
//                  locationsFound.add(it.id)
//                  keepGoing = true
//                }
//              }
//            }
//          }
//        }
//      } while (keepGoing)
//
//      -1
//
//      do {
//        var keepGoing = false
//        locationsById.forEach { _, locations ->
//          locations.forEach { location ->
//            if (!locationsFound.contains(location.id)) {
//              (location as? Location.ExtendFrom)?.also {
//                if (locationsFound.contains(location.startId) && locationsFound.contains(location.endId)) {
//                  println("new item $location.id")
//                  it.getPosition(locationsById, mutableSetOf())
//                  locationsFound.add(it.id)
//                  keepGoing = true
//                }
//              }
//            }
//          }
//        }
//      } while (keepGoing)
//
//      -1
//    }
  }

  private fun location(line: String): List<Location> {

    return if (line.contains("at")) {
      val data = line.split(" is at ")
      val id = data[0]
      val (y, x) = data[1].split(",").map(String::toInt)
      listOf(Location.Exact(id, x, y))

    } else if (line.contains("from")) {
      val data01 = line.split(" from ")
      val data02 = data01[0].split(" is ")
      val id = data02[0]
      val (dy, dx) = data02[1].split(",").map(String::toInt)
      val source = data01[1]
      listOf(
        Location.Relative(id, dx,  dy, source),
        Location.Relative(source, -dx,  -dy, id),
      )

    } else if (line.contains("between")) {
      val data01 = line.split(" is between ")
      val id = data01[0]
      val (startId, endId) = data01[1].split(" and ")
      listOf(
        // S <-> [id] <-> End
        Location.Between(id, startId, endId),
        Location.ExtendFrom(startId, endId, id),
        Location.ExtendFrom(endId, startId,id)
      )

    } else {
      throw IllegalArgumentException("Unknown location information $line")
    }
  }
}

sealed class Location(val id: String) {
  private val cache = mutableListOf<Pair<Int, Int>>()

  abstract fun copy(id: String): Location

  fun getPosition(knownLocations: Map<String, Pair<Int, Int>>): Pair<Int, Int> {
    if (cache.isNotEmpty()) return cache.first()

    val result = when (this) {
      is Between -> {
        val (sy, sx) = knownLocations[startId]!!
        val (ey, ex) = knownLocations[endId]!!
        (((sy + ey) / 2) to ((sx + ex) / 2))
      }
      is Exact -> (y to x)
      is ExtendFrom -> {
        val (sy, sx) = knownLocations[startId]!!
        val (ey, ex) = knownLocations[endId]!!
        val dy = (sy - ey)
        val dx = (sx - ex)
        ((ey + dy) to (ex + dx))
      }
      is Relative -> {
        val (y, x) = knownLocations[sourceId]!!
        (dy + y to dx + x)
      }
    }

    cache.add(result)

    return result
  }

//  fun getPosition(data: Map<String, List<Location>>, idsExplored: MutableSet<String>): Pair<Int, Int>? {
//    println("Someone asked for position of $id")
//    if (cache.isNotEmpty()) return cache.first()
//
//    idsExplored.add(id)
//
//    val resultMaybe = when (this) {
//      is Between    -> {
//        val startOptions = data[startId]!!.filterNot { idsExplored.contains(it.id) }
//        val endOptions = data[endId]!!.filterNot { idsExplored.contains(it.id) }
//
//        if (startOptions.isEmpty() || endOptions.isEmpty()) { null } else {
//          val sPoints = startOptions.firstNotNullOfOrNull { location -> location.getPosition(data, idsExplored) }
//          val ePoints = endOptions.firstNotNullOfOrNull { location -> location.getPosition(data, idsExplored) }
//
//          if (sPoints == null || ePoints == null) { null} else {
//            val (sy, sx) = sPoints
//            val (ey, ex) = ePoints
//            (((sy + ey) / 2) to ((sx + ex) / 2))
//          }
//        }
//      }
//      is Exact      -> (y to x)
//      is ExtendFrom -> {
//        val startOptions = data[startId]!!.filterNot { idsExplored.contains(it.id) }
//        val endOptions = data[endId]!!.filterNot { idsExplored.contains(it.id) }
//
//        if (startOptions.isEmpty() || endOptions.isEmpty()) { null } else {
//          val sPoints = startOptions.firstNotNullOfOrNull { location -> location.getPosition(data, idsExplored) }
//          val ePoints = endOptions.firstNotNullOfOrNull { location -> location.getPosition(data, idsExplored) }
//
//          if (sPoints == null || ePoints == null) { null} else {
//            val (sy, sx) = sPoints
//            val (ey, ex) = ePoints
//            val dy = (sy - ey)
//            val dx = (sx - ex)
//            ((ey + dy) to (ex + dx))
//          }
//        }
//      }
//      is Relative   -> {
//        val options = data[sourceId]!!.filterNot { idsExplored.contains(it.id) }
//        if (options.isEmpty()) { null } else {
//          val sourcePoint = options.firstNotNullOfOrNull { location -> location.getPosition(data, idsExplored) }
//          if (sourcePoint == null) { null } else {
//            val (sy, sx) = sourcePoint
//            ((dy + sy) to (dx + sx))
//          }
//        }
//      }
//    }?.also { cache.add(it) }
//
//    if (resultMaybe == null) {
////      println("Could not find value for $id")
////      Thread.sleep(100)
//    }
//
////    idsExplored.remove(id)
//    return cache.firstOrNull()
//
////    val result = when (this) {
////      is Between -> {
////        val (sy, sx) = data[startId]?.getPosition(data) ?: throw IllegalArgumentException("Unknown Id $startId")
////        val (ey, ex) = data[endId]?.getPosition(data) ?: throw IllegalArgumentException("Unknown Id $endId")
////        (((sy + ey) / 2) to ((sx + ex) / 2))
////      }
////      is Exact -> {
////        (y to x)
////      }
////      is Relative -> {
////        val (sy, sx) = data[sourceId]?.getPosition(data) ?: throw IllegalArgumentException("Unknown Id $sourceId")
////        ((dy + sy) to (dx + sx))
////      }
////
////      is ExtendFrom -> {
////        val (sy, sx) = data[startId]?.getPosition(data) ?: throw IllegalArgumentException("Unknown Id $startId")
////        val (ey, ex) = data[endId]?.getPosition(data) ?: throw IllegalArgumentException("Unknown Id $endId")
////        val dy = (sy - ey)
////        val dx = (sx - ex)
////        ((ey + dy) to (ex + dx))
////      }
////    }
////
////    return result.also { cache.add(it) }
//  }

  data class Exact(private val _id: String, val x: Int, val y: Int) : Location(_id) {
    override fun copy(id: String): Location = copy(_id = id)

    override fun equals(other: Any?): Boolean {
      if (this === other) return true
      if (javaClass != other?.javaClass) return false

      other as Exact

      if (x != other.x) return false
      if (y != other.y) return false

      return true
    }

    override fun hashCode(): Int {
      var result = x
      result = 31 * result + y
      return result
    }
  }

  data class Relative(private val _id: String, val dx: Int, val dy: Int, val sourceId: String) : Location(_id) {
    override fun copy(id: String): Location = copy(_id = id)

    override fun equals(other: Any?): Boolean {
      if (this === other) return true
      if (javaClass != other?.javaClass) return false

      other as Relative

      if (dx != other.dx) return false
      if (dy != other.dy) return false
      if (sourceId != other.sourceId) return false

      return true
    }

    override fun hashCode(): Int {
      var result = dx
      result = 31 * result + dy
      result = 31 * result + sourceId.hashCode()
      return result
    }
  }

  data class Between(private val _id: String, val startId: String, val endId: String) : Location(_id) {
    override fun copy(id: String): Location = copy(_id = id)

    override fun equals(other: Any?): Boolean {
      if (this === other) return true
      if (javaClass != other?.javaClass) return false

      other as Between

      if (startId != other.startId) return false
      if (endId != other.endId) return false

      return true
    }

    override fun hashCode(): Int {
      var result = startId.hashCode()
      result = 31 * result + endId.hashCode()
      return result
    }
  }

  data class ExtendFrom(private val _id: String, val startId: String, val endId: String) : Location(_id) {
    override fun copy(id: String): Location = copy(_id = id)

    override fun equals(other: Any?): Boolean {
      if (this === other) return true
      if (javaClass != other?.javaClass) return false

      other as ExtendFrom

      if (startId != other.startId) return false
      if (endId != other.endId) return false

      return true
    }

    override fun hashCode(): Int {
      var result = startId.hashCode()
      result = 31 * result + endId.hashCode()
      return result
    }
  }
}