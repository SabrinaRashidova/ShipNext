package com.sabrina.shipnext.di

import com.sabrina.shipnext.feature.auth.data.session.RememberMeSessionManager
import com.sabrina.shipnext.BuildConfig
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
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp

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
            httpEngine = OkHttp.create()

            install(Postgrest)
            install(Auth) {
                autoLoadFromStorage = true
                autoSaveToStorage =  true
                alwaysAutoRefresh = true
                this.sessionManager = sessionManager
            }
            install(Realtime)
            install(Storage)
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