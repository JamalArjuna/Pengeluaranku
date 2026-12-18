package id.jamalarjuna.pengeluaranku.domain.repository

import id.jamalarjuna.pengeluaranku.domain.model.ParsedReceipt

interface ReceiptOcrReader {
    suspend fun readReceipt(imageUri: String): ParsedReceipt
}
