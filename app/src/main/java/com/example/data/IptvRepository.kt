package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class IptvRepository(
    private val dao: IptvDao,
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    val playlists: Flow<List<PlaylistEntity>> = dao.getAllPlaylists()
    val favorites: Flow<List<FavoriteEntity>> = dao.getAllFavorites()

    suspend fun savePlaylist(name: String, url: String): Long = withContext(Dispatchers.IO) {
        val normalizedUrl = if (!url.contains("://")) "https://$url" else url
        dao.insertPlaylist(PlaylistEntity(name = name, url = normalizedUrl))
    }

    suspend fun removePlaylist(id: Int) = withContext(Dispatchers.IO) {
        dao.deletePlaylist(id)
    }

    suspend fun addFavorite(favorite: FavoriteEntity) = withContext(Dispatchers.IO) {
        dao.insertFavorite(favorite)
    }

    suspend fun removeFavorite(url: String) = withContext(Dispatchers.IO) {
        dao.deleteFavorite(url)
    }

    suspend fun fetchPlaylist(url: String): List<ChannelItem> = withContext(Dispatchers.IO) {
        val normalizedUrl = if (!url.contains("://")) "https://$url" else url
        val request = Request.Builder()
            .url(normalizedUrl)
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) IPTVPlayer/1.0")
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Server returned error code: ${response.code}")
            }
            val bodyString = response.body?.string() ?: throw IOException("Response body is empty")
            val channels = M3uParser.parse(bodyString)
            if (channels.isEmpty()) {
                throw IOException("No playable stream channels found in this playlist source.")
            }
            channels
        }
    }
}
