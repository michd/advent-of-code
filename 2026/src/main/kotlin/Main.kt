package org.example

import java.io.File

fun main() {
    val f = File("input.txt")
    val input = f.readLines()

    val puzzle = Puzzle.DECEMBER_3_B

    println("Solving input for $puzzle:\n${puzzle.solver(input)}")
}

enum class Puzzle(val solver: (List<String>) -> String = { "" }) {
    DECEMBER_1_A(::threeMostCommonNumbersMultiplied),
    DECEMBER_1_B(::threeLeastCommonNumbersMultiplied),

    DECEMBER_2_A(::travelDistance),
    DECEMBER_2_B(::maximizedTravelDistance),

    DECEMBER_3_A(::countSquares),
    DECEMBER_3_B(::countPotentiallyRotatedSquares),
}