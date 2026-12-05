package com.nexora.app

internal object SupabaseConfig {

    const val PROJECT_URL =
        "https://qqfopnmpltudujznjjcm.supabase.co"

    const val PUBLISHABLE_KEY =
        "sb_publishable_z8SAJ_t4S-fVJFAKV6QpPg_HS2WNGtb"

    const val OWNER_EMAIL =
        "harerimanayackinboy@gmail.com"

    const val AUTH_LOGIN_URL =
        "$PROJECT_URL/auth/v1/token?grant_type=password"

    const val RESIDENTS_URL =
        "$PROJECT_URL/rest/v1/residents"

    const val ACCESS_REQUESTS_URL =
        "$PROJECT_URL/rest/v1/access_requests"

    const val DATA_LIMITS_URL =
        "$PROJECT_URL/rest/v1/data_limits"
}
