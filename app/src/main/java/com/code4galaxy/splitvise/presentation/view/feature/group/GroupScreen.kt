//package com.code4galaxy.splitvise.presentation.view.feature.group
//
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Add
//import com.code4galaxy.splitvise.R
//import androidx.compose.material.icons.filled.Group
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.res.dimensionResource
//import androidx.compose.ui.res.stringResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import com.code4galaxy.splitvise.data.datamodel.GroupDto
//import com.code4galaxy.splitvise.presentation.util.GroupAvatars
//import com.code4galaxy.splitvise.presentation.view.feature.animation.LottieLoadingOverlay
//import com.code4galaxy.splitvise.presentation.view.state.GroupScreenState
//import com.code4galaxy.splitvise.presentation.view.state.GroupUiState
//import com.code4galaxy.splitvise.presentation.view.theme.PrimaryGreen100
//
//@Composable
//fun GroupScreenContent(
//    state: GroupScreenState,
//    onAddGroupClick: () -> Unit,
//    onDeleteGroupClick: (String) -> Unit,
//    onOpenGroup: (String) -> Unit
//) {
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(MaterialTheme.colorScheme.background)
//    ) {
//        // Only show Create Group Button when there are groups
//        val showButton = when (val groupsState = state.groupsState) {
//            is GroupUiState.Success -> groupsState.groups.isNotEmpty()
//            else -> false
//        }
//
//        if (showButton) {
//            Button(
//                onClick = onAddGroupClick,
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 16.dp, vertical = 12.dp)
//                    .height(55.dp),
//                shape = RoundedCornerShape(14.dp),
//                colors = ButtonDefaults.buttonColors(
//                    containerColor = MaterialTheme.colorScheme.primary,
//                    contentColor = MaterialTheme.colorScheme.onPrimary
//                ),
//                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
//            ) {
//                Icon(
//                    imageVector = Icons.Default.Add,
//                    contentDescription = null,
//                    modifier = Modifier.size(24.dp)
//                )
//                Spacer(modifier = Modifier.width(8.dp))
//                Text(
//                    text = stringResource(R.string.create_new_group),
//                    fontSize = 16.sp,
//                    fontWeight = FontWeight.Bold
//                )
//            }
//        }
//
//
//        // Groups Content
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .weight(1f)
//        ) {
//            when (val groupsState = state.groupsState) {
//                is GroupUiState.Loading -> {
//                    LottieLoadingOverlay(
//                        visible = true,
//                        rawRes = R.raw.group_loader
//                    )
//                }
//                is GroupUiState.Success -> {
//                    if (groupsState.groups.isEmpty()) {
//                        EmptyGroupsState(
//                            onAddGroupClick = onAddGroupClick,
//                            modifier = Modifier.align(Alignment.Center)
//                        )
//                    } else {
//                        LazyColumn(
//                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
//                            verticalArrangement = Arrangement.spacedBy(12.dp)
//                        ) {
//                            items(groupsState.groups) { group ->
//                                GroupItem(
//                                    group = group,
//                                    onDeleteClick = { onDeleteGroupClick(group.groupId) },
//                                    onOpenGroup = { onOpenGroup(group.groupId) }
//                                )
//                            }
//                            item {
//                                Spacer(modifier = Modifier.height(16.dp))
//                            }
//                        }
//                    }
//                }
//                is GroupUiState.Error -> {
//                    ErrorState(
//                        message = groupsState.message,
//                        modifier = Modifier.align(Alignment.Center)
//                    )
//                }
//                is GroupUiState.Idle -> {}
//            }
//        }
//    }
//}
//
//@Composable
//fun EmptyGroupsState(
//    onAddGroupClick: () -> Unit,
//    modifier: Modifier = Modifier
//) {
//    Column(
//        modifier = modifier
//            .fillMaxWidth()
//            .padding(horizontal = 32.dp),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        Box(
//            modifier = Modifier
//                .size(100.dp)
//                .clip(CircleShape)
//                .background(PrimaryGreen100),
//            contentAlignment = Alignment.Center
//        ) {
//            Icon(
//                imageVector = Icons.Default.Group,
//                contentDescription = null,
//                tint = MaterialTheme.colorScheme.primary,
//                modifier = Modifier.size(50.dp)
//            )
//        }
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        Text(
//            text = "No groups yet",
//            fontSize = 24.sp,
//            fontWeight = FontWeight.Bold,
//            color = MaterialTheme.colorScheme.onBackground
//        )
//
//        Spacer(modifier = Modifier.height(8.dp))
//
//        Text(
//            text = "Create your first group and start\nsplitting expenses with friends",
//            fontSize = 14.sp,
//            color = MaterialTheme.colorScheme.onSurfaceVariant,
//            textAlign = TextAlign.Center,
//            lineHeight = 20.sp
//        )
//
//        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_24_dp)))
//
//        Button(
//            onClick = onAddGroupClick,
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(dimensionResource(R.dimen.dimen_55_dp)),
//            shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_14_dp)),
//            colors = ButtonDefaults.buttonColors(
//                containerColor = MaterialTheme.colorScheme.primary,
//                contentColor = MaterialTheme.colorScheme.onPrimary
//            )
//        ) {
//            Icon(
//                imageVector = Icons.Default.Add,
//                contentDescription = null,
//                modifier = Modifier.size(dimensionResource(R.dimen.dimen_20_dp))
//            )
//            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_8_dp)))
//            Text(
//                text = "Create Group",
//                fontSize = 16.sp,
//                fontWeight = FontWeight.Bold
//            )
//        }
//    }
//}
//
//@Composable
//fun ErrorState(
//    message: String,
//    modifier: Modifier = Modifier
//) {
//    Column(
//        modifier = modifier.padding(dimensionResource(R.dimen.dimen_32_dp)),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        Text(
//            text = "⚠️",
//            fontSize = 48.sp
//        )
//        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))
//        Text(
//            text = message,
//            fontSize = 16.sp,
//            color = MaterialTheme.colorScheme.error,
//            textAlign = TextAlign.Center
//        )
//    }
//}
//
//@Composable
//fun GroupItem(
//    group: GroupDto,
//    onDeleteClick: () -> Unit,
//    onOpenGroup: () -> Unit
//) {
//
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .clickable { onOpenGroup() },
//        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.dimen_2_dp)),
//        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
//        shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_12_dp))
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(dimensionResource(R.dimen.dimen_16_dp)),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Row(
//                modifier = Modifier.weight(1f),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Box(
//                    modifier = Modifier
//                        .size(dimensionResource(R.dimen.dimen_50_dp))
//                        .clip(CircleShape)
//                        .background(PrimaryGreen100),
//                    contentAlignment = Alignment.Center
//                ) {
//                    val avatarRes = GroupAvatars
//                        .resIdFor(group.groupImage)
//                    Image(
//                        painter = androidx.compose.ui.res.painterResource(id = avatarRes),
//                        contentDescription = "Group avatar",
//                        modifier = Modifier
//                            .size(dimensionResource(R.dimen.dimen_28_dp)) // inner padding look
//                            .clip(CircleShape)
//                    )
//                }
//
//                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_16_dp)))
//
//                Column {
//                    Text(
//                        text = group.groupName,
//                        fontSize = 18.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = MaterialTheme.colorScheme.onSurface
//                    )
//                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_4_dp)))
//                    Text(
//                        text = "${group.members.size + 1} members",
//                        fontSize = 14.sp,
//                        color = MaterialTheme.colorScheme.primary
//                    )
//                }
//            }
//
//            /*IconButton(
//                onClick = onDeleteClick,
//                modifier = Modifier
//                    .size(40.dp)
//                    .clip(CircleShape)
//                    .background(Color(0xFFFFEBEE))
//            ) {
//                Icon(
//                    imageVector = Icons.Default.Delete,
//                    contentDescription = "Delete",
//                    tint = Color(0xFFE53935),
//                    modifier = Modifier.size(20.dp)
//                )
//            }*/
//        }
//    }
//}
//
//@Preview(name = "Loading State", showBackground = true)
//@Composable
//private fun GroupScreenPreview_Loading() {
//    GroupScreenContent(
//        state = GroupScreenState(
//            groupsState = GroupUiState.Loading
//        ),
//        onAddGroupClick = {},
//        onDeleteGroupClick = {},
//        onOpenGroup = {}
//    )
//}
//
//@Preview(name = "Empty State", showBackground = true)
//@Composable
//private fun GroupScreenPreview_Empty() {
//    GroupScreenContent(
//        state = GroupScreenState(
//            groupsState = GroupUiState.Success(emptyList())
//        ),
//        onAddGroupClick = {},
//        onDeleteGroupClick = {},
//        onOpenGroup = {}
//    )
//}
//
//@Preview(name = "Error State", showBackground = true)
//@Composable
//private fun GroupScreenPreview_Error() {
//    GroupScreenContent(
//        state = GroupScreenState(
//            groupsState = GroupUiState.Error(stringResource(R.string.failed_group))
//        ),
//        onAddGroupClick = {},
//        onDeleteGroupClick = {},
//        onOpenGroup = {}
//    )
//}


package com.code4galaxy.splitvise.presentation.view.feature.group

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import com.code4galaxy.splitvise.R
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.presentation.util.GroupAvatars
import com.code4galaxy.splitvise.presentation.view.feature.animation.LottieLoadingOverlay
import com.code4galaxy.splitvise.presentation.view.state.GroupScreenState
import com.code4galaxy.splitvise.presentation.view.state.GroupUiState
import com.code4galaxy.splitvise.presentation.view.theme.PrimaryGreen100

@Composable
fun GroupScreenContent(
    state: GroupScreenState,
    onAddGroupClick: () -> Unit,
    onDeleteGroupClick: (String) -> Unit,
    onOpenGroup: (String) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Only show Create Group Button when there are groups
        val showButton = when (val groupsState = state.groupsState) {
            is GroupUiState.Success -> groupsState.groups.isNotEmpty()
            else -> false
        }

        if (showButton) {
            Button(
                onClick = onAddGroupClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.create_new_group),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }


        // Groups Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when (val groupsState = state.groupsState) {
                is GroupUiState.Loading -> {
                    LottieLoadingOverlay(
                        visible = true,
                        rawRes = R.raw.group_loader
                    )
                }
                is GroupUiState.Success -> {
                    if (groupsState.groups.isEmpty()) {
                        EmptyGroupsState(
                            onAddGroupClick = onAddGroupClick,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(groupsState.groups) { group ->
                                GroupItem(
                                    group = group,
                                    onDeleteClick = { onDeleteGroupClick(group.groupId) },
                                    onOpenGroup = { onOpenGroup(group.groupId) }
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
                is GroupUiState.Error -> {
                    ErrorState(
                        message = groupsState.message,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is GroupUiState.Idle -> {}
            }
        }
    }
}

@Composable
fun EmptyGroupsState(
    onAddGroupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(PrimaryGreen100),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Group,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(50.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "No groups yet",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Create your first group and start\nsplitting expenses with friends",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_24_dp)))

        Button(
            onClick = onAddGroupClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.dimen_55_dp)),
            shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_14_dp)),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.dimen_20_dp))
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_8_dp)))
            Text(
                text = "Create Group",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.dimen_32_dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "⚠️",
            fontSize = 48.sp
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))
        Text(
            text = message,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun GroupItem(
    group: GroupDto,
    onDeleteClick: () -> Unit,
    onOpenGroup: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenGroup() },
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.dimen_2_dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_12_dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.dimen_16_dp)),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.dimen_50_dp))
                        .clip(CircleShape)
                        .background(PrimaryGreen100),
                    contentAlignment = Alignment.Center
                ) {
                    val avatarRes = GroupAvatars
                        .resIdFor(group.groupImage)
                    Image(
                        painter = androidx.compose.ui.res.painterResource(id = avatarRes),
                        contentDescription = "Group avatar",
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.dimen_28_dp)) // inner padding look
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_16_dp)))

                Column {
                    Text(
                        text = group.groupName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_4_dp)))

                    // Show member count + names, e.g. "2 members (Alice, Bob)"
                    val memberCount = group.members.size + 1 // friends + you
                    val memberNames = group.members.map { it.name }

                    val maxNamesToShow = 3
                    val shownNames = memberNames.take(maxNamesToShow)
                    val hasMore = memberNames.size > shownNames.size

                    val namesPart = if (shownNames.isNotEmpty()) {
                        val base = shownNames.joinToString(", ")
                        if (hasMore) " ($base, ...)" else " ($base)"
                    } else {
                        ""
                    }

                    Text(
                        text = "$memberCount members$namesPart",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            /*IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFEBEE))
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFE53935),
                    modifier = Modifier.size(20.dp)
                )
            }*/
        }
    }
}

@Preview(name = "Loading State", showBackground = true)
@Composable
private fun GroupScreenPreview_Loading() {
    GroupScreenContent(
        state = GroupScreenState(
            groupsState = GroupUiState.Loading
        ),
        onAddGroupClick = {},
        onDeleteGroupClick = {},
        onOpenGroup = {}
    )
}

@Preview(name = "Empty State", showBackground = true)
@Composable
private fun GroupScreenPreview_Empty() {
    GroupScreenContent(
        state = GroupScreenState(
            groupsState = GroupUiState.Success(emptyList())
        ),
        onAddGroupClick = {},
        onDeleteGroupClick = {},
        onOpenGroup = {}
    )
}

@Preview(name = "Error State", showBackground = true)
@Composable
private fun GroupScreenPreview_Error() {
    GroupScreenContent(
        state = GroupScreenState(
            groupsState = GroupUiState.Error(stringResource(R.string.failed_group))
        ),
        onAddGroupClick = {},
        onDeleteGroupClick = {},
        onOpenGroup = {}
    )
}