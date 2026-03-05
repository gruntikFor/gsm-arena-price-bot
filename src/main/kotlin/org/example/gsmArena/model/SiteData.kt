package org.example.gsmArena.model

import org.springframework.data.mongodb.core.mapping.Document
import java.util.UUID

@Document(collection = "site_data")
class SiteData(
    var uuid: UUID = UUID.randomUUID(),
    var chatId: Long = 0,
    var title: String = "",
    var url: String = "",
    var selector: String = "",
    var show: Boolean = true
)
