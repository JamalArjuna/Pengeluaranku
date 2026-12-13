package id.jamalarjuna.pengeluaranku.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import id.jamalarjuna.pengeluaranku.data.local.CatatinDatabase
import id.jamalarjuna.pengeluaranku.data.local.TransactionDao
import id.jamalarjuna.pengeluaranku.data.repository.TransactionRepositoryImpl
import id.jamalarjuna.pengeluaranku.domain.repository.TransactionRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl,
    ): TransactionRepository

    companion object {
        @Provides
        @Singleton
        fun provideDatabase(
            @ApplicationContext context: Context,
        ): CatatinDatabase = Room.databaseBuilder(
            context,
            CatatinDatabase::class.java,
            CatatinDatabase.NAME,
        )
            .setDriver(AndroidSQLiteDriver())
            .build()

        @Provides
        fun provideTransactionDao(database: CatatinDatabase): TransactionDao =
            database.transactionDao()
    }
}
