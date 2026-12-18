package id.jamalarjuna.pengeluaranku.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.jamalarjuna.pengeluaranku.data.ocr.MlKitReceiptOcrReader
import id.jamalarjuna.pengeluaranku.domain.parser.ReceiptParser
import id.jamalarjuna.pengeluaranku.domain.repository.ReceiptOcrReader
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class OcrModule {

    @Binds
    @Singleton
    abstract fun bindReceiptOcrReader(
        impl: MlKitReceiptOcrReader,
    ): ReceiptOcrReader

    companion object {
        @Provides
        @Singleton
        fun provideReceiptParser(): ReceiptParser = ReceiptParser()
    }
}
