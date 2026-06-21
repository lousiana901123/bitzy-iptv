package com.example

import com.example.data.M3uParser
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class ExampleUnitTest {
  @Test
  fun testLiveUrlParsing() {
    val client = OkHttpClient()
    val request = Request.Builder()
        .url("https://bit.ly/cok2110")
        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) IPTVPlayer/1.0")
        .build()

    try {
        client.newCall(request).execute().use { response ->
            assertTrue("Network request should be successful", response.isSuccessful)
            val body = response.body?.string()
            assertNotNull("Body should not be null", body)
            val channels = M3uParser.parse(body!!)
            println("Successfully parsed ${channels.size} channels from bit.ly/cok2110")
            assertTrue("Channels list should not be empty", channels.isNotEmpty())
            
            // Print top 3 channels as info/debug
            channels.take(3).forEach { chan ->
                println("Parsed stream channel: ${chan.title} -> ${chan.url}")
            }
        }
    } catch (e: IOException) {
        println("Warning: Network check skipped or failed: ${e.message}")
    }
  }
}
