package com.code4galaxy.splitvise.presentation.view.feature.groupdetailsscreen.PieChart

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.model.Expense

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupBalanceSheet(
    onDismiss: () -> Unit,
    expenses: List<Expense>,
    members: List<UserDto>,
) {
    val memberById = remember(members) { members.associateBy { it.userId } }


    val (owes, owed) = remember(expenses) {
        val net = mutableMapOf<String, Double>()
        expenses.forEach { e ->
            e.shares.forEach { s ->
                val amt = s.amountOwed ?: 0.0
                net[s.userId] = (net[s.userId] ?: 0.0) + amt
            }
        }
        val owesMap = net.filterValues { it > 0 }.mapValues { it.value }               // owes as +ve
        val owedMap = net.filterValues { it < 0 }.mapValues { -it.value }              // owed as +ve magnitudes
        owesMap to owedMap
    }

    var tab by remember { mutableStateOf(0) } // 0 = Is Owed, 1 = Owes

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.chart_group_balances),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))

            // tabs
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.is_owed)) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.owes)) })
            }
            Spacer(Modifier.height(12.dp))

            val data = if (tab == 0) owed else owes
            if (data.isEmpty()) {
                Text(
                    text = if (tab == 0) stringResource(R.string.no_one_is_owed)
                    else stringResource(R.string.no_one_owes),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
            } else {
                // build slices
                val colors = defaultSliceColors()
                val slices = data.entries.mapIndexed { idx, e ->
                    PieSlice(
                        label = memberById[e.key]?.name.orEmpty().ifBlank { "User" },
                        value = e.value,
                        color = colors[idx % colors.size]
                    )
                }

                PieChart(
                    slices = slices,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .padding(horizontal = 8.dp)
                )

                Spacer(Modifier.height(12.dp))

                // legend
                slices.forEach {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Box(
                            Modifier
                                .size(12.dp)
                                .background(it.color, shape = CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${it.label}  —  ${"%.2f".format(it.value)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
