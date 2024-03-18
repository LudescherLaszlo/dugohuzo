package com.example.dugohuzo.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.dugohuzo.Chat.ui.auth.AuthViewModel
import com.example.dugohuzo.Composables.*
import com.example.dugohuzo.Groups.Group
import com.example.dugohuzo.Groups.GroupsViewModel
import com.example.dugohuzo.data.DugohuzoViewModel
import com.example.dugohuzo.data.Quarter
import com.example.dugohuzo.data.Ride
import com.example.dugohuzo.searchViewModel
//import com.example.dugohuzo.ui.theme.data.rides
import com.google.firebase.database.FirebaseDatabase
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun AddScreen(
    authViewModel: AuthViewModel,
    groupsViewModel: GroupsViewModel,
    viewModel: DugohuzoViewModel,
    navToUserProfile:()->Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val from by viewModel.from.collectAsState()
    val to by viewModel.to.collectAsState()
    val startingPDes by viewModel.startingPDes.collectAsState()
    val endingPDes by viewModel.endingPDes.collectAsState()
    val pickedDate by viewModel.pickedDateState.collectAsState()
    val pickedTime by viewModel.pickedTimeState.collectAsState()
    val pickedSeats by viewModel.pickedSeats.collectAsState()

    Card(
        modifier = modifier
            .fillMaxSize()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .padding(32.dp)
            .padding(top = 16.dp)

    ) {

        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            val quarterSelecterDialogState by viewModel.quarterSelecterDialogState.collectAsState()
            val from by viewModel.from.collectAsState()
            val to by viewModel.to.collectAsState()
            FromAndToPicker(
                quarterSelecterDialogState = quarterSelecterDialogState,
                from = from,
                to = to,
                openFromSelecterDialog = { viewModel.openFromSelecterDialog() },
                openToSelecterDialog = { viewModel.openToSelecterDialog() },
                confirmQuarterSelecterDialog = { viewModel.confirmQuarterSelecterDialog(it) },
                closeQuarterSelecterDialog = { viewModel.closeQuarterSelecterDialog() }
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = startingPDes,
                onValueChange = { viewModel.updateStartingPDes(it) },
                label = { Text("From") },
                singleLine = true
            )

            OutlinedTextField(
                value = endingPDes,
                onValueChange = { viewModel.updateEndingPDes(it) },
                label = { Text("To") },
                singleLine = true

            )

            Spacer(modifier = Modifier.height(16.dp))
            DateAndTimePicker(
                updatePickedDate = { viewModel.updatePickedDate(it) },
                updatePickedTime = { viewModel.updatePickedTime(it) },
                viewModel = viewModel
            )

            Spacer(modifier = Modifier.height(16.dp))


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),

                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center

            ) {

                val placeNumberDialogState by viewModel.placeNumberDialogState.collectAsState()
                val pickedSeats by viewModel.pickedSeats.collectAsState()
                SelectPlaceNumber(
                    text = "How many empty places do you have in your car?",
                    pickedSeats = pickedSeats,
                    placeNumberDialogState = placeNumberDialogState,
                    openPlaceNumberDialog = { viewModel.openPlaceNumberDialog() },
                    confirmPlaceNumberDialog = { viewModel.confirmPickedSeats(it) },
                    dismissPlaceNumberDialog = { viewModel.closePlaceNumberDialog() }
                )
                Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))

                Text("|",)
                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = {
                        groupsViewModel.changeGroupSelecterDialogState()
                    }
                ) {
                    Text(
                        "Filter by group",
                        style = MaterialTheme.typography.body1
                    )

                }
                val groupSelecterDialogState by groupsViewModel.groupSelecterDialogState.collectAsState()
                val searchText by groupsViewModel.searchText.collectAsState()
                val groups: List<Group> by groupsViewModel.groups.collectAsState()
                val isSearching by groupsViewModel.isSearching.collectAsState()
                val items = groupsViewModel.items.collectAsState()

                if (groupSelecterDialogState) {
                    GroupSelecterDialog(
                        updateItems = { groupsViewModel.updateItems(it) },
                        onSearchTextChange = { groupsViewModel.onSearchTextChange(it) },
                        setGroups = { groupsViewModel.setGroups(it as MutableList<Group>) },
                        searchText = searchText,
                        groups = groups,
                        isSearching = isSearching,
                        items = items.value,
                        authViewModel = authViewModel,
                        searchViewModel = searchViewModel,
                        confirmGroupSelecterDialog = {
                            viewModel.updateGroups(it)
                            groupsViewModel.changeGroupSelecterDialogState()
                        },
                        dismissGroupSelecterDialog = {
                            groupsViewModel.changeGroupSelecterDialogState()
                        }
                    )
                }

            }



            Spacer(modifier = Modifier.height(32.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                ExtendedFloatingActionButton(
                    onClick = {

                        if (authViewModel.currentUser!=null)
                        {
                            addRide(
                                "",
                                pickedSeats,
                                from,
                                to,
                                startingPDes,
                                endingPDes,
                                pickedTime,
                                pickedDate,
                                authViewModel.currentUser!!.displayName!!,
                                authViewModel.currentUser!!.email.toString(),
                                viewModel.groups.value

                            )
                            Toast.makeText(
                                context,
                                "Ride added succesfully",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        else
                        {
                            Toast.makeText(
                                context,
                                "You are not logged in",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    icon = {
                        Icon(
                            Icons.Filled.Add,null
                        )
                    },
                    text = { Text("Upload ride") },
                    shape = MaterialTheme.shapes.medium
                )
            }
        }
    }
    TopSection(
        navToUserProfile = navToUserProfile,
        viewModel = viewModel
    )
}

fun addRide(

    id:String,
    emptyPlaces:Int,
    startingP: Quarter,
    endingP: Quarter,
    startingPDes: String,
    endingPDes: String,
    startingTime: LocalTime,
    startingDate: LocalDate,
    uploaderName:String,
    uploaderEmail: String,
    groups:List<Group>?
){

    val database = FirebaseDatabase.getInstance().reference




    val dateString =  DateTimeFormatter
        .ofPattern("MMM dd yyyy")
        .format(startingDate)

    val timeString =DateTimeFormatter
        .ofPattern("HH:mm")
        .format(startingTime)

    val ride = Ride(
        id = id,
        emptyPlaces = emptyPlaces,
        startingP = startingP,
        endingP = endingP,
        startingPDes = startingPDes,
        endingPDes = endingPDes,
        startingTimeStr = timeString,
        startingDateStr = dateString,
        uploaderName = uploaderName,
        uploaderEmail = uploaderEmail,
        groups = groups
    )


    if (ride != null) {
        database.child("Rides").push().setValue(ride)
    }

}
