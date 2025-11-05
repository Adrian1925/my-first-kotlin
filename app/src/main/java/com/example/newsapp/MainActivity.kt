package com.example.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.newsapp.model.Article
import com.example.newsapp.ui.NewsScreen
import com.example.newsapp.ui.ReadScreen
import com.example.newsapp.ui.SearchScreen
import com.example.newsapp.ui.screens.FavoriteScreen
import com.example.newsapp.viewmodel.NewsViewModel

class MainActivity : ComponentActivity() {
    private val viewModel = NewsViewModel()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen(viewModel)
        }
    }
    @Composable
    fun MainScreen(viewModel: NewsViewModel) {
        val navController = rememberNavController()

        NavHost(navController = navController, startDestination = "news") {

            composable("news") {
                NewsScreen(
                    viewModel = viewModel,
                    navController = navController
                )
            }

            composable("favorites") {
                FavoriteScreen(
                    navController = navController,
                    viewModel = viewModel
                )
            }

            composable("read") {
                val article = navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.get<Article>("article")

                article?.let {
                    ReadScreen(
                        article = it,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable("search") {
                SearchScreen(
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }
}
