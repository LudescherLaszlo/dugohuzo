package com.example.dugohuzo.Chat.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.dugohuzo.ViewModels.AuthViewModel
import com.example.dugohuzo.DugohuzoScreen
import com.example.dugohuzo.R


@Composable
fun AuthHomeScreen(
    viewModel: AuthViewModel,
    navController: NavHostController,
    modifier:Modifier
) {

   Card(modifier = modifier
       .fillMaxSize()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(top = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = stringResource(id = R.string.welcome_back),
                style = MaterialTheme.typography.h4,

                )

            Text(
                text = viewModel.currentUser?.displayName ?: "",
                style = MaterialTheme.typography.h6,

                )
            Spacer(modifier = Modifier.height(128.dp))


            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = stringResource(id = R.string.name) + ":",
                        style = MaterialTheme.typography.subtitle1,
                        modifier = Modifier.weight(0.3f),

                        )

                    Text(
                        text = viewModel?.currentUser?.displayName ?: "",
                        style = MaterialTheme.typography.subtitle1,
                        modifier = Modifier.weight(0.7f),

                        )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = stringResource(id = R.string.email) + ":",
                        style = MaterialTheme.typography.subtitle1,
                        modifier = Modifier.weight(0.3f),

                        )

                    Text(
                        text = viewModel?.currentUser?.email ?: "",
                        style = MaterialTheme.typography.subtitle1,
                        modifier = Modifier.weight(0.7f),

                        )
                }

                ExtendedFloatingActionButton(
                    onClick = {

                        navController.navigate(DugohuzoScreen.Start.name) {
                            popUpTo(DugohuzoScreen.Start.name) { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 64.dp),
                    text = { Text(text = "Ok") },
                    shape = MaterialTheme.shapes.medium

                )
            }
        }
    }
}
