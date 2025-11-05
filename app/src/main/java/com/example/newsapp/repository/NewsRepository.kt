package com.example.newsapp.repository

import com.example.newsapp.model.Article
import com.example.newsapp.network.RetrofitInstance
import com.example.newsapp.BuildConfig
import com.example.newsapp.model.NewsResponse

class NewsRepository {

    suspend fun getTopHeadlines(page: Int, pageSize: Int): List<Article> {
        val response = RetrofitInstance.api.getTopHeadlines(
            page = page,
            pageSize = pageSize,
            apiKey = BuildConfig.NEWS_API_KEY
        )
        return response.articles
    }

    suspend fun getPopularArticles(page: Int = 1, pageSize: Int = 5): List<Article> {
        val response = RetrofitInstance.api.searchEverything(
            q = "news",
            sortBy = "popularity",
            page = page,
            pageSize = pageSize,
            apiKey = BuildConfig.NEWS_API_KEY
        )
        return response.articles
    }

    suspend fun search(q: String, page: Int, pageSize: Int): NewsResponse {
        return RetrofitInstance.api.searchEverything(
            q = q,
            sortBy = "publishedAt",
            page = page,
            pageSize = pageSize,
            apiKey = BuildConfig.NEWS_API_KEY
        )
    }
}
