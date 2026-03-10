package com.example.dugohuzo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.dugohuzo.ViewModels.AuthViewModel
import com.example.dugohuzo.ui.theme.DugohuzoTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    private val authViewModel by viewModels<AuthViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DugohuzoTheme {

                    DugohuzoApp(authViewModel)

            }
        }

    }
}

