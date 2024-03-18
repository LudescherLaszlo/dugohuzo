package com.example.dugohuzo.Groups

import android.content.ContentValues
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dugohuzo.Chat.data.Person
import com.example.dugohuzo.data.Ride
import com.example.dugohuzo.screens.ListPerson
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ktx.getValue
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class SearchViewModel: ViewModel() {

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()


    private var _persons = MutableStateFlow<MutableList<Person>>(mutableListOf())

    val persons = searchText
                .debounce(500L)
                .onEach { _isSearching.update { true } }
                .combine(_persons) { text, persons ->
                    if (text.isBlank()) {
                        persons
                    } else {
                        delay(2000L)
                        persons.filter {
                            it.doesMatchSearchQuery(text)
                        }
                    }
                }
                .onEach { _isSearching.update { false } }
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    _persons.value
                )


    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }
    fun setPersons(persons: MutableList<Person>) {
        _persons.value = persons
    }


    private val _items = MutableStateFlow<MutableList<ListPerson>>(mutableListOf())
    val items: StateFlow<MutableList<ListPerson>> get() = _items

    fun updateItems(it:MutableList<ListPerson>) {
        _items.value = it
    }

    private val _groupName = MutableStateFlow<String>("")
    val groupName: StateFlow<String> get() = _groupName
    fun onGroupNameChange(text: String) {
        _groupName.value = text
    }
    //fetching groups from firestore



    private val _groups = MutableStateFlow<MutableList<Group>>(mutableListOf())
    val groups: StateFlow<MutableList<Group>> get() = _groups

    val response: MutableState<GroupsDataState> = mutableStateOf(GroupsDataState.Empty)

    fun updateGroups(groups: MutableList<Group> ) {
        _groups.value = groups
    }
    fun addNewPersonToUsers(group: Group ) {
        _groups.value.add(group)
    }

    init {
        getData(_groups.value)
    }
    private fun getData(groups: MutableList<Group>){
        viewModelScope.launch {
            updateGroups( getDataFromFireStore(groups))

        }
    }

    suspend fun getDataFromFireStore(groups: MutableList<Group>): MutableList<Group>{

        val usersRef = FirebaseDatabase.getInstance().getReference("Groups")
        response.value = GroupsDataState.Loading
        val childEventListener = object : ChildEventListener {
            override fun onChildAdded(dataSnapshot: DataSnapshot, previousChildName: String?) {
                Log.d(ContentValues.TAG, "onChildAdded:" + dataSnapshot.key!!)

                // A new ride has been added, add it to the displayed list
                val group = dataSnapshot.getValue<Group>()
                val groupKey = dataSnapshot.key
                if (groupKey != null && group != null) {
                    group.id = groupKey
                }

                if (groups.find { it.id ==groupKey } == null) {
                    if (groupKey != null) {
                        if (group != null) {
                            addNewPersonToUsers(group)
                        }
                    }
                }
                response.value = GroupsDataState.Success(groups)
                // ...
            }

            override fun onChildChanged(dataSnapshot: DataSnapshot, previousChildName: String?) {
                Log.d(ContentValues.TAG, "onChildChanged: ${dataSnapshot.key}")

                // A comment has changed, use the key to determine if we are displaying this
                // comment and if so displayed the changed comment.
                //  val newComment = dataSnapshot.getValue<Comment>()
                //val commentKey = dataSnapshot.key

                // ...
            }

            override fun onChildRemoved(dataSnapshot: DataSnapshot) {
                Log.d(ContentValues.TAG, "onChildRemoved:" + dataSnapshot.key!!)

                // A comment has changed, use the key to determine if we are displaying this
                // comment and if so remove it.
                // val commentKey = dataSnapshot.key

                // ...
            }

            override fun onChildMoved(dataSnapshot: DataSnapshot, previousChildName: String?) {
                Log.d(ContentValues.TAG, "onChildMoved:" + dataSnapshot.key!!)

                // A comment has changed position, use the key to determine if we are
                // displaying this comment and if so move it.
                //  val movedComment = dataSnapshot.getValue<Comment>()
                //  val commentKey = dataSnapshot.key

                // ...
            }

            override fun onCancelled(databaseError: DatabaseError) {
                Log.w(ContentValues.TAG, "postComments:onCancelled", databaseError.toException())
                response.value = GroupsDataState.Failure("error.message")

            }
        }
        usersRef.addChildEventListener(childEventListener)
        return groups
    }

}

sealed class GroupsDataState {
    class Success(val data: MutableList<Group>) : GroupsDataState()
    class Failure(val message: String) : GroupsDataState()
    object Loading : GroupsDataState()
    object Empty : GroupsDataState()
}





















