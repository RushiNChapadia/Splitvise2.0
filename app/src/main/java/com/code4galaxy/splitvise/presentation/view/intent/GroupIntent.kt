package com.code4galaxy.splitvise.presentation.view.intent

import com.code4galaxy.splitvise.data.datamodel.GroupDto

sealed class GroupIntent {
    data class LoadGroups(val userId: String) : GroupIntent()
    data class AddGroup(val groupDto: GroupDto) : GroupIntent()
    data class DeleteGroup(val groupId: String) : GroupIntent()
    data class GetGroupById(val groupId: String) : GroupIntent()
    data object ShowAddDialog : GroupIntent()
    data object HideAddDialog : GroupIntent()
}