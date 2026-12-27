package com.burpdroid.feature.matchreplace

data class MatchReplaceRule(
    val id: String,
    val name: String,
    val find: String,
    val replace: String,
    val isRegex: Boolean = false,
    val direction: Direction = Direction.REQUEST,
    val enabled: Boolean = true
) {
    enum class Direction { REQUEST, RESPONSE, BOTH }
}
