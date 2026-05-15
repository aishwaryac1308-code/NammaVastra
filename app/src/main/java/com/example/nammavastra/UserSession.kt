package com.example.nammavastra

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object UserSession {
    var weaverName by mutableStateOf("")
    var profileImage by mutableStateOf("")
}