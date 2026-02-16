package com.hazalakkaya.eventfriend.feature.search

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hazalakkaya.eventfriend.core.ui.components.EventCard
import com.hazalakkaya.eventfriend.core.ui.theme.BackgroundColor
import com.hazalakkaya.eventfriend.core.ui.theme.EventFriendTheme
import com.hazalakkaya.eventfriend.core.ui.theme.PurpleAccent
import com.hazalakkaya.eventfriend.core.ui.theme.TextFieldBorder
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.EventOwner
import com.hazalakkaya.eventfriend.feature.register.InterestCategory
import com.hazalakkaya.eventfriend.feature.register.InterestItem
import com.hazalakkaya.eventfriend.feature.register.InterestProvider

@Composable
fun SearchScreen(
    viewModel: SearchViewModel = hiltViewModel()
) {
    LogComposableLifecycle("SearchScreen")
    val uiState by viewModel.uiState.collectAsState()

    SearchScreenContent(
        query = uiState.query,
        selectedTab = uiState.selectedTab,
        selectedCategoryId = uiState.selectedCategoryId,
        currentTabInterests = uiState.currentTabInterests,
        events = uiState.events,
        isLoading = uiState.isLoading,
        error = uiState.error,
        onQueryChange = viewModel::onQueryChange,
        onClearQuery = viewModel::clearQuery,
        onTabSelected = viewModel::selectTab,
        onCategorySelected = viewModel::selectCategory,
        onJoinClick = { /* TODO: Join event */ }
    )
}

@Composable
fun SearchScreenContent(
    query: String,
    selectedTab: InterestCategory,
    selectedCategoryId: String?,
    currentTabInterests: List<InterestItem>,
    events: List<Event>,
    isLoading: Boolean,
    error: String?,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onTabSelected: (InterestCategory) -> Unit,
    onCategorySelected: (InterestItem) -> Unit,
    onJoinClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .statusBarsPadding()
    ) {
        // Search Bar
        SearchBar(
            query = query,
            onQueryChange = onQueryChange,
            onClear = onClearQuery
        )

        // Category Tabs (Sportif / Sosyal)
        CategoryTabs(
            selectedTab = selectedTab,
            onTabSelected = onTabSelected
        )

        // Category Icon Row
        CategoryIconRow(
            interests = currentTabInterests,
            selectedCategoryId = selectedCategoryId,
            onCategorySelected = onCategorySelected
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Event Results
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PurpleAccent)
                }
            }
            events.isEmpty() && (query.length >= 3 || selectedCategoryId != null) -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sonuç bulunamadı",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 16.sp
                    )
                }
            }
            events.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aramaya başlamak için yazın veya kategori seçin",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 14.sp
                    )
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(events) { event ->
                        EventCard(
                            event = event,
                            onJoinClick = { onJoinClick(event.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(TextFieldBorder.copy(alpha = 0.3f))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            textStyle = TextStyle(
                color = Color.White,
                fontSize = 16.sp
            ),
            cursorBrush = SolidColor(PurpleAccent),
            singleLine = true,
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
                if (query.isEmpty()) {
                    Text(
                        text = "Etkinlik ara...",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 16.sp
                    )
                }
                innerTextField()
            }
        )

        if (query.isNotEmpty()) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Temizle",
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CategoryTabs(
    selectedTab: InterestCategory,
    onTabSelected: (InterestCategory) -> Unit
) {
    val tabs = listOf(
        InterestCategory.SPORTIVE to "Sportif",
        InterestCategory.SOCIAL to "Sosyal"
    )

    TabRow(
        selectedTabIndex = tabs.indexOfFirst { it.first == selectedTab },
        containerColor = Color.Transparent,
        contentColor = Color.White,
        indicator = { tabPositions ->
            val index = tabs.indexOfFirst { it.first == selectedTab }
            SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[index]),
                height = 2.dp,
                color = PurpleAccent
            )
        },
        divider = {
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
        },
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        tabs.forEach { (category, title) ->
            Tab(
                selected = selectedTab == category,
                onClick = { onTabSelected(category) },
                text = {
                    Text(
                        text = title,
                        fontWeight = if (selectedTab == category) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 15.sp
                    )
                },
                selectedContentColor = Color.White,
                unselectedContentColor = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun CategoryIconRow(
    interests: List<InterestItem>,
    selectedCategoryId: String?,
    onCategorySelected: (InterestItem) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(interests) { interest ->
            val isSelected = interest.id == selectedCategoryId
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) PurpleAccent else PurpleAccent.copy(alpha = 0.3f)
                    )
                    .then(
                        if (isSelected) {
                            Modifier.border(2.dp, Color.White, CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onCategorySelected(interest) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = interest.icon,
                    contentDescription = interest.title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Preview(
    name = "Search Screen",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun SearchScreenPreview() {
    val sampleEvents = listOf(
        Event(
            id = "1",
            title = "Tenis oynamak istiyorum. Bana eşlik eder misin?",
            description = "Yarın sabah Caddebostan sahilinde...",
            category = "Tenis",
            eventDate = "23.12.2024",
            eventTime = "10:00 - 11:00",
            location = "Caddebostan Sahil Tenis Kortu",
            maxParticipants = 2,
            participantCount = 1,
            createdAt = "23.12.2024",
            owner = EventOwner("1", "dogakkaya", "Doğa Akkaya", avatarUrl = null)
        ),
        Event(
            id = "2",
            title = "Yarın oynayacağım tenis maçında bana eşlik eder misin?",
            description = null,
            category = "Tenis",
            eventDate = "24.12.2024",
            eventTime = "22:00 - 23:00",
            location = "Maltepe Sahil Tenis Kortu",
            maxParticipants = 2,
            participantCount = 1,
            createdAt = "23.12.2024",
            owner = EventOwner("2", "tahaaltinisik", "Taha Altınışık", avatarUrl = null)
        )
    )

    EventFriendTheme {
        SearchScreenContent(
            query = "",
            selectedTab = InterestCategory.SPORTIVE,
            selectedCategoryId = "tennis",
            currentTabInterests = InterestProvider.getByCategory(InterestCategory.SPORTIVE),
            events = sampleEvents,
            isLoading = false,
            error = null,
            onQueryChange = {},
            onClearQuery = {},
            onTabSelected = {},
            onCategorySelected = {},
            onJoinClick = {}
        )
    }
}