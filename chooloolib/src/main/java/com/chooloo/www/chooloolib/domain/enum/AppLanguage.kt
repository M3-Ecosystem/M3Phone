package com.chooloo.www.chooloolib.domain.enum

enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    FRENCH("fr"),
    ENGLISH("en"),
    ;

    companion object {
        /** Language tags as the system lists them, such as "fr-FR" or "en". */
        fun fromTags(tags: String) = when (tags.substringBefore(',').substringBefore('-')) {
            "fr" -> FRENCH
            "en" -> ENGLISH
            else -> SYSTEM
        }
    }
}
