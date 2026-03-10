package com.example.dugohuzo.Composables

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Face
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.dugohuzo.R
import com.example.dugohuzo.data.RideDataSelecterViewModel
import com.example.dugohuzo.data.Quarter
import com.example.dugohuzo.data.*
import com.vanpra.composematerialdialogs.MaterialDialog
import com.vanpra.composematerialdialogs.datetime.date.datepicker
import com.vanpra.composematerialdialogs.datetime.time.timepicker
import com.vanpra.composematerialdialogs.rememberMaterialDialogState
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter





@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PlaceNumberDialog(
    text:String,
    defaultSeats:Int,
    confirmPlaceNumberDialog:(Int)->Unit,
    dismissPlaceNumberDialog:()->Unit,

){
  var pickedSeats by remember{ mutableStateOf(defaultSeats)}
    Dialog(
        onDismissRequest = { dismissPlaceNumberDialog },
    properties = DialogProperties(
        usePlatformDefaultWidth = false
    )

        ) {
        Card(
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier
                .padding(16.dp)
                ,
                verticalArrangement = Arrangement.spacedBy(16.dp)

            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ){
                    Text(text = text,
                    style = MaterialTheme.typography.h6
                        )
                }
                Spacer(modifier = Modifier.width(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {


                   Button(onClick = { pickedSeats=1 }) {
                        Text(text = "1")
                    }
                    Button(onClick = {  pickedSeats=2}) {
                        Text(text = "2")
                    }
                    Button(onClick = {  pickedSeats=3 }) {
                        Text(text = "3")
                    }
                    Button(onClick = {  pickedSeats=4 }) {
                        Text(text = "4")
                    }

                }
                Spacer(modifier = Modifier.width(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(painterResource(id = R.drawable.seat),contentDescription = null,
                    modifier = Modifier.height(32.dp))
                    Text(
                        text = "${ pickedSeats}",
                        style = MaterialTheme.typography.h4
                    )
                }
                Spacer(modifier = Modifier.width(32.dp))
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End) {


                    ClickableText(
                        text = AnnotatedString("Cancel"),
                        style = MaterialTheme.typography.body1,
                       onClick = {dismissPlaceNumberDialog()}

                            )
                    Spacer(modifier = Modifier.width(8.dp))
                    ClickableText(
                        text = AnnotatedString("Ok"),
                        style = MaterialTheme.typography.body1,
                        onClick ={ confirmPlaceNumberDialog(pickedSeats )}
                    )


                }
            }
        }
    }
}


@Composable
fun SelectPlaceNumber(
    text:String,
    pickedSeats:Int,
    placeNumberDialogState:Boolean,
    openPlaceNumberDialog:()->Unit,
    confirmPlaceNumberDialog:(Int)->Unit,
    dismissPlaceNumberDialog:()->Unit
){



    Column(
        modifier = Modifier
            .padding(4.dp)
            .wrapContentSize(Alignment.Center)
            .background(Color.Transparent),
        verticalArrangement = Arrangement.Center,

    ) {
        Row(
        horizontalArrangement = Arrangement.Center)
        {
            IconButton(modifier = Modifier.then(Modifier.size(24.dp)),
                onClick = { openPlaceNumberDialog() }
            ) {
                Icon(
                    painterResource(id = R.drawable.seat),
                    "contentDescription",
                     tint =MaterialTheme.colors.onPrimary

                )
            }
            Text("${pickedSeats}")
        }
        if(placeNumberDialogState) {
            PlaceNumberDialog(
                text,
                pickedSeats,
                confirmPlaceNumberDialog ={ confirmPlaceNumberDialog(it)},
                dismissPlaceNumberDialog = {dismissPlaceNumberDialog()}
            )

        }
    }





}

@Composable
fun UserProfileOpener(
    navToUserProfile:()->Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .background(Color.Transparent),
        verticalArrangement = Arrangement.Top
    ) {
        IconButton(modifier = Modifier.size(32.dp),
            onClick =  navToUserProfile
        ) {
            Icon(
                Icons.Rounded.Face,
                "contentDescription",
                tint = MaterialTheme.colors.secondary,
            modifier = Modifier.size(28.dp)
                )
        }


    }

}
@Composable
fun DarkModeIcon(
    viewModel: RideDataSelecterViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .background(Color.Transparent),
        verticalArrangement = Arrangement.Top
    ) {
        IconButton(modifier = Modifier.size(30.dp),
            // then(Modifier.size(64.dp)),
            onClick = { viewModel.changeDarkMode() }
        ) {
            Icon(
                painter = painterResource(id = R.drawable.darkmode),
                "contentDescription",
                tint = MaterialTheme.colors.secondary,
                modifier = Modifier.size(28.dp)
            )
        }


    }

}

