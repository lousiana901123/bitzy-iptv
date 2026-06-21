package com.example.ui

import android.content.res.Configuration
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import kotlinx.coroutines.delay
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.ChannelItem
import com.example.data.FavoriteEntity
import com.example.data.PlaylistEntity

// Immersive UI "Aura Stream" Golden Theme Colors
val CinemaBlack = Color(0xFF050505)      // Deep black backdrop
val SurfaceDark = Color(0xFF141318)      // Dark standard surfaces (matte smooth black)
val SurfaceLighter = Color(0xFF222129)   // Interactive surface/selection card
val BrightAccent = Color(0xFFFFD54F)     // Glowing Golden Yellow accent (as like Android 17 design)
val GlowBorder = Color(0xFFFFD54F)       // Golden border highlights
val AuraPurpleDark = Color(0xFF1E1400)    // High-contrast deep dark brown/black text inside gold buttons
val AuraHighlight = Color(0xFF9CA3AF)     // Inactive elements label text
val AuraWhite = Color(0xFFF3F4F6)         // Premium off-white text
val AuraBorder = Color(0xFF2F2D38)        // Smooth dark grey border outline color

@Composable
fun IptvDashboard(
    viewModel: IptvViewModel,
    modifier: Modifier = Modifier
) {
    val loadState by viewModel.loadState.collectAsStateWithLifecycle()
    val allChannels by viewModel.allChannels.collectAsStateWithLifecycle()
    val filteredChannels by viewModel.filteredChannels.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeChannel by viewModel.currentChannel.collectAsStateWithLifecycle()
    val savedPlaylists by viewModel.savedPlaylists.collectAsStateWithLifecycle()
    val favoriteChannels by viewModel.favoriteChannels.collectAsStateWithLifecycle()

    var playlistInputUrl by remember { mutableStateOf("") }
    var playlistInputName by remember { mutableStateOf("") }

    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2000)
        showSplash = false
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CinemaBlack
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (showSplash) {
                SmoothSplashScreen()
            } else if (allChannels.isEmpty()) {
                // Setup / Welcome / Load Playlist Screen
                IptvSetupScreen(
                    inputUrl = playlistInputUrl,
                    inputName = playlistInputName,
                    onUrlChange = { playlistInputUrl = it },
                    onNameChange = { playlistInputName = it },
                    loadState = loadState,
                    savedPlaylists = savedPlaylists,
                    presets = viewModel.presetPlaylists,
                    onLoadUrl = { url, name -> viewModel.loadPlaylist(url, name) },
                    onDeleteSaved = { id -> viewModel.removeSavedPlaylist(id) }
                )
            } else {
                // Adaptive Player Interface
                if (isLandscape) {
                    IptvLandscapeLayout(
                        activeChannel = activeChannel,
                        allChannels = allChannels,
                        channels = filteredChannels,
                        categories = categories,
                        selectedCategory = selectedCategory,
                        searchQuery = searchQuery,
                        favorites = favoriteChannels,
                        onChannelSelect = { viewModel.playChannel(it) },
                        onCategorySelect = { viewModel.selectCategory(it) },
                        onSearchChange = { viewModel.setSearchQuery(it) },
                        onFavoriteToggle = { channel, isFav -> viewModel.toggleFavorite(channel, isFav) },
                        onResetPlaylist = { viewModel.loadPlaylist("") } // Triggers empty state reset
                    )
                } else {
                    IptvPortraitLayout(
                        activeChannel = activeChannel,
                        allChannels = allChannels,
                        channels = filteredChannels,
                        categories = categories,
                        selectedCategory = selectedCategory,
                        searchQuery = searchQuery,
                        favorites = favoriteChannels,
                        onChannelSelect = { viewModel.playChannel(it) },
                        onCategorySelect = { viewModel.selectCategory(it) },
                        onSearchChange = { viewModel.setSearchQuery(it) },
                        onFavoriteToggle = { channel, isFav -> viewModel.toggleFavorite(channel, isFav) },
                        onResetPlaylist = { viewModel.loadPlaylist("") }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IptvSetupScreen(
    inputUrl: String,
    inputName: String,
    onUrlChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    loadState: PlaylistLoadState,
    savedPlaylists: List<PlaylistEntity>,
    presets: List<PresetPlaylist>,
    onLoadUrl: (String, String?) -> Unit,
    onDeleteSaved: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentPadding = PaddingValues(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // High-polished display branding
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(BrightAccent, AuraPurpleDark)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "IPTV",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "AURA STREAM",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White
                )
            }
            Text(
                text = "Premium Live Media Streaming Center",
                style = MaterialTheme.typography.bodyMedium,
                color = AuraHighlight,
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }

        // Custom Input Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Load M3U Playlist URL",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = inputName,
                        onValueChange = onNameChange,
                        label = { Text("Playlist Name (Optional)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrightAccent,
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = BrightAccent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("playlist_name_input")
                    )

                    OutlinedTextField(
                        value = inputUrl,
                        onValueChange = onUrlChange,
                        label = { Text("M3U Playlist streaming URL") },
                        placeholder = { Text("https://example.com/playlist.m3u") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrightAccent,
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = BrightAccent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("playlist_url_input")
                    )

                    Button(
                        onClick = {
                            if (inputUrl.isNotBlank()) {
                                onLoadUrl(inputUrl, inputName.ifBlank { null })
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrightAccent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("load_playlist_button"),
                        enabled = inputUrl.isNotBlank() && loadState != PlaylistLoadState.Loading
                    ) {
                        if (loadState == PlaylistLoadState.Loading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text("Import Live Channels", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Handle load states
                    when (loadState) {
                        is PlaylistLoadState.Error -> {
                            Text(
                                text = "Load failed: ${loadState.message}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                        is PlaylistLoadState.Success -> {
                            Text(
                                text = "Loaded ${loadState.count} channels successfully!",
                                color = Color.Green,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                        else -> {}
                    }
                }
            }
        }

        // Live presets cards (1 tap load)
        item {
            Text(
                text = "Preset trial channels (One-Tap Load)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                textAlign = TextAlign.Start
            )
        }

        items(presets) { preset ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { onLoadUrl(preset.url, preset.name) },
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, SurfaceLighter),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = BrightAccent,
                        modifier = Modifier
                            .size(40.dp)
                            .background(CinemaBlack, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 14.dp)
                    ) {
                        Text(
                            text = preset.name,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = preset.description,
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

        // SQLite saved historic lists
        if (savedPlaylists.isNotEmpty()) {
            item {
                Text(
                    text = "Saved History",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 28.dp, bottom = 12.dp),
                    textAlign = TextAlign.Start
                )
            }

            items(savedPlaylists) { save ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onLoadUrl(save.url, save.name) }
                        ) {
                            Text(
                                text = save.name,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = save.url,
                                color = Color.Gray,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onDeleteSaved(save.id) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete from history",
                                tint = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IptvLandscapeLayout(
    activeChannel: ChannelItem?,
    allChannels: List<ChannelItem>,
    channels: List<ChannelItem>,
    categories: List<String>,
    selectedCategory: String,
    searchQuery: String,
    favorites: List<FavoriteEntity>,
    onChannelSelect: (ChannelItem) -> Unit,
    onCategorySelect: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onFavoriteToggle: (ChannelItem, Boolean) -> Unit,
    onResetPlaylist: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize()
    ) {
        // Continuous Sidebar layout
        Column(
            modifier = Modifier
                .width(340.dp)
                .fillMaxHeight()
                .background(SurfaceDark)
                .border(BorderStroke(1.dp, SurfaceLighter))
        ) {
            // Header actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Live Channels",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                TextButton(
                    onClick = onResetPlaylist,
                    colors = ButtonDefaults.textButtonColors(contentColor = BrightAccent)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Playlists")
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search channel...", color = Color.Gray) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrightAccent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Horizontal Categories row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    AssistChip(
                        onClick = { onCategorySelect(cat) },
                        label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isSelected) BrightAccent else CinemaBlack,
                            labelColor = if (isSelected) AuraPurpleDark else AuraHighlight
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) BrightAccent else AuraBorder
                        )
                    )
                }
            }

            // Channel rows list (optimised for TV Remote Controls focusing)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(channels) { channel ->
                    val isActive = channel.url == activeChannel?.url
                    val isFav = favorites.any { it.url == channel.url }

                    ChannelListRow(
                        channel = channel,
                        isActive = isActive,
                        isFav = isFav,
                        onSelect = { onChannelSelect(channel) },
                        onFavToggle = { onFavoriteToggle(channel, isFav) }
                    )
                }
            }
        }

        // Expanded video panel (Desktop/Tablet/TV Cinematic right side)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            IptvVideoPlayer(
                streamUrl = activeChannel?.url,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            // Channel details section at bottom of viewport
            activeChannel?.let { ch ->
                val isFav = favorites.any { it.url == ch.url }
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!ch.logo.isNullOrEmpty()) {
                            AsyncImage(
                                model = ch.logo,
                                contentDescription = "Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CinemaBlack)
                                    .padding(4.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = BrightAccent,
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(CinemaBlack, RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = ch.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ch.category ?: "Unknown Category",
                                    color = Color.LightGray,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "LIVE",
                                    color = BrightAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .background(
                                            color = BrightAccent.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onFavoriteToggle(ch, isFav) }
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite Toggle",
                                tint = if (isFav) BrightAccent else Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IptvPortraitLayout(
    activeChannel: ChannelItem?,
    allChannels: List<ChannelItem>,
    channels: List<ChannelItem>,
    categories: List<String>,
    selectedCategory: String,
    searchQuery: String,
    favorites: List<FavoriteEntity>,
    onChannelSelect: (ChannelItem) -> Unit,
    onCategorySelect: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onFavoriteToggle: (ChannelItem, Boolean) -> Unit,
    onResetPlaylist: () -> Unit
) {
    var selectedTabState by remember { mutableStateOf(0) } // 0 = Channels, 1 = Favorites

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // High quality top video widget (Locked 16:9 aspect)
        IptvVideoPlayer(
            streamUrl = activeChannel?.url,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.777f)
                .background(CinemaBlack)
        )

        // Sub head navigation tab and reset button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activeChannel?.title ?: "No Broadcaster Selected",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = activeChannel?.category ?: "Live Streams",
                    color = Color.LightGray,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            IconButton(onClick = onResetPlaylist) {
                Icon(
                    imageVector = Icons.Default.Close,
                    tint = Color.LightGray,
                    contentDescription = "Switch Playlists"
                )
            }
        }

        // Segmented tabs (Channels / Favorites)
        TabRow(
            selectedTabIndex = selectedTabState,
            containerColor = SurfaceDark,
            contentColor = BrightAccent,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabState]),
                    color = BrightAccent
                )
            }
        ) {
            Tab(
                selected = selectedTabState == 0,
                onClick = { selectedTabState = 0 },
                text = { Text("Channels (${allChannels.size})", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTabState == 1,
                onClick = { selectedTabState = 1 },
                text = { Text("Favorites (${favorites.size})", fontWeight = FontWeight.Bold) }
            )
        }

        // Operational searches & filters
        if (selectedTabState == 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Find stream channel...", color = Color.Gray) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrightAccent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = cat == selectedCategory
                        AssistChip(
                            onClick = { onCategorySelect(cat) },
                            label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSelected) BrightAccent else CinemaBlack,
                                labelColor = if (isSelected) AuraPurpleDark else AuraHighlight
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) BrightAccent else AuraBorder
                            )
                        )
                    }
                }
            }

            // Scroll item list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(CinemaBlack)
            ) {
                items(channels) { channel ->
                    val isActive = channel.url == activeChannel?.url
                    val isFav = favorites.any { it.url == channel.url }

                    ChannelListRow(
                        channel = channel,
                        isActive = isActive,
                        isFav = isFav,
                        onSelect = { onChannelSelect(channel) },
                        onFavToggle = { onFavoriteToggle(channel, isFav) }
                    )
                }
            }
        } else {
            // Favorites view Tab
            if (favorites.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(CinemaBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No favorites added yet",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(CinemaBlack)
                ) {
                    items(favorites) { fav ->
                        val channel = ChannelItem(
                            title = fav.title,
                            url = fav.url,
                            logo = fav.logo,
                            category = fav.category
                        )
                        val isActive = channel.url == activeChannel?.url

                        ChannelListRow(
                            channel = channel,
                            isActive = isActive,
                            isFav = true,
                            onSelect = { onChannelSelect(channel) },
                            onFavToggle = { onFavoriteToggle(channel, true) }
                        )
                    }
                }
            }
        }
    }
}

