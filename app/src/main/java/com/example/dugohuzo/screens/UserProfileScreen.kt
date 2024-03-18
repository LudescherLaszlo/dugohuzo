package com.example.dugohuzo.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.dugohuzo.Chat.ui.auth.AuthViewModel
import com.example.dugohuzo.DugohuzoScreen
import com.example.dugohuzo.R
import com.example.dugohuzo.ui.theme.DugohuzoTheme
import org.intellij.lang.annotations.JdkConstants.HorizontalAlignment

@Composable
fun UserProfileScreen(
    navToStartScreen: () -> Unit,
    navToLogInScreen: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel,

) {
    val context = LocalContext.current
    Card(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(16.dp)
                .padding(top = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Your account: ",
                style = MaterialTheme.typography.headlineSmall,

                )

            Text(
                text = viewModel.currentUser?.displayName ?: "",
                style = MaterialTheme.typography.displaySmall,
            )
            if (viewModel.currentUser != null) {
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
                            text = stringResource(id = R.string.name),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(0.3f),

                            )

                        Text(
                            text = viewModel?.currentUser?.displayName ?: "",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(0.7f),

                            )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                    ) {
                        Text(
                            text = stringResource(id = R.string.email),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(0.3f),

                            )

                        Text(
                            text = viewModel?.currentUser?.email ?: "",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(0.7f),

                            )
                    }
                }
            }
            else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text( text = "You are not logged in yet")
                }
            }

            ExtendedFloatingActionButton(
                onClick = {
                    if (viewModel.currentUser == null)
                        navToLogInScreen()
                    else {
                        viewModel?.logout()
                        navToStartScreen()

                        Toast.makeText(
                            context,
                            "Logged out",
                            Toast.LENGTH_LONG
                        ).show()

                    }

                },
                text = {
                    if (viewModel.currentUser == null)

                        Text(
                            text = "Log in",
                            style = androidx.compose.material.MaterialTheme.typography.subtitle1
                        )
                    else
                        Text(
                            "Log out",
                            style = androidx.compose.material.MaterialTheme.typography.subtitle1
                        )

                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 64.dp, bottom = 16.dp),
                shape = androidx.compose.material.MaterialTheme.shapes.medium

                )


        }
    }
}