@Composable
fun DateAndTimePicker (
    updatePickedDate:(LocalDate)->Unit,
    updatePickedTime:(LocalTime)->Unit,
    viewModel: RideDataSelecterViewModel
) {
    val dateDialogState = rememberMaterialDialogState()
    val timeDialogState = rememberMaterialDialogState()
    val context = LocalContext.current

    val pickedDate by viewModel.pickedDateState.collectAsState()
    val pickedTime by viewModel.pickedTimeState.collectAsState()

    val formattedDate: String by remember {
        derivedStateOf {
            DateTimeFormatter
                .ofPattern("MMM dd yyyy")
                .format(pickedDate)
        }

    }
    val formattedTime by remember {
        derivedStateOf {
            DateTimeFormatter
                .ofPattern("hh:mm")
                .format(pickedTime)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(onClick = {
            dateDialogState.show()
        }) {
            Icon(painter = painterResource(id = R.drawable.calendar),
                contentDescription = null)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Button(onClick = {
            timeDialogState.show()
        }) {

            Text(

                text =  formattedTime
            )
        }
    }
    MaterialDialog(
        dialogState = dateDialogState,
        buttons = {
            positiveButton(text = "Ok") {
                Toast.makeText(
                    context,
                    "date picked",
                    Toast.LENGTH_LONG
                ).show()
            }
            negativeButton(text = "Cancel")
        }
    ) {
        datepicker(
            initialDate = LocalDate.now(),
            title = "Pick starting date",
            allowedDateValidator = {
                it >= LocalDate.now()
            }
        ) {
            updatePickedDate(it)

        }
    }
    MaterialDialog(
        dialogState = timeDialogState,
        buttons = {
            positiveButton(text = "Ok") {
                Toast.makeText(
                    context,
                    "time picked",
                    Toast.LENGTH_LONG
                ).show()
            }
            negativeButton(text = "Cancel")
        }
    ) {
        timepicker(
            initialTime = LocalTime.NOON,
            title = "Pick starting time",
            timeRange =     if(LocalDate.now()==pickedDate)
            { LocalTime.now()..LocalTime.MAX}
            else LocalTime.MIDNIGHT..LocalTime.MAX,
            // colors = TimePickerDefaults.colors(activeBackgroundColor = Color.Red)
        ) {
            updatePickedTime(it)
            Toast.makeText(
                context,
                deleteEndOfString(it.toString(),5),
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
fun deleteEndOfString(text: String, position: Int): String {
    // Return the substring from the beginning of the string to the provided position (exclusive)
    return text.substring(0, position)
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun QuarterSelecterDialog(
    @StringRes stringRes: Int,
    confirmQuarterSelecterDialog:(Quarter)->Unit,
    dismissQuarterSelecterDialog:()->Unit,

    ) {
    var pickedQuarter by remember { mutableStateOf(Quarter.values()[1]) }
    val (selectedOption, onOptionSelected) = remember { mutableStateOf(Quarter.values()[1] ) }
    Dialog(
        onDismissRequest = { dismissQuarterSelecterDialog },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(stringRes),
                        style = MaterialTheme.typography.h6
                    )
                }
                Spacer(modifier = Modifier.width(32.dp))

                Column {
                    Quarter.values().forEach { quarter ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = (quarter == selectedOption),
                                    onClick = {
                                        onOptionSelected(quarter)
                                    }
                                )
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (quarter == selectedOption),
                                onClick = { onOptionSelected(quarter) }
                            )
                            Text(
                                text = stringResource(id = quarter.title),
                                style = MaterialTheme.typography.body1.merge(),
                                modifier = Modifier.padding(start = 16.dp)
                            )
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
                            onClick = { dismissQuarterSelecterDialog() }

                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        ClickableText(
                            text = AnnotatedString("Ok"),
                            style = MaterialTheme.typography.body1,
                            onClick = { confirmQuarterSelecterDialog(selectedOption) }
                        )


                    }
                }
            }
        }
    }
}
@Composable
fun FromAndToPicker (
    quarterSelecterDialogState:Boolean,
    from:Quarter,
    to:Quarter,
    openFromSelecterDialog:()->Unit,
    openToSelecterDialog:()->Unit,
    confirmQuarterSelecterDialog:(Quarter)->Unit,
    closeQuarterSelecterDialog: () -> Unit
) {


    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start) {
    OutlinedButton(
        onClick = { openFromSelecterDialog() },


        ) {
        Text(
            text = "From: " + stringResource(id = from.title),
            style = MaterialTheme.typography.body1,
            textAlign = TextAlign.End,
            color =  MaterialTheme.colors.onSurface
        )
    }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End) {
    OutlinedButton(
        onClick = { openToSelecterDialog() },


    ) {
        Text(
            text = "To: " + stringResource(id = to.title),
            style = MaterialTheme.typography.body1,
            textAlign = TextAlign.End,
            color =  MaterialTheme.colors.onSurface
        )
    }
    }

    if(quarterSelecterDialogState) {
        QuarterSelecterDialog(
            stringRes = R.string.start,
            confirmQuarterSelecterDialog ={confirmQuarterSelecterDialog(it)},
            dismissQuarterSelecterDialog = {closeQuarterSelecterDialog()}
        )

    }
}

@Composable
fun TopSection(
    navToUserProfile:()->Unit,
    viewModel: RideDataSelecterViewModel
){
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ){
        UserProfileOpener(navToUserProfile = navToUserProfile)
        DarkModeIcon(viewModel)
        Spacer(modifier = Modifier.width(8.dp))
    }
}


