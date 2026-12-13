package id.jamalarjuna.pengeluaranku.data.local

import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    amount = amount,
    type = TransactionType.valueOf(type),
    status = TransactionStatus.valueOf(status),
    source = TransactionSource.valueOf(source),
    merchant = merchant,
    category = category,
    occurredAt = occurredAt,
    sourcePackage = sourcePackage,
    fingerprint = fingerprint,
    rawText = rawText,
    duplicateOfId = duplicateOfId,
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    amount = amount,
    type = type.name,
    status = status.name,
    source = source.name,
    merchant = merchant,
    category = category,
    occurredAt = occurredAt,
    sourcePackage = sourcePackage,
    fingerprint = fingerprint,
    rawText = if (status == TransactionStatus.PENDING) rawText else null,
    duplicateOfId = duplicateOfId,
)
