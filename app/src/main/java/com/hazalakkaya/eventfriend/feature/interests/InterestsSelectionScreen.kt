package com.hazalakkaya.eventfriend.feature.interests

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hazalakkaya.eventfriend.R
import com.hazalakkaya.eventfriend.core.ui.components.InterestsSection
import com.hazalakkaya.eventfriend.core.ui.theme.BackgroundColor
import com.hazalakkaya.eventfriend.core.ui.theme.EventFriendTheme
import com.hazalakkaya.eventfriend.core.ui.theme.PurpleAccent
import com.hazalakkaya.eventfriend.core.ui.theme.PurpleLight
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle
import com.hazalakkaya.eventfriend.feature.register.InterestCategory
import com.hazalakkaya.eventfriend.feature.register.InterestItem
import com.hazalakkaya.eventfriend.feature.register.InterestProvider

@Composable
fun InterestsSelectionScreen(
    onComplete: () -> Unit,
    viewModel: InterestsSelectionViewModel = hiltViewModel()
) {
    LogComposableLifecycle("InterestsSelectionScreen")

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onComplete()
            viewModel.resetState()
        }
    }

    InterestsSelectionContent(
        allInterests = uiState.allInterests,
        selectedInterestIds = uiState.selectedInterestIds,
        selectedTab = uiState.selectedTab,
        hasError = uiState.hasError,
        isLoading = uiState.isLoading,
        onTabSelected = viewModel::selectTab,
        onToggleInterest = viewModel::toggleInterest,
        onContinueClick = viewModel::saveInterests
    )
}

@Composable
fun InterestsSelectionContent(
    allInterests: List<InterestItem>,
    selectedInterestIds: Set<String>,
    selectedTab: InterestCategory,
    hasError: Boolean,
    isLoading: Boolean,
    onTabSelected: (InterestCategory) -> Unit,
    onToggleInterest: (String) -> Unit,
    onContinueClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            // Title
            Text(
                text = stringResource(R.string.interests_screen_title),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = stringResource(R.string.interests_screen_subtitle),
                color = Color.Gray,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Interests Section
            InterestsSection(
                allInterests = allInterests,
                selectedInterestIds = selectedInterestIds,
                selectedTab = selectedTab,
                onTabSelected = onTabSelected,
                onToggleInterest = onToggleInterest,
                hasError = hasError
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Continue Button
            Button(
                onClick = onContinueClick,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = if (isLoading) {
                                    listOf(
                                        PurpleAccent.copy(alpha = 0.5f),
                                        PurpleLight.copy(alpha = 0.5f)
                                    )
                                } else {
                                    listOf(PurpleAccent, PurpleLight)
                                }
                            ),
                            shape = RoundedCornerShape(28.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.interests_screen_continue),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun InterestsSelectionScreenPreview() {
    EventFriendTheme {
        InterestsSelectionContent(
            allInterests = InterestProvider.allInterests,
            selectedInterestIds = setOf("football", "tennis", "music"),
            selectedTab = InterestCategory.SPORTIVE,
            hasError = false,
            isLoading = false,
            onTabSelected = {},
            onToggleInterest = {},
            onContinueClick = {}
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun InterestsSelectionScreenErrorPreview() {
    EventFriendTheme {
        InterestsSelectionContent(
            allInterests = InterestProvider.allInterests,
            selectedInterestIds = setOf("football"),
            selectedTab = InterestCategory.SPORTIVE,
            hasError = true,
            isLoading = false,
            onTabSelected = {},
            onToggleInterest = {},
            onContinueClick = {}
        )
    }
}
