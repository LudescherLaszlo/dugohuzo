package com.example.dugohuzo.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dugohuzo.Composables.ListGroup
import com.example.dugohuzo.data.Group
import com.example.dugohuzo.data.FromOrToEnum
import com.example.dugohuzo.data.Quarter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import java.time.LocalTime

class SearchedRideViewModel: ViewModel() {
    //---------------------------------------------------------------
    //group selecter dialog
    private val _groupSelecterDialogState = MutableStateFlow<Boolean>(false)
    val groupSelecterDialogState: StateFlow<Boolean> get() = _groupSelecterDialogState

    fun changeGroupSelecterDialogState(){
        _groupSelecterDialogState.value = !_groupSelecterDialogState.value
    }

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()


    private var _groups = MutableStateFlow<MutableList<Group>>(mutableListOf())

    val groups = searchText
        .debounce(500L)
        .onEach { _isSearching.update { true } }
        .combine(_groups) { text, group ->
            if (text.isBlank()) {
                group
            } else {
                delay(2000L)
                group.filter {
                    it.doesMatchSearchQuery(text)
                }
            }
        }
        .onEach { _isSearching.update { false } }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            _groups.value
        )


    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }
    fun setGroups(groups: MutableList<Group>) {
        _groups.value = groups
    }


    private val _items = MutableStateFlow<MutableList<ListGroup>>(mutableListOf())
    val items: StateFlow<MutableList<ListGroup>> get() = _items

    fun updateItems(it:MutableList<ListGroup>) {
        _items.value = it
    }




    //-----------------------------------------------------------------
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


    private val _pickedSeats = MutableStateFlow<Int>(1)
    val pickedSeats: StateFlow<Int> get() = _pickedSeats

    fun confirmPickedSeats(it:Int) {
        closePlaceNumberDialog()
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