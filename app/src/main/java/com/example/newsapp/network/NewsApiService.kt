package com.example.newsapp.network

import com.example.newsapp.model.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {
    @GET("v2/top-headlines")
    suspend fun getTopHeadlines(
        @Query("country") country: String? = "us",
        @Query("category") category: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20,
        @Query("apiKey") apiKey: String? = null
    ): NewsResponse

    @GET("v2/everything")
    suspend fun searchEverything(
        @Query("q") q: String = "news",
        @Query("sortBy") sortBy: String? = "popularity",
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100,
        @Query("apiKey") apiKey: String? = null
    ): NewsResponse
}
