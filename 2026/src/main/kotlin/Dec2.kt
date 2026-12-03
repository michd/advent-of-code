package org.example

val WAYPOINTS = listOf("r", "o", "y", "g", "b", "v")

fun List<String>.distanceBetween(current: String, target: String): Int {
    val curIndex = indexOf(current)
    val targetIndex = indexOf(target)

    return when {
        curIndex == targetIndex -> size
        curIndex < targetIndex -> targetIndex - curIndex
        else -> targetIndex - curIndex + size
    }
}

private fun calcTravelDistance(program: List<String>): Int =
    program.fold(Pair<Int, String?>(0, WAYPOINTS.first())) { (acc, lastStep), step: String ->
        Pair(
            acc + (lastStep?.let { WAYPOINTS.distanceBetween(it, step) } ?: 0),
            step
        )
    }.first

fun travelDistance(input: List<String>): String {
    val program = input[0].split("").filter { it != "" }
    return calcTravelDistance(program).toString()
}

fun maximizedTravelDistance(input: List<String>): String {
    val program = input[0].split("").filter { it != "" }

    val rearrangedWaypoints = WAYPOINTS.drop(1) + listOf(WAYPOINTS.first())
    val maximizedProgram = program.groupBy { it }
        .map { it.toPair() }
        .sortedByDescending { (k, _) -> rearrangedWaypoints.indexOf(k) }
        .flatMap { (_, values) -> values }

    return calcTravelDistance(maximizedProgram).toString()
}