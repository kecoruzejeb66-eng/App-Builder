package com.hash3.ramram.data

object Config {
    var SUPABASE_URL: String = "https://YOUR_SUPABASE_PROJECT_ID.supabase.co"
    var SUPABASE_ANON_KEY: String = "YOUR_SUPABASE_ANON_KEY"

    fun isConfigured(): Boolean {
        return !SUPABASE_URL.contains("YOUR_SUPABASE_PROJECT_ID") && SUPABASE_ANON_KEY.isNotBlank()
    }
}
