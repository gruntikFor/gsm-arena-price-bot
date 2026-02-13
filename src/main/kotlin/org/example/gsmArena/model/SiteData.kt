package org.example.gsmArena.model

import org.bson.codecs.pojo.annotations.BsonProperty
import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "site_data")
public class SiteData(
    @Id
    @BsonProperty("_id")
    val id: ObjectId = ObjectId(),
    var chatId: Long = 0,
    var title: String = "",
    var url: String = "",
    var selector: String = "",
    var show: Boolean = false
)