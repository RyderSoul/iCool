package com.example.c001apk.compose.logic.model

import com.example.c001apk.compose.logic.model.HomeFeedResponse.Feed
import com.google.gson.Gson
import com.google.gson.TypeAdapter
import com.google.gson.TypeAdapterFactory
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import java.io.IOException

object FeedAdapterFactory : TypeAdapterFactory {
    override fun <T> create(gson: Gson, type: TypeToken<T>): TypeAdapter<T> {
        return FeedAdapter(gson) as TypeAdapter<T>
    }
}

class FeedAdapter(private val gson: Gson) : TypeAdapter<Feed?>() {
    @Throws(IOException::class)
    override fun write(jsonWriter: JsonWriter, feed: Feed?) {
        if (feed == null) {
            jsonWriter.nullValue()
        } else {
            gson.toJson(feed, Feed::class.java, jsonWriter)
        }
    }

    @Throws(IOException::class)
    override fun read(jsonReader: JsonReader): Feed? {
        return when (jsonReader.peek()) {
            JsonToken.NULL -> {
                jsonReader.nextNull()
                null
            }

            JsonToken.NUMBER, JsonToken.STRING -> Feed(id = jsonReader.nextString())

            JsonToken.BEGIN_OBJECT ->
                gson.fromJson(jsonReader, Feed::class.java)

            else -> {
                jsonReader.skipValue()
                null
            }
        }
    }
}