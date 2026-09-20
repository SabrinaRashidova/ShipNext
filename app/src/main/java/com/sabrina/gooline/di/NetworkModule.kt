package com.sabrina.gooline.di

import com.sabrina.gooline.BuildConfig
import com.sabrina.gooline.features.auth.data.session.RememberMeSessionManager
import com.sabrina.gooline.features.auth.forgotpassword.data.PasswordRecoveryRepositoryImpl
import com.sabrina.gooline.features.auth.forgotpassword.domain.PasswordRecoveryRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Singleton
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.realtime

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideSupabaseClient(sessionManager: SessionManager): SupabaseClient {
        return createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_KEY
        ) {
            install(Postgrest)
            install(Auth) {
                autoLoadFromStorage = true
                autoSaveToStorage =  true
                alwaysAutoRefresh = true
                this.sessionManager = sessionManager
            }
            install(Realtime)
        }
    }

    @Provides
    @Singleton
    fun provideSupabaseAuth(supabaseClient: SupabaseClient): Auth {
        return supabaseClient.auth
    }

    @Provides
    @Singleton
    fun provideSupabasePostgrest(supabaseClient: SupabaseClient): Postgrest {
        return supabaseClient.postgrest
    }

    @Provides
    @Singleton
    fun provideSupabaseRealtime(supabaseClient: SupabaseClient): Realtime {
        return supabaseClient.realtime
    }

    @Provides
    @Singleton
    fun provideSessionManager(
        rememberMeSessionManager: RememberMeSessionManager
    ): SessionManager {
        return rememberMeSessionManager
    }

//    @Provides
//    @Singleton
//    fun providePasswordRecoveryRepository(
//        supabaseClient: SupabaseClient
//    ) : PasswordRecoveryRepository{
//        return PasswordRecoveryRepositoryImpl(supabaseClient)
//    }

}