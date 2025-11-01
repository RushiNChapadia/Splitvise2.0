package com.code4galaxy.splitvise.model.datamodel



data class Expense(
    val title: String,
    val description: String,
    val paidBy: String,
    val amount: Double,
    val category: ExpenseCategory
)
enum class ExpenseCategory {
    FLIGHT, FOOD, SHOPPING, MOVIE
}

val sampleExpenses = listOf(
    Expense("Flight Tickets", "you and Sam", "You", 2350.0, ExpenseCategory.FLIGHT),
    Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", 104.90, ExpenseCategory.FOOD),
    Expense("Supermarket Haul", "everyone", "Jane", 97.75, ExpenseCategory.SHOPPING),
    Expense("Movie Night", "you and Sam", "You", 40.00, ExpenseCategory.MOVIE),
    Expense("Flight Tickets", "you and Sam", "You", 2350.0, ExpenseCategory.FLIGHT),
    Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", 104.90, ExpenseCategory.FOOD),
    Expense("Supermarket Haul", "everyone", "Jane", 97.75, ExpenseCategory.SHOPPING),
    Expense("Movie Night", "you and Sam", "You", 40.00, ExpenseCategory.MOVIE),
    Expense("Flight Tickets", "you and Sam", "You", 2350.0, ExpenseCategory.FLIGHT),
    Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", 104.90, ExpenseCategory.FOOD),
    Expense("Supermarket Haul", "everyone", "Jane", 97.75, ExpenseCategory.SHOPPING),
    Expense("Movie Night", "you and Sam", "You", 40.00, ExpenseCategory.MOVIE),
    Expense("Flight Tickets", "you and Sam", "You", 2350.0, ExpenseCategory.FLIGHT),
    Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", 104.90, ExpenseCategory.FOOD),
    Expense("Supermarket Haul", "everyone", "Jane", 97.75, ExpenseCategory.SHOPPING),
    Expense("Movie Night", "you and Sam", "You", 40.00, ExpenseCategory.MOVIE),
    Expense("Flight Tickets", "you and Sam", "You", 2350.0, ExpenseCategory.FLIGHT),
    Expense("Dinner at Eatly", "you, Sam, and Jane", "Sam", 104.90, ExpenseCategory.FOOD),
    Expense("Supermarket Haul", "everyone", "Jane", 97.75, ExpenseCategory.SHOPPING),
    Expense("Movie Night", "you and Sam", "You", 40.00, ExpenseCategory.MOVIE)
)
