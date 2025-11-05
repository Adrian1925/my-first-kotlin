package com.example.newsapp.ui

import android.text.format.DateUtils
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.newsapp.R
import com.example.newsapp.model.Article
import com.example.newsapp.ui.thems.Red
import com.example.newsapp.viewmodel.NewsViewModel
import com.google.accompanist.pager.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    viewModel: NewsViewModel,
    navController: NavHostController
) {
    val banner by viewModel.bannerArticles.collectAsState()
    val articles by viewModel.articles.collectAsState()
    val favoriteArticles by viewModel.favoriteArticles.collectAsState()
    val isLoading = viewModel.isLoading.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Image(
                        painter = painterResource(id = R.drawable.livin),
                        contentDescription = "Logo NewsApp",
                        modifier = Modifier.size(120.dp)
                    )
                },
                actions = {
                    IconButton(onClick = { navController.navigate("search") }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { navController.navigate("favorites") }) {
                        Icon(Icons.Default.Bookmarks, contentDescription = "Favorite")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            if (banner.isNotEmpty()) {
                BannerCarousel(items = banner)
            }

            Text(
                text = "Recommendation",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            NewsList(
                articles = articles,
                favoriteArticles = favoriteArticles,
                onFavoriteClick = { viewModel.toggleFavorite(it) },
                onLoadMore = { viewModel.loadNextPage() },
                isLoading = isLoading,
                navController = navController
            )
        }
    }
}

@OptIn(ExperimentalPagerApi::class)
@Composable
fun BannerCarousel(items: List<Article>) {
    if (items.isEmpty()) return
    val pagerState = rememberPagerState(initialPage = 0)

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % items.size)
        }
    }

    Column(modifier = Modifier.fillMaxWidth().height(260.dp)) {
        HorizontalPager(
            count = items.size,
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            val article = items[page]
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box {
                    AsyncImage(
                        model = article.urlToImage,
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = article.title ?: "",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 2
                        )
                    }
                }
            }
        }

        HorizontalPagerIndicator(
            pagerState = pagerState,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(8.dp),
            activeColor = MaterialTheme.colorScheme.primary,
            inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
    }
}


@Composable
fun NewsList(
    articles: List<Article>,
    favoriteArticles: List<Article>,
    onFavoriteClick: (Article) -> Unit,
    onLoadMore: () -> Unit,
    isLoading: Boolean,
    navController: NavHostController
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                val totalItems = layoutInfo.totalItemsCount
                if (lastVisibleItem >= totalItems - 3 && !isLoading) {
                    onLoadMore()
                }
            }
    }

    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
        itemsIndexed(articles) { _, article ->
            NewsRow(
                article = article,
                isFavorite = favoriteArticles.contains(article),
                onFavoriteClick = onFavoriteClick,
                onClick = {
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("article", article)
                    navController.navigate("read")
                }
            )
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
fun NewsRow(
    article: Article,
    isFavorite: Boolean,
    onFavoriteClick: (Article) -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 12.dp)
            .clickable { onClick() }
            .height(100.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = article.urlToImage,
            contentDescription = article.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = article.title ?: "",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 2
            )
            article.author?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            article.publishedAt?.let {
                Text(
                    text = formatPublishedAt(it),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(onClick = { onFavoriteClick(article) }) {
            Icon(
                imageVector = Icons.Filled.Bookmark,
                contentDescription = "Favorite",
                tint = if (isFavorite) Red else Color.Gray
            )
        }
    }
}

fun formatPublishedAt(publishedAt: String?): String {
    if (publishedAt.isNullOrEmpty()) return ""
    return try {
        val df = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        df.timeZone = TimeZone.getTimeZone("UTC")
        val time = df.parse(publishedAt)?.time ?: return publishedAt
        DateUtils.getRelativeTimeSpanString(time).toString()
    } catch (e: Exception) {
        publishedAt
    }
}
