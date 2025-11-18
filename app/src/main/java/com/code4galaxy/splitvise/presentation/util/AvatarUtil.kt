package com.code4galaxy.splitvise.presentation.util

import android.content.Context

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
