package org.example

import kotlin.math.min

private typealias TreeField = List<List<Boolean>>

private data class Square(val x: Int, val y: Int, val size: Int)

private fun parseToField(input: List<String>): TreeField =
    input.map { row ->
        row.split("").filter { it != "" }.map { it == "#" }
    }

private fun TreeField.treeAt(x: Int, y: Int): Boolean =
    getOrNull(y)?.getOrNull(x) == true

private fun TreeField.haveSquare(square: Square): Boolean {
    if (!treeAt(square.x, square.y)) return false
    if (!treeAt(square.x + square.size, square.y)) return false
    if (!treeAt(square.x, square.y + square.size)) return false
    if (!treeAt(square.x + square.size, square.y + square.size)) return false
    return true
}

// Actually I think this can still use regular square except there are more checks
// namely we break up the offsets by all the possible ways to break down the square into X and Y offsets?
private fun TreeField.countRotatedSquares(square: Square): Int {
    if (!treeAt(square.x, square.y)) return 0


    // Build all permutations of breaking down the given size into two components to apply
    val breakdowns = (0..square.size).map {
        Pair(it, square.size - it)
    }

    val rotations = breakdowns.mapNotNull { (offset1, offset2) ->
        // Build the remaining 3 corners for each breakdown
        val potentials = listOf(
            Pair(square.x + offset1, square.y + offset2),
            Pair(square.x + offset1 - offset2, square.y + offset2 + offset1),
            Pair(square.x - offset2 , square.y + offset1)
        )

        // Remove any sets where any of the additional 3 points end up before the top left corner of the potential
        // square, as we will have already visited that permutation before
        if (potentials.any { it.first <= square.x && it.second <= square.y}) null else potentials
    }

    var squaresFound = 0

    rotations.forEach { squarePts ->
        // If all 3 additional corners have a tree, count it
        if (squarePts.all { treeAt(it.first, it.second) }) {
            squaresFound += 1
        }
    }

    return squaresFound
}

// part 1: grid-aligned
fun countSquares(input: List<String>): String {
    val field = parseToField(input)

    val cols = field.first().size
    val rows = field.size
    var squareCount = 0

    (0..<rows-1).forEach { y ->
        (0..<cols-1).forEach { x ->
            (1..min(cols - 1 - x, rows - 1 - y)).forEach { size ->
                if (field.haveSquare(Square(x, y, size))) squareCount += 1
            }
        }
    }

    return squareCount.toString()
}

// part 2: any rotation permutations
fun countPotentiallyRotatedSquares(input: List<String>): String {
    val field = parseToField(input)

    val cols = field.first().size
    val rows = field.size
    var squareCount = 0

    (0..<rows-1).forEach { y ->
        (0..<cols-1).forEach { x ->
            // This size bound here can be improved based on x/y position but I can't be bothered right now.
            (1..cols).forEach { size ->
                squareCount += field.countRotatedSquares(Square(x, y, size))
            }
        }
    }

    return squareCount.toString()
}