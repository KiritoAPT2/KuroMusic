package com.kuromusic.ui.skin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.kuromusic.data.model.HomeShelf
import com.kuromusic.data.model.ShelfItem
import com.kuromusic.data.model.Song
import com.kuromusic.ui.components.SongRow
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import java.io.File
import kotlin.math.min

@Immutable
data class MochyPageData(
    val title: String = "",
    val subtitle: String = "",
    val count: Int? = null,
    val coverUrl: String? = null,
    val query: String = "",
    val songs: List<Song> = emptyList(),
    val librarySongs: List<Song> = emptyList(),
    val shelves: List<HomeShelf> = emptyList(),
)

data class MochyPageActions(
    val onSong: (List<Song>, Int) -> Unit = { _, _ -> },
    val onSongLongPress: (Song) -> Unit = {},
    val onPlay: () -> Unit = {},
    val onShuffle: () -> Unit = {},
    val onOpenBrowse: (ShelfItem) -> Unit = {},
    val onBrowseLongPress: (ShelfItem) -> Unit = {},
    val onOriginal: () -> Unit = {},
    val onRoute: (String) -> Unit = {},
)

@Composable
fun MochyPageTakeoverView(
    spec: MochySkinSpec,
    page: MochyPage,
    data: MochyPageData,
    actions: MochyPageActions,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val state = remember { MochyRuntimeState() }
    var tabValues by remember(page.id) { mutableStateOf(emptyMap<String, String>()) }
    val settings = remember(spec.settings, tabValues) { spec.settings + tabValues }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val factor = if (page.designWidth > 0f) {
            (min(maxWidth.value, maxHeight.value) / page.designWidth).coerceIn(0.6f, 1.8f)
        } else {
            1f
        }
        val baseDensity = LocalDensity.current

        Box(modifier = Modifier.fillMaxSize()) {
            page.backgroundImagePath?.let { path ->
                AsyncImage(
                    model = File(path),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            page.layers.forEach { elem ->
                val layer = elem as? JsonObject ?: return@forEach
                when (layer.str("type")?.lowercase()) {
                    "image" -> layer.str("image")?.let { image ->
                        val file = spec.resolveFile(image) ?: return@let
                        AsyncImage(
                            model = file,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Transparent)
                                .alpha((layer.flt("opacity") ?: 1f).coerceIn(0f, 1f)),
                        )
                    }
                    "color" -> {
                        val color = MochyExpr.parseColorOrNull(layer.str("color"), settings)
                        if (color != null) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(color.copy(alpha = (layer.flt("opacity") ?: 1f).coerceIn(0f, 1f))),
                            )
                        }
                    }
                }
            }
            if (page.backgroundDim > 0f) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = page.backgroundDim)))
            }
        }

        CompositionLocalProvider(
            LocalDensity provides Density(baseDensity.density * factor, baseDensity.fontScale),
        ) {
            val blocks = remember(page.blocks, settings) {
                page.blocks
                    .mapNotNull { it as? JsonObject }
                    .filter { MochyExpr.evalWhen(it.str("when"), settings, state) }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding() + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(blocks.size) { index ->
                    MochyTakeoverBlock(
                        obj = blocks[index],
                        spec = spec,
                        page = page,
                        data = data,
                        actions = actions,
                        settings = settings,
                        state = state,
                        onTab = { key, value -> tabValues = tabValues + (key to value) },
                        depth = 0,
                    )
                }
            }
        }
    }
}

