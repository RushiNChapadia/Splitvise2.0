package com.code4galaxy.splitvise.data.mapper

import com.code4galaxy.splitvise.presentation.viewmodel.Activities
import com.code4galaxy.splitvise.data.datamodel.ActivityDto

fun ActivityDto.toDomain(): Activities {
    return Activities(
        activityId= this.activityId ?: " ",
        type= this.type ?: " ",
        message = this.message ?: " ",
        userId =  this.userId ?: " ",
        groupId = this.groupId ?: " ",
        createdAt = this.createdAt ?: System.currentTimeMillis(),
    )
}

