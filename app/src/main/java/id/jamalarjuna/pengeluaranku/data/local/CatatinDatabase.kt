package id.jamalarjuna.pengeluaranku.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [TransactionEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class CatatinDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao

    companion object {
        const val NAME = "catatin.db"
    }
}
