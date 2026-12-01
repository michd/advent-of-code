package org.example

import java.io.File

fun main() {
    val f = File("input.txt")
    val input = f.readLines()

    val puzzle = Puzzle.DECEMBER_1_B

    println("Solving input for $puzzle:\n${puzzle.solver(input)}")
}

enum class Puzzle(val solver: (List<String>) -> String = { "" }) {
    DECEMBER_1_A(::threeMostCommonNumbersMultiplied),
    DECEMBER_1_B(::threeLeastCommonNumbersMultiplied),
}