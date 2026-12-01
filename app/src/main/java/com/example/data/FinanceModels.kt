package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.CatBonus
import com.example.ui.theme.CatDining
import com.example.ui.theme.CatFamily
import com.example.ui.theme.CatFixedDeposit
import com.example.ui.theme.CatGold
import com.example.ui.theme.CatGroceries
import com.example.ui.theme.CatHealth
import com.example.ui.theme.CatMutualFunds
import com.example.ui.theme.CatOtherExpense
import com.example.ui.theme.CatOtherInvest
import com.example.ui.theme.CatRentHome
import com.example.ui.theme.CatSalary
import com.example.ui.theme.CatShopping
import com.example.ui.theme.CatSideIncome
import com.example.ui.theme.CatStocks
import com.example.ui.theme.CatTransport
import com.example.ui.theme.CatUtilities
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class TransactionType(val label: String) {
    EXPENSE("Expense"),
    SALARY("Salary"),
    INVESTMENT("Investment")
}

enum class ExpenseCategory(
    val displayName: String,
    val type: TransactionType,
    val color: Color,
    val icon: ImageVector,
    val suggestions: List<String>
) {
    // Household Expense Categories
    GROCERIES(
        displayName = "Groceries",
        type = TransactionType.EXPENSE,
        color = CatGroceries,
        icon = Icons.Rounded.ShoppingCart,
        suggestions = listOf("Supermarket", "Vegetables & Fruit", "Milk & Dairy", "Pantry Staples")
    ),
    RENT_HOME(
        displayName = "Rent & Home",
        type = TransactionType.EXPENSE,
        color = CatRentHome,
        icon = Icons.Rounded.Home,
        suggestions = listOf("Monthly Rent", "Home Maintenance", "Cleaning Supplies")
    ),
    UTILITIES(
        displayName = "Utilities & Bills",
        type = TransactionType.EXPENSE,
        color = CatUtilities,
        icon = Icons.Rounded.Bolt,
        suggestions = listOf("Electricity Bill", "Water Bill", "Internet & Wi-Fi", "Gas Cylinder")
    ),
    DINING(
        displayName = "Food & Dining",
        type = TransactionType.EXPENSE,
        color = CatDining,
        icon = Icons.Rounded.Restaurant,
        suggestions = listOf("Family Dinner", "Coffee & Snacks", "Takeout")
    ),
    TRANSPORT(
        displayName = "Transport",
        type = TransactionType.EXPENSE,
        color = CatTransport,
        icon = Icons.Rounded.DirectionsCar,
        suggestions = listOf("Fuel", "Cab / Ride", "Metro / Transit", "Car Service")
    ),
    HEALTH(
        displayName = "Health & Care",
        type = TransactionType.EXPENSE,
        color = CatHealth,
        icon = Icons.Rounded.MedicalServices,
        suggestions = listOf("Pharmacy", "Doctor Visit", "Health Checkup")
    ),
    SHOPPING(
        displayName = "Shopping",
        type = TransactionType.EXPENSE,
        color = CatShopping,
        icon = Icons.Rounded.ShoppingBag,
        suggestions = listOf("Clothing", "Home Appliances", "Electronics")
    ),
    FAMILY(
        displayName = "Family & Kids",
        type = TransactionType.EXPENSE,
        color = CatFamily,
        icon = Icons.Rounded.FamilyRestroom,
        suggestions = listOf("School Fees", "Parents Care", "Gifts")
    ),
    OTHER_EXPENSE(
        displayName = "Other Expense",
        type = TransactionType.EXPENSE,
        color = CatOtherExpense,
        icon = Icons.Rounded.ReceiptLong,
        suggestions = listOf("Subscriptions", "Laundry", "Misc Expense")
    ),

    // Salary & Income Categories
    MONTHLY_SALARY(
        displayName = "Monthly Salary",
        type = TransactionType.SALARY,
        color = CatSalary,
        icon = Icons.Rounded.AccountBalanceWallet,
        suggestions = listOf("Monthly Salary", "Paycheck")
    ),
    BONUS(
        displayName = "Bonus & Extra",
        type = TransactionType.SALARY,
        color = CatBonus,
        icon = Icons.Rounded.Stars,
        suggestions = listOf("Performance Bonus", "Reimbursement", "Incentive")
    ),
    SIDE_INCOME(
        displayName = "Other Income",
        type = TransactionType.SALARY,
        color = CatSideIncome,
        icon = Icons.Rounded.Payments,
        suggestions = listOf("Freelance", "Dividends", "Rental Income")
    ),

    // Investment Categories
    MUTUAL_FUNDS(
        displayName = "Mutual Funds / SIP",
        type = TransactionType.INVESTMENT,
        color = CatMutualFunds,
        icon = Icons.Rounded.TrendingUp,
        suggestions = listOf("Monthly SIP", "Index Fund", "Equity Mutual Fund")
    ),
    STOCKS(
        displayName = "Stocks & ETFs",
        type = TransactionType.INVESTMENT,
        color = CatStocks,
        icon = Icons.Rounded.ShowChart,
        suggestions = listOf("Bluechip Stocks", "ETF Contribution", "Brokerage Deposit")
    ),
    GOLD_BONDS(
        displayName = "Gold & Bonds",
        type = TransactionType.INVESTMENT,
        color = CatGold,
        icon = Icons.Rounded.Savings,
        suggestions = listOf("Digital Gold", "Sovereign Gold", "Treasury Bonds")
    ),
    FIXED_DEPOSIT(
        displayName = "Fixed Deposit / PF",
        type = TransactionType.INVESTMENT,
        color = CatFixedDeposit,
        icon = Icons.Rounded.AccountBalance,
        suggestions = listOf("Fixed Deposit", "Provident Fund", "High-Yield Savings")
    ),
    OTHER_INVESTMENT(
        displayName = "Other Investment",
        type = TransactionType.INVESTMENT,
        color = CatOtherInvest,
        icon = Icons.Rounded.PieChart,
        suggestions = listOf("Retirement Fund", "Real Estate", "Emergency Reserve")
    );

    companion object {
        fun forType(type: TransactionType): List<ExpenseCategory> =
            entries.filter { it.type == type }

        fun defaultForType(type: TransactionType): ExpenseCategory = when (type) {
            TransactionType.EXPENSE -> GROCERIES
            TransactionType.SALARY -> MONTHLY_SALARY
            TransactionType.INVESTMENT -> MUTUAL_FUNDS
        }
    }
}

