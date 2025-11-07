package com.code4galaxy.splitvise.domain




data class Expense(
    val expenseId: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val paidBy: String = "",
    val splitAmong: List<String> = emptyList(),
    val date: Long = System.currentTimeMillis(),
    val notes: String = "",
    val groupId: String = "",
    val shares: List<ParticipantShare> = emptyList()
)

data class ParticipantShare(
    val userId: String = "",
    val amountOwed: Double = 0.0,
    val status: String = "PENDING"
)

//
//data class Expense(
//    val id: String = "",
//    val title: String,
//    val description: String,
//    val paidBy: String,
//    val amount: Double,
//    val category: ExpenseCategory = ExpenseCategory.FLIGHT,
//    val createdAt: Long = System.currentTimeMillis()
//)
//
//enum class ExpenseCategory {
//    FLIGHT, FOOD, SHOPPING, MOVIE
//}
//
//val sampleExpenses = listOf(
//    Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", "104.90", amount = 20.0, ExpenseCategory.FOOD),
//    /*Expense("Supermarket Haul", "everyone", "Jane", "97.75", ExpenseCategory.SHOPPING),
//    Expense("Movie Night", "you and Sam", "You", "40.00", ExpenseCategory.MOVIE),
//    Expense("Flight Tickets", "you and Sam", "You", "2350.0", ExpenseCategory.FLIGHT),
//    Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", "104.90", ExpenseCategory.FOOD),
//    Expense("Supermarket Haul", "everyone", "Jane", "97.75", ExpenseCategory.SHOPPING),
//    Expense("Movie Night", "you and Sam", "You", "40.00", ExpenseCategory.MOVIE),
//    Expense("Flight Tickets", "you and Sam", "You", "2350.0", ExpenseCategory.FLIGHT),
//    Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", "104.90", ExpenseCategory.FOOD),
//    Expense("Supermarket Haul", "everyone", "Jane", "97.75", ExpenseCategory.SHOPPING),
//    Expense("Movie Night", "you and Sam", "You", "40.00", ExpenseCategory.MOVIE),
//    Expense("Flight Tickets", "you and Sam", "You", "2350.0", ExpenseCategory.FLIGHT),
//    Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", "104.90", ExpenseCategory.FOOD),
//    Expense("Supermarket Haul", "everyone", "Jane", "97.75", ExpenseCategory.SHOPPING),
//    Expense("Movie Night", "you and Sam", "You", "40.00", ExpenseCategory.MOVIE),
//    Expense("Flight Tickets", "you and Sam", "You", "2350.0", ExpenseCategory.FLIGHT),
//    Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", "104.90", ExpenseCategory.FOOD),
//    Expense("Supermarket Haul", "everyone", "Jane", "97.75", ExpenseCategory.SHOPPING),
//    Expense("Movie Night", "you and Sam", "You", "40.00", ExpenseCategory.MOVIE)*/
//)
