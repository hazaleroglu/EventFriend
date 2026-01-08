package com.hazalakkaya.eventfriend.feature.onboarding

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hazalakkaya.eventfriend.R
import com.hazalakkaya.eventfriend.core.ui.theme.BackgroundColor
import com.hazalakkaya.eventfriend.core.ui.theme.EventFriendTheme
import com.hazalakkaya.eventfriend.core.ui.theme.PurpleAccent
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle
import kotlinx.coroutines.launch

data class OnBoardingPage(
    @StringRes val welcomeTitleResId: Int? = null,
    @StringRes val titleResId: Int?,
    @StringRes val descriptionResId: Int,
    @DrawableRes val imageRes: Int
)

val onBoardingPages = listOf(
    OnBoardingPage(
        welcomeTitleResId = R.string.onboarding_title,
        titleResId = R.string.onboarding_welcome_title,
        descriptionResId = R.string.onboarding_welcome_desc,
        imageRes = R.drawable.onboarding_first
    ),
    OnBoardingPage(
        titleResId = R.string.onboarding_plan_title,
        descriptionResId = R.string.onboarding_plan_desc,
        imageRes = R.drawable.onboarding_second
    ),
    OnBoardingPage(
        titleResId = R.string.onboarding_discover_title,
        descriptionResId = R.string.onboarding_discover_desc,
        imageRes = R.drawable.onboarding_third
    )
)

@Composable
fun OnBoardingScreen(
    onComplete: () -> Unit,
    viewModel: OnBoardingViewModel = hiltViewModel(),
) {
    LogComposableLifecycle("OnBoardingScreen")

    OnBoardingScreenContent(
        onComplete = {
            viewModel.saveOnBoardingVisibility()
            onComplete.invoke()
        }
    )
}

@Composable
fun OnBoardingScreenContent(
    modifier: Modifier = Modifier,
    onComplete: () -> Unit = {}
) {
    val pagerState = rememberPagerState(pageCount = { onBoardingPages.size })
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        // Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            OnBoardingPageContent(
                page = onBoardingPages[page],
                backgroundColor = BackgroundColor
            )
        }

        // Bottom section with indicators and next button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Page indicators
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(onBoardingPages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    val color by animateColorAsState(
                        targetValue = if (isSelected) PurpleAccent else Color.Gray.copy(alpha = 0.5f),
                        label = "indicator_color"
                    )

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (isSelected) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Next button
            val buttonText = if (pagerState.currentPage < onBoardingPages.size - 1) {
                stringResource(R.string.btn_next)
            } else {
                stringResource(R.string.btn_get_started)
            }

            Row(
                modifier = Modifier
                    .clickable {
                        if (pagerState.currentPage < onBoardingPages.size - 1) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            onComplete()
                        }
                    }
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = buttonText,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = buttonText,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun OnBoardingPageContent(
    page: OnBoardingPage,
    backgroundColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(80.dp))

        page.welcomeTitleResId?.let { titleRes ->
            Text(
                text = stringResource(titleRes),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 40.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Title (if exists)
        page.titleResId?.let { titleRes ->
            Text(
                text = stringResource(titleRes),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Description
        Text(
            text = stringResource(page.descriptionResId),
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Image
        Image(
            painter = painterResource(id = page.imageRes),
            contentDescription = page.titleResId?.let { stringResource(it) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun OnBoardingScreenPreview() {
    EventFriendTheme {
        OnBoardingScreenContent()
    }
}