package org.example

private sealed interface Operation {
    data class NumberEntry(val number: Int) : Operation // just numbers
    data class Multiply(val multiplier: Int) : Operation // *numbers
    data class Divide(val divisor: Int) : Operation // /numbers
    data class Replace(val find: String, val replace: String) : Operation //number->number
    data object Oct : Operation // oct
    data object Backspace : Operation // bksp

    companion object {
        fun parse(input: String): Operation {
            val raw = input.replace("[", "").replace("]", "")

            return when {
                raw == "bksp" -> Backspace
                raw == "oct" -> Oct
                raw.startsWith("*") -> Multiply(raw.substring(1).toInt(10))
                raw.startsWith("/") -> Divide(raw.substring(1).toInt(10))
                raw.contains("->") -> raw.split("->").let { Replace(it[0], it[1]) }
                else -> NumberEntry(raw.toInt(10))
            }
        }
    }
}

private fun String.operate(op: Operation): String {
    val str = this
    val num = this.toInt(10)

    return when (op) {
        is Operation.NumberEntry -> "${str}${op.number}"
        is Operation.Multiply -> (num * op.multiplier).toString()
        is Operation.Divide -> (num / op.divisor).toString()
        is Operation.Replace -> str.replace(op.find, op.replace)
        Operation.Oct -> num.toString(8)
        Operation.Backspace -> when {
            str.length < 2 -> "0"
            else -> str.substring(0, str.length - 1)
        }
    }
}

private fun String.operateLimitedTo4Digits(op: Operation): String =
    operate(op).let {
        if (it.length > 4) this else it
    }

private fun findAllOutputsWithOneButtonPress(
    startValues: Set<String>,
    buttons: Set<Operation>,
    limitDigits: Boolean = false
): Set<String> {
    val outputSet = mutableSetOf<String>()

    startValues.forEach { start ->
        buttons.forEach { op ->
            outputSet.add(
                if (limitDigits) start.operateLimitedTo4Digits(op)
                else start.operate(op)
            )
        }
    }

    return outputSet
}

private fun findAllOutputsWithMaxNButtonPresses(
    maxPresses: Int = Int.MAX_VALUE,
    buttons: Set<Operation>,
    limitDigits: Boolean = false
): Set<Int> {
    val sets = mutableListOf(setOf("0"))

    // Combine into a single set (which removes all duplicate values)
    // and convert the outputs to numbers along the way
    fun produceResult(): Set<Int> = sets.fold(initial = emptySet()) { acc, stringSet ->
        acc + stringSet.map { it.toInt() }
    }

    (1..maxPresses).forEach {
        val startSet = sets[it - 1]
        val newSet = findAllOutputsWithOneButtonPress(
            startValues = sets[it - 1],
            buttons = buttons,
            limitDigits = limitDigits
        )

        // No changes for any of initial screens after button presses ->
        // we hit the limit of the display; return now.
        if (startSet == newSet) return produceResult()

        // otherwise continue
        sets.add(newSet)
    }

    return produceResult()
}

fun sumOfAllPossibleAtMost3PressSequences(input: List<String>): String {
    val buttons = input[0].split(" ").map(Operation::parse).toSet()
    return findAllOutputsWithMaxNButtonPresses(maxPresses = 3, buttons = buttons).sum().toString()
}

// I know, it rolls right of the tongue doesn't it
fun sumOfAllPossibleValuesWithUnlimitedPressesButLimitedBy4Digits(input: List<String>): String {
    val buttons = input[0].split(" ").map(Operation::parse).toSet()
    return findAllOutputsWithMaxNButtonPresses(
        buttons = buttons,
        limitDigits = true,
    ).sum().toString()
}