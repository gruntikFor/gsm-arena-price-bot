package org.example.gsmArena.model

import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "user_data")
class UserData(
    var chatId: Long = 0,
    var banned: Boolean = false,
    var admin: Boolean = false,
)
