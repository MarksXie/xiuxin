package com.xiuxin.app.di

import android.content.Context
import androidx.room.Room
import com.xiuxin.app.core.crypto.KeystoreCrypto
import com.xiuxin.app.core.time.SystemLogicalClock
import com.xiuxin.app.core.time.SystemTimeTickSource
import com.xiuxin.app.data.db.XiuxinDao
import com.xiuxin.app.data.db.XiuxinDatabase
import com.xiuxin.app.data.repo.CultivationRepositoryImpl
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.repository.DomainSettingsGateway
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.time.TimeTickSource
import com.xiuxin.app.domain.usecase.*
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingsModule {
    @Binds
    @Singleton
    abstract fun bindCultivationRepository(impl: CultivationRepositoryImpl): CultivationRepository

    @Binds
    @Singleton
    abstract fun bindSettingsGateway(impl: SettingsRepository): DomainSettingsGateway

    @Binds
    @Singleton
    abstract fun bindLogicalClock(impl: SystemLogicalClock): LogicalClock

    @Binds
    @Singleton
    abstract fun bindTimeTickSource(impl: SystemTimeTickSource): TimeTickSource
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        crypto: KeystoreCrypto
    ): XiuxinDatabase {
        System.loadLibrary("sqlcipher")
        val passphrase = crypto.getOrCreateDatabasePassphrase()
        val factory = SupportOpenHelperFactory(passphrase)
        return Room.databaseBuilder(
            context,
            XiuxinDatabase::class.java,
            "xiuxin_encrypted.db"
        )
            .openHelperFactory(factory)
            .build()
    }

    @Provides
    @Singleton
    fun provideDao(db: XiuxinDatabase): XiuxinDao = db.dao()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideStateEvaluator(
        repo: CultivationRepository,
        settings: DomainSettingsGateway,
        clock: LogicalClock
    ): StateEvaluator = StateEvaluator(repo, settings, clock)

    @Provides
    @Singleton
    fun provideObserveCultivationStateUseCase(
        repo: CultivationRepository,
        settings: DomainSettingsGateway,
        clock: LogicalClock,
        timeTickSource: TimeTickSource
    ): ObserveCultivationStateUseCase = ObserveCultivationStateUseCase(repo, settings, clock, timeTickSource)

    @Provides
    @Singleton
    fun provideSubmitCheckInUseCase(
        repo: CultivationRepository,
        evaluator: StateEvaluator,
        clock: LogicalClock
    ): SubmitCheckInUseCase = SubmitCheckInUseCase(repo, evaluator, clock)

    @Provides
    @Singleton
    fun provideCompleteSosUseCase(
        repo: CultivationRepository,
        evaluator: StateEvaluator
    ): CompleteSosUseCase = CompleteSosUseCase(repo, evaluator)

    @Provides
    @Singleton
    fun provideReportRelapseUseCase(
        repo: CultivationRepository,
        settings: DomainSettingsGateway,
        evaluator: StateEvaluator,
        clock: LogicalClock
    ): ReportRelapseUseCase = ReportRelapseUseCase(repo, settings, evaluator, clock)

    @Provides
    @Singleton
    fun provideCompleteChainAnalysisUseCase(
        repo: CultivationRepository,
        evaluator: StateEvaluator
    ): CompleteChainAnalysisUseCase = CompleteChainAnalysisUseCase(repo, evaluator)

    @Provides
    @Singleton
    fun provideComputeReportStatsUseCase(
        repo: CultivationRepository,
        clock: LogicalClock
    ): ComputeReportStatsUseCase = ComputeReportStatsUseCase(repo, clock)
}
