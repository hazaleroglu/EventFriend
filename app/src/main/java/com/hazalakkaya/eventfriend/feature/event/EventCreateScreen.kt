package com.hazalakkaya.eventfriend.feature.event

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.hazalakkaya.eventfriend.core.ui.theme.TextFieldBorder
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle
import com.hazalakkaya.eventfriend.feature.register.InterestItem
import com.hazalakkaya.eventfriend.feature.register.InterestProvider
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventCreateScreen(
    onEventCreated: () -> Unit = {},
    viewModel: CreateEventViewModel = hiltViewModel()
) {
    LogComposableLifecycle("EventCreateScreen")

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSuccessDialog by remember { mutableStateOf(false) }

    // Show success dialog on success
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            showSuccessDialog = true
        }
    }

    // Show error in snackbar
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }


    // Success Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Text(
                    text = stringResource(R.string.event_success_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(stringResource(R.string.event_success_message))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        viewModel.resetState()
                        onEventCreated()
                    }
                ) {
                    Text(stringResource(R.string.btn_ok), color = PurpleAccent)
                }
            },
            containerColor = BackgroundColor,
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.8f)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CreateEventContent(
            comment = uiState.comment,
            categories = uiState.categories,
            selectedCategory = uiState.selectedCategory,
            formattedDate = uiState.formattedDate,
            formattedTime = uiState.formattedTime,
            selectedLocation = uiState.selectedLocation,
            isLoading = uiState.isLoading,
            onCommentChange = viewModel::updateComment,
            onCategorySelect = viewModel::selectCategory,
            onDateClick = viewModel::showDatePicker,
            onTimeClick = viewModel::showTimePicker,
            onLocationClick = viewModel::showLocationPicker,
            onCreateClick = viewModel::createEvent
        )

        // Date Picker Dialog
        if (uiState.showDatePicker) {
            DatePickerBottomSheet(
                onDateSelected = viewModel::selectDate,
                onDismiss = viewModel::hideDatePicker
            )
        }

        // Time Picker Dialog
        if (uiState.showTimePicker) {
            TimePickerBottomSheet(
                onTimeSelected = viewModel::selectTime,
                onDismiss = viewModel::hideTimePicker
            )
        }

        // Location Picker
        if (uiState.showLocationPicker) {
            LocationPickerBottomSheet(
                onLocationSelected = viewModel::selectLocation,
                onDismiss = viewModel::hideLocationPicker
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = Color(0xFFB71C1C),
                contentColor = Color.White
            )
        }
    }
}

