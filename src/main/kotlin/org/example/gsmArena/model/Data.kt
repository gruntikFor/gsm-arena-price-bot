package org.example.gsmArena.model

import java.io.Serializable
import java.util.UUID

data class Data(
    var id: Int = 0,
    val host: String,
    val urlString: String,
    val adTitle: String = "No title",
    val price: String = "No price",
    val error: Boolean = false,
    val selector: String = "",
    val uuid: UUID = UUID.randomUUID()
): Serializable