// Reusable single channel row component designed for remote-control televisions
@Composable
fun ChannelListRow(
    channel: ChannelItem,
    isActive: Boolean,
    isFav: Boolean,
    onSelect: () -> Unit,
    onFavToggle: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            // Visual dynamic glow feedback on selection or dpad arrow navigation
            .border(
                width = if (isFocused || isActive) 2.dp else 1.dp,
                color = if (isFocused || isActive) GlowBorder else AuraBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .background(
                color = if (isFocused || isActive) SurfaceLighter else SurfaceDark,
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onSelect)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Channel icon logo loading
        if (!channel.logo.isNullOrEmpty()) {
            AsyncImage(
                model = channel.logo,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CinemaBlack)
                    .padding(2.dp)
            )
        } else {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = if (isActive) BrightAccent else AuraHighlight,
                modifier = Modifier
                    .size(44.dp)
                    .background(CinemaBlack, RoundedCornerShape(6.dp))
                    .padding(10.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Title and description details
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = channel.title,
                fontWeight = FontWeight.Bold,
                color = if (isActive) BrightAccent else AuraWhite,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = channel.category ?: "Other",
                color = if (isActive) BrightAccent.copy(alpha = 0.8f) else AuraHighlight,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Favorites action inside listing
        IconButton(
            onClick = onFavToggle
        ) {
            Icon(
                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Toggle Favorite",
                tint = if (isFav) BrightAccent else AuraHighlight,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SmoothSplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Adaptive modern glossy geometric golden TV wrapper block
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1E1C24),
                                Color(0xFF0F0E13)
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            2.dp,
                            Brush.sweepGradient(
                                colors = listOf(
                                    BrightAccent.copy(alpha = 0.2f),
                                    BrightAccent,
                                    BrightAccent.copy(alpha = 0.2f)
                                )
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Aura Stream Icon",
                    tint = BrightAccent,
                    modifier = Modifier
                        .size(54.dp)
                        .scale(pulseScale)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Elegant typography branding representation
            Text(
                text = "AURA STREAM",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 6.sp
                ),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle status detail
            Text(
                text = "IMMERSIVE MEDIA STREAMING",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                ),
                color = BrightAccent
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Clean gold loading slider progress bar
            LinearProgressIndicator(
                color = BrightAccent,
                trackColor = SurfaceLighter,
                modifier = Modifier
                    .width(140.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(1.5.dp))
            )
        }

        // Bottom design specification watermark detail
        Text(
            text = "AURA IMMERSIVE UI v17.0",
            color = AuraHighlight.copy(alpha = 0.5f),
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.5.sp,
                fontSize = 9.sp
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
    }
}

