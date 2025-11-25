package com.code4galaxy.splitvise.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ParticipantShare(
    val userId: String = "",
    val amountOwed: Double? = null
) : Parcelable