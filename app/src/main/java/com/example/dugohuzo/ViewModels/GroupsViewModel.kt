package com.example.dugohuzo.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dugohuzo.Composables.ListGroup
import com.example.dugohuzo.data.Group
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

class GroupsViewModel: ViewModel() {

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





}