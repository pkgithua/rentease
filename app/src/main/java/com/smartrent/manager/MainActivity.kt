package com.smartrent.manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartrent.manager.ui.theme.SmartRentTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SmartRentViewModel by viewModels {
        SmartRentViewModelFactory(application as SmartRentApplication)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartRentTheme {
                SmartRentApp(viewModel = viewModel)
            }
        }
    }
}

class SmartRentViewModelFactory(
    private val application: SmartRentApplication
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SmartRentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SmartRentViewModel(
                application = application,
                repository = application.repository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

