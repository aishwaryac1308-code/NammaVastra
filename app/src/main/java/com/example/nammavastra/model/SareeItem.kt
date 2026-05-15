package com.example.nammavastra.model

data class SareeItem(
    val id: String = "",
    val imageBase64: String = "",
    val name: String = "",
    val price: String = "",
    val heritage: String = "",   // maps to "material" field in Firestore
    val whatsapp: String = "",
    val offer: String = "",
    val isSoldOut: Boolean = false,
    val ownerEmail: String = ""
)

