package id.jamalarjuna.pengeluaranku.domain.model

data class MonthlySummary(
    val totalExpense: Long,
    val totalIncome: Long,
    val expenseByCategory: Map<String, Long>,
)
