package com.example.dugohuzo.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.*
import java.util.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dugohuzo.Chat.ui.auth.AuthViewModel
import com.example.dugohuzo.Composables.*
import com.example.dugohuzo.Groups.Group
import com.example.dugohuzo.data.*
import com.example.dugohuzo.searchViewModel
import java.time.format.DateTimeFormatter

@Composable
fun StartScreen(
    authViewModel:AuthViewModel,
    ridesViewModel: RidesViewModel,
    viewModel: DugohuzoViewModel,
    navToUserProfile:()->Unit,
    searchedRideViewModel:SearchedRideViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val from by searchedRideViewModel.from.collectAsState()
    val to by searchedRideViewModel.to.collectAsState()
    val pickedDate by searchedRideViewModel.pickedDateState.collectAsState()
    val pickedTime by searchedRideViewModel.pickedTimeState.collectAsState()
    val pickedSeats by searchedRideViewModel.pickedSeats.collectAsState()
    val quarterSelecterDialogState by searchedRideViewModel.quarterSelecterDialogState.collectAsState()
    val groupSelecterDialogState by searchedRideViewModel.groupSelecterDialogState.collectAsState()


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
            FromAndToPicker(
                quarterSelecterDialogState = quarterSelecterDialogState,
                from = from,
                to = to,
                openFromSelecterDialog = { searchedRideViewModel.openFromSelecterDialog() },
                openToSelecterDialog = { searchedRideViewModel.openToSelecterDialog() },
                confirmQuarterSelecterDialog ={searchedRideViewModel.confirmQuarterSelecterDialog(it)},
                closeQuarterSelecterDialog = {searchedRideViewModel.closeQuarterSelecterDialog()}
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
                val placeNumberDialogState by searchedRideViewModel.placeNumberDialogState.collectAsState()
                val pickedSeats by searchedRideViewModel.pickedSeats.collectAsState()
                SelectPlaceNumber(
                    text= "How many places do you need?",
                    pickedSeats = pickedSeats,
                    placeNumberDialogState = placeNumberDialogState,
                    openPlaceNumberDialog = { searchedRideViewModel.openPlaceNumberDialog() },
                    confirmPlaceNumberDialog = { searchedRideViewModel.confirmPickedSeats(it) },
                    dismissPlaceNumberDialog = { searchedRideViewModel.closePlaceNumberDialog() }
                )
                Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))

                Text("|",)
                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = {
                        searchedRideViewModel.changeGroupSelecterDialogState()
                     }
                ) {
                    Text(
                        "Search by group",
                        style = MaterialTheme.typography.body1
                    )
                }
                val searchText by searchedRideViewModel.searchText.collectAsState()
                val groups by searchedRideViewModel.groups.collectAsState()
                val isSearching by searchedRideViewModel.isSearching.collectAsState()
                val items = searchedRideViewModel.items.collectAsState()

                if(groupSelecterDialogState) {
                    GroupSelecterDialog(
                        updateItems = { searchedRideViewModel.updateItems(it)},
                        onSearchTextChange = { searchedRideViewModel.onSearchTextChange(it) },
                        setGroups = {searchedRideViewModel.setGroups(it as MutableList<Group>)},
                        searchText = searchText,
                        groups = groups,
                        isSearching = isSearching,
                        items = items.value,
                        authViewModel = authViewModel,
                        searchViewModel = searchViewModel,
                        confirmGroupSelecterDialog = {
                            viewModel.updateGroups(it)
                            searchedRideViewModel.changeGroupSelecterDialogState()
                        },
                        dismissGroupSelecterDialog = {
                            searchedRideViewModel.changeGroupSelecterDialogState()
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
                        ridesViewModel.updateSearchedRide(
                            SearchedRide(
                                emptyPlaces = pickedSeats,
                                startingP = from,
                                endingP = to,
                                startingTimeStr = DateTimeFormatter
                                    .ofPattern("MMM dd yyyy")
                                    .format(pickedDate),
                                startingDateStr = DateTimeFormatter
                                    .ofPattern("hh:mm")
                                    .format(pickedTime)
                            )
                        )
                        ridesViewModel.changeSearchedRidesDialogState()

                    },
                    icon = {
                        Icon(
                            Icons.Filled.Search,null
                        )
                    },
                    text = { Text("Search") },
                    shape = MaterialTheme.shapes.medium
                )
                val searchedRidesDialogState by ridesViewModel.searchedRidesDialogState.collectAsState()
                if(searchedRidesDialogState) {
                    SearchedRidesDialog(
                        authViewModel = authViewModel,
                        viewModel = ridesViewModel,
                        dismissSearchedRidesDialog = {ridesViewModel.changeSearchedRidesDialogState()}
                    )
                }
            }
        }
    }
    TopSection(
        navToUserProfile = navToUserProfile,
        viewModel = viewModel
    )
}