@Composable
private fun MochyTakeoverBlock(
    obj: JsonObject,
    spec: MochySkinSpec,
    page: MochyPage,
    data: MochyPageData,
    actions: MochyPageActions,
    settings: Map<String, String>,
    state: MochyRuntimeState,
    onTab: (String, String) -> Unit,
    depth: Int,
) {
    if (depth > 6) return
    val whenExpr = obj.str("when")
    if (!MochyExpr.evalWhen(whenExpr, settings, state)) return

    when (obj.str("type")?.lowercase()) {
        "space" -> Spacer(Modifier.height((obj.flt("size") ?: 10f).coerceIn(0f, 400f).dp))

        "divider" -> Box(
            Modifier
                .fillMaxWidth()
                .height((obj.flt("size") ?: 1f).coerceIn(0.5f, 8f).dp)
                .background(Color.White.copy(alpha = 0.18f)),
        )

        "title", "artist", "subtitle" -> {
            val isArtist = obj.str("type").equals("artist", ignoreCase = true)
            val fallback = if (isArtist) data.subtitle else data.title
            val text = (obj.str("text") ?: fallback).pageText(spec, data)
            if (text.isBlank()) return
            Text(
                text = text,
                color = obj.color(spec, settings) ?: Color.White,
                fontSize = (obj.flt("size") ?: if (isArtist) 14f else 30f).coerceIn(8f, 72f).sp,
                fontWeight = if (isArtist) obj.fontWeight() else FontWeight.Bold,
                fontFamily = spec.fontFamily,
                textAlign = obj.textAlign(),
                maxLines = obj.int("lines")?.coerceIn(1, 20) ?: 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
            )
        }

        "heading", "text" -> {
            val text = obj.str("text")?.pageText(spec, data) ?: return
            val isHeading = obj.str("type").equals("heading", ignoreCase = true)
            Text(
                text = text,
                color = obj.color(spec, settings) ?: Color.White,
                fontSize = (obj.flt("size") ?: if (isHeading) 24f else 14f).coerceIn(8f, 72f).sp,
                fontWeight = when {
                    isHeading -> FontWeight.Bold
                    else -> obj.fontWeight()
                },
                fontFamily = spec.fontFamily,
                textAlign = obj.textAlign(),
                maxLines = obj.int("lines")?.coerceIn(1, 20) ?: Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
            )
        }

        "image" -> {
            val file = spec.resolveFile(obj.str("image")) ?: return
            val corner = (obj.flt("corner") ?: 0f).coerceIn(0f, 80f).dp
            val height = obj.flt("height")?.coerceIn(24f, 800f)?.dp
            AsyncImage(
                model = file,
                contentDescription = null,
                contentScale = if (height == null) ContentScale.FillWidth else ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (height != null) Modifier.height(height) else Modifier)
                    .clip(RoundedCornerShape(corner)),
            )
        }

        "card", "box", "panel" -> {
            val corner = (obj.flt("corner") ?: 22f).coerceIn(0f, 80f).dp
            val shape = RoundedCornerShape(corner)
            val fill = obj.color(spec, settings)
                ?: if (obj.bool("glass") == true) Color.White.copy(alpha = 0.08f) else null
            val strokeColor = obj.color(spec, settings, "strokeColor")
            val stroke = (obj.flt("stroke") ?: 0f).coerceIn(0f, 6f).dp
            val padding = (obj.flt("padding") ?: 16f).coerceIn(0f, 60f).dp
            val click = obj.caller(actions, data, settings)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(shape)
                    .then(if (fill != null && fill.alpha > 0f) Modifier.background(fill, shape) else Modifier)
                    .then(
                        if (stroke > 0.dp && strokeColor != null && strokeColor.alpha > 0f) {
                            Modifier.border(stroke, strokeColor, shape)
                        } else {
                            Modifier
                        },
                    )
                    .then(if (click != null) Modifier.clickable { click() } else Modifier)
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                obj.children(settings, state).forEach { child ->
                    MochyTakeoverBlock(
                        obj = child,
                        spec = spec,
                        page = page,
                        data = data,
                        actions = actions,
                        settings = settings,
                        state = state,
                        onTab = onTab,
                        depth = depth + 1,
                    )
                }
            }
        }

        "row" -> {
            val gap = (obj.flt("gap") ?: 10f).coerceIn(0f, 40f).dp
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                obj.children(settings, state).forEach { child ->
                    Box(Modifier.weight(1f)) {
                        MochyTakeoverBlock(
                            obj = child,
                            spec = spec,
                            page = page,
                            data = data,
                            actions = actions,
                            settings = settings,
                            state = state,
                            onTab = onTab,
                            depth = depth + 1,
                        )
                    }
                }
            }
        }

        "column" -> {
            val gap = (obj.flt("gap") ?: 10f).coerceIn(0f, 40f).dp
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                obj.children(settings, state).forEach { child ->
                    MochyTakeoverBlock(
                        obj = child,
                        spec = spec,
                        page = page,
                        data = data,
                        actions = actions,
                        settings = settings,
                        state = state,
                        onTab = onTab,
                        depth = depth + 1,
                    )
                }
            }
        }

        "stack" -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((obj.flt("height") ?: 180f).coerceIn(40f, 600f).dp)
                    .padding(horizontal = 14.dp),
            ) {
                obj.children(settings, state).forEach { child ->
                    MochyTakeoverBlock(
                        obj = child,
                        spec = spec,
                        page = page,
                        data = data,
                        actions = actions,
                        settings = settings,
                        state = state,
                        onTab = onTab,
                        depth = depth + 1,
                    )
                }
            }
        }

        "cover" -> {
            val height = (obj.flt("height") ?: 240f).coerceIn(80f, 800f).dp
            val corner = (obj.flt("corner") ?: 24f).coerceIn(0f, 80f).dp
            val shape = RoundedCornerShape(corner)
            Box(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .fillMaxWidth()
                    .height(height)
                    .clip(shape)
                    .background(Color.White.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center,
            ) {
                if (!data.coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = data.coverUrl,
                        contentDescription = data.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Album,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(56.dp),
                    )
                }
            }
        }

        "play", "shuffle" -> {
            val isPlay = obj.str("type").equals("play", ignoreCase = true)
            val label = obj.str("text")?.pageText(spec, data)
                ?: if (isPlay) "Play" else "Shuffle"
            val onClick = if (isPlay) actions.onPlay else actions.onShuffle
            val corner = (obj.flt("corner") ?: 22f).coerceIn(0f, 50f).dp
            if (obj.bool("filled") == false) {
                OutlinedButton(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(corner),
                ) {
                    Icon(
                        if (isPlay) Icons.Rounded.PlayArrow else Icons.Rounded.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(label)
                }
            } else {
                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(corner),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = obj.color(spec, settings) ?: Color.White,
                        contentColor = Color.Black,
                    ),
                ) {
                    Icon(
                        if (isPlay) Icons.Rounded.PlayArrow else Icons.Rounded.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(label)
                }
            }
        }

        "original" -> {
            OutlinedButton(
                onClick = actions.onOriginal,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                shape = RoundedCornerShape((obj.flt("corner") ?: 22f).coerceIn(0f, 50f).dp),
            ) {
                Text(obj.str("text")?.pageText(spec, data) ?: "Open original page")
            }
        }

        "actionButton", "button" -> {
            val click = obj.caller(actions, data, settings) ?: return
            val label = obj.str("text")?.pageText(spec, data) ?: return
            val corner = (obj.flt("corner") ?: 22f).coerceIn(0f, 50f).dp
            if (obj.bool("filled") == false) {
                OutlinedButton(
                    onClick = click,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(corner),
                ) { Text(label) }
            } else {
                Button(
                    onClick = click,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(corner),
                ) { Text(label) }
            }
        }

        "tabs", "segmented" -> {
            val key = obj.str("setting") ?: obj.str("key") ?: return
            val tabs = obj.tabItems()
            if (tabs.isEmpty()) return
            val selected = settings[key] ?: tabs.first().first
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                tabs.forEach { (value, label) ->
                    val active = value == selected
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) Color.White else Color.White.copy(alpha = 0.08f))
                            .clickable { onTab(key, value) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.Black else Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }
        }

        "songs", "tracks" -> {
            val source = obj.str("source")?.lowercase()
            val songs = data.songsFor(source)
            val limit = (obj.int("limit") ?: 120).coerceIn(1, 200)
            val visible = songs.take(limit)
            if (visible.isEmpty()) {
                Text(
                    text = obj.str("empty")?.pageText(spec, data) ?: "Nothing here yet",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                )
            } else if (obj.str("layout").equals("row", ignoreCase = true)) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                ) {
                    items(visible.size) { index ->
                        val song = visible[index]
                        Column(
                            modifier = Modifier.width(108.dp).clickable {
                                actions.onSong(visible, index)
                            },
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            CoverArt(url = song.thumbnailUrl, title = song.title, circle = false)
                            Text(
                                text = song.title,
                                color = Color.White,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = song.artist,
                                color = Color.White.copy(alpha = 0.62f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    visible.forEachIndexed { index, song ->
                        SongRow(
                            song = song,
                            onClick = { actions.onSong(visible, index) },
                            onLongPress = { actions.onSongLongPress(song) },
                            rowBackground = Color.Transparent,
                            subtitleColor = Color.White.copy(alpha = 0.62f),
                            downloadedTint = null,
                            trackNumber = if (obj.bool("numbers") == true) index + 1 else null,
                        )
                    }
                }
            }
        }

        "albums", "artists", "playlists" -> {
            val type = obj.str("type")?.lowercase().orEmpty()
            val source = obj.str("source")?.lowercase()
            val shelfItems = data.browseItemsFor(type, source)
            val limit = (obj.int("limit") ?: 20).coerceIn(1, 100)
            val visible = shelfItems.take(limit)
            if (visible.isEmpty()) {
                Text(
                    text = obj.str("empty")?.pageText(spec, data) ?: "Nothing here yet",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                )
            } else {
                when (obj.str("layout")?.lowercase()) {
                    "grid" -> {
                        val columns = (obj.int("columns") ?: 2).coerceIn(1, 4)
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            visible.chunked(columns).forEach { rowItems ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    rowItems.forEach { item ->
                                        BrowseCard(
                                            item = item,
                                            type = type,
                                            actions = actions,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    repeat(columns - rowItems.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                    "list" -> Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    ) {
                        visible.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { actions.onOpenBrowse(item) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.width(56.dp)) {
                                    CoverArt(
                                        url = item.thumbnailUrl,
                                        title = item.title,
                                        circle = type == "artists",
                                        height = 56.dp,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = item.title,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = item.subtitle,
                                        color = Color.White.copy(alpha = 0.62f),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                    else -> LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                    ) {
                        items(visible) { item ->
                            BrowseCard(
                                item = item,
                                type = type,
                                actions = actions,
                                modifier = Modifier.width(if (type == "artists") 104.dp else 132.dp),
                            )
                        }
                    }
                }
            }
        }

        "mochy_settings" -> {
            OutlinedButton(
                onClick = actions.onOriginal,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                shape = RoundedCornerShape(22.dp),
            ) { Text("Open settings") }
        }
    }
}

@Composable
private fun BrowseCard(
    item: ShelfItem,
    type: String,
    actions: MochyPageActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.clickable { actions.onOpenBrowse(item) },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        CoverArt(
            url = item.thumbnailUrl,
            title = item.title,
            circle = type == "artists",
        )
        Text(
            text = item.title,
            color = Color.White,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.subtitle,
            color = Color.White.copy(alpha = 0.62f),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CoverArt(
    url: String?,
    title: String,
    circle: Boolean,
    height: Dp = if (circle) 104.dp else 132.dp,
) {
    val shape = if (circle) CircleShape else RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.06f)),
        contentAlignment = Alignment.Center,
    ) {
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = url,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Album,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.45f),
                modifier = Modifier.size(36.dp),
            )
        }
    }
}

private fun JsonObject.children(
    settings: Map<String, String>,
    state: MochyRuntimeState,
): List<JsonObject> = (this["blocks"] as? JsonArray).orEmpty()
    .mapNotNull { it as? JsonObject }
    .filter { MochyExpr.evalWhen(it.str("when"), settings, state) }

private fun JsonObject.tabItems(): List<Pair<String, String>> =
    (this["items"] as? JsonArray ?: this["tabs"] as? JsonArray).orEmpty()
        .mapNotNull { elem ->
            when (elem) {
                is JsonPrimitive -> elem.contentOrNull?.let { it to it }
                is JsonObject -> {
                    val value = elem.str("value") ?: elem.str("key") ?: return@mapNotNull null
                    value to (elem.str("label") ?: value)
                }
                else -> null
            }
        }

@Composable
private fun JsonObject.caller(
    actions: MochyPageActions,
    data: MochyPageData,
    settings: Map<String, String>,
): (() -> Unit)? {
    val uriHandler = LocalUriHandler.current
    val route = str("route")
    val link = str("link")
    val search = str("search")
    val action = str("action")?.lowercase()
    val target = str("page") ?: str("sheetPage")

    return when {
        !route.isNullOrBlank() -> {
            val resolved = route.pageText(settings, data);
            { actions.onRoute(resolved) }
        }
        !link.isNullOrBlank() -> {
            val resolved = link.pageText(settings, data);
            { runCatching { uriHandler.openUri(resolved) } }
        }
        !search.isNullOrBlank() -> {
            val resolved = search.pageText(settings, data);
            { actions.onRoute("search:$resolved") }
        }
        !target.isNullOrBlank() -> {
            val resolved = target.pageText(settings, data);
            { actions.onRoute("page:$resolved") }
        }
        action == "play" -> actions.onPlay
        action == "shuffle" -> actions.onShuffle
        action == "original" -> actions.onOriginal
        else -> null
    }
}

private fun JsonObject.str(key: String): String? =
    (this[key] as? JsonPrimitive)?.contentOrNull

private fun JsonObject.flt(key: String): Float? =
    (this[key] as? JsonPrimitive)?.floatOrNull

private fun JsonObject.int(key: String): Int? =
    (this[key] as? JsonPrimitive)?.intOrNull

private fun JsonObject.bool(key: String): Boolean? =
    (this[key] as? JsonPrimitive)?.booleanOrNull

private fun JsonObject.color(
    spec: MochySkinSpec,
    settings: Map<String, String>,
    key: String = "color",
): Color? = MochyExpr.parseColorOrNull(str(key), settings + spec.settings)

private fun JsonObject.fontWeight(): FontWeight = when (str("weight")?.lowercase()) {
    "thin" -> FontWeight.Thin
    "light" -> FontWeight.Light
    "medium" -> FontWeight.Medium
    "semibold" -> FontWeight.SemiBold
    "bold" -> FontWeight.Bold
    "black" -> FontWeight.Black
    else -> FontWeight.Normal
}

private fun JsonObject.textAlign(): TextAlign = when (str("align")?.lowercase()) {
    "start", "left" -> TextAlign.Start
    "end", "right" -> TextAlign.End
    else -> TextAlign.Center
}

private fun String.pageText(spec: MochySkinSpec, data: MochyPageData): String =
    pageText(spec.settings, data)

private fun String.pageText(settings: Map<String, String>, data: MochyPageData): String {
    var out = this
        .replace("{title}", data.title)
        .replace("{subtitle}", data.subtitle)
        .replace("{count}", data.count?.toString().orEmpty())
        .replace("{query}", data.query)
    out = MochyExpr.resolveTokens(out, settings, MochyRuntimeState())
    return out
}

private fun MochyPageData.songsFor(source: String?): List<Song> = when (source) {
    "library" -> librarySongs
    "subject", null, "" -> songs
    "recent" -> shelves.firstOrNull {
        val title = it.title.lowercase()
        title.contains("recent") || title.contains("reciente") || title.contains("volver")
    }?.items?.mapNotNull { it.asSong() } ?: librarySongs
    "liked" -> shelves.firstOrNull {
        val title = it.title.lowercase()
        title.contains("liked") || title.contains("gusta")
    }?.items?.mapNotNull { it.asSong() } ?: librarySongs
    "downloaded" -> shelves.firstOrNull {
        val title = it.title.lowercase()
        title.contains("download") || title.contains("descarg")
    }?.items?.mapNotNull { it.asSong() } ?: librarySongs
    else -> songs.ifEmpty { librarySongs }
}

private fun MochyPageData.browseItemsFor(type: String, source: String?): List<ShelfItem> {
    val shelves = if (source == "subject") {
        shelves
    } else {
        shelves.filter { shelf ->
            val title = shelf.title.lowercase()
            when (type) {
                "albums" -> title.contains("album") || title.contains("álbum")
                "artists" -> title.contains("artist") || title.contains("artista")
                "playlists" -> title.contains("playlist") || title.contains("lista")
                else -> false
            }
        }
    }
    return shelves
        .flatMap { it.items }
        .distinctBy { it.browseId ?: it.videoId ?: it.title }
}

private fun ShelfItem.asSong(): Song? = videoId?.let { id ->
    Song(
        videoId = id,
        title = title,
        artist = subtitle,
        thumbnailUrl = thumbnailUrl,
        isVideo = isVideo,
    )
}
