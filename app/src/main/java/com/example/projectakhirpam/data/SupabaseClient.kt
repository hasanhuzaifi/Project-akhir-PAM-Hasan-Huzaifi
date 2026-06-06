package com.example.projectakhirpam.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://biiuwrkmzmvxdtvgokft.supabase.co",
        supabaseKey = "sb_publishable_wYw6rXiifHsGSjg0SbOVeQ_h0dK-cQx"
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
    }
}