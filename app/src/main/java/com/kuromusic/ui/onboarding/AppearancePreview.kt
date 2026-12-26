package com.kuromusic.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kuromusic.R
import com.kuromusic.data.settings.AppSettings
import com.kuromusic.data.settings.ThemeMode
import com.kuromusic.ui.components.BottomTab
import com.kuromusic.ui.components.FloatingBottomBar
import com.kuromusic.ui.player.MeshGradientBackground
import com.kuromusic.ui.player.MeshPalette
import com.kuromusic.ui.player.PlayerTransportPreview
import com.kuromusic.ui.theme.kuroThemePalette
import dev.chrisbanes.haze.HazeState

/**
 * A live, scaled copy of the player and the dock. It is not a drawing of the
 * app: the transport is the real [PlayerTransportPreview] and the dock is the
 * real [FloatingBottomBar], both reading the same settings the options above
 * write, so every chip changes this frame exactly as it changes the app.
 */
@Composable
internal fun AppearancePreview(modifier: Modifier = Modifier) {
    val dynamicAurora by AppSettings.dynamicAurora.collectAsStateWithLifecycle()
    val kuroTheme by AppSettings.kuroTheme.collectAsStateWithLifecycle()
    val themeMode by AppSettings.themeMode.collectAsStateWithLifecycle()
    val lightMode = when (themeMode) {
        ThemeMode.SYSTEM -> !isSystemInDarkTheme()
        ThemeMode.LIGHT -> true
        ThemeMode.DARK -> false
    }
    val (primary, secondary) = kuroThemePalette(kuroTheme, darkTheme = !lightMode)
    val palette = remember(dynamicAurora, kuroTheme, lightMode) {
        if (dynamicAurora) {
            listOf(
                Color(0xFF2E1065),
                Color(0xFFBE185D),
                Color(0xFF0B1120),
                Color(0xFF7C3AED),
            )
        } else {
            listOf(
                primary,
                secondary,
                Color(0xFF0B0B0F),
                lerp(Color(0xFF0B0B0F), primary, 0.42f),
            )
        }
    }
    val hazeState = remember { HazeState() }
    val homeLabel = stringResource(R.string.home)
    val exploreLabel = stringResource(R.string.explore)
    val libraryLabel = stringResource(R.string.library)
    val searchLabel = stringResource(R.string.search)
    val tabs = remember(homeLabel, exploreLabel, libraryLabel, searchLabel) {
        listOf(
            BottomTab(homeLabel, Icons.Rounded.Home),
            BottomTab(exploreLabel, Icons.Rounded.Explore),
            BottomTab(libraryLabel, Icons.Rounded.LibraryMusic),
            BottomTab(searchLabel, Icons.Rounded.Search),
        )
    }
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(214.dp)
                .height(304.dp)
                .shadow(22.dp, RoundedCornerShape(36.dp))
                .clip(RoundedCornerShape(36.dp))
                .background(Color(0xFF07070A))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(36.dp))
                .padding(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.Black),
            ) {
                MeshGradientBackground(
                    palette = MeshPalette(palette),
                    modifier = Modifier.fillMaxSize(),
                    continuous = false,
                    blurRadius = 34.dp,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.18f),
                                0.55f to Color.Black.copy(alpha = 0.08f),
                                1f to Color.Black.copy(alpha = 0.46f),
                            ),
                        ),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    PreviewStatusBar()
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(88.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(primary, secondary))),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.kuromusic_estrella),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Transparent,
                                        1f to Color.Black.copy(alpha = 0.38f),
                                    ),
                                ),
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = "Aurora",
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                    Text(
                        text = stringResource(R.string.onboarding_preview_badge),
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.66f),
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                scaleX = 0.82f
                                scaleY = 0.82f
                            },
                        ) {
                            PlayerTransportPreview(
                                isPlaying = true,
                                compact = true,
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    FloatingBottomBar(
                        tabs = tabs,
                        selectedIndex = selectedTab,
                        onTabSelected = { selectedTab = it },
                        hazeState = hazeState,
                        modifier = Modifier.fillMaxWidth(),
                        applyWindowInsets = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewStatusBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        Text(
            text = "9:41",
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.82f),
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(3.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.8f)),
        )
        Spacer(Modifier.width(2.dp))
        Box(
            modifier = Modifier
                .width(10.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(1.dp))
                .border(0.5.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(1.dp)),
        )
    }
}
