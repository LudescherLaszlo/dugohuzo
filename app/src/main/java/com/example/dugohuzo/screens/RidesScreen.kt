package com.example.dugohuzo.screens



import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.materialIcon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.dugohuzo.Chat.ui.auth.AuthViewModel
import com.example.dugohuzo.Composables.RideList
import com.example.dugohuzo.data.RidesDataState
import com.example.dugohuzo.data.RidesViewModel
import com.example.dugohuzo.data.*





@Composable
fun RidesScreen(
    authViewModel: AuthViewModel,
    ridesViewModel: RidesViewModel,
    modifier: Modifier
) {

    SetData(
        authViewModel = authViewModel,
        viewModel = ridesViewModel,
        modifier

        )
}

@Composable
fun SetData(
    authViewModel: AuthViewModel,
    viewModel: RidesViewModel,
    modifier:Modifier
) {
    when (val result = viewModel.response.value) {
        is RidesDataState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is RidesDataState.Success -> {
            RideList(
                authViewModel = authViewModel,
                rides = result.data,
                modifier = modifier
            )
        }
        is RidesDataState.Failure -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = result.message,
                    fontSize = MaterialTheme.typography.h5.fontSize,
                )
            }
        }
        else -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Error Fetching data",
                    fontSize = MaterialTheme.typography.h5.fontSize,
                )
            }
        }
    }
}






