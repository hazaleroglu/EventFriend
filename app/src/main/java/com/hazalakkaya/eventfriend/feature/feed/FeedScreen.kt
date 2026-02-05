package com.hazalakkaya.eventfriend.feature.feed

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hazalakkaya.eventfriend.EventFriendNavController
import com.hazalakkaya.eventfriend.core.ui.components.EventCard
import com.hazalakkaya.eventfriend.core.ui.theme.BackgroundColor
import com.hazalakkaya.eventfriend.core.ui.theme.EventFriendTheme
import com.hazalakkaya.eventfriend.core.ui.theme.PurpleAccent
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.EventOwner

@Composable
fun FeedScreen(
    navController: EventFriendNavController? = null,
    viewModel: FeedViewModel = hiltViewModel()
) {
    LogComposableLifecycle("FeedScreen")
    val uiState by viewModel.uiState.collectAsState()

    FeedScreenContent(
        isLoading = uiState.isLoading,
        error = uiState.error,
        events = uiState.events,
        onJoinClick = { eventId -> viewModel.joinEvent(eventId) }
    )
}

@Composable
fun FeedScreenContent(
    isLoading: Boolean,
    error: String?,
    events: List<Event>,
    onJoinClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        // Custom Top Bar similar to design
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PurpleAccent.copy(alpha = 0.5f))
                .statusBarsPadding()
                .padding(vertical = 16.dp)
                .clip(
                    RoundedCornerShape(
                        bottomStart = 24.dp,
                        bottomEnd = 24.dp
                    )
                ), // Attempting rounded bottom
            contentAlignment = Alignment.Center
        ) {
            // To achieve the rounded bottom effect of the header in the design,
            // we might need a Box shape hack or just standard Surface.
            // For now, standard rectangular header as base.
            Text(
                text = "EventFriend",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PurpleAccent)
            }
        } else if (error != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = error,
                    color = Color.Red
                )
            }
        } else {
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

@Preview(
    name = "Dark Mode",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun FeedScreenPreview() {
    val sampleEvents = listOf(
        Event(
            id = "1",
            title = "Tenis oynamak istiyorum. Bana eşlik eder misin?",
            description = "Yarın sabah Caddebostan sahilinde...",
            category = "Tenis",
            eventDate = "23.12.2024",
            eventTime = "10:00 - 11:00",
            location = "Caddebostan Sahil",
            maxParticipants = 2,
            participantCount = 1,
            createdAt = "22.12.2024",
            owner = EventOwner("1", "dogakkaya", "Doğa Akkaya", avatarUrl = null)
        ),
        Event(
            id = "2",
            title = "Halı saha maçı",
            description = "Eksik oyuncu var, kaleci lazım.",
            category = "Futbol",
            eventDate = "25.12.2024",
            eventTime = "20:00 - 21:00",
            location = "Maltepe Sahil",
            maxParticipants = 14,
            participantCount = 13,
            createdAt = "24.12.2024",
            owner = EventOwner("2", "ahmet", "Ahmet Yılmaz", avatarUrl = null)
        )
    )

    EventFriendTheme {
        FeedScreenContent(
            isLoading = false,
            error = null,
            events = sampleEvents,
            onJoinClick = {}
        )
    }
}

@Preview(name = "Loading State")
@Composable
fun FeedScreenLoadingPreview() {
    EventFriendTheme {
        FeedScreenContent(
            isLoading = true,
            error = null,
            events = emptyList(),
            onJoinClick = {}
        )
    }
}