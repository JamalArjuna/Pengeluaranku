package id.jamalarjuna.pengeluaranku.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.jamalarjuna.pengeluaranku.BuildConfig
import id.jamalarjuna.pengeluaranku.data.notification.AndroidNotificationListenerMonitor
import id.jamalarjuna.pengeluaranku.data.notification.NotificationSourceRepositoryImpl
import id.jamalarjuna.pengeluaranku.domain.parser.NotificationParser
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationListenerMonitor
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationSourceRepository
import id.jamalarjuna.pengeluaranku.domain.repository.TransactionRepository
import id.jamalarjuna.pengeluaranku.domain.usecase.ProcessNotificationUseCase
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationModule {

    @Binds
    @Singleton
    abstract fun bindNotificationSourceRepository(
        impl: NotificationSourceRepositoryImpl,
    ): NotificationSourceRepository

    @Binds
    @Singleton
    abstract fun bindNotificationListenerMonitor(
        impl: AndroidNotificationListenerMonitor,
    ): NotificationListenerMonitor

    companion object {
        @Provides
        @Named("isDebugBuild")
        fun provideIsDebugBuild(): Boolean = BuildConfig.DEBUG

        @Provides
        @Singleton
        fun provideNotificationParser(): NotificationParser = NotificationParser()

        @Provides
        @Singleton
        fun provideProcessNotificationUseCase(
            sourceRepository: NotificationSourceRepository,
            transactionRepository: TransactionRepository,
            notificationParser: NotificationParser,
        ): ProcessNotificationUseCase = ProcessNotificationUseCase(
            sourceRepository = sourceRepository,
            transactionRepository = transactionRepository,
            notificationParser = notificationParser,
        )
    }
}
