package com.code4galaxy.splitvise.presentation.util

import android.content.Context
import androidx.annotation.DrawableRes

object AvatarUtil {

    private const val MAX_AVATAR = 20

    fun generateRandomAvatar(): String {
        val number = (1..MAX_AVATAR).random()
        return "avatar_$number"
    }

    fun getAvatarResId(avatarName: String, context: Context): Int {
        return context.resources.getIdentifier(
            avatarName,        // e.g. "avatar_7"
            "drawable",
            context.packageName
        )
    }
}

@DrawableRes
fun drawableIdByName(context: Context, name: String?): Int {
    if (name.isNullOrBlank()) return 0
    return context.resources.getIdentifier(name, "drawable", context.packageName)
}