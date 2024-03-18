package com.example.dugohuzo.data

import androidx.lifecycle.ViewModel
import com.example.dugohuzo.Groups.Group
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.*

enum class FromOrToEnum() {
    FROM,
    TO
}

class DugohuzoViewModel: ViewModel() {



    private val _groups = MutableStateFlow<List<Group>?>(null)
    val groups: StateFlow<List<Group>?> get() = _groups

    fun updateGroups(groups:List<Group>){
        _groups.value = groups
    }

    private val _darkMode = MutableStateFlow<Boolean>(true)
    val darkMode: StateFlow<Boolean> get() = _darkMode

    fun changeDarkMode(){
        _darkMode.value = !_darkMode.value
    }

    private val _startingPDes = MutableStateFlow<String>("")
    val startingPDes: StateFlow<String> get() = _startingPDes
    private val _endingPDes = MutableStateFlow<String>("")
    val endingPDes: StateFlow<String> get() = _endingPDes

    fun updateStartingPDes(str:String) {
        _startingPDes.value = str
    }
    fun updateEndingPDes(str:String) {
        _endingPDes.value = str
    }


    /*
    private val _expanded = MutableStateFlow<Boolean>(false)
    val expanded: StateFlow<Boolean> get() = _expanded

    fun updateExpanded(bool:Boolean) {
        _expanded.value = bool
    }*/

    private val _quarterSelecterDialogState = MutableStateFlow<Boolean>(false)
    val quarterSelecterDialogState: StateFlow<Boolean> get() = _quarterSelecterDialogState

    private val _fromOrTo = MutableStateFlow<Boolean>(false)
    val fromOrTo: StateFlow<Boolean> get() = _fromOrTo

    fun updateFromOrTo(fromOrToEnum: FromOrToEnum) {
        _fromOrTo.value = fromOrToEnum != FromOrToEnum.FROM

    }

    fun confirmQuarterSelecterDialog(selectedQuarter: Quarter) {
        _quarterSelecterDialogState.value = false
        if(fromOrTo.value) _to.value = selectedQuarter
        else _from.value = selectedQuarter
        _pickedQuarter.value = selectedQuarter
    }
    fun openFromSelecterDialog() {
        _quarterSelecterDialogState.value = true
        updateFromOrTo(FromOrToEnum.FROM)
    }
    fun openToSelecterDialog() {
        _quarterSelecterDialogState.value = true
        updateFromOrTo(FromOrToEnum.TO)
    }

    fun closeQuarterSelecterDialog() {
        _quarterSelecterDialogState.value = false
    }

    private val _from = MutableStateFlow<Quarter>(Quarter.KOZPONT)
    val from: StateFlow<Quarter> get() = _from

    private val _to = MutableStateFlow<Quarter>(Quarter.KOZPONT)
    val to: StateFlow<Quarter> get() = _to

    private val _pickedQuarter = MutableStateFlow<Quarter>(Quarter.KOZPONT)
    val pickedQuarter: StateFlow<Quarter> get() = _pickedQuarter

    fun updateFrom (from: Quarter) {
        _from.value = from
    }

    fun updateTo (to: Quarter) {
        _from.value = to
    }


    //EmptySeatPicker

    private val _pickedSeats = MutableStateFlow<Int>(1)
    val pickedSeats: StateFlow<Int> get() = _pickedSeats

    fun confirmPickedSeats(it:Int) {
        _placeNumberDialogState.value = false
        _pickedSeats.value = it
    }


    private val _placeNumberDialogState = MutableStateFlow<Boolean>(false)
    val placeNumberDialogState: StateFlow<Boolean> get() = _placeNumberDialogState

    fun openPlaceNumberDialog() {
        _placeNumberDialogState.value = true
    }
    fun closePlaceNumberDialog() {
        _placeNumberDialogState.value = false
    }

    //DateAndTimePicker

    private val _pickedDateState = MutableStateFlow<LocalDate>(LocalDate.now())
    val pickedDateState: StateFlow<LocalDate> get() = _pickedDateState


    private val _pickedTimeState = MutableStateFlow<LocalTime>(LocalTime.now())
    val pickedTimeState: StateFlow<LocalTime> get() = _pickedTimeState


    fun updatePickedDate ( pickedDate: LocalDate) {
        _pickedDateState.value = pickedDate

    }
    fun updatePickedTime ( pickedTime: LocalTime) {
        _pickedTimeState.value = pickedTime
    }

}




