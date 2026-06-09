package com.sabrina.gooline.core

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseModule {
    val client = createSupabaseClient(
        supabaseUrl = "https://envnolsdduuhdiugkteb.supabase.co",
        supabaseKey = "sb_publishable_CRKHPzUftaF0V_XV3CeR9Q_rBD36yha"
    ){
        install(Auth)
        install(Postgrest)
    }
}