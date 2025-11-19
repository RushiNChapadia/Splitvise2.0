package com.code4galaxy.splitvise.presentation.util

import com.code4galaxy.splitvise.R

object GroupAvatars {
    val ALL = listOf(
        "avatarg_1",
        "avatarg_2",
        "avatarg_3",
        "avatarg_4",
        "avatarg_5"
    )

    const val DEFAULT = "ic_group_default" // put a generic default in drawable (optional)
    fun randomName(): String = ALL.random()
    fun resIdFor(name: String): Int = when (name) {
        "avatarg_1" -> R.drawable.avatarg_1
        "avatarg_2" -> R.drawable.avatarg_2
        "avatarg_3" -> R.drawable.avatarg_3
        "avatarg_4" -> R.drawable.avatarg_4
        "avatarg_5" -> R.drawable.avatarg_5
        // fallback (make sure you have this in drawable, e.g. a generic group icon)
        else -> R.drawable.avatar_3
    }
}