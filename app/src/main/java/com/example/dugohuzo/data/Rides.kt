package com.example.dugohuzo.data

import androidx.annotation.StringRes
import com.example.dugohuzo.Groups.Group
import com.example.dugohuzo.R
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.firestore.auth.User
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

//@IgnoreExtraProperties
data class Ride(
    var id:String?="",
    var emptyPlaces:Int=1,
    val startingP: Quarter=Quarter.KOZPONT,
    val endingP: Quarter=Quarter.KOZPONT,
    val startingPDes: String?="",
    val endingPDes: String?="",
    val startingTimeStr: String?="",
    val startingDateStr: String?="",
    val uploaderName: String?="",
    val uploaderEmail: String="",
    val groups:List<Group>?=null,
    val reservers:List<User>?=null

) {
    fun doesMatchSearchQuery(
        searchedRide: SearchedRide
    ): Boolean {
        var placesMatch = false
                                                                                                                         //val fromAndToMatch = (startingP == it.)
        if( startingP==searchedRide.startingP && endingP == searchedRide.endingP ) {
             placesMatch = true
        }

        var timeMatch = false

        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        /*val startingTime = LocalTime.parse(startingTimeStr, formatter)
        val searchedStartingTime = LocalTime.parse(searchedRide.startingTimeStr, formatter)
        val duration = Duration.between(startingTime, searchedStartingTime)
        val maxDuration = Duration.ofHours(2)

         */
        if(
            startingDateStr.equals(searchedRide.startingDateStr) //&&
            //duration<=  maxDuration
        ) {
            timeMatch = true
        }

        var seatMatch = false
        if(emptyPlaces>=searchedRide.emptyPlaces) {
            seatMatch = true
        }

        if(
            placesMatch&&
            timeMatch&&
           seatMatch
        ) {
            return true
        }

        return false


    }
}
enum class Quarter(@StringRes val title: Int) {
    KOZPONT(title= R.string.kozpont),
    TUDOR(title = R.string.tudor),
    KOVESDOMB(title = R.string.kovesdomb),
    UNIRI(title = R.string.uniri),
    KORNISA(title= R.string.kornisa),
    ALEEA(title= R.string.aleea),
    BELVEDERE(title= R.string.belvedere),
    MEGGYESFALVA(title= R.string.meggyesfalva),
    BUDAI(title= R.string.budai),
    ADY(title= R.string.ady),

}
data class SearchedRide(

    var emptyPlaces:Int=1,
    val startingP: Quarter=Quarter.KOZPONT,
    val endingP: Quarter=Quarter.KOZPONT,
    val startingTimeStr: String?="",
    val startingDateStr: String?="",
    val searcherName: String?="",
    val searcherEmail: String="",
    val groups:List<Group>?=null

)

















