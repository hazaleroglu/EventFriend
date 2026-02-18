package com.hazalakkaya.eventfriend.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hazalakkaya.eventfriend.core.ui.theme.BackgroundColor
import com.hazalakkaya.eventfriend.core.ui.theme.EventFriendTheme
import com.hazalakkaya.eventfriend.core.ui.theme.TextFieldBorder
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.EventOwner
import com.hazalakkaya.eventfriend.core.ui.model.InterestProvider

@Composable
fun EventCard(
    event: Event,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val rotationState by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "Rotation"
    )

    val interestItem = remember(event.category) {
        InterestProvider.allInterests.find { it.id == event.category }
    }
    val categoryIcon = interestItem?.icon ?: Icons.Default.SportsSoccer
    val categoryTitle = interestItem?.title ?: event.category

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = TextFieldBorder.copy(alpha = 0.3f)
        ),
    ) {
        Box {
            // Decorative arc at bottom right
            DecorativeCorner(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(100.dp)
            )

            // Decorative icon in corner
            Icon(
                imageVector = categoryIcon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 16.dp, end = 16.dp)
                    .size(32.dp)
            )


            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Header: Avatar, Name, Date, Join Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar
                    AsyncImage(
                        model = event.owner.avatarUrl
                            ?: "https://ui-avatars.com/api/?name=${event.owner.fullName}&background=random",
                        contentDescription = event.owner.fullName,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Gray),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // Name
                    Text(
                        text = event.owner.fullName,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f)
                    )

                    // Join Button (+)
                    IconButton(onClick = onJoinClick) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Join",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Date Text below Header (Right aligned in design, handled here)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        text = event.createdAt.take(10), // Simple formatting
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }


                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(12.dp))

                // Title / Category
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = categoryTitle,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Description Title
                Text(
                    text = "Merhaba!",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )

                // Description Body
                Text(
                    text = event.description?.let { "\n$it" } ?: "",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Expanded Details
                AnimatedVisibility(visible = expanded) {
                    Column {
                        // Date & Time
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Date",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = event.eventDate,
                                color = Color.White,
                                fontSize = 14.sp
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Time",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = event.eventTime,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Location
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Location",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = event.location,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // Expand Arrow
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = Color.White,
                        modifier = Modifier
                            .size(32.dp)
                            .rotate(rotationState)
                    )
                }
            }
        }
    }
}

@Composable
fun DecorativeCorner(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        drawArc(
            color = Color.White.copy(alpha = 0.2f),
            startAngle = 180f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(width / 2, height / 2),
            size = size,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
        )
    }
}


@Preview
@Composable
fun EventCardPreview() {
    EventFriendTheme {
        Box(modifier = Modifier
            .background(BackgroundColor)
            .padding(16.dp)) {
            EventCard(
                event = Event(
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
                    owner = EventOwner("1", "dogakkaya", fullName = "Doğa Akkaya", avatarUrl = null)
                ),
                onJoinClick = {}
            )
        }
    }
}