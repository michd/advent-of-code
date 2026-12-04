package org.example

private enum class CodeColor(val marker: String) {
    Unknown("?"),
    Red("r"),
    Orange("o"),
    Yellow("y"),
    Green("g"),
    Blue("b"),
    Violet("v");
}

private typealias Code = List<CodeColor>
private typealias Instructions = List<CodeColor>

private fun parseCode(raw: String): Code =
    raw.split("")
        .filter { it != "" }
        .mapNotNull { char ->
            CodeColor.entries.find { it.marker == char }
        }

private fun reconstructBarcode(code: Code): Instructions {
    val distinctColors = code.filter { it != CodeColor.Unknown }.distinct()
    // No known colors: single digit instruction of whichever color.
    // Chosen is guaranteed to be random, chosen by a fair dice roll.
    if (distinctColors.isEmpty()) return listOf(CodeColor.Green)

    val knownSegments = code.mapIndexedNotNull { index, color ->
        if (color == CodeColor.Unknown) null
        else Pair(color, index)
    }

    // Approach: all we need to verify is that all KNOWN segments actually match against the
    // instructions.
    // A known segment (by its index and color) can be checked against a set of instructions of
    // given length n by instr[index % n] matching that color.
    // Here we construct it that way, by tackling on segment at a time.
    // If we encounter an instruction already specified that conflicts with a known segment,
    // we know it's not possible to construct instructions of this length to match the code,
    // se we immediately abandon the attempt by returning null.
    //
    // Not necessary to solve the puzzle, but if we have leftover instructions (not filled in by any
    // known segment that aligns with its position), we fill it in with the first color that appears
    // in the barcode, just so the instructions are valid.
    fun buildInstructionsForLength(n: Int): Instructions? {
        val instr = (0..<n).map { CodeColor.Unknown }.toMutableList()

        knownSegments.forEach { (c, i) ->
            // instruction that aligns to this index already taken and not matching?
            // Then we can't do it at this size.
            if (instr[i % n] != CodeColor.Unknown && instr[i % n] != c) return null

            // If no conflict, add instruction for color
            instr[i % n] = c
        }

        // Replace any remaining unknowns with a color. Doesn't matter which but everything
        // should be populated.
        instr.replaceAll { if (it == CodeColor.Unknown) distinctColors.first() else it }
        return instr
    }

    // The minimum instructions length must at least be as long as the distinct number of colors used,
    // otherwise they can't all appear in it.
    // the worse case scenario is a set of instructions as long as the actual code.
    return (distinctColors.size..code.size).firstNotNullOf { buildInstructionsForLength(it) }
}

fun getTotalNumberOfInstructionsToReconstructBarcodes(input: List<String>): String {
    val codes = input.map(::parseCode)
    val totalLength = codes.fold(0) { acc, code -> acc + reconstructBarcode(code).size }
    return totalLength.toString()
}

fun getTotalNumberOfInstructionsToReconstructLongBarcode(input: List<String>): String {
    val code = parseCode(input.joinToString())
    return reconstructBarcode(code).size.toString()
}