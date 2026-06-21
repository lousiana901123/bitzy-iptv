package com.example.data

import java.io.BufferedReader
import java.io.StringReader

data class ChannelItem(
    val title: String,
    val url: String,
    val logo: String? = null,
    val category: String? = null
)

object M3uParser {
    fun parse(m3uContent: String): List<ChannelItem> {
        val channels = mutableListOf<ChannelItem>()
        val reader = BufferedReader(StringReader(m3uContent))
        var line: String?
        var currentExtInf: String? = null

        val attrRegex = "([a-zA-Z0-9_-]+)=\"([^\"]*)\"".toRegex()

        while (reader.readLine().also { line = it } != null) {
            val trimmed = line!!.trim()
            if (trimmed.isEmpty()) continue

            if (trimmed.startsWith("#EXTINF:")) {
                currentExtInf = trimmed
            } else if (!trimmed.startsWith("#")) {
                // This is a stream URL line
                if (currentExtInf != null) {
                    val title = currentExtInf.substringAfterLast(",", "Unknown Channel").trim()
                    
                    // Parse attributes
                    var logo: String? = null
                    var category: String? = null

                    attrRegex.findAll(currentExtInf).forEach { match ->
                        val key = match.groupValues[1].lowercase()
                        val value = match.groupValues[2]
                        if (key == "tvg-logo" || key == "logo") {
                            logo = value
                        } else if (key == "group-title" || key == "category" || key == "group") {
                            category = value
                        }
                    }

                    channels.add(
                        ChannelItem(
                            title = if (title.isEmpty()) "Unknown Channel" else title,
                            url = trimmed,
                            logo = if (logo.isNullOrEmpty()) null else logo,
                            category = if (category.isNullOrEmpty()) "Other" else category
                        )
                    )
                    currentExtInf = null
                } else if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.endsWith(".m3u8") || trimmed.contains(".m3u8")) {
                    // Raw streaming URL without metadata header preceding it
                    val titlePattern = trimmed.substringAfterLast("/").substringBefore("?")
                    channels.add(
                        ChannelItem(
                            title = if (titlePattern.isEmpty()) "Channel" else titlePattern,
                            url = trimmed,
                            logo = null,
                            category = "Other"
                        )
                    )
                }
            }
        }
        return channels
    }
}
