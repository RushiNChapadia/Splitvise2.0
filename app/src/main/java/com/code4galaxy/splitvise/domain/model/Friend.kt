package com.code4galaxy.splitvise.domain.model

data class Friend(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val imageUrl: String = "",
    val statusText: String = "settled up",
    val amount: Double = 0.00,
    val statusColor: String= "#030303", // replace this with some enum as status and based on that status handle the color everywhere and make sure to use serialization
    val userId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    var userRef: String = ""
)