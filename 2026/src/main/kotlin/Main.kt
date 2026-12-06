package org.example

import java.io.File

fun main() {
    val f = File("input.txt")
    val input = f.readLines()

    val puzzle = Puzzle.DECEMBER_6_B

    println("Solving input for $puzzle:\n${puzzle.solver(input)}")
}

enum class Puzzle(val solver: (List<String>) -> String = { "" }) {
    DECEMBER_1_A(::threeMostCommonNumbersMultiplied),
    DECEMBER_1_B(::threeLeastCommonNumbersMultiplied),

    DECEMBER_2_A(::travelDistance),
    DECEMBER_2_B(::maximizedTravelDistance),

    DECEMBER_3_A(::countSquares),
    DECEMBER_3_B(::countPotentiallyRotatedSquares),

    DECEMBER_4_A(::getTotalNumberOfInstructionsToReconstructBarcodes),
    DECEMBER_4_B(::getTotalNumberOfInstructionsToReconstructLongBarcode),

    DECEMBER_5_A(::sumOfAllPossibleAtMost3PressSequences),
    DECEMBER_5_B(::sumOfAllPossibleValuesWithUnlimitedPressesButLimitedBy4Digits),

    DECEMBER_6_A(::findExactCentreLight),
    DECEMBER_6_B(::findCoordinatesOf2026)
}