package id.jamalarjuna.pengeluaranku.domain.usecase

import id.jamalarjuna.pengeluaranku.domain.model.IncomingNotification
import id.jamalarjuna.pengeluaranku.domain.model.NotificationProcessResult
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.parser.NotificationParser
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationSourceRepository
import id.jamalarjuna.pengeluaranku.domain.repository.TransactionRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.MessageDigest

class ProcessNotificationUseCase(
    private val sourceRepository: NotificationSourceRepository,
    private val transactionRepository: TransactionRepository,
    private val notificationParser: NotificationParser,
) {
    private val mutex = Mutex()

    suspend operator fun invoke(notification: IncomingNotification): NotificationProcessResult {
        if (!sourceRepository.isPackageEnabled(notification.packageName)) {
            return NotificationProcessResult.IGNORED_UNSELECTED_SOURCE
        }

        val parsed = notificationParser.parse(
            packageName = notification.packageName,
            title = notification.title,
            body = notification.body,
        ) ?: return NotificationProcessResult.IGNORED_NOT_TRANSACTION

        val rawText = listOf(notification.title.trim(), notification.body.trim())
            .filter { it.isNotEmpty() }
            .joinToString(separator = "\n")

        val fingerprint = buildFingerprint(
            packageName = notification.packageName,
            notificationKey = notification.notificationKey,
            rawText = rawText,
        )

        val status = if (parsed.requiresReview) {
            TransactionStatus.PENDING
        } else {
            TransactionStatus.CONFIRMED
        }

        val saved = mutex.withLock {
            if (transactionRepository.isRecentRepost(fingerprint, notification.occurredAtMillis)) {
                return@withLock false
            }

            transactionRepository.insert(
                Transaction(
                    amount = parsed.amount,
                    type = parsed.type,
                    status = status,
                    source = TransactionSource.NOTIFICATION,
                    merchant = parsed.merchant,
                    category = parsed.category,
                    occurredAt = notification.occurredAtMillis,
                    sourcePackage = notification.packageName,
                    fingerprint = fingerprint,
                    rawText = if (status == TransactionStatus.PENDING) rawText else null,
                    duplicateOfId = null,
                ),
            )
            true
        }

        if (!saved) {
            return NotificationProcessResult.IGNORED_REPOST
        }

        return if (status == TransactionStatus.PENDING) {
            NotificationProcessResult.SAVED_PENDING
        } else {
            NotificationProcessResult.SAVED_CONFIRMED
        }
    }

    internal fun buildFingerprint(
        packageName: String,
        notificationKey: String,
        rawText: String,
    ): String {
        val payload = "$packageName\u0000$notificationKey\u0000$rawText"
        val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }
}
