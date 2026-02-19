package org.example.gsmArena.model

import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "site_data")
class SiteData(
    var chatId: Long = 0,
    var title: String = "",
    var url: String = "",
    var selector: String = "",
    var show: Boolean = false
)