@Composable
fun CreateEventContent(
    comment: String,
    categories: List<InterestItem>,
    selectedCategory: InterestItem?,
    formattedDate: String,
    formattedTime: String,
    selectedLocation: String,
    isLoading: Boolean,
    onCommentChange: (String) -> Unit,
    onCategorySelect: (InterestItem) -> Unit,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
    onLocationClick: () -> Unit,
    onCreateClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.create_event_title),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Comment Section
        Text(
            text = stringResource(R.string.create_event_comment),
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = comment,
            onValueChange = onCommentChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            enabled = !isLoading,
            placeholder = {
                Text(
                    text = stringResource(R.string.create_event_comment_placeholder),
                    color = Color.Gray
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurpleAccent,
                unfocusedBorderColor = TextFieldBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = PurpleAccent
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Category Section
        Text(
            text = stringResource(R.string.create_event_category),
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        CategoryCarousel(
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelect = onCategorySelect,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Date and Time Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Date Field
            DateTimeField(
                label = stringResource(R.string.create_event_date),
                value = formattedDate,
                placeholder = "GG/AA/YYYY",
                icon = Icons.Default.CalendarMonth,
                onClick = onDateClick,
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            )

            // Time Field
            DateTimeField(
                label = stringResource(R.string.create_event_time),
                value = formattedTime,
                placeholder = "SS:DD",
                icon = Icons.Default.AccessTime,
                onClick = onTimeClick,
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Location Field
        LocationField(
            location = selectedLocation,
            onClick = onLocationClick,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Create Button
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onCreateClick,
                enabled = !isLoading,
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 2.dp,
                            color = if (isLoading) Color.Gray else Color.White,
                            shape = CircleShape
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
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.create_event_button),
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.create_event_button),
                color = if (isLoading) Color.Gray else Color.White,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun CategoryCarousel(
    categories: List<InterestItem>,
    selectedCategory: InterestItem?,
    onCategorySelect: (InterestItem) -> Unit,
    enabled: Boolean = true
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items(categories) { category ->
            CategoryItem(
                category = category,
                isSelected = category.id == selectedCategory?.id,
                onClick = { onCategorySelect(category) },
                enabled = enabled
            )
        }
    }
}

@Composable
fun CategoryItem(
    category: InterestItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) PurpleAccent else Color.Transparent,
        label = "CategoryBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) PurpleAccent else TextFieldBorder,
        label = "CategoryBorder"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.Gray,
        label = "CategoryText"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(enabled = enabled) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(backgroundColor)
                .border(
                    width = 1.dp,
                    color = borderColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = category.title,
                tint = textColor,
                modifier = Modifier.size(28.dp)
            )
        }

        if (isSelected) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = category.title,
                color = textColor,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DateTimeField(
    label: String,
    value: String,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(
                    width = 1.dp,
                    color = TextFieldBorder,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable(enabled = enabled) { onClick() }
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value.ifEmpty { placeholder },
                color = if (value.isEmpty()) Color.Gray else Color.White,
                fontSize = 14.sp
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun LocationField(
    location: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = 1.dp,
                color = TextFieldBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = location.ifEmpty { stringResource(R.string.create_event_location) },
            color = if (location.isEmpty()) Color.Gray else Color.White,
            fontSize = 14.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerBottomSheet(
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        onDateSelected(date)
                    }
                }
            ) {
                Text("OK", color = PurpleAccent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.create_event_cancel), color = Color.Gray)
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerBottomSheet(
    onTimeSelected: (LocalTime) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = 20,
        initialMinute = 0,
        is24Hour = true
    )

    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BackgroundColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.create_event_enter_time),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(24.dp))

            TimePicker(state = timePickerState)

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.create_event_cancel), color = Color.Gray)
                }
                Spacer(modifier = Modifier.width(16.dp))
                TextButton(
                    onClick = {
                        val time = LocalTime.of(timePickerState.hour, timePickerState.minute)
                        onTimeSelected(time)
                    }
                ) {
                    Text("OK", color = PurpleAccent)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerBottomSheet(
    onLocationSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var searchQuery by remember { mutableStateOf("") }

    // Sample locations - in real app, this would come from an API
    val allLocations = listOf(
        "Istanbul/Turkey" to "Kadıköy",
        "Istanbul/Turkey" to "Maltepe",
        "Istanbul/Turkey" to "Ataşehir",
        "Istanbul/Turkey" to "Beşiktaş",
        "Istanbul/Turkey" to "Üsküdar",
        "Ankara/Turkey" to "Çankaya",
        "Ankara/Turkey" to "Kızılay",
        "İzmir/Turkey" to "Karşıyaka",
        "İzmir/Turkey" to "Alsancak"
    )

    val filteredLocations = if (searchQuery.isBlank()) {
        emptyList()
    } else {
        allLocations.filter { (region, district) ->
            region.contains(searchQuery, ignoreCase = true) ||
                    district.contains(searchQuery, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF5F0FF)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.create_event_location),
                    color = Color.Black,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Location search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.create_event_select_location)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = Color.Gray
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = Color.Gray
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurpleAccent,
                    unfocusedBorderColor = Color.Gray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                shape = RoundedCornerShape(24.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Location list
            filteredLocations.forEach { (region, district) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLocationSelected("$region - $district") }
                        .padding(vertical = 12.dp)
                ) {
                    Text(
                        text = region,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = district,
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun CreateEventScreenPreview() {
    EventFriendTheme {
        CreateEventContent(
            comment = "",
            categories = InterestProvider.allInterests,
            selectedCategory = InterestProvider.allInterests[2],
            formattedDate = "17/08/2023",
            formattedTime = "20:30",
            selectedLocation = "",
            isLoading = false,
            onCommentChange = {},
            onCategorySelect = {},
            onDateClick = {},
            onTimeClick = {},
            onLocationClick = {},
            onCreateClick = {}
        )
    }
}