data class MonthKey(val year: Int, val month: Int) { // month: 1..12
    val storageKey: String
        get() = String.format(Locale.US, "%04d-%02d", year, month)

    fun displayLabel(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(cal.time)
    }

    fun shortLabel(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMM", Locale.ENGLISH).format(cal.time)
    }

    fun plusMonths(delta: Int): MonthKey {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        return MonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun defaultDateMillis(): Long {
        val now = Calendar.getInstance()
        return if (now.get(Calendar.YEAR) == year && (now.get(Calendar.MONTH) + 1) == month) {
            now.timeInMillis
        } else {
            Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis
        }
    }

    companion object {
        fun current(): MonthKey {
            val cal = Calendar.getInstance()
            return MonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        }

        fun fromMillis(millis: Long): MonthKey {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return MonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        }
    }
}

data class CurrencyOption(
    val symbol: String,
    val name: String,
    val code: String
)

val SupportedCurrencies = listOf(
    CurrencyOption("$", "US Dollar", "USD"),
    CurrencyOption("₹", "Indian Rupee", "INR"),
    CurrencyOption("£", "British Pound", "GBP"),
    CurrencyOption("€", "Euro", "EUR"),
    CurrencyOption("AED", "UAE Dirham", "AED"),
    CurrencyOption("SAR", "Saudi Riyal", "SAR")
)

fun formatCurrency(amount: Double, symbol: String, showDecimals: Boolean = false): String {
    val absValue = kotlin.math.abs(amount)
    val pattern = if (showDecimals || (absValue % 1.0 != 0.0 && absValue < 1000)) {
        "#,##0.00"
    } else {
        "#,##0"
    }
    val formatter = DecimalFormat(pattern)
    val formattedNumber = formatter.format(absValue)
    val prefix = if (amount < 0) "-" else ""
    val space = if (symbol.length > 1) " " else ""
    return "$prefix$symbol$space$formattedNumber"
}

fun formatDateShort(millis: Long): String {
    return SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH).format(millis)
}

fun formatDateDayOnly(millis: Long): String {
    return SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).format(millis)
}
