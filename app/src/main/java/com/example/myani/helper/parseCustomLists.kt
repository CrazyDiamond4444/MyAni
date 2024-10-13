package com.example.myani.helper


data class NameBooleanPair(val name: String?, val value: Boolean?)

fun parseCustomList(input: Any?) : NameBooleanPair? {

    val s = input.toString()

    val lastEqualIndex = s.lastIndexOf('=')
    if (lastEqualIndex == -1 || lastEqualIndex == s.length - 1) {
        return null // Invalid input, no '=' found or '=' is the last character
    }

    val name = if (s.first() == '{' || s.first() == '[') {
          s.substring(1, lastEqualIndex).trim()
    } else {
        s.substring(0, lastEqualIndex).trim()
    }
    val boolean = s.substring(lastEqualIndex + 1).trim().lowercase().toBooleanStrictOrNull()

    return NameBooleanPair(name, boolean)
}

fun parseMultiplePairs(input: Any?): List<NameBooleanPair> {
    return input?.toString()?.split(",")?.map { it.trim() }?.mapNotNull { parseCustomList(it) }
        ?: emptyList()
}