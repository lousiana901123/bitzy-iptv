package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface PlaylistLoadState {
    object Idle : PlaylistLoadState
    object Loading : PlaylistLoadState
    data class Success(val count: Int) : PlaylistLoadState
    data class Error(val message: String) : PlaylistLoadState
}

class IptvViewModel(application: Application) : AndroidViewModel(application) {
    private val database = Room.databaseBuilder(
        application,
        IptvDatabase::class.java, "iptv_db"
    ).build()

    private val repository = IptvRepository(database.iptvDao())

    val savedPlaylists: StateFlow<List<PlaylistEntity>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteChannels: StateFlow<List<FavoriteEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _loadState = MutableStateFlow<PlaylistLoadState>(PlaylistLoadState.Idle)
    val loadState: StateFlow<PlaylistLoadState> = _loadState.asStateFlow()

    private val _allChannels = MutableStateFlow<List<ChannelItem>>(emptyList())
    val allChannels: StateFlow<List<ChannelItem>> = _allChannels.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _currentChannel = MutableStateFlow<ChannelItem?>(null)
    val currentChannel: StateFlow<ChannelItem?> = _currentChannel.asStateFlow()

    // Preset high-quality legal open-source IPTV channels for immediate test
    val presetPlaylists = listOf(
        PresetPlaylist(
            name = "Global Free Streams",
            url = "https://iptv-org.github.io/iptv/index.m3u",
            description = "Index of thousands of free and legal TV streams globally."
        ),
        PresetPlaylist(
            name = "International News",
            url = "https://iptv-org.github.io/iptv/categories/news.m3u",
            description = "Up-to-the-minute global news channels in various languages."
        ),
        PresetPlaylist(
            name = "Movies & Docs",
            url = "https://iptv-org.github.io/iptv/categories/movies.m3u",
            description = "Legal collection of movie channels and broadcast documentaries."
        )
    )

    // Combined Flow for filtering channels based on category and search query
    val filteredChannels: StateFlow<List<ChannelItem>> = combine(
        _allChannels,
        _searchQuery,
        _selectedCategory
    ) { channels, query, category ->
        channels.filter { channel ->
            val matchesQuery = channel.title.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || channel.category == category
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All categories listed in the currently parsed playlist
    val categories: StateFlow<List<String>> = _allChannels.map { channels ->
        val list = channels.mapNotNull { it.category }.distinct().sorted()
        listOf("All") + list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun playChannel(channel: ChannelItem) {
        _currentChannel.value = channel
    }

    fun loadPlaylist(url: String, playlistName: String? = null) {
        viewModelScope.launch {
            _loadState.value = PlaylistLoadState.Loading
            try {
                val channels = repository.fetchPlaylist(url)
                if (channels.isEmpty()) {
                    _loadState.value = PlaylistLoadState.Error("No valid channels found in this playlist.")
                } else {
                    _allChannels.value = channels
                    _selectedCategory.value = "All"
                    _searchQuery.value = ""
                    _loadState.value = PlaylistLoadState.Success(channels.size)
                    
                    // Auto-play first available channel
                    _currentChannel.value = channels.firstOrNull()

                    // Save the playlist to SQLite history if not a constant preset list
                    val finalName = playlistName ?: url.substringAfterLast("/").substringBefore("?").ifEmpty { "My Playlist" }
                    if (presetPlaylists.none { it.url == url }) {
                        // Check if already exists, if so do not duplicate
                        val exists = savedPlaylists.value.any { it.url == url }
                        if (!exists) {
                            repository.savePlaylist(finalName, url)
                        }
                    }
                }
            } catch (e: Exception) {
                _loadState.value = PlaylistLoadState.Error(e.message ?: "Failed to fetch or parse playlist.")
            }
        }
    }

    fun toggleFavorite(channel: ChannelItem, isFavorite: Boolean) {
        viewModelScope.launch {
            if (isFavorite) {
                repository.removeFavorite(channel.url)
            } else {
                repository.addFavorite(
                    FavoriteEntity(
                        url = channel.url,
                        title = channel.title,
                        logo = channel.logo,
                        category = channel.category
                    )
                )
            }
        }
    }

    fun removeSavedPlaylist(id: Int) {
        viewModelScope.launch {
            repository.removePlaylist(id)
        }
    }
}

data class PresetPlaylist(val name: String, val url: String, val description: String)
