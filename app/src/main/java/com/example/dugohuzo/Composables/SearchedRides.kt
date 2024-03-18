package com.example.dugohuzo.Composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.*
import androidx.compose.material.*
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.dugohuzo.Chat.ui.auth.AuthViewModel

import com.example.dugohuzo.Groups.Group
import com.example.dugohuzo.Groups.GroupsDataState
import com.example.dugohuzo.Groups.GroupsViewModel
import com.example.dugohuzo.Groups.SearchViewModel
import com.example.dugohuzo.data.*
import com.example.dugohuzo.screens.GroupList
import com.example.dugohuzo.screens.ListPerson
import com.example.dugohuzo.screens.PersonsList

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SearchedRidesDialog(
    authViewModel: AuthViewModel,
    viewModel: RidesViewModel,
    dismissSearchedRidesDialog:()->Unit
) {
    val context = LocalContext.current

    val foundRides by viewModel.foundRides.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    Dialog(
        onDismissRequest = { dismissSearchedRidesDialog() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )

    ) {


        Card(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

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
                        viewModel.setFoundRides(result.data)

                        SearchedRidesList(
                            authViewModel,
                            foundRides as MutableList<Ride>,
                            isSearching,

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
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(32.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {


                    ClickableText(
                        text = AnnotatedString("Cancel"),
                        style = MaterialTheme.typography.body1,
                        onClick = { dismissSearchedRidesDialog() }

                    )

                }
            }
        }
    }
}
@Composable
fun SearchedRidesList (
    authViewModel:AuthViewModel,
    foundRides:MutableList<Ride>,
    isSearching: Boolean,

) {

    if (isSearching) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    } else {


        RideList(
            authViewModel = authViewModel,
            rides = foundRides
        )

    }
}

