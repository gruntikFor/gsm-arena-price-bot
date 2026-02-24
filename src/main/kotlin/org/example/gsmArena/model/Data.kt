package org.example.gsmArena.model

class Data(
    val host: String,
    val urlString: String,
    val adTitle: String = "No title",
    val price: String = "No price",
    val error: Boolean = false,
    val selector: String = ""
)