package com.code4galaxy.splitvise.presentation.view.feature.expense

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.datamodel.Person
import com.code4galaxy.splitvise.presentation.view.intent.ExpenseIntent
import com.code4galaxy.splitvise.presentation.view.navigation.MainScreen
import com.code4galaxy.splitvise.presentation.view.state.ExpenseUiEvent
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseInputUiModel
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseViewModel

//data class DropdownItem(
//    val name: String
//)

//one to track the expanded state of the dropdown and
// another to store the selected item.

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    groupId: String,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: ExpenseViewModel = hiltViewModel()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ExpenseUiEvent.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is ExpenseUiEvent.ExpenseAdded -> {
                    onSaved()
                }
            }
        }
    }


    var expenseTitle: MutableState<String> = remember { mutableStateOf("") }
    var amount: MutableState<String> = remember { mutableStateOf("") }
    var paidBy: MutableState<String> = remember { mutableStateOf("You") }
    var people: MutableState<List<Person>> = remember {
        mutableStateOf(
            listOf(
                Person("You", true),
                Person("Alex", true),
                Person("Sarah", false),
                Person("David", false)
            )
        )
    }

    var expandedDropDown = remember { mutableStateOf(false) }
    val selectedItem = remember { mutableStateOf(Person("You", isPaid = true)) }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        val (closeIconId, titleId, spacer1, expenseTitleId, textFieldId,
            amountTitleId, amountId, paidTitleId, paidById,
            splitAmongId, selectAllBtnId,
            person1, person2, person3, person4,
            saveExpenseBtnId) = createRefs()

        // Close Icon
        Icon(
            painter = painterResource(id = R.drawable.baseline_close_24),
            contentDescription = "Close Icon",
            tint = Color.Black,
            modifier = Modifier
                .size(32.dp)
                .constrainAs(closeIconId) {
                    top.linkTo(parent.top, margin = 20.dp)
                    start.linkTo(parent.start)
                }
                .clickable {
                    onSaved()
                },

            )

        // Add New Expense Title
        Text(
            "Add New Expense",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .constrainAs(titleId) {
                    top.linkTo(parent.top, margin = 20.dp)
                    start.linkTo(closeIconId.end)
                    end.linkTo(parent.end)
                },
        )

        Spacer(
            modifier = Modifier
                .height(40.dp)
                .constrainAs(spacer1) {
                    top.linkTo(titleId.bottom)
                }
        )

        // Expense Title
        Text(
            "Expense Title",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .constrainAs(expenseTitleId) {
                    top.linkTo(spacer1.bottom)
                    start.linkTo(closeIconId.end, margin = (-20).dp)
                },
        )

        // Expense Title Placeholder
        OutlinedTextField(
            value = expenseTitle.value,
            onValueChange = { it -> expenseTitle.value = it },
            minLines = 1,
            placeholder = {
                Text(
                    "eg: Dinner with friends",
                    color = Color(0xFF2E7D32)
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.outline_receipt_long_24),
                    contentDescription = "Close Icon",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.padding(4.dp)
                )
            },
            modifier = Modifier
                .constrainAs(textFieldId) {
                    top.linkTo(expenseTitleId.bottom, margin = 10.dp)
                    start.linkTo(parent.start, margin = 8.dp)
                    end.linkTo(parent.end, margin = 8.dp)
                }
                .fillMaxWidth(.95f),
            shape = RoundedCornerShape(50.dp, 50.dp, 50.dp, 50.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0x85DFFFD6),
                unfocusedContainerColor = Color(0x99DFFFD6),
                focusedBorderColor = Color(0xFF4CAF50),
                unfocusedBorderColor = Color(0xFF81C784),
                cursorColor = Color(0xFF388E3C)
            )
        )

        // Amount Title
        Text(
            "Amount",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .constrainAs(amountTitleId) {
                    top.linkTo(textFieldId.bottom, margin = 20.dp)
                    start.linkTo(closeIconId.end, margin = (-20).dp)
                },
        )

        // Amount Placeholder
        OutlinedTextField(
            value = amount.value,
            onValueChange = { it -> amount.value = it },
            minLines = 1,
            placeholder = {
                Text(
                    "0.00",
                    color = Color(0xFF2E7D32)
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.outline_attach_money_24),
                    contentDescription = "Expense Amount",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.padding(4.dp)
                )
            },
            modifier = Modifier
                .constrainAs(amountId) {
                    top.linkTo(amountTitleId.bottom, margin = 10.dp)
                    start.linkTo(parent.start, margin = 8.dp)
                }
                .width(160.dp),
            shape = RoundedCornerShape(50.dp, 50.dp, 50.dp, 50.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0x85DFFFD6),
                unfocusedContainerColor = Color(0x99DFFFD6),
                focusedBorderColor = Color(0xFF4CAF50),
                unfocusedBorderColor = Color(0xFF81C784),
                cursorColor = Color(0xFF388E3C)
            )
        )

        // PaidBy Title
        Text(
            "Paid By",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .constrainAs(paidTitleId) {
                    top.linkTo(textFieldId.bottom, margin = 20.dp)
                    start.linkTo(amountId.end, margin = 5.dp)
                },
        )


        ExposedDropdownMenuBox(
            modifier = Modifier
                .padding(10.dp)
                .width(160.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(Color(0xFF2E7D32))
                .constrainAs(paidById) {
                    top.linkTo(paidTitleId.bottom)
                    start.linkTo(amountId.end)
                },
            expanded = expandedDropDown.value,
            onExpandedChange = {
                expandedDropDown.value = !expandedDropDown.value
            },

        ) {

            TextField(
                modifier = Modifier
                    .menuAnchor()
                    .background(Color(0xFF00E676), shape = RoundedCornerShape(50.dp)),
                value = selectedItem.value.name,
                onValueChange = {},
                readOnly = true,
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropDown.value)
                },
                colors = ExposedDropdownMenuDefaults.textFieldColors(
                    focusedContainerColor = Color(0xFF00E676),
                    unfocusedContainerColor = Color(0xFF00E676),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color.White
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
            )



            ExposedDropdownMenu(
                expanded = expandedDropDown.value,
                onDismissRequest = {
                    expandedDropDown.value = false
                }
            ) {
                people.value.forEachIndexed { index, item ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    item.name,
                                    color = if (item == selectedItem.value) Color(0xFF2E7D32) else Color.Black
                                )
                            }
                        },
                        onClick = {
                            selectedItem.value = item
                            expandedDropDown.value = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                        modifier = Modifier.background(
                            if (item == selectedItem.value) Color(0xFFDFFFD6) else Color.White
                        )
                    )

                }
            }
        }


        // Split Amount Title
        Text(
            "Split among",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .constrainAs(splitAmongId) {
                    top.linkTo(amountId.bottom, margin = 20.dp)
                    start.linkTo(closeIconId.end, margin = (-20).dp)
                },
        )

        // Select All
        Text(
            "Select All",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .constrainAs(selectAllBtnId) {
                    top.linkTo(amountId.bottom, margin = 23.dp)
                    end.linkTo(parent.end, margin = 5.dp)
                }
                .clickable {
                    people.value = people.value.map { it.copy(isSelected = true) }
                },
            color = Color(0xFF00E676)
        )

        // Person 1
        PersonAvatar(
            person = people.value[0],
            onClick = {
                people.value = people.value.mapIndexed { index, p ->
                    if (index == 0) p.copy(isSelected = !p.isSelected) else p
                }
            },
            modifier = Modifier.constrainAs(person1) {
                top.linkTo(splitAmongId.bottom, margin = 16.dp)
                start.linkTo(parent.start)
            }
        )

        // Person 2
        PersonAvatar(
            person = people.value[1],
            onClick = {
                people.value = people.value.mapIndexed { index, p ->
                    if (index == 1) p.copy(isSelected = !p.isSelected) else p
                }
            },
            modifier = Modifier.constrainAs(person2) {
                top.linkTo(person1.top)
                start.linkTo(person1.end, margin = 16.dp)
            }
        )

        // Person 3
        PersonAvatar(
            person = people.value[2],
            onClick = {
                people.value = people.value.mapIndexed { index, p ->
                    if (index == 2) p.copy(isSelected = !p.isSelected) else p
                }
            },
            modifier = Modifier.constrainAs(person3) {
                top.linkTo(person1.top)
                start.linkTo(person2.end, margin = 16.dp)
            }
        )

        // Person 4
        PersonAvatar(
            person = people.value[3],
            onClick = {
                people.value = people.value.mapIndexed { index, p ->
                    if (index == 3) p.copy(isSelected = !p.isSelected) else p
                }
            },
            modifier = Modifier.constrainAs(person4) {
                top.linkTo(person1.top)
                start.linkTo(person3.end, margin = 16.dp)
            }
        )

        // Save Expense Button
        Button(
            onClick = {
                val selectedPeople = people.value.filter { it.isSelected }.map { it.name }

                if (selectedPeople.isEmpty() || expenseTitle.value.isBlank() || amount.value.isBlank()) {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val totalAmount = amount.value.toDoubleOrNull()
                if (totalAmount == null || totalAmount <= 0) {
                    Toast.makeText(context, "Enter a valid amount", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val input = ExpenseInputUiModel(
                    title = expenseTitle.value,
                    amount = totalAmount,
                    paidBy = selectedItem.value.name,
                    selectedPeople = selectedPeople,
                    groupId = groupId
                )

                // Send user intent to ViewModel
                viewModel.submitIntent(ExpenseIntent.AddExpense(input))


            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .constrainAs(saveExpenseBtnId) {
                    bottom.linkTo(parent.bottom, margin = 35.dp)
                },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00E676),
                contentColor = Color.Black
            ),
        ) {
            Text("Save Expense", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PersonAvatar(
    person: Person,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ConstraintLayout(
        modifier = modifier
            .width(70.dp)
            .clickable(onClick = onClick)
    ) {
        val (avatarBox, checkIcon, nameText) = createRefs()

        // Circle border if selected
        ConstraintLayout(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(
                    if (person.isSelected) Color(0xFFE8F5E9)
                    else Color(0xFFE0E0E0)
                )
                .border(
                    width = 2.dp,
                    color = if (person.isSelected) Color(0xFF00E676) else Color.Transparent,
                    shape = CircleShape
                )
                .constrainAs(avatarBox) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        ) {
            val (initial) = createRefs()
            // UserIcon If Selected
            Icon(
                painter = painterResource(id = R.drawable.outline_person_24),
                contentDescription = "Close Icon",
                tint = if (person.isSelected) Color(0xFF2E7D32) else Color.Gray,
                modifier = Modifier
                    .size(38.dp)
                    .constrainAs(initial) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    }
            )
        }

        // Check icon visible only when selected/clicked
        if (person.isSelected) {
            ConstraintLayout(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF00E676))
                    .constrainAs(checkIcon) {
                        bottom.linkTo(avatarBox.bottom, margin = (-2).dp)
                        end.linkTo(avatarBox.end, margin = (-2).dp)
                    }
            ) {
                val (check) = createRefs()
                Icon(
                    painter = painterResource(id = R.drawable.outline_check_small_24),
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier
                        .size(16.dp)
                        .constrainAs(check) {
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }
                )
            }
        }

        // Name
        Text(
            text = person.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.constrainAs(nameText) {
                top.linkTo(avatarBox.bottom, margin = 8.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )
    }
}

//@Preview
//@Composable
//private fun AddExpenseScreenPrev() {
//    val navController = NavHostController(LocalContext.current)
//    AddExpenseScreen(
//        groupId = "1",
//        onSaved = {}
//    )
//}