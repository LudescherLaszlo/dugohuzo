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
import com.example.dugohuzo.data.Quarter
import com.example.dugohuzo.screens.GroupList
import com.example.dugohuzo.screens.ListPerson
import com.example.dugohuzo.screens.PersonsList

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun GroupSelecterDialog(
    updateItems:(MutableList<ListGroup>)->Unit,
    onSearchTextChange:(String)->Unit,
    setGroups:(List<Group>)->Unit,
    searchText:String,
    groups:List<Group>,
    isSearching: Boolean,
    items:List<ListGroup>,
    authViewModel: AuthViewModel,
    searchViewModel: SearchViewModel,
    confirmGroupSelecterDialog:(List<Group>)->Unit,
    dismissGroupSelecterDialog:()->Unit,
    ) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = { dismissGroupSelecterDialog() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )

    ) {


        Card(
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)

            ) {
                Spacer(modifier = Modifier.height(16.dp))
                TextField(
                    value = searchText,
                    onValueChange = { onSearchTextChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text = "Search") }
                )


                when (val result = searchViewModel.response.value) {
                    is GroupsDataState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is GroupsDataState.Success -> {
                        setGroups(result.data)
                        if(searchText=="") {
                            GroupsList(

                                result.data.filter {
                                    it.members.find { it.email == authViewModel.currentUser?.email}!=null
                                },
                                isSearching,
                                updateItems
                            )
                        }
                        else
                        {
                        GroupsList(
                            groups,
                            isSearching,
                            updateItems
                        )
                        }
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
                Spacer(modifier = Modifier.width(32.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {


                    ClickableText(
                        text = AnnotatedString("Cancel"),
                        style = MaterialTheme.typography.body1,
                        onClick = { dismissGroupSelecterDialog() }

                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ClickableText(
                        text = AnnotatedString("Ok"),
                        style = MaterialTheme.typography.body1,
                        onClick = {
                            val groupItems = items.filter {  it.isSelected}
                            var selectedGroups: List<Group> =groupItems
                                .map {
                                it.group
                            }
                            confirmGroupSelecterDialog(
                                selectedGroups
                            )
                        }
                    )


                }
            }
        }
    }
}
@Composable
fun GroupsList (
    groups:List<Group>,
    isSearching: Boolean,
    updateItems:(MutableList<ListGroup>)->Unit
) {

    if (isSearching) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    } else {

        var items: List<ListGroup> by remember {
            mutableStateOf(
                groups.map {
                    ListGroup(
                        group = it,
                        isSelected = false
                    )
                }
            )
        }
        Column(
            modifier = Modifier
                //.padding(start=16.dp,end=16.dp)
                .fillMaxWidth()
        ) {

            Text(
                text = "Select groups:",
                style = MaterialTheme.typography.subtitle2
            )
            Spacer(modifier = Modifier.height(16.dp))
            Divider(
                thickness = 3.dp,
                modifier = Modifier.width(312.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
            ) {

                items(items.size) { i ->
                    Column(

                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    items = items.mapIndexed { j, item ->
                                        if (i == j) {
                                            item.copy(isSelected = !item.isSelected)
                                        } else item
                                    }
                                    updateItems(items as MutableList<ListGroup>)
                                }
                                .padding(top = 8.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {


                            if (items[i].isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colors.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(text = items[i].group.name)

                        }
                        Divider(thickness = 1.dp)
                    }
                }
            }
        }

    }
}
data class ListGroup(
    val group: Group,
    var isSelected: Boolean
)
