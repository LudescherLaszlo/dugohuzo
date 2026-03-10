package com.example.dugohuzo.Chat.auth

import android.content.ContentValues
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dugohuzo.data.Person
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ktx.getValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UsersViewModel: ViewModel() {
    private val _users = MutableStateFlow<MutableList<Person>>(mutableListOf())
    val users: StateFlow<MutableList<Person>> get() = _users

    val response: MutableState<UsersDataState> = mutableStateOf(UsersDataState.Empty)

    fun updateUsers(persons:MutableList<Person> ) {
        _users.value = persons
    }
    fun addNewPersonToUsers(person: Person) {
        _users.value.add(person)
    }

    init {
        getData(_users.value)
    }
    private fun getData(users: MutableList<Person>){
        viewModelScope.launch {
            updateUsers( getDataFromFireStore(users))

        }
    }

    suspend fun getDataFromFireStore(users: MutableList<Person>): MutableList<Person>{

        val usersRef = FirebaseDatabase.getInstance().getReference("Users")
        response.value = UsersDataState.Loading
        val childEventListener = object : ChildEventListener {
            override fun onChildAdded(dataSnapshot: DataSnapshot, previousChildName: String?) {
                Log.d(ContentValues.TAG, "onChildAdded:" + dataSnapshot.key!!)

                // A new ride has been added, add it to the displayed list
                val person = dataSnapshot.getValue<Person>()
                val personKey = dataSnapshot.key
                if (personKey != null && person != null) {
                    person.id = personKey
                }

                if (users.find { it.id ==personKey } == null) {
                    if (personKey != null) {
                        if (person != null) {
                            addNewPersonToUsers(person)
                        }
                    }
                }
                response.value = UsersDataState.Success(users)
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
                response.value = UsersDataState.Failure("error.message")

            }
        }
        usersRef.addChildEventListener(childEventListener)
        return users
    }

}
sealed class UsersDataState {
    class Success(val data: MutableList<Person>) : UsersDataState()
    class Failure(val message: String) : UsersDataState()
    object Loading : UsersDataState()
    object Empty : UsersDataState()
}
