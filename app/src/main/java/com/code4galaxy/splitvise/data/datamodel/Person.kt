package com.code4galaxy.splitvise.data.datamodel

data class Person(
    val name: String,
    val isSelected: Boolean = false,
    val isPaid: Boolean = false
)