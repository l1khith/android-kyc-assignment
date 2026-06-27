package com.l1kiiiiii.signzy.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

interface RazorpayIfscApi {
    @GET("{ifscCode}")
    suspend fun resolveIfsc(
        @Path("ifscCode") ifscCode: String
    ): IfscResponse
}
