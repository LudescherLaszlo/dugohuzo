package com.example.dugohuzo.screens

import com.example.dugohuzo.Chat.data.Person
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.*
import androidx.compose.material.*
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.dugohuzo.Chat.ui.auth.AuthViewModel
import com.example.dugohuzo.Groups.Group
import com.example.dugohuzo.Groups.SearchViewModel
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.auth.User
import kotlinx.coroutines.flow.filter

@Composable
fun CreateGroupScreen(
    authViewModel: AuthViewModel,
    viewModel: SearchViewModel,
    navToGroupsScreen:()->Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current


    val groupName = viewModel.groupName.collectAsState()
    val items = viewModel.items.collectAsState()


        val currentUserPerson = Person(
            authViewModel.currentUser!!.providerId,
            authViewModel.currentUser!!.email.toString(),
            authViewModel.currentUser!!.displayName.toString()
        )
        val currentUserListPerson: ListPerson = ListPerson(currentUserPerson, true)
        // items.value.add(currentUserListPerson)
       // viewModel.updateItems( items.value )






    val members: MutableList<ListPerson> = items.value.filter {  it.isSelected} as MutableList<ListPerson>
    if(members.find { it.person == currentUserListPerson.person }==null) members.add(currentUserListPerson)
    Card(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ){
        Column(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        ) {

            Spacer(modifier = Modifier.height(16.dp))


                TextField(
                    value = groupName.value,
                    onValueChange = {viewModel.onGroupNameChange(it)},
                        label = {Text( "Group name") },
                        textStyle = MaterialTheme.typography.body1,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                )


            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Group members:",
                style = MaterialTheme.typography.subtitle2
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()

            ) {
                items(members) { item ->
                    MembersListItem(
                        item,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

        }
        
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Bottom){
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom
            ) {
                ExtendedFloatingActionButton(
                    text = { Text(text = "Create group") },
                    onClick = {

                        if(authViewModel.currentUser!=null) {
                            if (groupName.value != "")
                                createGroup(
                                    groupName = groupName.value,
                                    membersList = members
                                )
                            else
                                createGroup(
                                    groupName = "Group",
                                    membersList = members
                                )
                            Toast.makeText(
                                context,
                                "Group created",
                                Toast.LENGTH_LONG
                            ).show()
                        } else
                        {
                            Toast.makeText(
                                context,
                                "You are not logged in",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        viewModel.onGroupNameChange("")
                        items.value.forEach(){
                            it.isSelected = false
                        }
                        viewModel.updateItems(items.value)
                        navToGroupsScreen()

                    }
                        )

            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

}
@Composable
fun MembersListItem(
    item:ListPerson,
    modifier: Modifier = Modifier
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
                    text = item.person.name,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.weight(1f))
            }

        }
}

fun createGroup(
    groupName:String,
    membersList:MutableList<ListPerson>
) {

    val database = FirebaseDatabase.getInstance().reference
    val members:MutableList<Person> = membersList.map { it.person } as MutableList<Person>
    val group = Group("",groupName,members)
    database.child("Groups").push().setValue(group)

}

