package org.example.gsmArena.model

import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "site_data")
class TimerData(
    var chatId: Long = 0,
    var minutes: Int = 30,
    var enabled: Boolean = false
)
