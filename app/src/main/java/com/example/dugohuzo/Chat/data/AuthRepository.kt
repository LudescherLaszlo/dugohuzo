package com.example.dugohuzo.data

import com.example.dugohuzo.Chat.data.Resource
import com.google.firebase.auth.FirebaseUser

interface AuthRepository {
    val currentUser:FirebaseUser?
    suspend fun login(email:String,password:String): Resource<FirebaseUser>
    suspend fun signup(name:String,email:String,password:String): Resource<FirebaseUser>
    fun logout()
}