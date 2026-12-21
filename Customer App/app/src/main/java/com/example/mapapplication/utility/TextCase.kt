package com.example.mapapplication.utility

import java.util.Locale

/** A letter at the start of the text or right after a space, bracket or hyphen. */
private val WordStart = Regex("""(^|[\s(\-/])(\p{L})""")

/**
 * Title case for names shown in the UI (restaurants, dishes, categories):
 * every word starts with a capital, the rest small.
 * "chicken BIRYANI (half)" -> "Chicken Biryani (Half)". Null or blank gives "".
 */
fun String?.toTitleCase(): String {
    val text = this?.trim().orEmpty()
    if (text.isEmpty()) return ""
    return WordStart.replace(text.lowercase(Locale.ROOT)) { match ->
        match.groupValues[1] + match.groupValues[2].uppercase(Locale.ROOT)
    }
}

/**
 * Sentence case for longer text such as descriptions: first letter capital, the rest small.
 * "served with RAITA" -> "Served with raita". Null or blank gives "".
 */
fun String?.toSentenceCase(): String {
    val text = this?.trim().orEmpty()
    if (text.isEmpty()) return ""
    return text.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
}
