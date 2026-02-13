package com.hazalakkaya.eventfriend.feature.profile

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import coil.compose.AsyncImage
import com.hazalakkaya.eventfriend.R
import com.hazalakkaya.eventfriend.core.ui.components.EventCard
import com.hazalakkaya.eventfriend.core.ui.theme.BackgroundColor
import com.hazalakkaya.eventfriend.core.ui.theme.EventFriendTheme
import com.hazalakkaya.eventfriend.core.ui.theme.PurpleAccent
import com.hazalakkaya.eventfriend.core.ui.theme.TextFieldBorder
import com.hazalakkaya.eventfriend.core.ui.theme.ThemeMode
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.EventOwner
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onLogout: () -> Unit = {}
) {
    LogComposableLifecycle("ProfileScreen")

    LifecycleResumeEffect(Unit) {
        viewModel.loadProfileData()
        onPauseOrDispose { }
    }

    val currentThemeMode by viewModel.themeMode.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    // Local photo selection state (overrides server avatar until uploaded)
    var selectedPhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }

    // Navigate to login when logged out
    androidx.compose.runtime.LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLogout()
        }
    }

    ProfileScreenContent(
        username = uiState.username,
        avatarUrl = selectedPhotoUri?.toString() ?: uiState.avatarUrl,
        selectedTab = uiState.selectedTab,
        createdEvents = uiState.createdEvents,
        joinedEvents = uiState.joinedEvents,
        onTabSelected = { viewModel.selectTab(it) },
        onSettingsClick = { showBottomSheet = true },
        onChatClick = { /* TODO: Navigate to chat */ },
        onJoinClick = { /* TODO: Handle join click */ },
        onPhotoChange = { uri ->
            println("ProfileScreen: onPhotoChange triggered. Uri: $uri")
            selectedPhotoUri = uri
            uri?.let { viewModel.uploadProfilePhoto(it) }
        }
    )

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            containerColor = BackgroundColor,
            contentColor = Color.White
        ) {
            ThemeSelectionContent(
                currentThemeMode = currentThemeMode,
                onThemeModeSelected = { mode ->
                    viewModel.setThemeMode(mode)
                    scope.launch {
                        sheetState.hide()
                        showBottomSheet = false
                    }
                },
                onLogoutClick = {
                    viewModel.logout()
                    scope.launch {
                        sheetState.hide()
                        showBottomSheet = false
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileScreenContent(
    username: String,
    avatarUrl: String,
    selectedTab: Int,
    createdEvents: List<Event>,
    joinedEvents: List<Event>,
    onTabSelected: (Int) -> Unit,
    onSettingsClick: () -> Unit,
    onChatClick: () -> Unit,
    onJoinClick: (String) -> Unit,
    onPhotoChange: (android.net.Uri?) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        // Profile Header Section
        ProfileHeader(
            avatarUrl = avatarUrl,
            onChatClick = onChatClick,
            onSettingsClick = onSettingsClick,
            onPhotoChange = onPhotoChange
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Username
        Text(
            text = username,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Interest Buttons
        InterestButtons()

        Spacer(modifier = Modifier.height(24.dp))

        // Tabs Section
        ProfileTabs(
            selectedTab = selectedTab,
            onTabSelected = onTabSelected
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Event List
        val events = if (selectedTab == 0) createdEvents else joinedEvents
        LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileHeader(
    avatarUrl: String,
    onChatClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPhotoChange: (Uri?) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showPhotoOptionsSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        onPhotoChange(uri)
    }

    // For camera: prepare URI first, then launch
    var cameraPhotoUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            onPhotoChange(cameraPhotoUri)
        }
    }

    fun createPhotoUri(): Uri {
        val file = java.io.File(context.cacheDir, "profile_photo_${System.currentTimeMillis()}.jpg")
        return androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Chat Icon
        IconButton(
            onClick = onChatClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                contentDescription = stringResource(R.string.profile_chat_desc),
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Avatar with Edit Button
        Box(
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .border(
                        width = 4.dp,
                        color = PurpleAccent,
                        shape = CircleShape
                    )
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(Color.Gray)
            ) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = stringResource(R.string.profile_avatar_desc),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Edit Button
            Box(
                modifier = Modifier
                    .offset(y = 8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(PurpleAccent)
                    .clickable { showPhotoOptionsSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.profile_edit_photo),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Settings Icon
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.profile_settings_desc),
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(28.dp)
            )
        }
    }

    // Photo Options Bottom Sheet
    if (showPhotoOptionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhotoOptionsSheet = false },
            sheetState = sheetState,
            containerColor = BackgroundColor,
            contentColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.profile_edit_photo),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Take Photo Option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val uri = createPhotoUri()
                            cameraPhotoUri = uri
                            cameraLauncher.launch(uri)
                            scope.launch {
                                sheetState.hide()
                                showPhotoOptionsSheet = false
                            }
                        }
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.profile_take_photo),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }

                // Choose from Gallery Option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            galleryLauncher.launch("image/*")
                            scope.launch {
                                sheetState.hide()
                                showPhotoOptionsSheet = false
                            }
                        }
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.profile_choose_gallery),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun InterestButtons() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Interest Button 1
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(PurpleAccent)
                .clickable { /* TODO: Handle interest 1 */ },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = stringResource(R.string.profile_interest_desc),
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        // Interest Button 2
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(PurpleAccent)
                .clickable { /* TODO: Handle interest 2 */ },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = stringResource(R.string.profile_interest_desc),
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun ProfileTabs(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf(
        stringResource(R.string.profile_tab_created),
        stringResource(R.string.profile_tab_joined)
    )
    val density = LocalDensity.current

    var tabWidth by remember { mutableIntStateOf(0) }

    val indicatorOffset by animateDpAsState(
        targetValue = with(density) { (tabWidth * selectedTab).toDp() },
        animationSpec = tween(durationMillis = 300),
        label = "TabIndicator"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = TextFieldBorder.copy(alpha = 0.3f)
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onTabSelected(index) }
                            .onGloballyPositioned { coordinates ->
                                tabWidth = coordinates.size.width
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = if (selectedTab == index) Color.White else Color.White.copy(alpha = 0.5f),
                            fontSize = 16.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Animated Indicator
            Box(
                modifier = Modifier
                    .width(with(density) { tabWidth.toDp() })
                    .height(3.dp)
                    .offset(x = indicatorOffset)
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun ThemeSelectionContent(
    currentThemeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onLogoutClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = stringResource(R.string.theme_selection_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        ThemeOption(
            title = stringResource(R.string.theme_system),
            isSelected = currentThemeMode == ThemeMode.SYSTEM,
            onClick = { onThemeModeSelected(ThemeMode.SYSTEM) }
        )
        ThemeOption(
            title = stringResource(R.string.theme_light),
            isSelected = currentThemeMode == ThemeMode.LIGHT,
            onClick = { onThemeModeSelected(ThemeMode.LIGHT) }
        )
        ThemeOption(
            title = stringResource(R.string.theme_dark),
            isSelected = currentThemeMode == ThemeMode.DARK,
            onClick = { onThemeModeSelected(ThemeMode.DARK) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Logout Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onLogoutClick() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.logout),
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFE57373)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = stringResource(R.string.logout),
                tint = Color(0xFFE57373),
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ThemeOption(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isSelected) PurpleAccent else Color.White.copy(alpha = 0.7f)
        )
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = PurpleAccent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// Preview
@Preview(
    name = "Profile Screen Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun ProfileScreenPreview() {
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
            createdAt = "23.12.2024",
            owner = EventOwner("1", "tahaaltinisik", "Taha Altınışık", avatarUrl = null)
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
            owner = EventOwner("2", "dogakkaya", "Doğa Akkaya", avatarUrl = null)
        )
    )

    EventFriendTheme {
        ProfileScreenContent(
            username = "Doğa Akkaya",
            avatarUrl = "https://ui-avatars.com/api/?name=Doga+Akkaya&background=random",
            selectedTab = 0,
            createdEvents = sampleEvents,
            joinedEvents = sampleEvents.take(1),
            onTabSelected = {},
            onSettingsClick = {},
            onChatClick = {},
            onJoinClick = {}
        )
    }
}