package com.code4galaxy.splitvise.presentation.view.feature.expense

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.view.feature.animation.LottieLoadingOverlay
import com.code4galaxy.splitvise.presentation.view.theme.OweRed
import com.code4galaxy.splitvise.presentation.view.theme.OwedGreen
import com.code4galaxy.splitvise.presentation.viewmodel.SettlementViewModel
import kotlin.math.abs

@Composable
fun SettleUpScreen(
    onNavigateToPayment: (String, Double, String) -> Unit = { _, _, _ -> },
    settlementViewModel: SettlementViewModel
) {
    val balances by settlementViewModel.balances.collectAsState()
    val userNames by settlementViewModel.userNames.collectAsState()
    val isLoading by settlementViewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        settlementViewModel.loadUserBalances()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 0.dp, horizontal = 24.dp)
    ) {

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LottieLoadingOverlay(
                    visible = true,
                    rawRes = R.raw.money_loader
                )
            }
        } else {
            if (balances.isEmpty()) {
                // Empty state
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.settled_up),
                            contentDescription = stringResource(R.string.all_settled_up)
                        )
                        Spacer(
                            modifier = Modifier.padding(dimensionResource(R.dimen.dimen_16_dp))
                        )
                        Text(
                            text = stringResource(R.string.all_settled_up),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Header summary
                Text(
                    text = stringResource(R.string.settle_up),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                // List of balances
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    balances.forEach { (userId, balance) ->
                        UserBalanceItem(
                            userName = userNames[userId] ?: userId,
                            balance = balance,
                            onPayClick = {
                                onNavigateToPayment(
                                    userId,
                                    balance,
                                    userNames[userId] ?: userId
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UserBalanceItem(
    userName: String,
    balance: Double,
    onPayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val youOwe = balance < 0
    val amountValue = abs(balance)

    val balanceColor = if (youOwe) OweRed else OwedGreen
    val backgroundColor = if (youOwe) OweRed.copy(alpha = 0.1f) else OwedGreen.copy(alpha = 0.1f)

    val relationshipText = if (youOwe) {
        stringResource(R.string.you_owe_user, userName)
    } else {
        stringResource(R.string.user_owes_you, userName)
    }

    val buttonText = if (youOwe) {
        stringResource(R.string.pay)
    } else {
        stringResource(R.string.record_payment)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = relationshipText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "$${"%.2f".format(amountValue)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = balanceColor,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Action button
            OutlinedButton(
                onClick = onPayClick,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = balanceColor
                )
            ) {
                Text(
                    text = buttonText,
                    fontSize = 14.sp
                )
            }
        }
    }
}