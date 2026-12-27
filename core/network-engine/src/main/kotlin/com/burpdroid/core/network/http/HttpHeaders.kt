package com.burpdroid.core.network.http

class HttpHeaders private constructor(
    private val entries: MutableList<Pair<String, String>>
) {
    fun add(name: String, value: String) {
        entries.add(name to value)
    }

    fun set(name: String, value: String) {
        entries.removeAll { it.first.equals(name, ignoreCase = true) }
        entries.add(name to value)
    }

    fun get(name: String): String? =
        entries.firstOrNull { it.first.equals(name, ignoreCase = true) }?.second

    fun getAll(name: String): List<String> =
        entries.filter { it.first.equals(name, ignoreCase = true) }.map { it.second }

    fun remove(name: String) {
        entries.removeAll { it.first.equals(name, ignoreCase = true) }
    }

    fun contains(name: String): Boolean =
        entries.any { it.first.equals(name, ignoreCase = true) }

    fun all(): List<Pair<String, String>> = entries.toList()

    fun isEmpty(): Boolean = entries.isEmpty()

    fun copy(): HttpHeaders = HttpHeaders(entries.toMutableList())

    companion object {
        fun empty(): HttpHeaders = HttpHeaders(mutableListOf())
        fun of(vararg pairs: Pair<String, String>): HttpHeaders =
            HttpHeaders(pairs.toMutableList())
        fun from(entries: List<Pair<String, String>>): HttpHeaders =
            HttpHeaders(entries.toMutableList())
    }
}
