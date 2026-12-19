package com.nxt.fieldsync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import com.nxt.fieldsync.presentation.FieldSyncNavigation
import com.nxt.fieldsync.presentation.VisitsViewModel
import com.nxt.fieldsync.ui.theme.FieldSyncTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: VisitsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FieldSyncTheme {
                FieldSyncNavigation(viewModel)
            }
        }
    }
}