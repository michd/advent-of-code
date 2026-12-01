package org.example

private enum class SortMethod {
    MOST_COMMON,
    LEAST_COMMON,
}

private fun threeNumbersMultiplied(
    input: List<String>,
    sortMethod: SortMethod
): String = input.map { it.toLong() }
    .groupBy { it }
    .asSequence()
    .map { (k, items) -> Pair(k, items.size) }
    .run {
        val sortLambda: (Pair<Long, Int>) -> Int = { (k, count) -> count }
        when (sortMethod) {
            SortMethod.MOST_COMMON -> sortedByDescending(sortLambda)
            SortMethod.LEAST_COMMON -> sortedBy(sortLambda)
        }
    }
    .take(3)
    .map { (k, _) -> k }
    .fold(1L) { acc, item -> acc * item }
    .toString()

fun threeMostCommonNumbersMultiplied(input: List<String>): String =
    threeNumbersMultiplied(input, SortMethod.MOST_COMMON)

fun threeLeastCommonNumbersMultiplied(input: List<String>): String =
    threeNumbersMultiplied(input, SortMethod.LEAST_COMMON)

