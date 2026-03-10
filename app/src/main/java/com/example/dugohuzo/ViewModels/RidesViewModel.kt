package com.example.dugohuzo.data




import android.content.ContentValues
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ktx.getValue
import com.google.firebase.firestore.auth.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch



class RidesViewModel: ViewModel() {

    //------------------------------------------------------------------------------------------------------
    //SearchRidesDialog


    private val _searchedRidesDialogState = MutableStateFlow<Boolean>(false)
    val searchedRidesDialogState: StateFlow<Boolean> get() = _searchedRidesDialogState

    fun changeSearchedRidesDialogState(){
        _searchedRidesDialogState.value = !_searchedRidesDialogState.value
    }




    private val _searchedRide = MutableStateFlow(
        SearchedRide(
        emptyPlaces = 1,
        startingP = Quarter.UNIRI,
        endingP = Quarter.KOZPONT,
        startingTimeStr = "",
        startingDateStr = "",
        searcherName = "",
        searcherEmail = ""
        )
    )
    val searchedRide = _searchedRide.asStateFlow()


    fun updateSearchedRide(searchedRide: SearchedRide) {
        _searchedRide.value = searchedRide
    }

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()


    private var _foundRides = MutableStateFlow<MutableList<Ride>>(mutableListOf())

    val foundRides = searchedRide
        .debounce(500L)
        .onEach { _isSearching.update { true } }
        .combine(_foundRides) { ride, rides ->
                delay(2000L)
                rides.filter {
                    it.doesMatchSearchQuery(searchedRide.value)
                }
        }
        .onEach { _isSearching.update { false } }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            _foundRides.value
        )

    fun setFoundRides(rides: MutableList<Ride>) {
        _foundRides.value = rides
    }

    //-----------------------------------------------------------------------------------------------

    // reserve ride

    private val _isOpenReserveDialog = MutableStateFlow(false)
    val isOpenReserveDialog: StateFlow<Boolean> get() = _isOpenReserveDialog

    private val _reservedRide = MutableStateFlow<Ride?>(null)
    val reservedRide: StateFlow<Ride?> get() = _reservedRide

    fun openReserveDialog(ride:Ride)
    {
        _isOpenReserveDialog.value=!_isOpenReserveDialog.value
        _reservedRide.value=ride

    }
    fun closeReserveDialog()
    {
        _isOpenReserveDialog.value=!_isOpenReserveDialog.value

    }

    fun reserveRide(ride: Ride?, user: FirebaseUser) {
        if(ride!=null) {

            ride.emptyPlaces--
           // ride.reservers?.add(user)


            //val database = FirebaseDatabase.getInstance().reference


            //database.child("Rides").child(ride).setValue(ride)
        }

    }
    //-------------------------------------------------------------------------------------------

    private val _rides = MutableStateFlow<MutableList<Ride>>(mutableListOf())
    val rides: StateFlow<MutableList<Ride>> get() = _rides

    val response: MutableState<RidesDataState> = mutableStateOf(RidesDataState.Empty)

    fun updateRides(rides:MutableList<Ride> ) {
        _rides.value = rides
    }
    fun addNewRideToRides(ride: Ride) {
        _rides.value.add(ride)
    }

    init {
        getData(_rides.value)
    }
    private fun getData(rides: MutableList<Ride>){
        viewModelScope.launch {
            updateRides( getDataFromFireStore(rides))

        }
    }

    suspend fun getDataFromFireStore(rides: MutableList<Ride>): MutableList<Ride>{

        val ridesRef = FirebaseDatabase.getInstance().getReference("Rides")
        response.value = RidesDataState.Loading

        val childEventListener = object : ChildEventListener {
            override fun onChildAdded(dataSnapshot: DataSnapshot, previousChildName: String?) {
                Log.d(ContentValues.TAG, "onChildAdded:" + dataSnapshot.key!!)

                // A new ride has been added, add it to the displayed list
                val ride = dataSnapshot.getValue<Ride>()
                val rideKey = dataSnapshot.key
                if (rideKey != null && ride != null) {
                        ride.id = rideKey
                    }

                if (rides.find { it.id ==rideKey } == null) {
                    if (rideKey != null) {
                        if (ride != null) {
                            addNewRideToRides(ride)
                        }
                    }
                }
                response.value = RidesDataState.Success(rides)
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
                response.value = RidesDataState.Failure("error.message")

            }
        }
        ridesRef.addChildEventListener(childEventListener)
        return rides
    }

}
sealed class RidesDataState {
    class Success(val data: MutableList<Ride>) : RidesDataState()
    class Failure(val message: String) : RidesDataState()
    object Loading : RidesDataState()
    object Empty : RidesDataState()
}
