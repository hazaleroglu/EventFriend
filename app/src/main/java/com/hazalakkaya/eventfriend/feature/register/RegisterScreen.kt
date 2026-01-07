package com.hazalakkaya.eventfriend.feature.register

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: ()-> Unit,
    onBackClick: ()-> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {

}