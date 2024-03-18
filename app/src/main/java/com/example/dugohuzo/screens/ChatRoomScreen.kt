package com.example.dugohuzo.screens

import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dugohuzo.Chat.data.Person
import com.example.dugohuzo.Chat.data.UsersDataState
import com.example.dugohuzo.Chat.data.UsersViewModel
import com.example.dugohuzo.Groups.SearchViewModel
import org.intellij.lang.annotations.JdkConstants.HorizontalAlignment


@Composable
fun ChatRoomScreen(
    navToCreateGroupScreen:()->Unit,
    userViewModel: UsersViewModel,
    viewModel: SearchViewModel,
    modifier: Modifier
) {
    val context = LocalContext.current

    val searchText by viewModel.searchText.collectAsState()
    val persons by viewModel.persons.collectAsState()
    val isSearching  by viewModel.isSearching.collectAsState()


    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)

    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Select the members of the group",
                style = MaterialTheme.typography.subtitle2
            )
            Spacer(modifier = Modifier.width(8.dp))
           Button(
               onClick =  {
                   navToCreateGroupScreen()
                          },

           ) {
                   Text(
                       text = "done",
                       style = MaterialTheme.typography.button
                   )

           }
        }
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = searchText,
            onValueChange = viewModel::onSearchTextChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = "Search") }
        )
        Spacer(modifier = Modifier.height(16.dp))

    when (val result = userViewModel.response.value) {
            is UsersDataState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UsersDataState.Success -> {
                viewModel.setPersons(result.data)
                if(searchText=="")
                {
                    PersonsList(
                        persons = result.data,
                        isSearching = false,
                        viewModel = viewModel,
                        modifier = modifier,
                    )
                } else
                {
                    PersonsList(
                        persons = persons,
                        isSearching = isSearching,
                        viewModel = viewModel,
                        modifier = modifier
                    )
                }
            }
            is UsersDataState.Failure -> {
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
}
@Composable
fun PersonsList (
    persons:List<Person>,
    isSearching: Boolean,
    viewModel: SearchViewModel,
    modifier:Modifier
) {

    if (isSearching) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    } else {
        var items: List<ListPerson> by remember {
            mutableStateOf(
                persons.map {
                    ListPerson(
                        person = it,
                        isSelected = false
                    )
                }
            )
        }

        Card(
            elevation = 4.dp,
            modifier = Modifier
                //.padding(8.dp)
                .fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                items(items.size) { i ->
                    Column(
                        modifier = Modifier .padding(start=16.dp,end =16.dp),
                    ){
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top=8.dp,bottom = 8.dp)
                                .clickable {
                                    items = items.mapIndexed { j, item ->
                                        if (i == j) {
                                            item.copy(isSelected = !item.isSelected)
                                        } else item
                                    }
                                    viewModel.updateItems(items as MutableList<ListPerson>)
                                },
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
                            Text(text = items[i].person.name)
                        }
                        Divider(thickness = 1.dp)
                    }
                }
            }
        }
    }
}
data class ListPerson(
    val person: Person,
    var isSelected: Boolean
)





@Composable
fun PersonSelecterItem(
    person: Person,
    modifier: Modifier = Modifier
) {
    /*LazyColumn(
modifier = Modifier
.fillMaxWidth()
.weight(1f)
) {
    items(persons) { person ->
        PersonSelecterItem(person,modifier = Modifier.fillMaxWidth())
    }
}*/
    Card(
        elevation = 4.dp,
        modifier = modifier.padding(8.dp)
    ) {
        Column(
            modifier = Modifier
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
               Text (
                   text = person.name,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.weight(1f))
            }

        }
    }
}








/*
@Composable
fun ChatRoomScreen(
    viewModel: DugohuzoViewModel,
    modifier: Modifier = Modifier
) {
    Text(text = "Chat")
    val title by viewModel.titleInputFlow.collectAsState()
    Content(title = title,
        onTitleChange = {
                 viewModel.setTitle(it)
                },
        onResetClicked = { viewModel.resetTitle() })
}
@Composable
fun Content(
    title: String,
    onTitleChange: (String) -> Unit,
    onResetClicked: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = title,
            onValueChange = { onTitleChange(it) },
            label = { Text(text = "Title") },
            textStyle = MaterialTheme.typography.body1,
            singleLine = true
        )
        OutlinedButton(onClick = { onResetClicked() },
            modifier = Modifier.padding(16.dp)) {
            Text("Reset")
        }
    }
}
 */