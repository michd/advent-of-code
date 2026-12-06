package org.example

import kotlin.math.abs
import kotlin.math.sqrt

typealias Vertex = Int
typealias Graph = Map<Vertex, Set<Vertex>>

data class Coord(val x: Int, val y: Int)
typealias MappedGraph = Map<Coord, Vertex>

private fun parseGraph(input: List<String>): Graph {
    val graph = mutableMapOf<Vertex, Set<Vertex>>()

    input.forEach { line ->
        line
            .split("-")
            .let { (originRaw, destinationsRaw) ->
                val origin = originRaw.toInt()
                val destinations = destinationsRaw
                    .split(",")
                    .map { it.toInt() }
                    .toSet()

                // Enter each vertex mentioned in this line into the graph and add the
                // newly established edges, in both directions
                val existingConnections =  graph[origin] ?: emptySet()
                graph[origin] = existingConnections + destinations
                destinations.forEach {
                    val existingConnections =  graph[it] ?: emptySet()
                    graph[it] = existingConnections + setOf(origin)
                }
            }
    }

    return graph
}

private class SquareEnvironment(
    val graph: Graph
) {
    val Vertex.neighbours: Set<Vertex>
        get() = graph[this] ?: emptySet()

    val Vertex.isCorner : Boolean
        get() = neighbours.size == 2

    val Vertex.isEdge : Boolean
        get() = neighbours.size == 3

    val Vertex.isEdgeOrCorner: Boolean
        get() = neighbours.size < 4

    val Vertex.neighbouringEdges: Set<Vertex>
        get() = neighbours.filter { it.isEdge }.toSet()

    val Vertex.neighbouringEdgesOrCorners: Set<Vertex>
        get() = neighbours.filter { it.isEdgeOrCorner }.toSet()

    val squareSize = sqrt(graph.size.toDouble()).toInt()

    val Vertex.dbg: String get() = when {
        this.isCorner -> "C$this"
        this.isEdge -> "E$this"
        else -> "S$this"
    }

    val Vertex.debug: String get() =
        "${this.dbg}->${neighbours.joinToString(","){ it.dbg }}"

    fun findFirstVertex(predicate: (Vertex) -> Boolean): Vertex? = graph.keys.find(predicate)

    // Assumes that the size of our square is an uneven number
    fun findCentreVertex(): Vertex {
        // Start at a corner, any corner
        val cornerV = findFirstVertex { it.isCorner }
        checkNotNull(cornerV)
        // Calculate the distance from that corner we need to be on the edges (square size / 2)
        val targetDistance = squareSize / 2

        // Make our way inward from the corner toward those points on 2 edges to locate
        val (edgeAV, edgeBV) = cornerV.neighbouringEdges.toList()

        var visited = emptySet<Vertex>()
        fun visit(vertex: Vertex) {
            if (vertex in visited) return
            visited = visited + vertex
        }
        visit(cornerV)

        fun expandInwardFromEdgesToMeet(edgeA: Vertex, edgeB: Vertex): Vertex? {
            var curLightA: Vertex? = edgeA
            var curLightB: Vertex? = edgeB
            var lastAVisit: Vertex? = null

            while (curLightA != null && curLightB != null) {
                curLightA = curLightA.neighbours
                    .find { it !in visited && (it.neighbours intersect visited).size == 2 }
                    ?.also {
                        visit(it)
                        lastAVisit = it
                    }

                curLightB = curLightB.neighbours
                    .find { it !in visited && (it.neighbours intersect visited).size == 2 }
                    ?.also { visit(it) }
            }

            return lastAVisit
        }

        var curEdges = listOf(edgeAV, edgeBV)
        var mostInward: Vertex? = null
        (0..<targetDistance).forEach { dist ->
            val (edgeA, edgeB) = curEdges
            visit(edgeA)
            visit(edgeB)
            mostInward = expandInwardFromEdgesToMeet(edgeA, edgeB)
            if (dist < targetDistance - 1) {
                val nextEdgeA = edgeA.neighbouringEdges.find { it !in visited }
                checkNotNull(nextEdgeA)
                val nextEdgeB = edgeB.neighbouringEdges.find { it !in visited }
                checkNotNull(nextEdgeB)
                curEdges = listOf(nextEdgeA, nextEdgeB)
            }
        }

        checkNotNull(mostInward)
        return mostInward
    }

    fun constructProvisionalMap(): MappedGraph {
        val map = mutableMapOf<Coord, Vertex>()
        var visited = setOf<Vertex>()

        val cornerV = findFirstVertex { it.isCorner }
        checkNotNull(cornerV)

        // visiting: now we mix in locations. cornerV = 0,0
        fun visit(coord: Coord, vertex: Vertex) {
            if (vertex in visited) return
            map[coord] = vertex
            visited = visited + vertex
        }
        visit(Coord(0,0), cornerV)

        fun visitInwardFromEdges(edgeX: Vertex, edgeY: Vertex, edgePos: Int) {
            var curLightX: Vertex? = edgeX
            var curLightY: Vertex? = edgeY
            var i = 1

            while (curLightX != null && curLightY != null) {
                curLightX = curLightX.neighbours
                    .find { it !in visited && (it.neighbours intersect visited).size == 2 }
                    ?.also {
                        visit(Coord(x = edgePos, i), it)
                    }

                curLightY = curLightY.neighbours
                    .find { it !in visited && (it.neighbours intersect visited).size == 2 }
                    ?.also {
                        visit(Coord(x = i, y = edgePos), it)
                    }

                i += 1
            }
        }

        val (edgeXV, edgeYV) = cornerV.neighbouringEdges.toList()
        var curEdges = Pair(edgeXV, edgeYV)

        (0..<squareSize).forEach { dist ->
            val (edgeX, edgeY) = curEdges
            visit(Coord(dist + 1, 0), edgeX)
            visit(Coord(0, dist + 1), edgeY)

            visitInwardFromEdges(edgeX, edgeY, dist + 1)
            if (dist < squareSize - 2) {
                val nextEdgeX = edgeX.neighbouringEdgesOrCorners.find { it !in visited }
                checkNotNull(nextEdgeX)
                val nextEdgeY = edgeY.neighbouringEdgesOrCorners.find { it !in visited }
                checkNotNull(nextEdgeY)
                curEdges = Pair(nextEdgeX, nextEdgeY)
            }
        }

        return map
    }

    fun fixMap(
        provisionalMap: MappedGraph,
        light1Coord: Coord,
        light2Coord: Coord,
        light3Coord: Coord
    ): MappedGraph {
        fun Vertex.locate() = provisionalMap.entries.find { (_, light) ->
            light == this
        }?.let { (c, _) -> c }

        //println("originally mapped")
        //printMap(provisionalMap)

        val l1Prov = 1.locate()!!
        val l2Prov = 2.locate()!!
        val l3Prov = 3.locate()!!

        // abusing coord type, sorry
        val l1toL2Offset = Coord(l1Prov.x - l2Prov.x, l1Prov.y - l2Prov.y)
        val l1toL3Offset = Coord(l1Prov.x - l3Prov.x, l1Prov.y - l3Prov.y)

        val targetL1toL2Offset = Coord(light1Coord.x - light2Coord.x, light1Coord.y - light2Coord.y)
        val targetL1toL3Offset = Coord(light1Coord.x - light3Coord.x, light1Coord.y - light3Coord.y)

        // axes mapping: match the absolute offsets to x or y.
        val isRotated = abs(l1toL2Offset.x) == abs(targetL1toL2Offset.y) &&
                abs(l1toL3Offset.x) == abs(targetL1toL3Offset.y) &&
                abs(l1toL2Offset.y) == abs(targetL1toL2Offset.x) &&
                abs(l1toL3Offset.y) == abs(targetL1toL3Offset.x)

        val isPreRotatedXFlipped = l1toL2Offset.x * -1 == (if (isRotated) targetL1toL2Offset.y else targetL1toL2Offset.x)
                || l1toL3Offset.x * -1 == (if (isRotated) targetL1toL3Offset.y else targetL1toL3Offset.x)

        val isPreRotatedYFlipped = l1toL2Offset.y * -1 == (if (isRotated) targetL1toL2Offset.x else targetL1toL2Offset.y)
                || l1toL3Offset.y * -1 == (if (isRotated) targetL1toL3Offset.x else targetL1toL3Offset.y)

        val orientationNormalisedMap = provisionalMap.asSequence().associate { (coord, vertex) ->
            val x = if (isPreRotatedXFlipped) (squareSize - 1) - coord.x else coord.x
            val y = if (isPreRotatedYFlipped) (squareSize - 1) - coord.y else coord.y
            Coord(x = if (isRotated) y else x, y = if (isRotated) x else y) to vertex
        }

        val normalisedL1Pos = orientationNormalisedMap.entries.find { (_, light) ->
            light == 1
        }!!.let { (c, _) -> c }

        //println("orientation fixed:")
        //printMap(orientationNormalisedMap)

        val offset = Coord(light1Coord.x - normalisedL1Pos.x, light1Coord.y - normalisedL1Pos.y)
        //println("offset: $offset")

        val offsetMap = orientationNormalisedMap.asSequence().associate { (coord, vertex) ->
            Coord(
                x = coord.x + offset.x,
                y = coord.y + offset.y
            ) to vertex
        }

        return offsetMap
    }

    fun printMap(mappedGraph: MappedGraph) {
        (0..<squareSize).forEach { y ->
            (0..<squareSize).forEach { x ->
                print((mappedGraph[Coord(x, y)]?.toString() ?: "XX ").padStart(4, ' '))
                if (x < squareSize - 1) print("-")
            }
            print("\n")
            if (y < squareSize - 1) {
                (0..<squareSize).forEach { x ->
                    print("   |")
                    if (x < squareSize - 1) print(" ")
                }
                print("\n")
            }
        }
    }
}

fun findExactCentreLight(input: List<String>): String {
    val square = SquareEnvironment(parseGraph(input))
    return square.findCentreVertex().toString()
}

fun findCoordinatesOf2026(input: List<String>): String {
    val square = SquareEnvironment(parseGraph(input))
    val fixedMap = square.fixMap(
        square.constructProvisionalMap(),
        light1Coord = Coord(47,30),
        light2Coord = Coord(29,59),
        light3Coord = Coord(56,35),
    )

    val coord = fixedMap.entries.find { (_, light) -> light == 2026 }!!.let { (coord, _) -> coord }
    return "${coord.x},${coord.y}"
}