package com.example.ui.screens

import android.webkit.WebView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.YouTubeFeedRepository
import com.example.data.YouTubePlaylist
import com.example.data.YouTubeVideo
import com.example.ui.MainViewModel
import com.example.ui.theme.AppTheme
import com.example.web.ContainedWebView
import com.example.web.TradingViewHtml

private val YouTubeRed = Color(0xFFFF0033)
private val FacebookBlue = Color(0xFF1877F2)

@Composable
fun FeedScreen(vm: MainViewModel) {
    val c = AppTheme.c

    LaunchedEffect(Unit) {
        vm.loadFeedIfNeeded()
    }

    // If a video is actively playing, show the full In-App YouTube Player + Queue
    val activeVideo = vm.playingVideo
    if (activeVideo != null) {
        InAppVideoPlayerScreen(
            vm = vm,
            video = activeVideo,
            queue = vm.playingQueue,
            playlistId = vm.playingPlaylistId
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .testTag("feed_screen")
    ) {
        // Primary Platform Switcher (YouTube vs Facebook)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.bg)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlatformTabPill(
                label = "YouTube",
                icon = Icons.Default.SmartDisplay,
                accentColor = YouTubeRed,
                selected = vm.feedMainTab == 0,
                onClick = { vm.selectFeedMainTab(0) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("feed_tab_youtube")
            )
            PlatformTabPill(
                label = "Facebook",
                icon = Icons.Default.Public,
                accentColor = FacebookBlue,
                selected = vm.feedMainTab == 1,
                onClick = { vm.selectFeedMainTab(1) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("feed_tab_facebook")
            )
        }

        // Content Area (fills 100% of remaining viewport without overlapping WebViews)
        Box(modifier = Modifier.weight(1f)) {
            if (vm.feedMainTab == 0) {
                YouTubeFeedSection(vm)
            } else {
                FacebookFeedSection(vm)
            }
        }
    }
}

@Composable
private fun PlatformTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = AppTheme.c
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accentColor else c.surface2)
            .border(
                width = 1.dp,
                color = if (selected) accentColor else c.border,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color.White else accentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = label,
            color = if (selected) Color.White else c.textPrimary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

// -------------------------------------------------------------
// YOUTUBE FEED SECTION (Latest Videos, Playlists, Channel View)
// -------------------------------------------------------------
@Composable
private fun YouTubeFeedSection(vm: MainViewModel) {
    val c = AppTheme.c
    val selectedPlaylist = vm.selectedPlaylist

    if (selectedPlaylist != null && vm.youTubeSubTab == 1) {
        PlaylistDetailSection(vm = vm, playlist = selectedPlaylist)
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-navigation bar + Refresh button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SubFilterChip(
                label = if (vm.latestVideos.isNotEmpty()) "Latest (${vm.latestVideos.size})" else "Latest",
                selected = vm.youTubeSubTab == 0,
                onClick = { vm.selectYouTubeSubTab(0) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("yt_subtab_latest")
            )
            SubFilterChip(
                label = if (vm.playlists.isNotEmpty()) "Playlists (${vm.playlists.size})" else "Playlists",
                selected = vm.youTubeSubTab == 1,
                onClick = { vm.selectYouTubeSubTab(1) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("yt_subtab_playlists")
            )
            SubFilterChip(
                label = "Channel",
                selected = vm.youTubeSubTab == 2,
                onClick = { vm.selectYouTubeSubTab(2) },
                modifier = Modifier
                    .weight(0.85f)
                    .testTag("yt_subtab_channel")
            )
            IconButton(
                onClick = { vm.loadFeedIfNeeded(force = true) },
                modifier = Modifier.testTag("yt_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh YouTube Feed",
                    tint = c.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        when (vm.youTubeSubTab) {
            0 -> LatestVideosList(vm)
            1 -> PlaylistsList(vm)
            else -> YouTubeMobileChannelWebView()
        }
    }
}

@Composable
private fun SubFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = AppTheme.c
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) c.blue.copy(alpha = 0.16f) else c.surface)
            .border(
                width = 1.dp,
                color = if (selected) c.blue else c.border,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) c.blue else c.textSecondary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LatestVideosList(vm: MainViewModel) {
    val c = AppTheme.c

    when {
        vm.isFeedLoading && vm.latestVideos.isEmpty() -> {
            FeedLoadingState(message = "Loading latest @WEALTHORBITCENTRE videos...")
        }
        vm.latestVideos.isEmpty() -> {
            FeedEmptyState(
                title = "Could not load video list",
                subtitle = vm.feedError ?: "Tap Retry to refresh or open the interactive Channel view.",
                onRetry = { vm.loadFeedIfNeeded(force = true) },
                onOpenChannel = { vm.selectYouTubeSubTab(2) }
            )
        }
        else -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("yt_latest_videos_list"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(vm.latestVideos, key = { _, v -> v.videoId }) { _, video ->
                    VideoFeedCard(
                        video = video,
                        onClick = { vm.playVideo(video, vm.latestVideos) }
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun VideoFeedCard(
    video: YouTubeVideo,
    onClick: () -> Unit
) {
    val c = AppTheme.c
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("video_card_${video.videoId}")
    ) {
        // 16:9 Thumbnail with Play button & Duration Pill
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        ) {
            AsyncImage(
                model = video.thumbnailUrl,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom gradient for legibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                        )
                    )
            )
            // Centered Play Badge
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play Video",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            // Duration Pill
            if (video.durationText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.82f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = video.durationText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Video Metadata
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = video.title,
                color = c.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 19.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(YouTubeRed.copy(alpha = 0.14f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "WEALTH ORBIT",
                        color = YouTubeRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                val metaParts = listOf(video.viewsText, video.publishedText).filter { it.isNotBlank() }
                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts.joinToString(" • "),
                        color = c.textTertiary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// YOUTUBE PLAYLISTS LIST & PLAYLIST DETAIL
// -------------------------------------------------------------
@Composable
private fun PlaylistsList(vm: MainViewModel) {
    when {
        vm.isFeedLoading && vm.playlists.isEmpty() -> {
            FeedLoadingState(message = "Loading @WEALTHORBITCENTRE playlists...")
        }
        vm.playlists.isEmpty() -> {
            FeedEmptyState(
                title = "No playlists detected yet",
                subtitle = vm.feedError ?: "Tap Retry or switch to Channel view to browse all playlists directly.",
                onRetry = { vm.loadFeedIfNeeded(force = true) },
                onOpenChannel = { vm.selectYouTubeSubTab(2) }
            )
        }
        else -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("yt_playlists_list"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(vm.playlists, key = { _, p -> p.playlistId }) { _, playlist ->
                    PlaylistCard(
                        playlist = playlist,
                        onClick = { vm.openPlaylist(playlist) }
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun PlaylistCard(
    playlist: YouTubePlaylist,
    onClick: () -> Unit
) {
    val c = AppTheme.c
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("playlist_card_${playlist.playlistId}")
    ) {
        // Subtle stacked-card visual bar at top
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(6.dp)
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(c.borderLight)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(14.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(c.surface3)
            ) {
                if (playlist.thumbnailUrl.isNotBlank()) {
                    AsyncImage(
                        model = playlist.thumbnailUrl,
                        contentDescription = playlist.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = null,
                            tint = c.textTertiary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                // Right-side translucent playlist count panel
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .width(104.dp)
                        .background(Color.Black.copy(alpha = 0.72f)),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.PlaylistPlay,
                        contentDescription = "Playlist",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = playlist.videoCountText.ifBlank { "Playlist" },
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.title,
                        color = c.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Tap to view & play all videos in-app",
                        color = c.textTertiary,
                        fontSize = 11.sp
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open Playlist",
                    tint = c.textSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun PlaylistDetailSection(
    vm: MainViewModel,
    playlist: YouTubePlaylist
) {
    val c = AppTheme.c
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .testTag("playlist_detail_screen")
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.surface)
                .border(1.dp, c.border)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { vm.closePlaylist() },
                modifier = Modifier.testTag("playlist_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Playlists",
                    tint = c.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.title,
                    color = c.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (vm.selectedPlaylistVideos.isNotEmpty()) {
                        "${vm.selectedPlaylistVideos.size} videos • @WEALTHORBITCENTRE"
                    } else {
                        playlist.videoCountText.ifBlank { "Loading playlist..." }
                    },
                    color = c.textTertiary,
                    fontSize = 11.sp
                )
            }
            if (vm.selectedPlaylistVideos.isNotEmpty()) {
                Button(
                    onClick = {
                        vm.playVideo(
                            video = vm.selectedPlaylistVideos.first(),
                            queue = vm.selectedPlaylistVideos,
                            playlistId = playlist.playlistId
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = YouTubeRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .testTag("playlist_play_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Play All", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        when {
            vm.isPlaylistLoading -> {
                FeedLoadingState(message = "Loading videos in \"${playlist.title}\"...")
            }
            vm.selectedPlaylistVideos.isEmpty() -> {
                FeedEmptyState(
                    title = "No videos found in this playlist",
                    subtitle = "Tap Retry or open Channel view to watch directly inside the app.",
                    onRetry = { vm.openPlaylist(playlist) },
                    onOpenChannel = {
                        vm.closePlaylist()
                        vm.selectYouTubeSubTab(2)
                    }
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(vm.selectedPlaylistVideos, key = { _, v -> v.videoId }) { index, video ->
                        CompactVideoRow(
                            index = index + 1,
                            video = video,
                            isPlaying = false,
                            onClick = {
                                vm.playVideo(
                                    video = video,
                                    queue = vm.selectedPlaylistVideos,
                                    playlistId = playlist.playlistId
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactVideoRow(
    index: Int,
    video: YouTubeVideo,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    val c = AppTheme.c
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isPlaying) c.blue.copy(alpha = 0.14f) else c.surface)
            .border(
                width = 1.dp,
                color = if (isPlaying) c.blue else c.border,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("playlist_video_row_${video.videoId}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isPlaying) "▶" else "$index",
            color = if (isPlaying) c.blue else c.textTertiary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(24.dp)
        )
        Box(
            modifier = Modifier
                .width(124.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black)
        ) {
            AsyncImage(
                model = video.thumbnailUrl,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (video.durationText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.82f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = video.durationText,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = video.title,
                color = if (isPlaying) c.blue else c.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val sub = listOf(video.viewsText, video.publishedText).filter { it.isNotBlank() }
                .joinToString(" • ")
            if (sub.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = sub,
                    color = c.textTertiary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// -------------------------------------------------------------
// IN-APP YOUTUBE VIDEO PLAYER + UP NEXT QUEUE
// -------------------------------------------------------------
@Composable
private fun InAppVideoPlayerScreen(
    vm: MainViewModel,
    video: YouTubeVideo,
    queue: List<YouTubeVideo>,
    playlistId: String?
) {
    val c = AppTheme.c
    val currentIndex = queue.indexOfFirst { it.videoId == video.videoId }
    val hasPrev = currentIndex > 0
    val hasNext = currentIndex in 0 until queue.lastIndex
    var playerReloadNonce by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .testTag("in_app_video_player")
    ) {
        // Player Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.surface)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { vm.closeVideoPlayer() },
                modifier = Modifier.testTag("player_close_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Feed",
                    tint = c.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Now Playing",
                    color = c.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "@WEALTHORBITCENTRE",
                    color = YouTubeRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            // Switch between Embed Player and Mobile Watch Mode if a video restricts embedding
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.surface2)
                    .border(1.dp, c.border, RoundedCornerShape(8.dp))
                    .clickable { vm.toggleMobileWatchPlayer() }
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .testTag("player_mode_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (vm.useMobileWatchPlayer) "Embed Mode" else "Alt Player",
                    color = c.blue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            IconButton(
                onClick = { playerReloadNonce++ },
                modifier = Modifier.testTag("player_reload_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reload Video",
                    tint = c.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Video Player Surface (16:9 for Embed, taller for Mobile Watch)
        val playerModifier = if (vm.useMobileWatchPlayer) {
            Modifier
                .fillMaxWidth()
                .weight(1f)
        } else {
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        }

        Box(
            modifier = playerModifier.background(Color.Black)
        ) {
            if (vm.useMobileWatchPlayer) {
                ContainedWebView(
                    url = "https://m.youtube.com/watch?v=${video.videoId}",
                    cacheKey = "yt-mobile-watch-${video.videoId}",
                    reloadNonce = playerReloadNonce,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                ContainedWebView(
                    html = TradingViewHtml.youtubeVideoPlayerHtml(video.videoId, playlistId),
                    baseUrl = "https://wealthorbitcenter.com/",
                    cacheKey = "yt-embed-player-${video.videoId}",
                    reloadNonce = playerReloadNonce,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Video Title + Transport Controls + Up Next Queue (shown in standard 16:9 Embed Mode)
        if (!vm.useMobileWatchPlayer) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surface)
                    .border(1.dp, c.border)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = video.title,
                    color = c.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val info = listOf(video.viewsText, video.publishedText, video.durationText)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    Text(
                        text = info.ifBlank { "Playing inside USA Stocks" },
                        color = c.textTertiary,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { vm.playPreviousVideo() },
                            enabled = hasPrev,
                            modifier = Modifier.testTag("player_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Previous Video",
                                tint = if (hasPrev) c.textPrimary else c.textTertiary.copy(alpha = 0.4f)
                            )
                        }
                        IconButton(
                            onClick = { vm.playNextVideo() },
                            enabled = hasNext,
                            modifier = Modifier.testTag("player_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next Video",
                                tint = if (hasNext) c.textPrimary else c.textTertiary.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }

            if (queue.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "UP NEXT (${queue.size} VIDEOS)",
                        color = c.textTertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    if (currentIndex >= 0) {
                        Text(
                            text = "${currentIndex + 1} / ${queue.size}",
                            color = c.blue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(queue, key = { _, item -> item.videoId }) { index, item ->
                        CompactVideoRow(
                            index = index + 1,
                            video = item,
                            isPlaying = item.videoId == video.videoId,
                            onClick = { vm.playVideo(item, queue, playlistId) }
                        )
                    }
                    item { Spacer(Modifier.height(14.dp)) }
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

// -------------------------------------------------------------
// YOUTUBE MOBILE CHANNEL VIEW (In-App Contained WebView)
// -------------------------------------------------------------
@Composable
private fun YouTubeMobileChannelWebView() {
    val c = AppTheme.c
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.surface)
                .border(1.dp, c.border)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { if (webViewRef?.canGoBack() == true) webViewRef?.goBack() },
                enabled = canGoBack
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (canGoBack) c.textPrimary else c.textTertiary.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = "youtube.com/@WEALTHORBITCENTRE/playlists",
                color = c.textSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { reloadNonce++ }) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reload Channel",
                    tint = c.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        ContainedWebView(
            url = YouTubeFeedRepository.MOBILE_CHANNEL_PLAYLISTS_URL,
            cacheKey = "yt-mobile-channel-playlists",
            reloadNonce = reloadNonce,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            onCanGoBackChanged = { canGoBack = it },
            onWebViewAttached = { webViewRef = it }
        )
    }
}

// -------------------------------------------------------------
// FACEBOOK FULL-BLEED RESPONSIVE FEED SECTION
// -------------------------------------------------------------
@Composable
private fun FacebookFeedSection(vm: MainViewModel) {
    val c = AppTheme.c
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("facebook_feed_section")
    ) {
        // Compact control bar: Full Page vs Timeline Widget + Back & Reload
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.surface)
                .border(1.dp, c.border)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = { if (webViewRef?.canGoBack() == true) webViewRef?.goBack() },
                enabled = canGoBack,
                modifier = Modifier.testTag("fb_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Facebook Back",
                    tint = if (canGoBack) c.textPrimary else c.textTertiary.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SubFilterChip(
                label = "Full Page",
                selected = vm.facebookViewMode == 0,
                onClick = { vm.selectFacebookViewMode(0) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("fb_mode_fullpage")
            )
            SubFilterChip(
                label = "Timeline Widget",
                selected = vm.facebookViewMode == 1,
                onClick = { vm.selectFacebookViewMode(1) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("fb_mode_timeline")
            )

            IconButton(
                onClick = { reloadNonce++ },
                modifier = Modifier.testTag("fb_reload_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reload Facebook",
                    tint = c.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Full-bleed edge-to-edge WebView (no clipping, no fixed 650px cutoff)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(c.bg)
        ) {
            if (vm.facebookViewMode == 0) {
                ContainedWebView(
                    url = YouTubeFeedRepository.FACEBOOK_MOBILE_URL,
                    cacheKey = "fb-mobile-full-page",
                    reloadNonce = reloadNonce,
                    modifier = Modifier.fillMaxSize(),
                    onCanGoBackChanged = { canGoBack = it },
                    onWebViewAttached = { webViewRef = it }
                )
            } else {
                ContainedWebView(
                    html = TradingViewHtml.wealthOrbitFacebookEmbed(isDark = vm.isDarkMode),
                    baseUrl = "https://www.facebook.com/",
                    cacheKey = "fb-timeline-widget-${vm.isDarkMode}",
                    reloadNonce = reloadNonce,
                    modifier = Modifier.fillMaxSize(),
                    onCanGoBackChanged = { canGoBack = it },
                    onWebViewAttached = { webViewRef = it }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// LOADING & EMPTY STATES
// -------------------------------------------------------------
@Composable
private fun FeedLoadingState(message: String) {
    val c = AppTheme.c
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            CircularProgressIndicator(
                color = c.blue,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = message,
                color = c.textSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun FeedEmptyState(
    title: String,
    subtitle: String,
    onRetry: () -> Unit,
    onOpenChannel: () -> Unit
) {
    val c = AppTheme.c
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(16.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.OndemandVideo,
                contentDescription = null,
                tint = YouTubeRed,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                color = c.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = c.textSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Retry", fontSize = 12.sp)
                }
                Button(
                    onClick = onOpenChannel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = YouTubeRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Open Channel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
