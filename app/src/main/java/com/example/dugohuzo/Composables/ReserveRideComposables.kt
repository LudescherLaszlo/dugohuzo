package com.example.dugohuzo.Composables

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.dugohuzo.ViewModels.AuthViewModel
import com.example.dugohuzo.data.Group
import com.example.dugohuzo.R
import com.example.dugohuzo.data.Ride
import com.example.dugohuzo.data.RidesViewModel

@Composable
fun RideList(
    authViewModel: AuthViewModel,
    viewModel: RidesViewModel,
    rides: MutableList<Ride>,
    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(
            rides.filter {
                seeable(it.groups,authViewModel.currentUser!!.email.toString())
            }

        ) { ride ->
            RideListItem(
                ride,
                viewModel =viewModel,
                authViewModel=authViewModel,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

fun seeable(groups:List<Group>?, currentUserEmail:String):Boolean {
    var seeable = false
    if(groups!=null)
    {
        groups.forEach() { group ->
            if (group.members.find { it.email == currentUserEmail } != null) {
                seeable = true
            }
        }
    }
    else
    {
        seeable = true
    }
    return seeable
}


@Composable
fun RideListItem(
    ride: Ride,
    viewModel: RidesViewModel,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        elevation = 4.dp,
        modifier = modifier.padding(8.dp)
    ) {
        Column(
            modifier= Modifier
                .animateContentSize ( animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )

                )


        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {

                Column() {
                    Text(text = "From: " + stringResource(id = ride.startingP.title))
                    Text(text = "To: " + stringResource(id = ride.endingP.title))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ){
                        Icon(
                            painterResource(id = R.drawable.person),
                            "contentDescription",
                            tint = MaterialTheme.colors.secondary,
                            modifier = Modifier.height(16.dp)
                        )

                        Text(text = ride.uploaderName.toString())
                    }

                }
                Spacer(modifier = Modifier.width(32.dp))
                Column(){
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ){
                        Icon(
                            painterResource(id = R.drawable.seat),
                            "contentDescription",
                            tint = Color.White,
                            modifier = Modifier.height(16.dp)
                        )

                        Text(text = ride.emptyPlaces.toString())
                    }

                    Column(){
                        Text(text = ride.startingDateStr!!)
                        Text(text = ride.startingTimeStr!!)
                    }



                }

                Spacer(Modifier.weight(1f))
                RideItemButton(
                    expanded = expanded,
                    onClick = { expanded = !expanded },
                )
            }
            if(expanded) {
                RideDes(
                    ride,
                    viewModel
                )
            }
            val isOpen = viewModel.isOpenReserveDialog.collectAsState()
            val reservedRide = viewModel.reservedRide.collectAsState()
            if(isOpen.value) {
                reserveDialog(
                    {viewModel.closeReserveDialog()
                    },
                    {
                        viewModel.closeReserveDialog()
                        viewModel.reserveRide(reservedRide.value, authViewModel.currentUser!!)
                    },



                    )
            }

        }
    }
}
@Composable
private fun RideItemButton(
    expanded:Boolean,
    onClick:()->Unit
) {
    IconButton(onClick = onClick) {
        Icon(
            if(expanded) {
                painterResource(id = R.drawable.expandless)
            } else {
                painterResource(id = R.drawable.expandmore)
            },
            tint = MaterialTheme.colors.secondary,
            contentDescription = null
        )

    }
}

@Composable
fun RideDes(
    ride: Ride,
    viewModel: RidesViewModel,
    modifier: Modifier = Modifier
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ){
        Column(
            modifier = modifier.padding(
                start = 16.dp,
                top = 8.dp,
                bottom = 16.dp,
                end = 16.dp
            )
        ) {
            Text(
                text = ride.startingPDes.toString(),
                style = MaterialTheme.typography.body1,
            )
            Text(
                text = ride.endingPDes.toString(),
                style = MaterialTheme.typography.body1
            )
            Row(

            ){
                Spacer(Modifier.weight(1f))
                Button(onClick = { viewModel.openReserveDialog(ride) }) {
                    Text(text = "reserve ride")
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
        }

    }
}





@Composable
fun reserveDialog(
    dismissReserveDialog:()->Unit,
    confirmReserveDialog:()->Unit
) {
    Dialog(
        onDismissRequest = {dismissReserveDialog},
    ) {
        Card(
            Modifier
                .height(128.dp)
                .width(512.dp)
                .padding(16.dp)
        ) {
            Column(
                Modifier
                    .padding(16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "You reserved the ride.",
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row (
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End

                ){
                    ClickableText(
                        text = AnnotatedString("Cancel"),
                        style = MaterialTheme.typography.body1,
                        onClick = { dismissReserveDialog() }

                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ClickableText(
                        text = AnnotatedString("Ok"),
                        style = MaterialTheme.typography.body1,
                        onClick = { confirmReserveDialog() }
                    )
                }
            }
        }
    }
}