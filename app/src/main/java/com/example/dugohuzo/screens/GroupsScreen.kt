package com.example.dugohuzo.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.example.dugohuzo.Groups.Group
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.dugohuzo.Chat.ui.auth.AuthViewModel
import com.example.dugohuzo.Composables.RideList
import com.example.dugohuzo.Composables.TopSection
import com.example.dugohuzo.Composables.UserProfileOpener
import com.example.dugohuzo.Groups.GroupsDataState
import com.example.dugohuzo.Groups.SearchViewModel
import com.example.dugohuzo.data.DugohuzoViewModel
import com.example.dugohuzo.data.RidesDataState
import com.example.dugohuzo.data.RidesViewModel

@Composable
fun GroupsScreen(
    navToUserProfile:()->Unit,
    authViewModel: AuthViewModel,
    viewModel:SearchViewModel,
    navToChatRoomScreen:()->Unit,
    darkModeViewModel: DugohuzoViewModel,
    modifier: Modifier
) {
    Card(
        elevation = 4.dp,
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
            .padding(top = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = "Your groups:",
                style = MaterialTheme.typography.subtitle2
            )
            Spacer(modifier = Modifier.height(16.dp))
            Divider(
                thickness = 3.dp,
                //startIndent = 32.dp,
                modifier = Modifier.width(312.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            SetGroupData(
                authViewModel,
                viewModel = viewModel
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center

            ){
                ExtendedFloatingActionButton(
                    onClick = navToChatRoomScreen,
                    icon = {
                        Icon(
                            Icons.Filled.Add, null
                        )
                    },
                    text = { Text("Create group") },
                    shape = MaterialTheme.shapes.medium
                )
            }



        }

    }
    TopSection(
        navToUserProfile = navToUserProfile,
        viewModel = darkModeViewModel
    )
}
@Composable
fun SetGroupData(
    authViewModel: AuthViewModel,
    viewModel: SearchViewModel
) {
    when (val result = viewModel.response.value) {
        is GroupsDataState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is GroupsDataState.Success -> {
            GroupList(
                authViewModel,
                result.data
            )
        }
        is GroupsDataState.Failure -> {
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

@Composable
fun GroupList(
    authViewModel: AuthViewModel,
    groups:MutableList<Group>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        items(
            groups.filter {
            it.members.find { it.email == authViewModel.currentUser?.email}!=null
            }
        ) { group ->
            GroupListItem(
                group,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
@Composable
fun GroupListItem(
    group:Group,
    modifier: Modifier = Modifier
) {


    Column(
        modifier = Modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = group.name,
                modifier = Modifier.weight(1f)
            )
        }
        Divider(
            thickness = 1.dp,

            modifier = Modifier.width(312.dp)
        )

    }
}