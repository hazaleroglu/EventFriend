package com.hazalakkaya.eventfriend.core.ui.components

import com.hazalakkaya.eventfriend.core.ui.model.InterestCategory
import com.hazalakkaya.eventfriend.core.ui.model.InterestItem
import com.hazalakkaya.eventfriend.core.ui.model.InterestProvider

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hazalakkaya.eventfriend.R
import com.hazalakkaya.eventfriend.core.ui.theme.BackgroundColor
import com.hazalakkaya.eventfriend.core.ui.theme.EventFriendTheme
import com.hazalakkaya.eventfriend.core.ui.theme.PurpleAccent
import com.hazalakkaya.eventfriend.core.ui.theme.TextFieldBorder

/**
 * Minimum number of interests required for registration
 */
const val MIN_INTERESTS_REQUIRED = 3

/**
 * Main interests section composable with tabs and chips
 */
@Composable
fun InterestsSection(
    allInterests: List<InterestItem>,
    selectedInterestIds: Set<String>,
    selectedTab: InterestCategory,
    onTabSelected: (InterestCategory) -> Unit,
    onToggleInterest: (String) -> Unit,
    hasError: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Title
        Text(
            text = stringResource(R.string.register_interests_title),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Subtitle
        Text(
            text = stringResource(R.string.register_interests_subtitle),
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Tabs
        InterestTabs(
            selectedTab = selectedTab,
            onTabSelected = onTabSelected
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Chips grid
        val filteredInterests = allInterests.filter { it.category == selectedTab }

        InterestChipsGrid(
            interests = filteredInterests,
            selectedInterestIds = selectedInterestIds,
            onToggleInterest = onToggleInterest
        )

        // Selection counter
        Spacer(modifier = Modifier.height(8.dp))

        val selectedCount = selectedInterestIds.size
        val counterColor = when {
            hasError -> Color(0xFFE57373)
            selectedCount >= MIN_INTERESTS_REQUIRED -> PurpleAccent
            else -> Color.Gray
        }

        Text(
            text = stringResource(
                R.string.register_interests_counter,
                selectedCount,
                MIN_INTERESTS_REQUIRED
            ),
            color = counterColor,
            fontSize = 12.sp
        )

        // Error message
        if (hasError) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.register_interests_error, MIN_INTERESTS_REQUIRED),
                color = Color(0xFFE57373),
                fontSize = 12.sp
            )
        }
    }
}

/**
 * Tab row for switching between Sportive and Social categories
 */
@Composable
fun InterestTabs(
    selectedTab: InterestCategory,
    onTabSelected: (InterestCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        InterestCategory.SPORTIVE to stringResource(R.string.interest_category_sportive),
        InterestCategory.SOCIAL to stringResource(R.string.interest_category_social)
    )

    val selectedIndex = if (selectedTab == InterestCategory.SPORTIVE) 0 else 1

    TabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        containerColor = TextFieldBorder.copy(alpha = 0.3f),
        contentColor = Color.White,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                height = 3.dp,
                color = PurpleAccent
            )
        },
        divider = {}
    ) {
        tabs.forEachIndexed { index, (category, title) ->
            Tab(
                selected = selectedIndex == index,
                onClick = { onTabSelected(category) },
                text = {
                    Text(
                        text = title,
                        fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedIndex == index) Color.White else Color.White.copy(alpha = 0.6f)
                    )
                }
            )
        }
    }
}

/**
 * Grid of interest chips using FlowRow
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterestChipsGrid(
    interests: List<InterestItem>,
    selectedInterestIds: Set<String>,
    onToggleInterest: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        interests.forEach { interest ->
            SelectableInterestChip(
                interest = interest,
                isSelected = interest.id in selectedInterestIds,
                onClick = { onToggleInterest(interest.id) }
            )
        }
    }
}

/**
 * Selectable chip for interest items with icon
 */
@Composable
fun SelectableInterestChip(
    interest: InterestItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) PurpleAccent else Color.Transparent,
        label = "ChipBackground"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) PurpleAccent else TextFieldBorder,
        label = "ChipBorder"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
        label = "ChipContent"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = interest.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = interest.title,
            color = contentColor,
            fontSize = 14.sp
        )
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// ============ PREVIEWS ============

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun InterestsSectionPreview() {
    EventFriendTheme {
        Box(
            modifier = Modifier
                .background(BackgroundColor)
                .padding(16.dp)
        ) {
            InterestsSection(
                allInterests = InterestProvider.allInterests,
                selectedInterestIds = setOf("football", "tennis"),
                selectedTab = InterestCategory.SPORTIVE,
                onTabSelected = {},
                onToggleInterest = {},
                hasError = false
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun InterestsSectionWithErrorPreview() {
    EventFriendTheme {
        Box(
            modifier = Modifier
                .background(BackgroundColor)
                .padding(16.dp)
        ) {
            InterestsSection(
                allInterests = InterestProvider.allInterests,
                selectedInterestIds = setOf("music"),
                selectedTab = InterestCategory.SOCIAL,
                onTabSelected = {},
                onToggleInterest = {},
                hasError = true
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun InterestTabsPreview() {
    EventFriendTheme {
        Box(
            modifier = Modifier
                .background(BackgroundColor)
                .padding(16.dp)
        ) {
            InterestTabs(
                selectedTab = InterestCategory.SPORTIVE,
                onTabSelected = {}
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun SelectableInterestChipPreview() {
    EventFriendTheme {
        Row(
            modifier = Modifier
                .background(BackgroundColor)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectableInterestChip(
                interest = InterestProvider.allInterests[0],
                isSelected = true,
                onClick = {}
            )
            SelectableInterestChip(
                interest = InterestProvider.allInterests[1],
                isSelected = false,
                onClick = {}
            )
        }
    }
}
