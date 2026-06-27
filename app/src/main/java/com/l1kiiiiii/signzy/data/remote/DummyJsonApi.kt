package com.l1kiiiiii.signzy.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface DummyJsonApi {
    @GET("users")
    suspend fun getUsers(
        @Query("limit") limit: Int = 30
    ): UserListResponse
}
