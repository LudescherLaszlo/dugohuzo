package com.example.dugohuzo.Chat.data

data class Person(
    var id:String="",
    var email:String="",
    var name:String=""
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
