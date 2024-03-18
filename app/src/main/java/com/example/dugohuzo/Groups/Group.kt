package com.example.dugohuzo.Groups

import com.example.dugohuzo.Chat.data.Person

data class Group(
    var id:String="",
    var name:String="",
    var members:MutableList<Person> = mutableListOf<Person>()
) {
    fun doesMatchSearchQuery(query: String): Boolean {
        val matchingCombinations = listOf(
            "$name"
            /* "$firstName$lastName",
             "$firstName $lastName",
             "${firstName.first()} ${lastName.first()}",

             */
        )

        return matchingCombinations.any {
            it.contains(query, ignoreCase = true)
        }
    }
}
