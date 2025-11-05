package com.example.newsapp.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.model.Article
import com.example.newsapp.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NewsViewModel : ViewModel() {
    private val repo = NewsRepository()
    private val _favoriteArticles = MutableStateFlow<List<Article>>(emptyList())
    val favoriteArticles: StateFlow<List<Article>> = _favoriteArticles

    private val _bannerArticles = MutableStateFlow<List<Article>>(emptyList())
    val bannerArticles: StateFlow<List<Article>> = _bannerArticles

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles

    private val _searchResults = MutableStateFlow<List<Article>>(emptyList())
    val searchResults: StateFlow<List<Article>> = _searchResults

    private val _isSearchLoading = MutableStateFlow(false)
    val isSearchLoading: StateFlow<Boolean> = _isSearchLoading


    var isLoading = mutableStateOf(false)
        private set

    private var currentPage = 1
    private val pageSize = 100
    private var reachedEnd = false

    init {
        loadBanner()
        loadNextPage()
    }
    private fun loadBanner() {
        viewModelScope.launch {
            try {
                val list = repo.getPopularArticles(page = 1, pageSize = 5)
                _bannerArticles.value = list
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    fun loadNextPage() {
        if (isLoading.value || reachedEnd) return
        isLoading.value = true
        viewModelScope.launch {
            try {
                val list = repo.getTopHeadlines(page = currentPage, pageSize = pageSize)
                if (list.isEmpty()) {
                    reachedEnd = true
                } else {
                    val updated = _articles.value.toMutableList()
                    updated.addAll(list)
                    _articles.value = updated
                    currentPage++
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading.value = false
            }
        }
    }
    fun toggleFavorite(article: Article) {
        val current = _favoriteArticles.value.toMutableList()
        if (current.contains(article)) {
            current.remove(article)
        } else {
            current.add(article)
        }
        _favoriteArticles.value = current
    }
    fun searchArticles(query: String) {
        viewModelScope.launch {
            _isSearchLoading.value = true
            try {
                val response = repo.search(
                    q = query,
                    page = 1,
                    pageSize = 100
                )
                _searchResults.value = response.articles
            } catch (e: Exception) {
                e.printStackTrace()
                _searchResults.value = emptyList()
            } finally {
                _isSearchLoading.value = false
            }
        }
    }
}
