package com.kuromusic.ui.screens

import com.kuromusic.ui.icons.SfIcons
import com.kuromusic.wear.WatchInstaller
import android.content.Context
import androidx.annotation.StringRes
import android.content.Intent
import android.media.AudioFormat
import android.media.audiofx.AudioEffect
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.ScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOff
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.WebAssetOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.Wifi
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import com.kuromusic.data.lyrics.translationLanguageName
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import com.kuromusic.ui.components.IosSwitch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import kotlin.math.abs
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import com.kuromusic.AppIcon
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import com.kuromusic.ui.components.PillSegmentedControl
import com.kuromusic.ui.components.isGlassSupported
import com.kuromusic.ui.components.languageDisplayNameRes
import com.kuromusic.ui.components.MessageState
import com.kuromusic.ui.components.SearchField
import com.kuromusic.ui.components.TextInputAlert
import com.kuromusic.ui.components.thumbnailBorder
import com.kuromusic.ui.performance.resolvePerformanceRefreshRate
import com.kuromusic.ui.performance.supportedPerformanceRefreshRates
import com.kuromusic.data.model.Account
import com.kuromusic.data.LocalMediaRepository
import com.kuromusic.data.NerdStats
import com.kuromusic.data.scrobbling.LastFM
import com.kuromusic.data.listentogether.ListenTogether
import com.kuromusic.data.settings.AppBarCornerStyle
import com.kuromusic.data.settings.AppBarLabelMode
import com.kuromusic.data.settings.AppBarSize
import com.kuromusic.data.settings.AppBarStyle
import com.kuromusic.data.settings.AppSettings
import androidx.compose.material.icons.rounded.Delete
import com.kuromusic.data.settings.CommunityThemeManager
import com.kuromusic.data.settings.KuroCommunityTheme
import com.kuromusic.data.skin.InstalledSkinPack
import com.kuromusic.data.skin.KuroSkinManager
import com.kuromusic.data.settings.KuroTheme
import com.kuromusic.data.settings.PlayerControlsStyle
import com.kuromusic.data.settings.PlayerSeekBarStyle
import com.kuromusic.data.settings.StartTab
import com.kuromusic.ui.theme.kuroThemePalette
import com.kuromusic.data.settings.OutputPcmMode
import com.kuromusic.data.settings.BitPerfectMode
import com.kuromusic.playback.AudioOutputStatus
import com.kuromusic.playback.audio.bitperfect.BitPerfectOutput
import com.kuromusic.data.settings.AutomixPerformanceMode
import com.kuromusic.playback.smart.AutomixModels
import com.kuromusic.R
import com.kuromusic.data.sources.DeviceCodecs
import com.kuromusic.data.settings.AudioQuality
import com.kuromusic.data.settings.DownloadQuality
import com.kuromusic.data.settings.ThemeMode
import com.kuromusic.data.settings.AppFont
import com.kuromusic.data.settings.HomeHeaderStyle
import com.kuromusic.data.settings.PlayerCoverStyle
import com.kuromusic.data.settings.PlayerQuickAction
import com.kuromusic.data.settings.PlayerTheme
import com.kuromusic.data.settings.SongMenuStyle
import com.kuromusic.data.stats.Backup
import com.kuromusic.playback.AudioCache
import com.kuromusic.ui.player.fullBleedArtworkAvailable
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import java.util.Locale

/**
 * Grouped settings, in the shape phones have taught people to expect: inset
 * cards of rows, a leading glyph per row, the current value on the right, and a
 * plain-language footer under any group whose effect isn't obvious from its
 * title. Anything with more than two choices opens a sheet rather than pushing
 * a row of chips into the layout.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    /** The window's width, for the gates that depend on it. */
    windowWidth: Dp,
    signedIn: Boolean,
    account: Account?,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onAccountScrobbling: () -> Unit,
    onEqualizer: () -> Unit,
    onOpenReplay: () -> Unit,
    /** Opens [DriveBackupScreen], under Backup and Restore. */
    onDriveBackup: () -> Unit,
    onLyricsSources: () -> Unit,
    onTranslationLanguage: () -> Unit,
    onSources: () -> Unit,
    onListenTogether: () -> Unit,
    onWearOs: () -> Unit,
    onSpotifyCanvasAuth: () -> Unit,
    onAppLanguage: () -> Unit,
    onEditSignatureApi: () -> Unit,
    /**
     * Asks before [mode] is turned on: it hands volume to the DAC at full
     * scale. Shown in the app's frosted alert, which needs the app's blur.
     */
    onConfirmBitPerfect: (BitPerfectMode) -> Unit,
    /** Asks before a DAC with no settable volume may play at full scale. */
    onConfirmFixedVolume: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    /**
     * The category this page is, or null for the main page — which lists the
     * categories rather than their rows, until something is typed into its
     * search field.
     */
    section: SettingsCategory? = null,
    /** Opens one category as a page of its own. */
    onOpenSection: (SettingsCategory) -> Unit = {},
    /** Opens a choice with more options than its row can show, as a page. */
    onOpenChoice: (SettingsChoiceKind) -> Unit = {},
) {
    val context = LocalContext.current

    val wifiQuality by AppSettings.audioQualityWifi.collectAsStateWithLifecycle()
    val cellularQuality by AppSettings.audioQualityCellular.collectAsStateWithLifecycle()
    val metered by AppSettings.meteredConnection.collectAsStateWithLifecycle()
    val crossfade by AppSettings.crossfadeSeconds.collectAsStateWithLifecycle()
    val smartFade by AppSettings.smartFadeEnabled.collectAsStateWithLifecycle()
    val automixModels by AutomixModels.state.collectAsStateWithLifecycle()
    val automixPerformance by AppSettings.automixPerformanceMode.collectAsStateWithLifecycle()
    val skipSilence by AppSettings.skipSilence.collectAsStateWithLifecycle()
    val sleepTimerFadeOut by AppSettings.sleepTimerFadeOut.collectAsStateWithLifecycle()
    val dolbyAtmos by AppSettings.dolbyAtmos.collectAsStateWithLifecycle()
    val directSourceStream by AppSettings.directSourceStream.collectAsStateWithLifecycle()
    // A property of the hardware, so it is read once rather than remembered
    // against a key that can never change — see [DeviceCodecs.playsDolbyAtmos],
    // which caches the codec-list walk for the life of the process.
    val dolbyAtmosSupported = DeviceCodecs.playsDolbyAtmos
    val spatialAudio by AppSettings.spatialAudio.collectAsStateWithLifecycle()
    val nerdStats by AppSettings.showNerdStats.collectAsStateWithLifecycle()
    val bestPart by AppSettings.showBestPart.collectAsStateWithLifecycle()
    val listenTogetherButton by AppSettings.showListenTogetherButton.collectAsStateWithLifecycle()
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val disableBlendEffects by AppSettings.disableBlendEffects.collectAsStateWithLifecycle()
    val liquidGlass by AppSettings.liquidGlass.collectAsStateWithLifecycle()
    val glassPerformance by AppSettings.glassPerformance.collectAsStateWithLifecycle()
    val progressiveBlur by AppSettings.progressiveBlur.collectAsStateWithLifecycle()
    val liquidGlassSupported = isGlassSupported()
    val lyricsBlur by AppSettings.lyricsBlur.collectAsStateWithLifecycle()
    val animatedCanvas by AppSettings.animatedCanvas.collectAsStateWithLifecycle()
    val canvasOverCellular by AppSettings.canvasOverCellular.collectAsStateWithLifecycle()
    val signatureApiEnabled by AppSettings.signatureApiEnabled.collectAsStateWithLifecycle()
    val signatureApiUrl by AppSettings.signatureApiUrl.collectAsStateWithLifecycle()
    val fullBleedArtwork by AppSettings.fullBleedArtwork.collectAsStateWithLifecycle()
    val fullBleedDetailArtwork by AppSettings.fullBleedDetailArtwork.collectAsStateWithLifecycle()
    val showTotalDuration by AppSettings.showTotalDuration.collectAsStateWithLifecycle()
    val playerTheme by AppSettings.playerTheme.collectAsStateWithLifecycle()
    val syncedLyrics by AppSettings.syncedLyrics.collectAsStateWithLifecycle()
    val hideLyricsPreview by AppSettings.hideLyricsPreview.collectAsStateWithLifecycle()
    val lyricsSources by AppSettings.lyricsSources.collectAsStateWithLifecycle()
    val translationLanguage by AppSettings.translationLanguage.collectAsStateWithLifecycle()
    val theme by AppSettings.themeMode.collectAsStateWithLifecycle()
    val kuroTheme by AppSettings.kuroTheme.collectAsStateWithLifecycle()
    val appFont by AppSettings.appFont.collectAsStateWithLifecycle()
    val sessionId by AppSettings.audioSessionId.collectAsStateWithLifecycle()
    val outputPcmMode by AppSettings.outputPcmMode.collectAsStateWithLifecycle()
    val preferUsbDac by AppSettings.preferUsbDac.collectAsStateWithLifecycle()
    val bitPerfectMode by AppSettings.bitPerfectMode.collectAsStateWithLifecycle()
    val bitPerfectStatus by BitPerfectOutput.status.collectAsStateWithLifecycle()
    val bitPerfectReady by BitPerfectOutput.ready.collectAsStateWithLifecycle()
    val dacVolume by BitPerfectOutput.hardwareVolume.collectAsStateWithLifecycle()
    val usbAllowFixedVolume by AppSettings.usbAllowFixedVolume.collectAsStateWithLifecycle()
    val convertForLimitedDac by AppSettings.convertForLimitedDac.collectAsStateWithLifecycle()
    val loudnessNormalization by AppSettings.loudnessNormalization.collectAsStateWithLifecycle()
    val loudnessOffOnSpeaker by AppSettings.loudnessOffOnSpeaker.collectAsStateWithLifecycle()
    val outputStatus by AudioOutputStatus.current.collectAsStateWithLifecycle()
    val playingFormat by NerdStats.current.collectAsStateWithLifecycle()
    val playingDolbyAtmos = playingFormat?.isDolbyAtmos == true
    val cacheLimitBytes by AppSettings.audioCacheLimitBytes.collectAsStateWithLifecycle()
    val showCacheFolder by AppSettings.showCacheFolder.collectAsStateWithLifecycle()
    val downloadQuality by AppSettings.downloadQuality.collectAsStateWithLifecycle()
    val wifiOnlyDownloads by AppSettings.wifiOnlyDownloads.collectAsStateWithLifecycle()
    val exportDownloads by AppSettings.exportDownloads.collectAsStateWithLifecycle()
    val syncDownloadedPlaylists by AppSettings.syncDownloadedPlaylists.collectAsStateWithLifecycle()
    val downloadLikedSongs by AppSettings.downloadLikedSongs.collectAsStateWithLifecycle()
    val stopOnTaskRemoved by AppSettings.stopOnTaskRemoved.collectAsStateWithLifecycle()
    val hideVolumeBar by AppSettings.hideVolumeBar.collectAsStateWithLifecycle()
    val hideStatusBarInPlayer by AppSettings.hideStatusBarInPlayer.collectAsStateWithLifecycle()
    val hideSongStatus by AppSettings.hideSongStatus.collectAsStateWithLifecycle()
    val showQueueHistory by AppSettings.showQueueHistory.collectAsStateWithLifecycle()
    val swipeToPlayNext by AppSettings.swipeToPlayNext.collectAsStateWithLifecycle()
    val dontRepeatSuggestions by AppSettings.dontRepeatSuggestions.collectAsStateWithLifecycle()
    val preferMusicOnly by AppSettings.preferMusicOnly.collectAsStateWithLifecycle()
    val squareVideoThumbnails by AppSettings.squareVideoThumbnails.collectAsStateWithLifecycle()
    val hideRecents by AppSettings.hideRecents.collectAsStateWithLifecycle()
    val hideHomeVideos by AppSettings.hideHomeVideos.collectAsStateWithLifecycle()
    val hideTopPicks by AppSettings.hideTopPicks.collectAsStateWithLifecycle()
    val hideHomeMoods by AppSettings.hideHomeMoods.collectAsStateWithLifecycle()
    val smartVersionAlignment by AppSettings.smartVersionAlignment.collectAsStateWithLifecycle()
    val filterNonMusicAudio by AppSettings.filterNonMusicAudio.collectAsStateWithLifecycle()
    val localMusicFolderUri by AppSettings.localMusicFolderUri.collectAsStateWithLifecycle()
    val highPerformanceMode by AppSettings.highPerformanceMode.collectAsStateWithLifecycle()
    val performanceRefreshRate by AppSettings.performanceRefreshRate.collectAsStateWithLifecycle()
    val currentDisplay = LocalView.current.display
    val supportedRefreshRates = remember(currentDisplay) {
        currentDisplay.supportedPerformanceRefreshRates()
    }
    val selectedPerformanceRefreshRate = remember(currentDisplay, performanceRefreshRate) {
        currentDisplay.resolvePerformanceRefreshRate(performanceRefreshRate)
    }

    LaunchedEffect(selectedPerformanceRefreshRate, performanceRefreshRate) {
        if (selectedPerformanceRefreshRate != performanceRefreshRate) {
            AppSettings.setPerformanceRefreshRate(selectedPerformanceRefreshRate)
        }
    }

    // Scrobbling states
    val lastfmEnabled by AppSettings.lastfmEnabled.collectAsStateWithLifecycle()
    val lastfmUsername by AppSettings.lastfmUsername.collectAsStateWithLifecycle()
    val lastfmSessionKey by AppSettings.lastfmSessionKey.collectAsStateWithLifecycle()
    val lastfmScrobbleEnabled by AppSettings.lastfmScrobbleEnabled.collectAsStateWithLifecycle()
    val lastfmNowPlayingEnabled by AppSettings.lastfmNowPlaying.collectAsStateWithLifecycle()
    val scrobbleMinDuration by AppSettings.scrobbleMinDuration.collectAsStateWithLifecycle()
    val scrobbleDelayPercent by AppSettings.scrobbleDelayPercent.collectAsStateWithLifecycle()
    val scrobbleDelaySeconds by AppSettings.scrobbleDelaySeconds.collectAsStateWithLifecycle()
    val listenBrainzEnabled by AppSettings.listenBrainzEnabled.collectAsStateWithLifecycle()
    val listenBrainzToken by AppSettings.listenBrainzToken.collectAsStateWithLifecycle()

    val replayGenres by AppSettings.replayGenres.collectAsStateWithLifecycle()

    // Read here so the row can say "In a party · ABC123" rather than making
    // somebody open the screen to find out whether they are still in one.
    val party by ListenTogether.state.collectAsStateWithLifecycle()

    // Filters the rows below — see [SettingsSearch]. Blank shows everything,
    // exactly as if the field weren't there.
    // Saveable so a search survives a trip into one of the pages it found.
    var searchQuery by rememberSaveable { mutableStateOf("") }
    // What the last export or import did, shown on the row that did it rather
    // than as a toast: a backup is the one action here whose outcome nobody can
    // check by looking at the app afterwards. Held per direction, or an import's
    // result reports itself under the word "Export".
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var importStatus by remember { mutableStateOf<String?>(null) }
    var confirmImport by remember { mutableStateOf(false) }
    var confirmClearSongCache by remember { mutableStateOf(false) }
    var confirmDeleteAutomixModel by remember { mutableStateOf(false) }
    var showPerformanceWarning by remember { mutableStateOf(false) }
    var showPerformanceConfirmation by remember { mutableStateOf(false) }
    val backupScope = rememberCoroutineScope()

    val batterySettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        showPerformanceConfirmation = true
    }
    val localMusicFolderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { folder ->
        if (folder == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                folder,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        AppSettings.setLocalMusicFolderUri(folder.toString())
    }

    /**
     * Both halves go through the system document picker rather than a path of
     * this app's own choosing. That is what puts the file somewhere the user can
     * actually find it — Drive, Files, a folder they already back up — and it
     * means neither direction needs a storage permission, since the grant
     * arrives with the document they picked.
     */
    val exportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { target ->
        if (target == null) return@rememberLauncherForActivityResult
        backupScope.launch {
            exportStatus = Backup.exportTo(context, target).fold(
                onSuccess = { months ->
                    context.getString(R.string.export_succeeded, context.countOfMonths(months))
                },
                onFailure = {
                    context.getString(R.string.export_failed, it.message ?: context.getString(R.string.unknown_error))
                },
            )
        }
    }
    val importPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { source ->
        if (source == null) return@rememberLauncherForActivityResult
        backupScope.launch {
            importStatus = Backup.importFrom(context, source).fold(
                onSuccess = {
                    context.getString(R.string.import_succeeded, context.countOfMonths(it.months), it.from)
                },
                onFailure = {
                    context.getString(R.string.import_failed, it.message ?: context.getString(R.string.unknown_error))
                },
            )
        }
    }
    var showListenBrainzTokenDialog by remember { mutableStateOf(false) }
    var showLastfmLoginDialog by remember { mutableStateOf(false) }
    val scrobbleScope = rememberCoroutineScope()

    val version = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.0"
    }

    // Made fresh on every pass rather than remembered: it tallies the rows
    // that answered to the query, and that tally has to start from zero each
    // time the query changes.
    //
    // A category page shows all of its rows, so it searches for nothing. The
    // main page searches every category at once: typed into, it lays out the
    // rows that answer from all of them, as the single page Settings once was.
    val search = SettingsSearch(if (section == null) searchQuery else "", inPage = section != null)
    val searching = section == null && searchQuery.isNotBlank()
    fun shows(category: SettingsCategory) = section == category || searching
    val watchAvailable = remember { WatchInstaller.available(context) }

    // What is left after a keystroke is a different list, and the offset the
    // last one was scrolled to means nothing in it.
    val scrollState = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    var isFirstSearchComposition by remember { mutableStateOf(true) }
    LaunchedEffect(searchQuery) {
        if (isFirstSearchComposition) {
            // Skip the initial composition — on Activity recreation, and on
            // coming back from a page opened here: rememberSaveable already
            // restored the scroll position and the query it belongs to.
            isFirstSearchComposition = false
        } else {
            isFirstSearchComposition = false
            scrollState.scrollTo(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(contentPadding),
    ) {
        SettingsPageTitle(stringResource(section?.title ?: R.string.settings))
        if (section == null) {
            SearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSubmit = {},
                placeholder = stringResource(R.string.settings_search_hint),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 4.dp),
            )

            if (!searching) {
                KuroControlHub(
                    version = version,
                    signedIn = signedIn,
                    account = account,
                    partyCode = party.code,
                    partyCount = party.members.size.takeIf { party.inParty && it > 1 },
                    onAccountScrobbling = onAccountScrobbling,
                    onEqualizer = onEqualizer,
                    onListenTogether = onListenTogether,
                    onOpenReplay = onOpenReplay,
                    onSources = onSources,
                )
            }

            if (searching) SearchableSettingsGroup(search) {
                val accountTitle = stringResource(R.string.account_integrations)
                // What the row opens is the scrobbling screen, so the services it
                // signs into are worth typing at this field even though none of
                // them is named on the row itself.
                row(accountTitle, "scrobbling", "last.fm", "listenbrainz") {
                    val avatarUrl = account?.thumbnailUrl?.takeIf { signedIn }
                    SettingsRow(
                        icon = SfIcons.Person,
                        iconContent = avatarUrl?.let { url ->
                            {
                                AsyncImage(
                                    model = url,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(ICON_SIZE).clip(CircleShape),
                                )
                            }
                        },
                        title = accountTitle,
                        subtitle = account?.email?.takeIf { it.isNotBlank() }
                            ?: stringResource(if (signedIn) R.string.signed_in else R.string.not_signed_in),
                        onClick = onAccountScrobbling,
                    )
                }
                // Sits with the account rather than with Playback: a party is up to
                // five signed-in people, and being signed in is the whole of what
                // the row needs before it will do anything.
                val listenTogetherTitle = stringResource(R.string.listen_together)
                row(listenTogetherTitle, "jam", "party", "sync", "friends") {
                    SettingsRow(
                        icon = SfIcons.Groups,
                        title = listenTogetherTitle,
                        subtitle = party.code?.let {
                            stringResource(R.string.listen_together_in_party, it)
                        } ?: stringResource(R.string.listen_together_subtitle),
                        badge = party.members.size.takeIf { party.inParty && it > 1 }?.toString(),
                        onClick = onListenTogether,
                    )
                }
            }

            // The row that used to sit at the top of this group was called
            // "Lossless / HQ Audio" and toggled `SourceRegistry.setModuleEnabled` —
            // it switched the *module source* on and off, not lossless. Sources
            // above lists that as the module's own row now. Lossless itself is no
            // longer a setting at all — see
            // [SourceResolver.requestForNow][com.kuromusic.data.sources.SourceResolver.requestForNow].
            // The categories, each a page of its own — until there is a query,
            // when their rows answer here instead (below).
            if (!searching) {
                val dynamicAuroraMain by AppSettings.dynamicAurora.collectAsStateWithLifecycle()
                SettingsCategoryList(
                    kuroTheme = kuroTheme,
                    dynamicAurora = dynamicAuroraMain,
                    onOpen = onOpenSection,
                )
                if (watchAvailable) {
                    SettingsGroup {
                        WearOsSettingsRow(onClick = onWearOs)
                    }
                }
                KuroAboutCard(version = version)
            }
        }

        if (shows(SettingsCategory.AUDIO_QUALITY)) SearchableSettingsGroup(search, header = stringResource(R.string.audio_quality)) {
            val sourceTitle = stringResource(R.string.source)
            val sourceSubtitle = stringResource(R.string.sources_subtitle)
            row(sourceTitle, sourceSubtitle, "addon", "lossless") {
                SettingsRow(
                    icon = SfIcons.Extension,
                    title = sourceTitle,
                    subtitle = sourceSubtitle,
                    onClick = onSources,
                )
            }
            val directSourceTitle = stringResource(R.string.direct_source_stream)
            row(directSourceTitle, "addon", "direct", "prefetch", "read-ahead", divided = false) {
                SettingsSubRow(
                    title = directSourceTitle,
                    checked = directSourceStream && !party.inParty,
                    onCheckedChange = AppSettings::setDirectSourceStream,
                    subtitle = stringResource(R.string.direct_source_stream_in_party).takeIf { party.inParty },
                    enabled = !party.inParty,
                )
            }
            val onWifiTitle = stringResource(R.string.on_wifi)
            row(onWifiTitle, "wi-fi", "streaming quality") {
                SettingsRow(
                    icon = SfIcons.Wifi,
                    title = onWifiTitle,
                    badge = stringResource(R.string.in_use).takeIf { metered == false },
                    value = wifiQuality.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.AUDIO_QUALITY_WIFI) },
                )
            }
            val onMobileDataTitle = stringResource(R.string.on_mobile_data)
            row(onMobileDataTitle, "cellular", "streaming quality") {
                SettingsRow(
                    icon = SfIcons.SignalCellularAlt,
                    title = onMobileDataTitle,
                    badge = stringResource(R.string.in_use).takeIf { metered == true },
                    value = cellularQuality.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.AUDIO_QUALITY_CELLULAR) },
                )
            }
            val dolbyAtmosTitle = stringResource(R.string.dolby_atmos)
            row(dolbyAtmosTitle, "surround", "e-ac-3") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsRow(
                        iconPainter = painterResource(R.drawable.ic_dolby_atmos),
                        title = dolbyAtmosTitle,
                        subtitle = stringResource(
                            if (dolbyAtmosSupported) {
                                R.string.dolby_atmos_subtitle
                            } else {
                                R.string.dolby_atmos_unavailable
                            },
                        ),
                        enabled = dolbyAtmosSupported,
                        trailing = {
                            IosSwitch(
                                checked = dolbyAtmos && dolbyAtmosSupported,
                                onCheckedChange = AppSettings::setDolbyAtmos,
                                enabled = dolbyAtmosSupported,
                            )
                        },
                        onClick = { AppSettings.setDolbyAtmos(!dolbyAtmos) },
                    )
                }
            }
        }

        // Its own group rather than rows bolted onto the two above, because a
        // download is not a third kind of connection. The ceilings answer "what
        // does this minute cost"; these answer "what am I keeping, and when may
        // it be fetched" — and those two questions only make sense read
        // together, which is what puts them side by side here.
        if (shows(SettingsCategory.DOWNLOADS)) SearchableSettingsGroup(search, header = stringResource(R.string.downloads)) {
            val downloadQualityTitle = stringResource(R.string.download_quality)
            row(downloadQualityTitle, "offline", "lossless") {
                SettingsRow(
                    icon = SfIcons.Download,
                    title = downloadQualityTitle,
                    subtitle = stringResource(R.string.download_quality_subtitle, downloadQuality.perTrack),
                    value = downloadQuality.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.DOWNLOAD_QUALITY) },
                )
            }
            // Reads as part of Download quality above it, not as a setting
            // of its own — same treatment as Play animated cover over
            // cellular gets under Animated cover art.
            val downloadWifiOnlyTitle = stringResource(R.string.download_wifi_only)
            row(downloadWifiOnlyTitle, "wi-fi", "cellular", divided = false) {
                SettingsSubRow(
                    title = downloadWifiOnlyTitle,
                    checked = wifiOnlyDownloads,
                    onCheckedChange = AppSettings::setWifiOnlyDownloads,
                    badge = stringResource(R.string.blocking).takeIf { wifiOnlyDownloads && metered == true },
                )
            }
            val exportDownloadsTitle = stringResource(R.string.export_compatible_downloads)
            row(exportDownloadsTitle, "music folder") {
                SettingsSubRow(
                    title = exportDownloadsTitle,
                    checked = exportDownloads,
                    onCheckedChange = AppSettings::setExportDownloads,
                    subtitle = "Music/KuroMusic".takeIf { exportDownloads },
                )
            }
            val syncPlaylistsTitle = stringResource(R.string.sync_downloaded_playlists)
            row(syncPlaylistsTitle, "playlist", "new songs", "background", "automatic") {
                SettingsSubRow(
                    title = syncPlaylistsTitle,
                    checked = syncDownloadedPlaylists,
                    onCheckedChange = AppSettings::setSyncDownloadedPlaylists,
                    subtitle = stringResource(R.string.sync_downloaded_playlists_subtitle),
                )
            }
            val downloadLikedTitle = stringResource(R.string.download_liked_songs)
            row(downloadLikedTitle, "liked", "favorites", "offline", "automatic") {
                SettingsSubRow(
                    title = downloadLikedTitle,
                    checked = downloadLikedSongs,
                    onCheckedChange = AppSettings::setDownloadLikedSongs,
                    subtitle = stringResource(R.string.download_liked_songs_subtitle),
                )
            }
        }

        if (shows(SettingsCategory.PLAYBACK)) SearchableSettingsGroup(
            search,
            header = stringResource(R.string.kuro_stability_header),
            showHeaderInPage = true,
            topSpacing = 0.dp,
        ) {
            val skipTempStreamErrorCache by AppSettings.skipTempStreamErrorCache.collectAsStateWithLifecycle()
            val skipTempTitle = stringResource(R.string.kuro_skip_temp_stream_cache)
            row(skipTempTitle, "429", "stream", "cache", "error", "red", "estabilidad") {
                SettingsRow(
                    icon = Icons.Rounded.Cached,
                    title = skipTempTitle,
                    subtitle = stringResource(R.string.kuro_skip_temp_stream_cache_sub),
                    trailing = {
                        IosSwitch(
                            checked = skipTempStreamErrorCache,
                            onCheckedChange = AppSettings::setSkipTempStreamErrorCache,
                        )
                    },
                    onClick = { AppSettings.setSkipTempStreamErrorCache(!skipTempStreamErrorCache) },
                )
            }
            val atomicQueueSave by AppSettings.atomicQueueSave.collectAsStateWithLifecycle()
            val atomicQueueTitle = stringResource(R.string.kuro_atomic_queue_save)
            row(atomicQueueTitle, "cola", "queue", "atomico", "atomic", "estabilidad") {
                SettingsRow(
                    icon = Icons.Rounded.Storage,
                    title = atomicQueueTitle,
                    subtitle = stringResource(R.string.kuro_atomic_queue_save_sub),
                    trailing = {
                        IosSwitch(
                            checked = atomicQueueSave,
                            onCheckedChange = AppSettings::setAtomicQueueSave,
                        )
                    },
                    onClick = { AppSettings.setAtomicQueueSave(!atomicQueueSave) },
                )
            }
            val screenOffPowerSave by AppSettings.screenOffPowerSave.collectAsStateWithLifecycle()
            val powerSaveTitle = stringResource(R.string.kuro_screen_off_power_save)
            row(powerSaveTitle, "bateria", "battery", "pantalla", "screen", "discord", "ahorro") {
                SettingsRow(
                    icon = Icons.Rounded.Brightness4,
                    title = powerSaveTitle,
                    subtitle = stringResource(R.string.kuro_screen_off_power_save_sub),
                    trailing = {
                        IosSwitch(
                            checked = screenOffPowerSave,
                            onCheckedChange = AppSettings::setScreenOffPowerSave,
                        )
                    },
                    onClick = { AppSettings.setScreenOffPowerSave(!screenOffPowerSave) },
                )
            }
        }

        if (shows(SettingsCategory.PLAYBACK)) SearchableSettingsGroup(
            search,
            header = stringResource(R.string.playback),
            footer = stringResource(R.string.bit_perfect_bypassed_footer).takeIf { bitPerfectReady },
            showHeaderInPage = true,
            topSpacing = 22.dp,
        ) {
            val showQuickBtn by AppSettings.showMiniPlayerQuickButton.collectAsStateWithLifecycle()
            val showPlayerDownload by AppSettings.showPlayerDownloadButton.collectAsStateWithLifecycle()
            row("Botón Repetir / Aleatorio en MiniReproductor", "repetir", "aleatorio", "repeat", "shuffle", "miniplayer") {
                SettingsRow(
                    icon = Icons.Rounded.Repeat,
                    title = stringResource(R.string.kuro_miniplayer_quick_btn),
                    subtitle = stringResource(R.string.kuro_miniplayer_quick_btn_sub),
                    trailing = {
                        IosSwitch(
                            checked = showQuickBtn,
                            onCheckedChange = AppSettings::setShowMiniPlayerQuickButton,
                        )
                    },
                    onClick = { AppSettings.setShowMiniPlayerQuickButton(!showQuickBtn) },
                )
            }
            row("Botón de descarga en reproductor", "descarga", "estrella", "favorito", "download") {
                SettingsRow(
                    icon = Icons.Rounded.Download,
                    title = stringResource(R.string.kuro_player_download_btn),
                    subtitle = stringResource(R.string.kuro_player_download_btn_sub),
                    trailing = {
                        IosSwitch(
                            checked = showPlayerDownload,
                            onCheckedChange = AppSettings::setShowPlayerDownloadButton,
                        )
                    },
                    onClick = { AppSettings.setShowPlayerDownloadButton(!showPlayerDownload) },
                )
            }
            val outputPrecisionTitle = stringResource(R.string.output_precision)
            row(outputPrecisionTitle, "pcm", "bit depth", "sample rate", "dac") {
                SettingsRow(
                    icon = SfIcons.GraphicEq,
                    title = outputPrecisionTitle,
                    subtitle = buildString {
                        append(outputStatus.sink)
                        append(" · ")
                        append(outputStatus.deviceName)
                        (outputStatus.actualSampleRateHz ?: outputStatus.sampleRatesHz.firstOrNull())
                            ?.let { append(" · ${it / 1000.0} kHz") }
                        append(" · ")
                        append(AudioOutputStatus.encodingLabel(outputStatus))
                    },
                )
                SegmentedControl(
                    options = OutputPcmMode.entries.map(OutputPcmMode::label),
                    selectedIndex = OutputPcmMode.entries.indexOf(outputPcmMode),
                    onSelect = { AppSettings.setOutputPcmMode(OutputPcmMode.entries[it]) },
                    modifier = Modifier.padding(start = TEXT_INSET, end = ROW_INSET, bottom = 14.dp),
                )
            }
            val preferUsbDacTitle = stringResource(R.string.prefer_usb_dac)
            row(preferUsbDacTitle, "headphone", "output") {
                SettingsSubRow(
                    title = preferUsbDacTitle,
                    checked = preferUsbDac,
                    onCheckedChange = AppSettings::setPreferUsbDac,
                    badge = stringResource(R.string.connected).takeIf { outputStatus.isUsb },
                )
            }
            val bitPerfectTitle = stringResource(R.string.bit_perfect_output)
            row(bitPerfectTitle, "usb", "dac", "exclusive", "hi-res", "bitperfect") {
                // The mode and the device it names can both be long, so they
                // go under the title rather than beside it, where they left
                // the title and status no room.
                SettingsRow(
                    icon = SfIcons.Usb,
                    title = bitPerfectTitle,
                    subtitleContent = {
                        Column {
                            Text(
                                text = bitPerfectSubtitle(bitPerfectMode, bitPerfectStatus),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = bitPerfectMode.localizedLabel(),
                                modifier = Modifier.padding(top = 2.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    onClick = { onOpenChoice(SettingsChoiceKind.BIT_PERFECT) },
                )
            }
            // The DAC's own attenuator: the only volume direct USB has, since
            // nothing upstream may scale a sample. It and the row after it
            // belong to Bit-perfect output, so neither is divided from it.
            dacVolume?.let { volume ->
                val dacVolumeTitle = stringResource(R.string.dac_volume)
                row(dacVolumeTitle, "volume", "usb", "dac", divided = false) {
                    SliderRow(
                        icon = SfIcons.VolumeUp,
                        title = dacVolumeTitle,
                        subtitle = stringResource(R.string.dac_volume_subtitle),
                        value = "%.1f dB".format(volume.currentDb),
                        sliderValue = volume.currentDb.toFloat(),
                        onSliderValue = { BitPerfectOutput.setHardwareVolume(it.toDouble()) },
                        valueRange = volume.minDb.toFloat()..volume.maxDb.toFloat(),
                        steps = 0,
                    )
                }
            }
            if (bitPerfectMode == BitPerfectMode.USB_DIRECT) {
                val fixedVolumeTitle = stringResource(R.string.usb_allow_fixed_volume)
                row(fixedVolumeTitle, "volume", "usb", "dac", divided = false) {
                    SettingsSubRow(
                        title = fixedVolumeTitle,
                        subtitle = stringResource(R.string.usb_allow_fixed_volume_subtitle),
                        checked = usbAllowFixedVolume,
                        onCheckedChange = { on ->
                            if (on) onConfirmFixedVolume() else AppSettings.setUsbAllowFixedVolume(false)
                        },
                    )
                }
            }
            if (bitPerfectMode != BitPerfectMode.OFF && bitPerfectMode.isSupported) {
                val convertTitle = stringResource(R.string.convert_for_limited_dac)
                row(convertTitle, "convert", "resample", "usb", "dac", "bitperfect", divided = false) {
                    SettingsSubRow(
                        title = convertTitle,
                        subtitle = stringResource(R.string.convert_for_limited_dac_subtitle),
                        checked = convertForLimitedDac,
                        onCheckedChange = AppSettings::setConvertForLimitedDac,
                    )
                }
            }
            val loudnessTitle = stringResource(R.string.loudness_normalization)
            row(loudnessTitle, "loudness", "volume", "normalize", "replaygain", "lufs") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsRow(
                        icon = SfIcons.VolumeUp,
                        title = loudnessTitle,
                        subtitle = stringResource(R.string.loudness_normalization_subtitle),
                        trailing = {
                            IosSwitch(
                                checked = loudnessNormalization,
                                onCheckedChange = AppSettings::setLoudnessNormalization,
                            )
                        },
                        onClick = { AppSettings.setLoudnessNormalization(!loudnessNormalization) },
                    )
                }
            }
            val loudnessSpeakerTitle = stringResource(R.string.loudness_off_on_speaker)
            row(loudnessSpeakerTitle, "loudness", "speaker", "normalize") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsSubRow(
                        title = loudnessSpeakerTitle,
                        checked = loudnessOffOnSpeaker,
                        onCheckedChange = AppSettings::setLoudnessOffOnSpeaker,
                    )
                }
            }
            // Automix decides its own length from each pair of tracks —
            // tempo, key, structure — so it replaces the manual slider rather
            // than needing it set to anything first.
            if (!smartFade) {
                val crossfadeTitle = stringResource(R.string.crossfade)
                row(crossfadeTitle, "fade", "gapless") {
                    BypassedByBitPerfect(bitPerfectReady) {
                        SliderRow(
                            icon = SfIcons.Waves,
                            title = crossfadeTitle,
                            subtitle = stringResource(R.string.crossfade_subtitle),
                            value = if (crossfade == 0) stringResource(R.string.off) else "${crossfade}s",
                            sliderValue = crossfade.toFloat(),
                            onSliderValue = { AppSettings.setCrossfadeSeconds(it.roundToInt()) },
                            valueRange = 0f..12f,
                            steps = 11,
                        )
                    }
                }
            }
            val automixTitle = stringResource(R.string.automix)
            val artTransitionTitle = stringResource(R.string.automix_art_transition)
            val miniArtTransitionTitle = stringResource(R.string.automix_mini_art_transition)
            row(
                automixTitle, "crossfade", "smart fade", "mix",
                artTransitionTitle.takeIf { smartFade }, miniArtTransitionTitle.takeIf { smartFade },
            ) {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsRow(
                        icon = SfIcons.AutoAwesome,
                        title = automixTitle,
                        subtitle = stringResource(
                            if (smartFade) R.string.automix_enabled_subtitle else R.string.automix_disabled_subtitle,
                        ),
                        trailing = {
                            IosSwitch(
                                checked = smartFade,
                                onCheckedChange = AppSettings::setSmartFadeEnabled,
                            )
                        },
                        onClick = { AppSettings.setSmartFadeEnabled(!smartFade) },
                    )
                    if (smartFade) {
                        val artwork by AppSettings.autoMixArtwork.collectAsStateWithLifecycle()
                        SettingsSubRow(
                            title = artTransitionTitle,
                            subtitle = stringResource(R.string.automix_art_transition_subtitle),
                            checked = artwork.artTransition,
                            onCheckedChange = AppSettings::setAutoMixArtTransition,
                            enabled = !bitPerfectReady,
                            subtitleEndPadding = 12.dp,
                        )
                        SettingsSubRow(
                            title = miniArtTransitionTitle,
                            subtitle = stringResource(R.string.automix_mini_art_transition_subtitle),
                            checked = artwork.miniPlayerTransition,
                            onCheckedChange = AppSettings::setAutoMixMiniPlayerTransition,
                            enabled = !bitPerfectReady,
                            titleMaxLines = 2,
                            subtitleEndPadding = 12.dp,
                        )
                    }
                }
            }
            // The weights Automix analyses with live outside the APK (see
            // AutomixModels): switching Automix on fetches them by itself,
            // and this row lets them be fetched ahead of time, retried after
            // a failure, or removed to free the space.
            val automixModelTitle = stringResource(R.string.automix_model)
            row(automixModelTitle, "automix", "model", "download", "storage", "free space") {
                val modelMb = (AutomixModels.totalBytes / 1_000_000).toInt()
                when (val model = automixModels) {
                    is AutomixModels.State.Downloading -> SettingsRow(
                        icon = SfIcons.Download,
                        title = automixModelTitle,
                        subtitle = stringResource(
                            R.string.automix_models_downloading,
                            modelMb,
                            (model.fraction * 100).toInt(),
                        ),
                    )
                    // The action sits under the description rather than on the
                    // right, where it squeezed the title and the text.
                    AutomixModels.State.Failed -> SettingsRow(
                        icon = SfIcons.Download,
                        title = automixModelTitle,
                        subtitleContent = {
                            SubtitleWithAction(
                                stringResource(R.string.automix_models_failed),
                                stringResource(R.string.retry),
                            )
                        },
                        onClick = AutomixModels::download,
                        trailing = {},
                    )
                    AutomixModels.State.Ready -> SettingsRow(
                        icon = SfIcons.Downloaded,
                        title = automixModelTitle,
                        subtitleContent = {
                            SubtitleWithAction(
                                stringResource(R.string.automix_model_ready, modelMb),
                                stringResource(R.string.delete),
                                actionColor = MaterialTheme.colorScheme.error,
                            )
                        },
                        onClick = { confirmDeleteAutomixModel = true },
                        trailing = {},
                    )
                    AutomixModels.State.Missing -> SettingsRow(
                        icon = SfIcons.Download,
                        title = automixModelTitle,
                        subtitleContent = {
                            SubtitleWithAction(
                                stringResource(R.string.automix_model_missing),
                                stringResource(R.string.automix_model_download, modelMb),
                            )
                        },
                        onClick = AutomixModels::download,
                        trailing = {},
                    )
                }
            }
            val automixPerformanceTitle = stringResource(R.string.automix_performance)
            row(automixPerformanceTitle, "cpu", "battery") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsRow(
                        icon = SfIcons.Tune,
                        title = automixPerformanceTitle,
                        subtitle = stringResource(R.string.automix_performance_subtitle),
                        value = automixPerformance.localizedLabel(),
                        onClick = { onOpenChoice(SettingsChoiceKind.AUTOMIX_PERFORMANCE) },
                    )
                }
            }
            val skipSilenceTitle = stringResource(R.string.skip_silence)
            row(skipSilenceTitle, "silence") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsRow(
                        icon = SfIcons.VolumeOff,
                        title = skipSilenceTitle,
                        // Silence skipping is Media3's own processor, and
                        // `DefaultAudioSink.configure` appends that processor list
                        // only on its 16-bit branch — the float branch gets the
                        // format converter and nothing else. So on a float track
                        // this switch really does nothing, and the row says so
                        // rather than letting someone toggle it and wonder. The
                        // equaliser is unaffected: it runs upstream of that sink.
                        subtitle = if (outputStatus.actualEncoding == AudioFormat.ENCODING_PCM_FLOAT) {
                            stringResource(R.string.skip_silence_float_subtitle)
                        } else {
                            stringResource(R.string.skip_silence_subtitle)
                        },
                        trailing = {
                            IosSwitch(
                                checked = skipSilence,
                                onCheckedChange = AppSettings::setSkipSilence,
                            )
                        },
                        onClick = { AppSettings.setSkipSilence(!skipSilence) },
                    )
                }
            }
            val sleepTimerFadeOutTitle = stringResource(R.string.sleep_timer_fade_out)
            row(sleepTimerFadeOutTitle, "sleep", "timer", "fade") {
                SettingsRow(
                    icon = SfIcons.SleepTimer,
                    title = sleepTimerFadeOutTitle,
                    subtitle = stringResource(R.string.sleep_timer_fade_out_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = sleepTimerFadeOut,
                            onCheckedChange = AppSettings::setSleepTimerFadeOut,
                        )
                    },
                    onClick = { AppSettings.setSleepTimerFadeOut(!sleepTimerFadeOut) },
                )
            }
            val spatialAudioTitle = stringResource(R.string.spatial_audio)
            row(spatialAudioTitle, "surround", "3d") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsRow(
                        icon = SfIcons.SurroundSound,
                        title = spatialAudioTitle,
                        // Widening a JOC stream would fight the object-based mix
                        // Dolby has already spatialized, so the service holds this
                        // off for the duration of an Atmos track — see
                        // `PlaybackService.applySpatialAudioEnabled`. Said on the
                        // row because the switch stays where the listener left it,
                        // and a switch reading "on" over an effect that is not
                        // running is the same silent lie the equaliser screen used
                        // to tell.
                        subtitle = if (playingDolbyAtmos) {
                            stringResource(R.string.spatial_audio_atmos_subtitle)
                        } else {
                            stringResource(R.string.spatial_audio_subtitle)
                        },
                        trailing = {
                            IosSwitch(
                                checked = spatialAudio,
                                onCheckedChange = AppSettings::setSpatialAudio,
                            )
                        },
                        onClick = { AppSettings.setSpatialAudio(!spatialAudio) },
                    )
                }
            }
            // The system panel is not listed here as well. A device with a
            // Dolby or Dirac panel has something KuroMusic cannot reproduce and
            // keeps its row — but one level in, at the foot of the equaliser
            // screen, rather than as a second equaliser entry alongside ours.
            val equalizerTitle = stringResource(R.string.equalizer)
            row(equalizerTitle, "eq", "bass", "treble") {
                BypassedByBitPerfect(bitPerfectReady) {
                    SettingsRow(
                        icon = SfIcons.Tune,
                        title = equalizerTitle,
                        subtitle = stringResource(R.string.equalizer_subtitle),
                        onClick = onEqualizer,
                    )
                }
            }
        }

        if (shows(SettingsCategory.CONTENT_PREFERENCES)) SearchableSettingsGroup(search, header = stringResource(R.string.content_preferences)) {
            val startTab by AppSettings.startTab.collectAsStateWithLifecycle()
            val showExplore by AppSettings.showExploreTab.collectAsStateWithLifecycle()
            val showRadio by AppSettings.showRadioTab.collectAsStateWithLifecycle()
            row("Pestaña inicial", "inicio", "home", "start", "tab", "pestaña") {
                SettingsRow(
                    icon = Icons.Rounded.Home,
                    title = stringResource(R.string.kuro_start_tab_title),
                    subtitle = stringResource(R.string.kuro_start_tab_sub),
                )
                SegmentedControl(
                    options = StartTab.entries.map(StartTab::label),
                    selectedIndex = StartTab.entries.indexOf(startTab),
                    onSelect = { AppSettings.setStartTab(StartTab.entries[it]) },
                    modifier = Modifier.padding(start = TEXT_INSET, end = ROW_INSET, bottom = 14.dp),
                )
            }
            row("Mostrar Novedades", "novedades", "explore", "tab", "barra") {
                SettingsRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = stringResource(R.string.kuro_show_explore_tab),
                    trailing = {
                        IosSwitch(
                            checked = showExplore,
                            onCheckedChange = AppSettings::setShowExploreTab,
                        )
                    },
                    onClick = { AppSettings.setShowExploreTab(!showExplore) },
                )
            }
            row("Mostrar Radio", "radio", "mixes", "tab", "barra") {
                SettingsRow(
                    icon = Icons.Rounded.GraphicEq,
                    title = stringResource(R.string.kuro_show_radio_tab),
                    trailing = {
                        IosSwitch(
                            checked = showRadio,
                            onCheckedChange = AppSettings::setShowRadioTab,
                        )
                    },
                    onClick = { AppSettings.setShowRadioTab(!showRadio) },
                )
            }
            val preferMusicOnlyTitle = stringResource(R.string.prefer_music_only)
            row(preferMusicOnlyTitle, "video", "audio", "music video", "convert", "song") {
                SettingsRow(
                    icon = SfIcons.Video,
                    title = preferMusicOnlyTitle,
                    subtitle = stringResource(R.string.prefer_music_only_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = preferMusicOnly,
                            onCheckedChange = AppSettings::setPreferMusicOnly,
                        )
                    },
                    onClick = { AppSettings.setPreferMusicOnly(!preferMusicOnly) },
                )
            }
            val hideRecentsTitle = stringResource(R.string.hide_recents)
            row(hideRecentsTitle, "recents", "recent", "history", "feed", "home") {
                SettingsRow(
                    icon = SfIcons.VisibilityOff,
                    title = hideRecentsTitle,
                    trailing = {
                        IosSwitch(
                            checked = hideRecents,
                            onCheckedChange = AppSettings::setHideRecents,
                        )
                    },
                    onClick = { AppSettings.setHideRecents(!hideRecents) },
                )
            }
            val hideHomeVideosTitle = stringResource(R.string.hide_home_videos)
            row(hideHomeVideosTitle, "video", "music video", "feed", "home") {
                SettingsRow(
                    icon = SfIcons.VisibilityOff,
                    title = hideHomeVideosTitle,
                    subtitle = stringResource(R.string.hide_home_videos_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = hideHomeVideos,
                            onCheckedChange = AppSettings::setHideHomeVideos,
                        )
                    },
                    onClick = { AppSettings.setHideHomeVideos(!hideHomeVideos) },
                )
            }
            val hideTopPicksTitle = stringResource(R.string.hide_top_picks)
            row(hideTopPicksTitle, "top picks", "recommendations", "feed", "home") {
                SettingsRow(
                    icon = SfIcons.AutoAwesome,
                    title = hideTopPicksTitle,
                    trailing = {
                        IosSwitch(
                            checked = hideTopPicks,
                            onCheckedChange = AppSettings::setHideTopPicks,
                        )
                    },
                    onClick = { AppSettings.setHideTopPicks(!hideTopPicks) },
                )
            }
            val hideHomeMoodsTitle = stringResource(R.string.hide_home_moods)
            row(hideHomeMoodsTitle, "mood", "moods", "find your mood", "feed", "home") {
                SettingsRow(
                    icon = SfIcons.Star,
                    title = hideHomeMoodsTitle,
                    trailing = {
                        IosSwitch(
                            checked = hideHomeMoods,
                            onCheckedChange = AppSettings::setHideHomeMoods,
                        )
                    },
                    onClick = { AppSettings.setHideHomeMoods(!hideHomeMoods) },
                )
            }
            val squareVideoThumbnailsTitle = stringResource(R.string.square_video_thumbnails)
            row(squareVideoThumbnailsTitle, "video", "thumbnail", "cover", "artwork", "player") {
                SettingsRow(
                    icon = SfIcons.Apps,
                    title = squareVideoThumbnailsTitle,
                    subtitle = stringResource(R.string.square_video_thumbnails_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = squareVideoThumbnails,
                            onCheckedChange = AppSettings::setSquareVideoThumbnails,
                        )
                    },
                    onClick = { AppSettings.setSquareVideoThumbnails(!squareVideoThumbnails) },
                )
            }
        }

        if (shows(SettingsCategory.APPEARANCE)) SearchableSettingsGroup(search, header = "Tema y Colores", showHeaderInPage = true, topSpacing = 8.dp) {
            val themeTitle = stringResource(R.string.theme)
            row(themeTitle, "dark mode", "light mode") {
                SettingsRow(icon = Icons.Rounded.Brightness4, title = themeTitle)
                SegmentedControl(
                    options = ThemeMode.entries.map { it.localizedLabel() },
                    selectedIndex = ThemeMode.entries.indexOf(theme),
                    onSelect = { AppSettings.setThemeMode(ThemeMode.entries[it]) },
                    modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
                )
            }
            val dynamicAurora by AppSettings.dynamicAurora.collectAsStateWithLifecycle()
            val customPrimaryArgb by AppSettings.customPrimaryColor.collectAsStateWithLifecycle()
            val customSecondaryArgb by AppSettings.customSecondaryColor.collectAsStateWithLifecycle()
            val customSingleColor by AppSettings.customSingleColor.collectAsStateWithLifecycle()
            row("Kuro Theme", "tema", "color", "accent", "pastel", "electric", "gold", "mono", "personalizado") {
                val isDarkNow = when (theme) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
                val (p, s) = if (dynamicAurora) {
                    MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.secondary
                } else {
                    kuroThemePalette(
                        theme = kuroTheme,
                        darkTheme = isDarkNow,
                        customPrimary = Color(customPrimaryArgb),
                        customSecondary = Color(if (customSingleColor) customPrimaryArgb else customSecondaryArgb),
                    )
                }
                Box(modifier = Modifier.alpha(if (dynamicAurora) 0.55f else 1f)) {
                    SettingsRow(
                        icon = Icons.Rounded.Gradient,
                        title = "Kuro Theme",
                        subtitle = if (dynamicAurora) {
                            "Colores vibrantes según la carátula"
                        } else {
                            "${kuroTheme.group} • ${kuroTheme.label}"
                        },
                        trailing = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(p, s))),
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        },
                        onClick = if (dynamicAurora) null else {
                            { onOpenChoice(SettingsChoiceKind.KURO_THEME) }
                        },
                    )
                }
            }
            row("Aurora dinámica", "aurora", "color", "carátula", "dynamic") {
                SettingsRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = stringResource(R.string.kuro_dynamic_aurora),
                    subtitle = stringResource(R.string.kuro_dynamic_aurora_sub),
                    trailing = {
                        IosSwitch(
                            checked = dynamicAurora,
                            onCheckedChange = AppSettings::setDynamicAurora,
                        )
                    },
                    onClick = { AppSettings.setDynamicAurora(!dynamicAurora) },
                )
            }
            val fontTitle = stringResource(R.string.font)
            row(fontTitle, "typeface", "sf pro", "legacy", "fuente", "ttf", "otf") {
                SettingsRow(
                    icon = SfIcons.Font,
                    title = fontTitle,
                    subtitle = appFont.description(),
                    value = appFont.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.FONT) },
                )
            }
            val communityThemesTitle = stringResource(R.string.kuro_community_themes)
            row(communityThemesTitle, "community", "theme", "json", "export", "import") {
                SettingsRow(
                    icon = Icons.Rounded.Palette,
                    title = communityThemesTitle,
                    subtitle = stringResource(R.string.kuro_community_themes_sub),
                    onClick = { onOpenChoice(SettingsChoiceKind.COMMUNITY_THEMES) },
                )
            }
        }

        if (shows(SettingsCategory.APPEARANCE)) SearchableSettingsGroup(search, header = "Barra y Reproductor", showHeaderInPage = true, topSpacing = 22.dp) {
            val appBarStyle by AppSettings.appBarStyle.collectAsStateWithLifecycle()
            row("Estilo de barra inferior", "appbar", "dock", "barra", "forma", "pill") {
                SettingsRow(
                    icon = Icons.Rounded.Apps,
                    title = stringResource(R.string.kuro_app_bar_style),
                    subtitle = appBarStyle.description,
                    value = appBarStyle.label,
                    onClick = { onOpenChoice(SettingsChoiceKind.APP_BAR_STYLE) },
                )
            }
            val playerSeekBarStyle by AppSettings.playerSeekBarStyle.collectAsStateWithLifecycle()
            row("Barra de progreso del reproductor", "barra", "seekbar", "onda", "glow", "reproductor") {
                SettingsRow(
                    icon = Icons.Rounded.GraphicEq,
                    title = stringResource(R.string.kuro_player_seek_style),
                    subtitle = playerSeekBarStyle.description,
                    value = playerSeekBarStyle.label,
                    onClick = { onOpenChoice(SettingsChoiceKind.PLAYER_SEEK_BAR_STYLE) },
                )
            }
            val playerControlsStyle by AppSettings.playerControlsStyle.collectAsStateWithLifecycle()
            row("Botones del reproductor", "pausa", "play", "controles", "iconos", "reproductor") {
                SettingsRow(
                    icon = SfIcons.PlayCircle,
                    title = stringResource(R.string.kuro_player_controls_style),
                    subtitle = playerControlsStyle.description,
                    value = playerControlsStyle.label,
                    onClick = { onOpenChoice(SettingsChoiceKind.PLAYER_CONTROLS_STYLE) },
                )
            }
            val playerThemeTitle = stringResource(R.string.player_theme)
            row(playerThemeTitle, "background", "player", "mesh", "gradient", "legacy", "simple", "blur", "oled") {
                SettingsRow(
                    icon = SfIcons.Gradient,
                    title = playerThemeTitle,
                    subtitle = playerTheme.description(),
                    value = playerTheme.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.PLAYER_THEME) },
                )
            }
            val playerCoverStyle by AppSettings.playerCoverStyle.collectAsStateWithLifecycle()
            val playerCoverTitle = stringResource(R.string.kuro_player_cover_style)
            val coverRadiusDp by AppSettings.coverCornerRadiusDp.collectAsStateWithLifecycle()
            row(playerCoverTitle, "caratula", "vinilo", "cover", "borde", "reproductor") {
                SettingsRow(
                    icon = SfIcons.Album,
                    title = playerCoverTitle,
                    subtitle = playerCoverStyle.localizedDescription(),
                    value = playerCoverStyle.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.PLAYER_COVER_STYLE) },
                )
                if (playerCoverStyle == PlayerCoverStyle.CLASSIC) {
                    val radiusOptions = listOf(0, 8, 12, 18, 24)
                    val selectedRadiusIndex = radiusOptions.indexOfFirst { it == coverRadiusDp }
                        .takeIf { it >= 0 } ?: 2
                    SettingsRow(
                        icon = Icons.Rounded.Palette,
                        title = stringResource(R.string.kuro_cover_corner_radius),
                        subtitle = stringResource(R.string.kuro_cover_corner_radius_sub),
                    )
                    SegmentedControl(
                        options = radiusOptions.map { "${it}dp" },
                        selectedIndex = selectedRadiusIndex,
                        onSelect = { AppSettings.setCoverCornerRadiusDp(radiusOptions[it]) },
                        modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
                    )
                }
            }
            val playerQuickAction by AppSettings.playerQuickAction.collectAsStateWithLifecycle()
            val quickActionTitle = stringResource(R.string.kuro_player_quick_action)
            row(quickActionTitle, "boton", "rapido", "descarga", "playlist", "compartir", "letras") {
                SettingsRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = quickActionTitle,
                    subtitle = playerQuickAction.localizedDescription(),
                    value = playerQuickAction.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.PLAYER_QUICK_ACTION) },
                )
            }
            val songMenuStyle by AppSettings.songMenuStyle.collectAsStateWithLifecycle()
            val songMenuTitle = stringResource(R.string.kuro_song_menu_style)
            row(songMenuTitle, "grid", "cuadricula", "lista", "menu", "cancion") {
                SettingsRow(
                    icon = SfIcons.Apps,
                    title = songMenuTitle,
                    subtitle = songMenuStyle.localizedDescription(),
                    value = songMenuStyle.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.SONG_MENU_STYLE) },
                )
            }
            val fastScrollbarEnabled by AppSettings.fastScrollbarEnabled.collectAsStateWithLifecycle()
            val fastScrollbarTitle = stringResource(R.string.kuro_fast_scrollbar)
            row(fastScrollbarTitle, "scroll", "rapida", "playlist", "biblioteca", "barra") {
                SettingsRow(
                    icon = SfIcons.PlaylistPlay,
                    title = fastScrollbarTitle,
                    subtitle = stringResource(R.string.kuro_fast_scrollbar_sub),
                    trailing = {
                        IosSwitch(
                            checked = fastScrollbarEnabled,
                            onCheckedChange = AppSettings::setFastScrollbarEnabled,
                        )
                    },
                    onClick = { AppSettings.setFastScrollbarEnabled(!fastScrollbarEnabled) },
                )
            }
            val homeHeaderStyle by AppSettings.homeHeaderStyle.collectAsStateWithLifecycle()
            val homeStyleTitle = stringResource(R.string.kuro_home_style)
            row(homeStyleTitle, "home", "inicio", "aurora", "glow", "carrusel", "carousel") {
                SettingsRow(
                    icon = Icons.Rounded.Home,
                    title = homeStyleTitle,
                    subtitle = homeHeaderStyle.localizedDescription(),
                    value = homeHeaderStyle.localizedLabel(),
                    onClick = { onOpenChoice(SettingsChoiceKind.HOME_STYLE) },
                )
            }
            if (fullBleedArtworkAvailable(windowWidth)) {
                val fullScreenCoverArtTitle = stringResource(R.string.full_screen_cover_art)
                row(fullScreenCoverArtTitle, "artwork", "player") {
                    SettingsRow(
                        icon = SfIcons.Fullscreen,
                        title = fullScreenCoverArtTitle,
                        subtitle = stringResource(R.string.full_screen_cover_art_subtitle),
                        trailing = {
                            IosSwitch(
                                checked = fullBleedArtwork,
                                onCheckedChange = AppSettings::setFullBleedArtwork,
                            )
                        },
                        onClick = { AppSettings.setFullBleedArtwork(!fullBleedArtwork) },
                    )
                }
            }
            val fullScreenDetailCoverTitle = stringResource(R.string.full_screen_detail_cover)
            row(fullScreenDetailCoverTitle, "artwork", "album", "playlist", "cover") {
                SettingsRow(
                    icon = SfIcons.Fullscreen,
                    title = fullScreenDetailCoverTitle,
                    subtitle = stringResource(R.string.full_screen_detail_cover_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = fullBleedDetailArtwork,
                            onCheckedChange = AppSettings::setFullBleedDetailArtwork,
                        )
                    },
                    onClick = { AppSettings.setFullBleedDetailArtwork(!fullBleedDetailArtwork) },
                )
            }
            val showTotalDurationTitle = stringResource(R.string.show_total_duration)
            row(showTotalDurationTitle, "seek bar", "remaining time", "duration", "song length") {
                SettingsRow(
                    icon = SfIcons.Clock,
                    title = showTotalDurationTitle,
                    subtitle = stringResource(R.string.show_total_duration_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = showTotalDuration,
                            onCheckedChange = AppSettings::setShowTotalDuration,
                        )
                    },
                    onClick = { AppSettings.setShowTotalDuration(!showTotalDuration) },
                )
            }
            val beatBuddyType by AppSettings.beatBuddyType.collectAsStateWithLifecycle()
            row("BeatBuddy (MiniPlayer)", "beatbuddy", "gato", "oso", "cat", "bear") {
                SettingsRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "BeatBuddy en MiniPlayer",
                    subtitle = "Mascota animada bailando al ritmo de la música",
                )
                val buddyKeys = listOf("NONE", "CAT", "BEAR")
                val buddyLabels = listOf("Ninguno", "Gato", "Oso")
                SegmentedControl(
                    options = buddyLabels,
                    selectedIndex = buddyKeys.indexOf(beatBuddyType).coerceAtLeast(0),
                    onSelect = { AppSettings.setBeatBuddyType(buddyKeys[it]) },
                    modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
                )
            }
        }

        if (shows(SettingsCategory.APPEARANCE)) SearchableSettingsGroup(search, header = "Letras y Carátulas", showHeaderInPage = true, topSpacing = 22.dp) {
            val lyricsInNotification by AppSettings.lyricsInNotification.collectAsStateWithLifecycle()
            val lyricsNotifTitle = stringResource(R.string.kuro_lyrics_in_notification)
            row(lyricsNotifTitle, "lyrics", "notification", "letras", "notificacion") {
                SettingsRow(
                    icon = SfIcons.MusicNote,
                    title = lyricsNotifTitle,
                    subtitle = stringResource(R.string.kuro_lyrics_in_notification_sub),
                    trailing = {
                        IosSwitch(
                            checked = lyricsInNotification,
                            onCheckedChange = AppSettings::setLyricsInNotification,
                        )
                    },
                    onClick = { AppSettings.setLyricsInNotification(!lyricsInNotification) },
                )
            }
            val animatedCoverArtTitle = stringResource(R.string.animated_cover_art)
            // Carries the keywords of the rows that only appear once it is on,
            // so searching "spotify" with animated covers switched off turns up
            // the switch that brings the Spotify row back rather than nothing.
            row(animatedCoverArtTitle, "canvas", "video", "spotify") {
                SettingsRow(
                    icon = SfIcons.Animation,
                    title = animatedCoverArtTitle,
                    subtitle = stringResource(R.string.animated_cover_art_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = animatedCanvas,
                            onCheckedChange = AppSettings::setAnimatedCanvas,
                        )
                    },
                    onClick = { AppSettings.setAnimatedCanvas(!animatedCanvas) },
                )
            }
            // Reads as part of the Animated cover art option above it, not
            // as a separate setting. Nothing to narrow while the clip itself
            // is off. Defaults to off: a clip loops for as long as its track
            // plays, so on cellular this is not a one-time video cost but
            // that cost repeated on every loop — see AppSettings.canvasOverCellular.
            if (animatedCanvas) {
                val coverCellularTitle = stringResource(R.string.animated_cover_cellular)
                row(coverCellularTitle, "canvas", "cellular", divided = false) {
                    SettingsSubRow(
                        title = coverCellularTitle,
                        checked = canvasOverCellular,
                        onCheckedChange = AppSettings::setCanvasOverCellular,
                    )
                }
                val spotifyCanvasTitle = stringResource(R.string.integrate_spotify_canvas)
                row(spotifyCanvasTitle, "spotify", "canvas", divided = false) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onSpotifyCanvasAuth)
                            .padding(start = ROW_INSET, end = ROW_INSET, top = 4.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = spotifyCanvasTitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Chevron()
                    }
                }
            }
            val artistSignaturesTitle = stringResource(R.string.artist_signatures)
            row(artistSignaturesTitle, "signature", "artist", "logo") {
                SettingsRow(
                    icon = SfIcons.Draw,
                    title = artistSignaturesTitle,
                    subtitle = stringResource(R.string.artist_signatures_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = signatureApiEnabled,
                            onCheckedChange = AppSettings::setSignatureApiEnabled,
                        )
                    },
                    onClick = { AppSettings.setSignatureApiEnabled(!signatureApiEnabled) },
                )
            }
            if (signatureApiEnabled) {
                val signatureUrlTitle = stringResource(R.string.artist_signatures_url)
                row(signatureUrlTitle, "signature", "api", "url", divided = false) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onEditSignatureApi)
                            .padding(start = ROW_INSET, end = ROW_INSET, top = 4.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = signatureApiUrl.ifBlank {
                                stringResource(R.string.artist_signatures_unconfigured)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Chevron()
                    }
                }
            }
            // This row replaced the old "Synced lyrics" switch, which is still
            // the setting that turns the lookup itself off. Someone who switched
            // that off before the change would be left without lyrics and no
            // row to bring them back, so the line counts as hidden while
            // either is set, and showing it turns lyrics back on too.
            val lyricsHidden = hideLyricsPreview || !syncedLyrics
            val setLyricsHidden: (Boolean) -> Unit = { hide ->
                AppSettings.setHideLyricsPreview(hide)
                if (!hide && !syncedLyrics) AppSettings.setSyncedLyrics(true)
            }
            val hideLyricsTitle = stringResource(R.string.hide_lyrics_preview)
            row(hideLyricsTitle, "lyrics", "hide", "synced", "translation", "lrclib", "musixmatch") {
                SettingsRow(
                    icon = SfIcons.VisibilityOff,
                    title = hideLyricsTitle,
                    subtitle = stringResource(R.string.hide_lyrics_preview_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = lyricsHidden,
                            onCheckedChange = setLyricsHidden,
                        )
                    },
                    onClick = { setLyricsHidden(!lyricsHidden) },
                )
            }
            // Nothing to choose between while the feature is off, and the
            // sources are third-party services being reached on the user's
            // connection — which is the part worth being able to narrow.
            if (syncedLyrics) {
                val lyricsBlurTitle = stringResource(R.string.blur_unfocused_lyrics)
                row(lyricsBlurTitle, "lyrics", "blur") {
                    SettingsRow(
                        icon = SfIcons.BlurOn,
                        title = lyricsBlurTitle,
                        subtitle = stringResource(R.string.blur_unfocused_lyrics_subtitle),
                        trailing = {
                            IosSwitch(
                                checked = lyricsBlur,
                                onCheckedChange = AppSettings::setLyricsBlur,
                            )
                        },
                        onClick = { AppSettings.setLyricsBlur(!lyricsBlur) },
                    )
                }
                val lyricsSourcesTitle = stringResource(R.string.lyrics_sources)
                row(lyricsSourcesTitle, "lyrics", "lrclib", "musixmatch") {
                    SettingsRow(
                        icon = SfIcons.Language,
                        title = lyricsSourcesTitle,
                        subtitle = lyricsSources
                            .sortedBy { it.ordinal }
                            .joinToString(", ") { it.label }
                            .ifEmpty { stringResource(R.string.no_lyrics_sources_enabled) },
                        trailing = { Chevron() },
                        onClick = onLyricsSources,
                    )
                }
                val translationLanguageTitle = stringResource(R.string.translation_language)
                row(translationLanguageTitle, "lyrics", "translate") {
                    SettingsRow(
                        icon = SfIcons.Translate,
                        title = translationLanguageTitle,
                        subtitle = if (translationLanguage.isBlank()) {
                            stringResource(R.string.translation_language_subtitle)
                        } else {
                            translationLanguageName(
                                translationLanguage,
                                AppCompatDelegate.getApplicationLocales().get(0) ?: Locale.getDefault(),
                            )
                        },
                        trailing = { Chevron() },
                        onClick = onTranslationLanguage,
                    )
                }
            }
        }

        if (shows(SettingsCategory.APPEARANCE)) SearchableSettingsGroup(search, header = "Efectos y Rendimiento", showHeaderInPage = true, topSpacing = 22.dp) {
            val liquidGlassTitle = stringResource(R.string.liquid_glass)
            row(liquidGlassTitle, "glass", "blur") {
                SettingsRow(
                    icon = SfIcons.AutoAwesome,
                    title = liquidGlassTitle,
                    subtitle = stringResource(
                        if (liquidGlassSupported) {
                            R.string.liquid_glass_subtitle
                        } else {
                            R.string.liquid_glass_unavailable
                        },
                    ),
                    enabled = liquidGlassSupported,
                    trailing = {
                        IosSwitch(
                            checked = liquidGlass,
                            onCheckedChange = AppSettings::setLiquidGlass,
                            enabled = liquidGlassSupported,
                        )
                    },
                    onClick = { AppSettings.setLiquidGlass(!liquidGlass) },
                )
            }
            if (liquidGlass && liquidGlassSupported) {
                val glassPerformanceTitle = stringResource(R.string.glass_performance)
                row(glassPerformanceTitle, "glass", "performance", "refraction", "frosted", "lag", divided = false) {
                    SettingsSubRow(
                        title = glassPerformanceTitle,
                        checked = glassPerformance,
                        onCheckedChange = AppSettings::setGlassPerformance,
                    )
                }
                val progressiveBlurTitle = stringResource(R.string.progressive_blur)
                row(progressiveBlurTitle, "blur", "status bar", "top", divided = false) {
                    SettingsSubRow(
                        title = progressiveBlurTitle,
                        checked = progressiveBlur,
                        onCheckedChange = AppSettings::setProgressiveBlur,
                    )
                }
            }
            val reduceAnimationTitle = stringResource(R.string.reduce_animation)
            row(reduceAnimationTitle, "motion") {
                SettingsRow(
                    icon = SfIcons.MotionPhotosOff,
                    title = reduceAnimationTitle,
                    subtitle = stringResource(R.string.reduce_animation_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = reduceAnimation,
                            onCheckedChange = AppSettings::setReduceAnimation,
                        )
                    },
                    onClick = { AppSettings.setReduceAnimation(!reduceAnimation) },
                )
            }
            val reduceDynamicBlurTitle = stringResource(R.string.reduce_dynamic_blur)
            row(reduceDynamicBlurTitle, "blur", "performance") {
                SettingsRow(
                    icon = SfIcons.BlurOff,
                    title = reduceDynamicBlurTitle,
                    subtitle = stringResource(R.string.reduce_dynamic_blur_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = reduceDynamicBlur,
                            onCheckedChange = AppSettings::setReduceDynamicBlur,
                        )
                    },
                    onClick = { AppSettings.setReduceDynamicBlur(!reduceDynamicBlur) },
                )
            }
            val disableBlendEffectsTitle = stringResource(R.string.disable_blend_effects)
            row(disableBlendEffectsTitle, "blend", "blending", "colour", "color", "tint", "player", "menu") {
                SettingsRow(
                    icon = SfIcons.Gradient,
                    title = disableBlendEffectsTitle,
                    subtitle = stringResource(R.string.disable_blend_effects_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = disableBlendEffects,
                            onCheckedChange = AppSettings::setDisableBlendEffects,
                        )
                    },
                    onClick = { AppSettings.setDisableBlendEffects(!disableBlendEffects) },
                )
            }
        }

        if (shows(SettingsCategory.PERFORMANCE)) SearchableSettingsGroup(search, header = stringResource(R.string.performance)) {
            val highPerformanceModeTitle = stringResource(R.string.high_performance_mode)
            row(highPerformanceModeTitle, "frame rate", "refresh rate", "hz", "battery", "smooth") {
                SettingsRow(
                    icon = SfIcons.Performance,
                    title = highPerformanceModeTitle,
                    subtitle = if (highPerformanceMode) {
                        stringResource(R.string.high_performance_active, selectedPerformanceRefreshRate)
                    } else {
                        stringResource(R.string.high_performance_subtitle)
                    },
                    trailing = {
                        IosSwitch(
                            checked = highPerformanceMode,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    showPerformanceWarning = true
                                } else {
                                    AppSettings.setHighPerformanceMode(false)
                                }
                            },
                        )
                    },
                    onClick = {
                        if (highPerformanceMode) {
                            AppSettings.setHighPerformanceMode(false)
                        } else {
                            showPerformanceWarning = true
                        }
                    },
                )
            }
            if (highPerformanceMode) {
                val refreshRateTitle = stringResource(R.string.refresh_rate)
                row(refreshRateTitle, "hz", "frame rate") {
                    SettingsRow(
                        icon = SfIcons.FrameRate,
                        title = refreshRateTitle,
                    )
                    SegmentedControl(
                        options = supportedRefreshRates.map { "$it Hz" },
                        selectedIndex = supportedRefreshRates.indexOf(selectedPerformanceRefreshRate),
                        onSelect = { index ->
                            AppSettings.setPerformanceRefreshRate(supportedRefreshRates[index])
                        },
                        modifier = Modifier.padding(
                            start = TEXT_INSET,
                            end = ROW_INSET,
                            bottom = 14.dp,
                        ),
                    )
                }
            }
        }

        if (shows(SettingsCategory.LOCAL_MUSIC)) SearchableSettingsGroup(search, header = stringResource(R.string.local_music)) {
            val localMusicFolderTitle = stringResource(R.string.local_music_folder)
            row(localMusicFolderTitle, "folder", "offline", "files") {
                SettingsRow(
                    icon = SfIcons.Folder,
                    title = localMusicFolderTitle,
                    subtitle = LocalMediaRepository.selectedFolderLabel(localMusicFolderUri)
                        ?: stringResource(R.string.all_audio_folders),
                    onClick = { localMusicFolderPicker.launch(null) },
                )
            }
            if (localMusicFolderUri.isNotBlank()) {
                val useAllAudioFoldersTitle = stringResource(R.string.use_all_audio_folders)
                row(useAllAudioFoldersTitle, "folder") {
                    SettingsRow(
                        icon = SfIcons.LibraryMusic,
                        title = useAllAudioFoldersTitle,
                        subtitle = stringResource(R.string.use_all_audio_folders_subtitle),
                        onClick = { AppSettings.setLocalMusicFolderUri("") },
                    )
                }
            }
            val filterNonMusicAudioTitle = stringResource(R.string.filter_non_music_audio)
            row(filterNonMusicAudioTitle, "podcast", "recording") {
                SettingsRow(
                    icon = SfIcons.FilterAlt,
                    title = filterNonMusicAudioTitle,
                    subtitle = stringResource(R.string.filter_non_music_audio_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = filterNonMusicAudio,
                            onCheckedChange = AppSettings::setFilterNonMusicAudio,
                        )
                    },
                    onClick = { AppSettings.setFilterNonMusicAudio(!filterNonMusicAudio) },
                )
            }
        }

        val cacheUnlimited = cacheLimitBytes == AppSettings.UNLIMITED_CACHE_LIMIT_BYTES
        // The slider's last stop, one step past the largest fixed size, is
        // "Unlimited" — see [AppSettings.setAudioCacheLimitBytes].
        val cacheLimitMb = if (cacheUnlimited) CACHE_UNLIMITED_STOP_MB else (cacheLimitBytes / (1024 * 1024)).toInt()
        val unlimitedLabel = stringResource(R.string.song_cache_unlimited)
        val cacheLimitLabel = if (cacheUnlimited) unlimitedLabel else formatCacheSize(cacheLimitMb)
        if (shows(SettingsCategory.STORAGE)) SearchableSettingsGroup(search, header = stringResource(R.string.storage)) {
            val showCacheFolderTitle = stringResource(R.string.show_cache_folder)
            row(showCacheFolderTitle, "cache", "cached songs", "library", "folder") {
                SettingsRow(
                    icon = SfIcons.Cached,
                    title = showCacheFolderTitle,
                    subtitle = stringResource(R.string.show_cache_folder_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = showCacheFolder,
                            onCheckedChange = AppSettings::setShowCacheFolder,
                        )
                    },
                    onClick = { AppSettings.setShowCacheFolder(!showCacheFolder) },
                )
            }
            val songCacheLimitTitle = stringResource(R.string.song_cache_limit)
            row(songCacheLimitTitle, "cache", "space", "unlimited") {
                SliderRow(
                    icon = SfIcons.Storage,
                    title = songCacheLimitTitle,
                    subtitle = when {
                        cacheUnlimited -> stringResource(R.string.song_cache_unlimited_subtitle)
                        cacheLimitMb > CACHE_WARNING_MB ->
                            stringResource(R.string.song_cache_large_subtitle, cacheLimitLabel)
                        else -> stringResource(R.string.song_cache_limit_subtitle)
                    },
                    value = cacheLimitLabel,
                    sliderValue = cacheLimitMb.toFloat(),
                    onSliderValue = {
                        AppSettings.setAudioCacheLimitBytes(it.roundToInt().toLong() * 1024 * 1024)
                    },
                    valueRange = (AppSettings.DEFAULT_CACHE_LIMIT_BYTES / (1024 * 1024)).toFloat()..
                        CACHE_UNLIMITED_STOP_MB.toFloat(),
                    steps = 19,
                )
            }
            val clearSongCacheTitle = stringResource(R.string.clear_song_cache)
            row(clearSongCacheTitle, "cache", "free space") {
                SettingsRow(
                    icon = SfIcons.DeleteSweep,
                    title = clearSongCacheTitle,
                    subtitle = stringResource(R.string.clear_song_cache_subtitle),
                    onClick = { confirmClearSongCache = true },
                )
            }
            val clearImageCacheTitle = stringResource(R.string.clear_image_cache)
            row(clearImageCacheTitle, "cache", "artwork", "free space") {
                SettingsRow(
                    icon = SfIcons.DeleteSweep,
                    title = clearImageCacheTitle,
                    subtitle = stringResource(R.string.clear_image_cache_subtitle),
                    onClick = {
                        val loader = SingletonImageLoader.get(context)
                        loader.memoryCache?.clear()
                        loader.diskCache?.clear()
                        Toast.makeText(context, context.getString(R.string.image_cache_cleared), Toast.LENGTH_SHORT).show()
                    },
                )
            }
        }

        // Only in a build that carries the watch app — see app/build.gradle.kts.
        // On the main page it is listed with the categories; here it answers
        // a search.
        if (searching && watchAvailable) {
            SearchableSettingsGroup(search) {
                row(stringResource(R.string.wear_os_section), "watch", "wear os", "galaxy watch", "pixel watch", "install") {
                    WearOsSettingsRow(onClick = onWearOs)
                }
            }
        }

        if (shows(SettingsCategory.YOUR_DATA)) SearchableSettingsGroup(search, header = stringResource(R.string.your_data)) {
            val replayTitle = stringResource(R.string.replay)
            row(replayTitle, "stats", "history", "wrapped") {
                SettingsRow(
                    icon = SfIcons.BarChart,
                    title = replayTitle,
                    subtitle = stringResource(R.string.replay_subtitle),
                    onClick = onOpenReplay,
                )
            }
            val workOutGenresTitle = stringResource(R.string.work_out_genres)
            row(workOutGenresTitle, "genre", "replay") {
                SettingsRow(
                    icon = SfIcons.LocalOffer,
                    title = workOutGenresTitle,
                    subtitle = if (replayGenres) {
                        stringResource(R.string.replay_genres_enabled_subtitle)
                    } else {
                        stringResource(R.string.replay_genres_disabled_subtitle)
                    },
                    trailing = {
                        IosSwitch(
                            checked = replayGenres,
                            onCheckedChange = AppSettings::setReplayGenres,
                        )
                    },
                    onClick = { AppSettings.setReplayGenres(!replayGenres) },
                )
            }
            val exportDataTitle = stringResource(R.string.export_data)
            row(exportDataTitle, "backup") {
                SettingsRow(
                    icon = SfIcons.FileUpload,
                    title = exportDataTitle,
                    subtitle = exportStatus ?: stringResource(R.string.export_data_subtitle),
                    onClick = { exportPicker.launch(Backup.suggestedName()) },
                )
            }
            val importDataTitle = stringResource(R.string.import_data)
            row(importDataTitle, "backup", "restore") {
                SettingsRow(
                    icon = SfIcons.FileDownload,
                    title = importDataTitle,
                    subtitle = importStatus ?: stringResource(R.string.import_data_subtitle),
                    onClick = { confirmImport = true },
                )
            }
            val driveBackupTitle = stringResource(R.string.drive_backup_title)
            row(driveBackupTitle, "backup", "restore", "google", "drive", "cloud") {
                DriveBackupSettingsRow(title = driveBackupTitle, onClick = onDriveBackup)
            }
        }

        // No footer: it only restated the stop-on-close row's own subtitle,
        // which sits four rows above it and says the same thing in fewer words.
        if (shows(SettingsCategory.MISCELLANEOUS)) SearchableSettingsGroup(search, header = stringResource(R.string.miscellaneous)) {
            val playNextOnSwipeTitle = stringResource(R.string.play_next_on_swipe)
            row(playNextOnSwipeTitle, "swipe", "queue") {
                SettingsRow(
                    icon = SfIcons.PlaylistPlay,
                    title = playNextOnSwipeTitle,
                    subtitle = if (swipeToPlayNext) {
                        stringResource(R.string.swipe_plays_next)
                    } else {
                        stringResource(R.string.swipe_adds_to_queue)
                    },
                    trailing = {
                        IosSwitch(
                            checked = swipeToPlayNext,
                            onCheckedChange = AppSettings::setSwipeToPlayNext,
                        )
                    },
                    onClick = { AppSettings.setSwipeToPlayNext(!swipeToPlayNext) },
                )
            }
            val dontRepeatSongsTitle = stringResource(R.string.dont_repeat_songs)
            row(dontRepeatSongsTitle, "radio", "suggestions") {
                SettingsRow(
                    icon = SfIcons.History,
                    title = dontRepeatSongsTitle,
                    subtitle = stringResource(R.string.dont_repeat_songs_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = dontRepeatSuggestions,
                            onCheckedChange = AppSettings::setDontRepeatSuggestions,
                        )
                    },
                    onClick = { AppSettings.setDontRepeatSuggestions(!dontRepeatSuggestions) },
                )
            }
            val stopMusicOnCloseTitle = stringResource(R.string.stop_music_on_close)
            row(stopMusicOnCloseTitle, "notification", "background") {
                SettingsRow(
                    icon = SfIcons.MusicOff,
                    title = stopMusicOnCloseTitle,
                    subtitle = stringResource(R.string.stop_music_on_close_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = stopOnTaskRemoved,
                            onCheckedChange = AppSettings::setStopOnTaskRemoved,
                        )
                    },
                    onClick = { AppSettings.setStopOnTaskRemoved(!stopOnTaskRemoved) },
                )
            }
            val hideVolumeBarTitle = stringResource(R.string.hide_volume_bar)
            row(hideVolumeBarTitle, "volume", "player") {
                SettingsRow(
                    icon = SfIcons.VolumeOff,
                    title = hideVolumeBarTitle,
                    subtitle = stringResource(R.string.hide_volume_bar_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = hideVolumeBar,
                            onCheckedChange = AppSettings::setHideVolumeBar,
                        )
                    },
                    onClick = { AppSettings.setHideVolumeBar(!hideVolumeBar) },
                )
            }
            val listenTogetherButtonTitle = stringResource(R.string.show_listen_together_button)
            row(listenTogetherButtonTitle, "party", "jam", "output", "headphones", "player") {
                SettingsRow(
                    icon = SfIcons.Groups,
                    title = listenTogetherButtonTitle,
                    subtitle = stringResource(R.string.show_listen_together_button_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = listenTogetherButton,
                            onCheckedChange = AppSettings::setShowListenTogetherButton,
                        )
                    },
                    onClick = { AppSettings.setShowListenTogetherButton(!listenTogetherButton) },
                )
            }
            val hideStatusBarTitle = stringResource(R.string.hide_status_bar_in_player)
            row(hideStatusBarTitle, "status bar", "immersive", "fullscreen", "player") {
                SettingsRow(
                    icon = SfIcons.WebAssetOff,
                    title = hideStatusBarTitle,
                    subtitle = stringResource(R.string.hide_status_bar_in_player_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = hideStatusBarInPlayer,
                            onCheckedChange = AppSettings::setHideStatusBarInPlayer,
                        )
                    },
                    onClick = { AppSettings.setHideStatusBarInPlayer(!hideStatusBarInPlayer) },
                )
            }
            val showQueueHistoryTitle = stringResource(R.string.show_queue_history)
            row(showQueueHistoryTitle, "player", "queue", "history", "previously played") {
                SettingsRow(
                    icon = SfIcons.History,
                    title = showQueueHistoryTitle,
                    subtitle = stringResource(R.string.show_queue_history_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = showQueueHistory,
                            onCheckedChange = AppSettings::setShowQueueHistory,
                        )
                    },
                    onClick = { AppSettings.setShowQueueHistory(!showQueueHistory) },
                )
            }
            val hideSongStatusTitle = stringResource(R.string.hide_song_status)
            row(hideSongStatusTitle, "player", "playing from", "played by") {
                SettingsRow(
                    icon = SfIcons.VisibilityOff,
                    title = hideSongStatusTitle,
                    subtitle = stringResource(R.string.hide_song_status_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = hideSongStatus,
                            onCheckedChange = AppSettings::setHideSongStatus,
                        )
                    },
                    onClick = { AppSettings.setHideSongStatus(!hideSongStatus) },
                )
            }
            val smartAlignmentTitle = stringResource(R.string.smart_version_alignment)
            row(smartAlignmentTitle, "alignment", "sync", "waveform", "video", "audio", "skit", "intro") {
                SettingsRow(
                    icon = SfIcons.GraphicEq,
                    title = smartAlignmentTitle,
                    subtitle = stringResource(R.string.smart_version_alignment_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = smartVersionAlignment,
                            onCheckedChange = AppSettings::setSmartVersionAlignment,
                        )
                    },
                    onClick = { AppSettings.setSmartVersionAlignment(!smartVersionAlignment) },
                )
            }
            val bestPartTitle = stringResource(R.string.show_best_part)
            row(bestPartTitle, "best part", "chorus", "skip", "replayed", "highlight") {
                SettingsRow(
                    icon = SfIcons.MusicNote,
                    title = bestPartTitle,
                    subtitle = stringResource(R.string.show_best_part_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = bestPart,
                            onCheckedChange = AppSettings::setShowBestPart,
                        )
                    },
                    onClick = { AppSettings.setShowBestPart(!bestPart) },
                )
            }
            val showNerdStatsTitle = stringResource(R.string.show_nerd_stats)
            row(showNerdStatsTitle, "debug", "bitrate", "codec") {
                SettingsRow(
                    icon = SfIcons.BarChart,
                    title = showNerdStatsTitle,
                    subtitle = stringResource(R.string.show_nerd_stats_subtitle),
                    trailing = {
                        IosSwitch(
                            checked = nerdStats,
                            onCheckedChange = AppSettings::setShowNerdStats,
                        )
                    },
                    onClick = { AppSettings.setShowNerdStats(!nerdStats) },
                )
            }
            val appIconTitle = stringResource(R.string.app_icon)
            row(appIconTitle, "icon", "launcher", "logo") {
                var selectedIcon by remember { mutableStateOf(AppIcon.current(context)) }
                SettingsRow(icon = SfIcons.Apps, title = appIconTitle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppIcon.entries.forEach { option ->
                        val selected = option == selectedIcon
                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    selectedIcon = option
                                    AppIcon.apply(context, option)
                                }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            // A glass foreground holds the finished icon in its own shape on the
                            // central 72 of 108 dp: scaled 1.5× it fills the tile as designed.
                            // Only the default goes through an adaptive mask.
                            val preview = option.previewRes
                            if (preview == null) {
                                AndroidView(
                                    factory = { ctx ->
                                        android.widget.ImageView(ctx).apply { setImageResource(option.iconRes) }
                                    },
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(22.dp)),
                                )
                            } else {
                                Image(
                                    painter = painterResource(preview),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .scale(1.5f),
                                )
                            }
                            Text(
                                text = stringResource(option.labelRes),
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        if (shows(SettingsCategory.LANGUAGE)) SearchableSettingsGroup(search, header = stringResource(R.string.language)) {
            val appLanguageTitle = stringResource(R.string.app_language)
            row(appLanguageTitle, "locale", "translate") {
                val selectedLanguage = AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag()
                    ?: Locale.getDefault().toLanguageTag()
                SettingsRow(
                    icon = SfIcons.Language,
                    title = appLanguageTitle,
                    subtitle = stringResource(languageDisplayNameRes(selectedLanguage)),
                    onClick = onAppLanguage,
                )
            }
        }

        // Read after every group above has had its turn at the query, which is
        // what makes this an accurate "nothing here" rather than a guess.
        if (searching && !search.anyMatch) {
            MessageState(stringResource(R.string.settings_search_empty, searchQuery))
        }

        if (section == null && searchQuery.isBlank()) {
        Text(
            text = buildAnnotatedString {
                append("KuroMusic $version  ")
                val linkStyles = TextLinkStyles(
                    style = SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                    ),
                )
                withLink(LinkAnnotation.Url("https://github.com/KiritoAPT2/KuroMusic", linkStyles)) {
                    append("GitHub")
                }
                append("  ")
                withLink(LinkAnnotation.Url("https://t.me/KiritoAPT2", linkStyles)) {
                    append("Telegram")
                }
                append("  ")
                withLink(LinkAnnotation.Url("https://kiritoapt2.github.io/KuroMusic-Web/", linkStyles)) {
                    append("Web")
                }
                append("\n- Team Animax ❤️")
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 8.dp),
        )
        }
    }

    // Everything in the Cached songs folder goes with it, so say so first.
    if (confirmClearSongCache) {
        AlertDialog(
            onDismissRequest = { confirmClearSongCache = false },
            title = { Text(stringResource(R.string.clear_song_cache_title)) },
            text = { Text(stringResource(R.string.clear_song_cache_warning)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClearSongCache = false
                    AudioCache.clear {
                        Toast.makeText(context, context.getString(R.string.song_cache_cleared), Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text(stringResource(R.string.clear))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearSongCache = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    // Deleting also turns Automix off: left on, its next analysis pass would
    // simply download the model again.
    if (confirmDeleteAutomixModel) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAutomixModel = false },
            title = { Text(stringResource(R.string.automix_model_delete_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.automix_model_delete_warning,
                        (AutomixModels.totalBytes / 1_000_000).toInt(),
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDeleteAutomixModel = false
                    AppSettings.setSmartFadeEnabled(false)
                    AutomixModels.delete()
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAutomixModel = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    // Asked before the picker opens rather than after a file is chosen: the
    // thing being confirmed is that this device's own history is about to be
    // thrown away, and that is true whichever file gets picked.
    if (confirmImport) {
        AlertDialog(
            onDismissRequest = { confirmImport = false },
            title = { Text(stringResource(R.string.import_backup_title)) },
            text = {
                Text(stringResource(R.string.import_backup_warning))
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmImport = false
                    importPicker.launch(arrayOf("application/json", "text/plain", "*/*"))
                }) {
                    Text(stringResource(R.string.choose_file))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmImport = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showPerformanceWarning) {
        AlertDialog(
            onDismissRequest = { showPerformanceWarning = false },
            title = { Text(stringResource(R.string.high_performance_before_enabling)) },
            text = { Text(stringResource(R.string.high_performance_battery_warning)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPerformanceWarning = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        val settingsIntent = intent.takeIf {
                            it.resolveActivity(context.packageManager) != null
                        } ?: Intent(Settings.ACTION_SETTINGS)
                        batterySettingsLauncher.launch(settingsIntent)
                    },
                ) {
                    Text(stringResource(R.string.open_battery_settings))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPerformanceWarning = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showPerformanceConfirmation) {
        AlertDialog(
            onDismissRequest = { showPerformanceConfirmation = false },
            title = { Text(stringResource(R.string.enable_high_performance_title)) },
            text = { Text(stringResource(R.string.enable_high_performance_confirmation)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPerformanceConfirmation = false
                        AppSettings.setHighPerformanceMode(true)
                    },
                ) {
                    Text(stringResource(R.string.enable))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPerformanceConfirmation = false }) {
                    Text(stringResource(R.string.not_yet))
                }
            },
        )
    }

    if (showListenBrainzTokenDialog) {
        var tokenInput by remember { mutableStateOf(listenBrainzToken) }
        AlertDialog(
            onDismissRequest = { showListenBrainzTokenDialog = false },
            title = { Text(stringResource(R.string.listenbrainz_token)) },
            text = {
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    label = { Text(stringResource(R.string.api_token)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    AppSettings.setListenBrainzToken(tokenInput.trim())
                    showListenBrainzTokenDialog = false
                }) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showListenBrainzTokenDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showLastfmLoginDialog) {
        var usernameInput by remember { mutableStateOf("") }
        var passwordInput by remember { mutableStateOf("") }
        var lastfmError by remember { mutableStateOf<String?>(null) }
        var lastfmLoading by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { if (!lastfmLoading) showLastfmLoginDialog = false },
            title = { Text(stringResource(R.string.lastfm_login)) },
            text = {
                Column {
                    if (lastfmError != null) {
                        Text(
                            text = lastfmError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text(stringResource(R.string.username)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text(stringResource(R.string.password)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        lastfmLoading = true
                        lastfmError = null
                        scrobbleScope.launch {
                            try {
                                // Use the credentials supplied for this build.
                                LastFM.initialize(
                                    apiKey = AppSettings.lastfmApiKey.value,
                                    secret = AppSettings.lastfmSecret.value,
                                )
                                LastFM.getMobileSession(usernameInput.trim(), passwordInput)
                                    .onSuccess { auth ->
                                        AppSettings.setLastfmSessionKey(auth.session.key)
                                        AppSettings.setLastfmUsername(auth.session.name)
                                        AppSettings.setLastfmEnabled(true)
                                        showLastfmLoginDialog = false
                                    }
                                    .onFailure { e ->
                                        lastfmError = e.message ?: context.getString(R.string.login_failed)
                                    }
                            } catch (e: Exception) {
                                lastfmError = e.message ?: context.getString(R.string.login_failed)
                            } finally {
                                lastfmLoading = false
                            }
                        }
                    },
                    enabled = !lastfmLoading && usernameInput.isNotBlank() && passwordInput.isNotBlank(),
                ) {
                    Text(stringResource(if (lastfmLoading) R.string.signing_in else R.string.sign_in))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLastfmLoginDialog = false }, enabled = !lastfmLoading) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

}

/** "3 months of listening" — the unit a backup is actually measured in. */
internal fun Context.countOfMonths(months: Int): String = if (months == 0) {
    getString(R.string.no_listening_history)
} else {
    resources.getQuantityString(R.plurals.listening_month_count, months, months)
}

@Composable
private fun AudioQuality.localizedLabel(): String = stringResource(
    when (this) {
        AudioQuality.LOW -> R.string.low
        AudioQuality.MEDIUM -> R.string.medium
        AudioQuality.HIGH -> R.string.high
        AudioQuality.LOSSLESS -> R.string.lossless
    },
)

@Composable
private fun DownloadQuality.localizedLabel(): String = stringResource(
    when (this) {
        DownloadQuality.STANDARD -> R.string.standard
        DownloadQuality.HIGH -> R.string.high
        DownloadQuality.LOSSLESS -> R.string.lossless
    },
)

@Composable
private fun ThemeMode.localizedLabel(): String = stringResource(
    when (this) {
        ThemeMode.SYSTEM -> R.string.system
        ThemeMode.LIGHT -> R.string.light
        ThemeMode.DARK -> R.string.dark
    },
)

@Composable
private fun PlayerTheme.localizedLabel(): String = stringResource(
    when (this) {
        PlayerTheme.DEFAULT -> R.string.player_theme_default
        PlayerTheme.LEGACY -> R.string.player_theme_legacy
        PlayerTheme.SIMPLE -> R.string.player_theme_simple
        PlayerTheme.OLED -> R.string.kuro_player_theme_oled
        PlayerTheme.DARK_GRADIENT -> R.string.kuro_player_theme_dark_gradient
    },
)

@Composable
private fun PlayerTheme.description(): String = stringResource(
    when (this) {
        PlayerTheme.DEFAULT -> R.string.player_theme_default_subtitle
        PlayerTheme.LEGACY -> R.string.player_theme_legacy_subtitle
        PlayerTheme.SIMPLE -> R.string.player_theme_simple_subtitle
        PlayerTheme.OLED -> R.string.kuro_player_theme_oled_sub
        PlayerTheme.DARK_GRADIENT -> R.string.kuro_player_theme_dark_gradient_sub
    },
)

@Composable
private fun PlayerCoverStyle.localizedLabel(): String = stringResource(
    when (this) {
        PlayerCoverStyle.CLASSIC -> R.string.kuro_cover_classic
        PlayerCoverStyle.EDGE_TO_EDGE -> R.string.kuro_cover_edge
        PlayerCoverStyle.VINYL -> R.string.kuro_cover_vinyl
    },
)

@Composable
private fun PlayerCoverStyle.localizedDescription(): String = stringResource(
    when (this) {
        PlayerCoverStyle.CLASSIC -> R.string.kuro_cover_classic_sub
        PlayerCoverStyle.EDGE_TO_EDGE -> R.string.kuro_cover_edge_sub
        PlayerCoverStyle.VINYL -> R.string.kuro_cover_vinyl_sub
    },
)

@Composable
private fun PlayerQuickAction.localizedLabel(): String = stringResource(
    when (this) {
        PlayerQuickAction.DOWNLOAD -> R.string.kuro_qa_download
        PlayerQuickAction.ADD_TO_PLAYLIST -> R.string.kuro_qa_playlist
        PlayerQuickAction.SHARE -> R.string.kuro_qa_share
        PlayerQuickAction.LYRICS -> R.string.kuro_qa_lyrics
        PlayerQuickAction.SLEEP_TIMER -> R.string.kuro_qa_sleep_timer
        PlayerQuickAction.NONE -> R.string.kuro_qa_none
    },
)

@Composable
private fun PlayerQuickAction.localizedDescription(): String = stringResource(
    when (this) {
        PlayerQuickAction.DOWNLOAD -> R.string.kuro_qa_download_sub
        PlayerQuickAction.ADD_TO_PLAYLIST -> R.string.kuro_qa_playlist_sub
        PlayerQuickAction.SHARE -> R.string.kuro_qa_share_sub
        PlayerQuickAction.LYRICS -> R.string.kuro_qa_lyrics_sub
        PlayerQuickAction.SLEEP_TIMER -> R.string.kuro_qa_sleep_timer_sub
        PlayerQuickAction.NONE -> R.string.kuro_qa_none_sub
    },
)

@Composable
private fun HomeHeaderStyle.localizedLabel(): String = when (this) {
    HomeHeaderStyle.AURORA -> stringResource(R.string.kuro_home_aurora)
    HomeHeaderStyle.TOP_GLOW_CAROUSEL -> "Hero inmersivo (sin Aurora)"
    HomeHeaderStyle.HERO_AURORA -> "Hero inmersivo + Aurora"
}

@Composable
private fun HomeHeaderStyle.localizedDescription(): String = when (this) {
    HomeHeaderStyle.AURORA -> stringResource(R.string.kuro_home_aurora_sub)
    HomeHeaderStyle.TOP_GLOW_CAROUSEL -> "Portada a pantalla completa con degradado limpio"
    HomeHeaderStyle.HERO_AURORA -> "Portada a pantalla completa combinada con brillo Aurora"
}

@Composable
private fun SongMenuStyle.localizedLabel(): String = stringResource(
    when (this) {
        SongMenuStyle.LIST -> R.string.kuro_menu_list
        SongMenuStyle.GRID -> R.string.kuro_menu_grid
    },
)

@Composable
private fun SongMenuStyle.localizedDescription(): String = stringResource(
    when (this) {
        SongMenuStyle.LIST -> R.string.kuro_menu_list_sub
        SongMenuStyle.GRID -> R.string.kuro_menu_grid_sub
    },
)

@Composable
private fun AppFont.localizedLabel(): String = when (this) {
    AppFont.DEFAULT -> stringResource(R.string.font_default)
    AppFont.LEGACY -> stringResource(R.string.font_legacy)
    AppFont.SYSTEM, AppFont.SERIF, AppFont.MONO, AppFont.CURSIVE, AppFont.CUSTOM -> label
}

/** The typeface each [AppFont] sets, named under its label. */
@Composable
private fun AppFont.description(): String = when (this) {
    AppFont.DEFAULT -> stringResource(R.string.font_default_subtitle)
    AppFont.LEGACY -> stringResource(R.string.font_legacy_subtitle)
    AppFont.SYSTEM -> "Tipografía predeterminada de Android"
    AppFont.SERIF -> "Estilo editorial con serifas clásicas"
    AppFont.MONO -> "Estilo técnico de ancho fijo"
    AppFont.CURSIVE -> "Trazo manuscrito expresivo"
    AppFont.CUSTOM -> "Archivo .ttf / .otf importado desde tu dispositivo"
}

@Composable
private fun AutomixPerformanceMode.localizedLabel(): String = stringResource(
    when (this) {
        AutomixPerformanceMode.EFFICIENT -> R.string.automix_mode_efficient
        AutomixPerformanceMode.BALANCED -> R.string.automix_mode_balanced
        AutomixPerformanceMode.PERFORMANCE -> R.string.automix_mode_performance
    },
)

/**
 * Hands the device's own effect panel this app's audio session.
 *
 * Shared with [EqualizerScreen], which offers the same escape hatch a second
 * time next to the equaliser it might be an alternative to.
 */
internal fun openEqualizer(context: Context, sessionId: Int) {
    val intent = Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).apply {
        putExtra(AudioEffect.EXTRA_AUDIO_SESSION, sessionId)
        putExtra(AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
        putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(context, context.getString(R.string.no_equalizer), Toast.LENGTH_SHORT).show()
    }
}

/** Above this, the cache limit slider's subtitle warns rather than reassures. */
private const val CACHE_WARNING_MB = 2048

/**
 * Where the cache limit slider's "Unlimited" stop sits: one 512MB step past
 * [AppSettings.MAX_CACHE_LIMIT_BYTES], so the fixed sizes keep their positions.
 */
private const val CACHE_UNLIMITED_STOP_MB = 10 * 1024 + 512

/** "512 MB", "2 GB", "2.5 GB" — whichever reads more naturally at that size. */
private fun formatCacheSize(mb: Int): String {
    if (mb < 1024) return "$mb MB"
    val gb = mb / 1024f
    return if (gb == gb.toInt().toFloat()) "${gb.toInt()} GB" else "%.1f GB".format(Locale.ROOT, gb)
}

/** Who you're signed in as, straight from YouTube Music's account menu. */
@Composable
internal fun AccountCard(
    signedIn: Boolean,
    account: Account?,
    onSignIn: () -> Unit,
    onClick: (() -> Unit)? = null,
    /** Sits inside a [SettingsGroup] that already supplies the card, so draws none of its own. */
    grouped: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (grouped) {
                    Modifier
                } else {
                    Modifier
                        .padding(horizontal = GROUP_INSET)
                        .clip(GroupShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                        .border(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f), GroupShape)
                },
            )
            .then(
                when {
                    signedIn && onClick != null -> Modifier.clickable(onClick = onClick)
                    !signedIn -> Modifier.clickable(onClick = onSignIn)
                    else -> Modifier
                },
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (account?.thumbnailUrl != null) {
            AsyncImage(
                model = account.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(52.dp).clip(CircleShape).thumbnailBorder(CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outline),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    SfIcons.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = account?.name
                    ?: stringResource(if (signedIn) R.string.signed_in else R.string.not_signed_in),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = account?.email?.takeIf { it.isNotBlank() }
                    ?: stringResource(
                        if (signedIn) R.string.youtube_music_account else R.string.tap_to_sign_in_google,
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!signedIn) {
            Spacer(Modifier.width(8.dp))
            Chevron()
        }
    }
}

/**
 * A setting the bit-perfect output bypasses, faded and closed to touch while
 * that output is ready. With the mode on but its DAC unplugged the setting
 * works, and looks it.
 *
 * Only the touches that would change something are taken, so the page still
 * scrolls when a swipe starts on one of these rows: the press and the
 * release (no ripple, no click, no switch flip) and a sideways drag (no
 * slider). A vertical drag is left alone, and the list's scrolling still
 * starts from a press that was taken, so it scrolls as from any other row.
 */
@Composable
private fun BypassedByBitPerfect(bypassed: Boolean, content: @Composable () -> Unit) {
    val alpha by animateFloatAsState(if (bypassed) 0.38f else 1f, label = "bypassed")
    // A Column, not a Box: a row can be several stacked pieces (a title row
    // and its control), and a Box would draw them over one another.
    Column(
        Modifier
            .alpha(alpha)
            .then(
                if (bypassed) {
                    Modifier.pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial).consume()
                            var sideways: Boolean? = null
                            var travel = Offset.Zero
                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                event.changes.forEach { change ->
                                    when {
                                        change.changedToUpIgnoreConsumed() -> change.consume()
                                        change.positionChanged() -> {
                                            travel += change.positionChange()
                                            if (sideways == null && travel.getDistance() > viewConfiguration.touchSlop / 2) {
                                                sideways = abs(travel.x) > abs(travel.y)
                                            }
                                            if (sideways == true) change.consume()
                                        }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        content()
    }
}

@Composable
private fun BitPerfectMode.localizedLabel(): String = stringResource(
    when (this) {
        BitPerfectMode.OFF -> R.string.off
        BitPerfectMode.USB_ANDROID -> R.string.bit_perfect_mode_usb_android
        BitPerfectMode.DAP_EXCLUSIVE -> R.string.bit_perfect_mode_dap_exclusive
        BitPerfectMode.USB_DIRECT -> R.string.bit_perfect_mode_usb_direct
    },
)

/** Whether this phone can use [this] at all, independent of what is plugged in. */
private val BitPerfectMode.isSupported: Boolean
    get() = when (this) {
        BitPerfectMode.OFF -> true
        BitPerfectMode.USB_ANDROID -> Build.VERSION.SDK_INT >= 34
        BitPerfectMode.DAP_EXCLUSIVE -> Build.VERSION.SDK_INT >= 27
        BitPerfectMode.USB_DIRECT -> true
    }

@Composable
private fun BitPerfectMode.description(): String = stringResource(
    when {
        this == BitPerfectMode.USB_ANDROID && !isSupported -> R.string.bit_perfect_requires_android_14
        this == BitPerfectMode.DAP_EXCLUSIVE && !isSupported -> R.string.bit_perfect_requires_android_8_1
        this == BitPerfectMode.OFF -> R.string.bit_perfect_mode_off_subtitle
        this == BitPerfectMode.USB_ANDROID -> R.string.bit_perfect_mode_usb_android_subtitle
        this == BitPerfectMode.USB_DIRECT -> R.string.bit_perfect_mode_usb_direct_subtitle
        else -> R.string.bit_perfect_mode_dap_exclusive_subtitle
    },
)

/**
 * What the exclusive output is doing now, rather than what was asked of it:
 * a mode can be on while the playing track still goes through the mixer.
 */
@Composable
private fun bitPerfectSubtitle(mode: BitPerfectMode, status: BitPerfectOutput.Status): String = when {
    mode == BitPerfectMode.OFF || !mode.isSupported -> mode.description()
    status.active && status.dacLimited -> stringResource(
        R.string.bit_perfect_status_dac_limited,
        status.deviceName.orEmpty(),
        "%.1f".format(status.sampleRateHz / 1000.0),
        status.outputBits,
    )
    status.active && !status.exact -> stringResource(
        R.string.bit_perfect_status_inexact,
        status.deviceName.orEmpty(),
    )
    status.active -> stringResource(
        R.string.bit_perfect_status_active,
        status.deviceName.orEmpty(),
        "%.1f".format(status.sampleRateHz / 1000.0),
        status.outputBits,
    )
    status.fallbackReason != null -> stringResource(R.string.bit_perfect_status_unavailable, status.fallbackReason)
    else -> stringResource(R.string.bit_perfect_status_waiting)
}

// ---- Building blocks --------------------------------------------------------

internal val GroupShape = RoundedCornerShape(20.dp)
internal val GROUP_INSET = 16.dp
internal val ROW_INSET = 16.dp
internal val ICON_SIZE = 22.dp
internal val ICON_GAP = 14.dp

/** Where a row's text starts — dividers are inset to match, as on iOS. */
internal val TEXT_INSET = ROW_INSET + ICON_SIZE + ICON_GAP

/**
 * What is typed into the field under the Settings title, and whether anything
 * on the screen has answered to it.
 *
 * A blank query matches everything, so the screen with the field untouched is
 * the screen as it was before there was a field. Rows ask [matches] as they
 * are composed; the empty state at the foot of the list reads [anyMatch] after
 * every group has had its turn, which is why this is made fresh on each pass
 * rather than remembered.
 */
private class SettingsSearch(
    query: String,
    /** Drawing one category's page rather than the main one: its top bar names it. */
    val inPage: Boolean = false,
) {
    // Trimmed, because a trailing space is a typo rather than a search for
    // something ending in one — and on a phone keyboard it is one keystroke
    // away from every word typed.
    private val needle = query.trim()

    var anyMatch = false
        private set

    fun matches(vararg keywords: String?): Boolean {
        val hit = needle.isEmpty() ||
            keywords.any { it?.contains(needle, ignoreCase = true) == true }
        if (hit) anyMatch = true
        return hit
    }
}

/** Collects the rows of one group that survived the search. */
private class SettingsGroupScope(
    private val search: SettingsSearch,
    private val header: String?,
) {
    class Entry(val divided: Boolean, val content: @Composable () -> Unit)

    val entries = mutableListOf<Entry>()

    /**
     * One searchable setting. [keywords] is everything somebody might type
     * looking for it: its title at least, plus whatever its subtitle or the
     * controls under it say that the title doesn't — "Spotify", say, for the
     * canvas link that lives under Animated cover art.
     *
     * [divided] is false for the rows drawn as part of the row above them
     * rather than as settings in their own right, so they keep hugging their
     * parent when both survive the filter.
     */
    fun row(
        vararg keywords: String?,
        divided: Boolean = true,
        content: @Composable () -> Unit,
    ) {
        // The header counts for every row beneath it: searching "playback"
        // should turn up the playback group entire, not nothing at all.
        if (search.matches(header, *keywords)) entries += Entry(divided, content)
    }
}

/**
 * A [SettingsGroup] whose rows are filtered by the search field, and which
 * takes itself off the screen when none of them are left. Dividers fall
 * between the rows that survived rather than around the gaps left by the ones
 * that didn't, so a filtered card is indistinguishable from a hand-written one.
 *
 * Inline so [content] is not a restartable lambda of its own. It only collects
 * rows into [SettingsGroupScope.entries], and drawing them happens here: as its
 * own recompose scope, a setting it reads — Automix hiding the crossfade
 * slider, say — re-ran it alone, filling a list nothing redrew, and the row
 * only came or went whenever something else recomposed the screen.
 */
@Composable
private inline fun SearchableSettingsGroup(
    search: SettingsSearch,
    header: String? = null,
    footer: String? = null,
    topSpacing: Dp = 26.dp,
    showHeaderInPage: Boolean = false,
    content: @Composable SettingsGroupScope.() -> Unit,
) {
    val scope = SettingsGroupScope(search, header)
    scope.content()
    if (scope.entries.isEmpty()) return
    // A category's page is titled by its large heading; the header over its
    // first card would only say the same word again unless [showHeaderInPage]
    // is set for multi-section pages like Apariencia.
    val inPageHeader = header != null && search.inPage && !showHeaderInPage
    SettingsGroup(
        header = header.takeUnless { inPageHeader },
        footer = footer,
        topSpacing = if (inPageHeader) 0.dp else topSpacing,
    ) {
        scope.entries.forEachIndexed { index, entry ->
            when {
                index > 0 && entry.divided -> RowDivider()
                // An undivided row is drawn tight to the top because something
                // it belongs to is usually above it. Filtered down to itself it
                // has nothing to sit under, so it is given that room back.
                index == 0 && !entry.divided -> Spacer(Modifier.height(10.dp))
            }
            CompositionLocalProvider(LocalSubRowStandalone provides entry.divided) {
                entry.content()
            }
        }
    }
}

@Composable
private fun KuroControlHub(
    version: String,
    signedIn: Boolean,
    account: Account?,
    partyCode: String?,
    partyCount: Int?,
    onAccountScrobbling: () -> Unit,
    onEqualizer: () -> Unit,
    onListenTogether: () -> Unit,
    onOpenReplay: () -> Unit,
    onSources: () -> Unit,
) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cardShape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GROUP_INSET, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Profile & status hero card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            primary.copy(alpha = if (isDark) 0.22f else 0.14f),
                            secondary.copy(alpha = if (isDark) 0.12f else 0.08f),
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                        ),
                    ),
                )
                .border(1.dp, primary.copy(alpha = 0.32f), cardShape)
                .clickable(onClick = onAccountScrobbling)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val avatarUrl = account?.thumbnailUrl?.takeIf { signedIn }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .border(2.dp, primary.copy(alpha = 0.7f), CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                if (avatarUrl != null) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = account?.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                } else {
                    Image(
                        painter = painterResource(R.drawable.img_kuro_logo),
                        contentDescription = "KuroMusic",
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = account?.name?.takeIf { signedIn && it.isNotBlank() } ?: "KuroMusic",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(primary.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "v$version",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = primary,
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = account?.email?.takeIf { signedIn && it.isNotBlank() }
                        ?: stringResource(if (signedIn) R.string.signed_in else R.string.not_signed_in),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (signedIn) "Cuenta y Scrobbling • Activo" else "Toca para iniciar sesión y scrobbling",
                    style = MaterialTheme.typography.labelSmall,
                    color = primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }

        // 2x2 Quick Control Center
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KuroQuickTile(
                    icon = Icons.Rounded.GraphicEq,
                    title = stringResource(R.string.equalizer),
                    subtitle = "Audio & DSP",
                    onClick = onEqualizer,
                    modifier = Modifier.weight(1f),
                )
                KuroQuickTile(
                    icon = SfIcons.Groups,
                    title = stringResource(R.string.listen_together),
                    subtitle = partyCode?.let {
                        if (partyCount != null) "Sala $it • $partyCount" else "Sala $it"
                    } ?: "Escuchar en grupo",
                    badge = partyCount?.toString(),
                    onClick = onListenTogether,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KuroQuickTile(
                    icon = Icons.Rounded.BarChart,
                    title = "Replay",
                    subtitle = "Tu resumen",
                    onClick = onOpenReplay,
                    modifier = Modifier.weight(1f),
                )
                KuroQuickTile(
                    icon = Icons.Rounded.Extension,
                    title = stringResource(R.string.sources),
                    subtitle = "Addons & Streams",
                    onClick = onSources,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun KuroAboutCard(version: String) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GROUP_INSET, vertical = 14.dp),
    ) {
        Text(
            text = stringResource(R.string.kuro_about_section),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = primary.copy(alpha = 0.9f),
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
        )
        // KuroMusic info + community + updates card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(GroupShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f))
                .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), GroupShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.img_kuro_logo),
                    contentDescription = "KuroMusic",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, primary.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "KuroMusic",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "v$version",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = primary,
                        )
                    }
                    Text(
                        text = "Tu espacio para disfrutar y escuchar tu música",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val openLink: (String) -> Unit = { url ->
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                }
                listOf(
                    Triple(Icons.AutoMirrored.Rounded.Send, "Telegram", "https://t.me/KiritoAPT2"),
                    Triple(SfIcons.Language, "Web", "https://kiritoapt2.github.io/KuroMusic-Web/"),
                    Triple(Icons.Rounded.Favorite, "Donar", "https://app.binance.com/uni-qr/TTgsNfUM"),
                ).forEach { (icon, label, url) ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                            .border(0.75.dp, primary.copy(alpha = 0.24f), RoundedCornerShape(50))
                            .clickable { openLink(url) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
            )

            if (com.kuromusic.BuildConfig.ENABLE_SELF_UPDATER) {
                val updateScope = rememberCoroutineScope()
                var checkingUpdates by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (!checkingUpdates) {
                                checkingUpdates = true
                                updateScope.launch {
                                    com.kuromusic.data.AppUpdateChecker.check()
                                    checkingUpdates = false
                                    if (com.kuromusic.data.AppUpdateChecker.available.value == null) {
                                        Toast.makeText(context, "KuroMusic está actualizado (v$version)", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cached,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (checkingUpdates) "Buscando actualizaciones..." else "Buscar actualizaciones",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Canal directo • GitHub Releases",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cached,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Canal FOSS • v$version",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Actualizaciones gestionadas por IzzyOnDroid / F-Droid",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KuroQuickTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    val primary = MaterialTheme.colorScheme.primary
    val tileShape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .clip(tileShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f))
            .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), tileShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (badge != null) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(primary)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun KuroThemeStrip(
    selected: KuroTheme,
    isDark: Boolean,
    onSelect: (KuroTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KuroTheme.entries.forEach { item ->
            val active = item == selected
            val (p, s) = kuroThemePalette(item, isDark)
            val chipShape = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .width(74.dp)
                    .clip(chipShape)
                    .background(
                        if (active) p.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                    )
                    .border(
                        width = if (active) 1.5.dp else 0.75.dp,
                        color = if (active) p else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        shape = chipShape,
                    )
                    .clickable { onSelect(item) }
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(p, s))),
                    contentAlignment = Alignment.Center,
                ) {
                    if (active) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (item == KuroTheme.MONO && isDark) Color.Black else Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = item.label.substringAfter(" ").ifEmpty { item.label },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) p else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * The large heading a Settings page leads with, under the bar's own small one —
 * the main page's "Settings", and every page opened from it.
 */
@Composable
internal fun SettingsPageTitle(text: String) {
    Row(
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

/**
 * One inset card of rows, with an uppercase header above and an optional
 * plain-language [footer] below. Rows are separated by [RowDivider].
 */
@Composable
internal fun SettingsGroup(
    header: String? = null,
    footer: String? = null,
    /** Room above the card, where there is no [header] to provide it. */
    topSpacing: Dp = 26.dp,
    content: @Composable () -> Unit,
) {
    if (header != null) {
        Text(
            text = header.uppercase(Locale.ROOT),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
            modifier = Modifier.padding(
                start = GROUP_INSET + 4.dp,
                end = GROUP_INSET,
                top = 26.dp,
                bottom = 8.dp,
            ),
        )
    } else {
        Spacer(Modifier.height(topSpacing))
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GROUP_INSET)
            .clip(GroupShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
            .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), GroupShape),
    ) {
        content()
    }
    if (footer != null) {
        Text(
            text = footer,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                start = GROUP_INSET + 4.dp,
                end = GROUP_INSET + 4.dp,
                top = 8.dp,
            ),
        )
    }
}

@Composable
internal fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = TEXT_INSET),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outline,
    )
}

/**
 * A row's description with what tapping the row does set under it in
 * [actionColor] — for rows whose action is too long to sit on the right.
 */
@Composable
private fun SubtitleWithAction(
    subtitle: String,
    action: String,
    actionColor: Color = MaterialTheme.colorScheme.primary,
) {
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 5,
    )
    Text(
        text = action,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = actionColor,
        modifier = Modifier.padding(top = 6.dp),
    )
}

/**
 * The standard row: glyph, title, optional subtitle, and on the right either
 * [trailing] (a switch, say) or the current [value] followed by a chevron.
 *
 * [iconPainter] is for the handful of rows whose glyph is a drawable rather
 * than a Material icon — the Dolby double-D, which is a mark and not something
 * to approximate with the nearest speaker outline. Exactly one of it and [icon]
 * is expected; the painter wins where both are given.
 *
 * [iconContent] takes the glyph's place outright — the account row's avatar —
 * and wins over both.
 */
@Composable
internal fun SettingsRow(
    icon: ImageVector? = null,
    title: String,
    subtitle: String? = null,
    subtitleContent: (@Composable () -> Unit)? = null,
    value: String? = null,
    badge: String? = null,
    enabled: Boolean = true,
    iconPainter: Painter? = null,
    iconContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null && enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .alpha(if (enabled) 1f else 0.45f)
            .heightIn(min = 52.dp)
            .padding(horizontal = ROW_INSET, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iconContent != null) {
            iconContent()
        } else if (iconPainter != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = iconPainter,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else if (icon != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.width(ICON_GAP))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (badge != null) {
                    Spacer(Modifier.width(8.dp))
                    Badge(badge)
                }
            }
            if (subtitleContent != null) {
                subtitleContent()
            } else if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 5,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        if (trailing != null) {
            trailing()
        } else if (value != null || onClick != null) {
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(Modifier.width(4.dp))
            }
            Chevron()
        }
    }
}

/**
 * Whether the [SettingsSubRow] being drawn is a row of its own, under a
 * divider or at the top of its card, rather than hanging off the row above.
 * Set per row by [SearchableSettingsGroup], which knows which rows are divided.
 */
private val LocalSubRowStandalone = staticCompositionLocalOf { false }

/**
 * A toggle that reads as part of the option above it rather than a setting
 * of its own: no icon, no divider, and pulled up close against its parent
 * instead of getting the same breathing room a full [SettingsRow] gets.
 *
 * Also drawn as a plain toggle row of its own, under a divider. There it gets
 * the same gap above its title as below it, or the title sits on the line.
 */
@Composable
internal fun SettingsSubRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    badge: String? = null,
    subtitle: String? = null,
    enabled: Boolean = true,
    indent: Dp = 0.dp,
    titleMaxLines: Int = 1,
    subtitleEndPadding: Dp = 0.dp,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .alpha(if (enabled) 1f else 0.45f)
            .padding(
                start = ROW_INSET + indent,
                end = ROW_INSET,
                top = if (LocalSubRowStandalone.current) 10.dp else 0.dp,
                bottom = 10.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = titleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
                if (badge != null) {
                    Spacer(Modifier.width(8.dp))
                    Badge(badge)
                }
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(end = subtitleEndPadding),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 5,
                )
            }
        }
        IosSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

/** Marks the connection whose ceiling is actually in force right now. */
@Composable
internal fun Badge(text: String) {
    Text(
        text = text.uppercase(Locale.ROOT),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
internal fun Chevron() {
    Icon(
        SfIcons.ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.size(20.dp),
    )
}

/** A continuous setting: label and current value on one line, track beneath. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SliderRow(
    icon: ImageVector,
    title: String,
    value: String,
    sliderValue: Float,
    onSliderValue: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    subtitle: String? = null,
) {
    val colors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.primary,
        activeTrackColor = MaterialTheme.colorScheme.primary,
        inactiveTrackColor = MaterialTheme.colorScheme.outline,
    )
    Column(Modifier.padding(start = ROW_INSET, end = ROW_INSET, top = 12.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(ICON_SIZE),
            )
            Spacer(Modifier.width(ICON_GAP))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = sliderValue,
            onValueChange = onSliderValue,
            valueRange = valueRange,
            steps = steps,
            colors = colors,
            // Bare track: the step ticks and the end-stop dot are noise when the
            // value is already spelled out on the line above.
            track = { state ->
                SliderDefaults.Track(
                    sliderState = state,
                    colors = colors,
                    drawStopIndicator = null,
                    drawTick = { _, _ -> },
                )
            },
            modifier = Modifier.padding(start = ICON_SIZE + ICON_GAP),
        )
    }
}

/** Sign out: centered, accent-coloured, no glyph — the shape of a real one. */
@Composable
internal fun DestructiveRow(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/**
 * Sliding pill selector, for the handful of settings with two or three states —
 * and the Search tab's source switcher. See [PillSegmentedControl].
 */
@Composable
internal fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabled: Set<Int> = emptySet(),
) {
    PillSegmentedControl(options, selectedIndex, onSelect, modifier, enabled, disabled)
}

// ---- Pages ------------------------------------------------------------------

/**
 * The groups of Settings that are pages of their own, in the order the main
 * page lists them. Account, Listen Together and Audio quality aren't here:
 * they stay on the main page, where they always were.
 */
enum class SettingsCategory(@param:StringRes val title: Int) {
    AUDIO_QUALITY(R.string.audio_quality),
    DOWNLOADS(R.string.downloads),
    PLAYBACK(R.string.playback),
    CONTENT_PREFERENCES(R.string.content_preferences),
    APPEARANCE(R.string.appearance),
    PERFORMANCE(R.string.performance),
    LOCAL_MUSIC(R.string.local_music),
    STORAGE(R.string.storage),
    YOUR_DATA(R.string.your_data),
    MISCELLANEOUS(R.string.miscellaneous),
    LANGUAGE(R.string.language),
    ;

    val icon: ImageVector
        get() = when (this) {
            AUDIO_QUALITY -> Icons.Rounded.GraphicEq
            DOWNLOADS -> SfIcons.Download
            PLAYBACK -> SfIcons.PlayCircle
            CONTENT_PREFERENCES -> SfIcons.Video
            APPEARANCE -> SfIcons.Appearance
            PERFORMANCE -> SfIcons.Performance
            LOCAL_MUSIC -> SfIcons.LibraryMusic
            STORAGE -> SfIcons.Storage
            YOUR_DATA -> SfIcons.YourData
            MISCELLANEOUS -> SfIcons.Miscellaneous
            LANGUAGE -> SfIcons.Language
        }
}

/** The settings whose options are a page of their own — see [SettingsChoicePage]. */
enum class SettingsChoiceKind(
    @param:StringRes val title: Int,
    val customTitle: String? = null,
) {
    AUDIO_QUALITY_WIFI(R.string.on_wifi),
    AUDIO_QUALITY_CELLULAR(R.string.on_mobile_data),
    DOWNLOAD_QUALITY(R.string.download_quality),
    AUTOMIX_PERFORMANCE(R.string.automix_performance),
    BIT_PERFECT(R.string.bit_perfect_output),
    FONT(R.string.font),
    KURO_THEME(R.string.theme),
    APP_BAR_STYLE(R.string.appearance, "Estilo de barra inferior"),
    PLAYER_SEEK_BAR_STYLE(R.string.appearance, "Barra de progreso del reproductor"),
    PLAYER_CONTROLS_STYLE(R.string.appearance, "Botones del reproductor"),
    PLAYER_THEME(R.string.player_theme),
    PLAYER_COVER_STYLE(R.string.kuro_player_cover_style),
    PLAYER_QUICK_ACTION(R.string.kuro_player_quick_action),
    SONG_MENU_STYLE(R.string.kuro_song_menu_style),
    HOME_STYLE(R.string.kuro_home_style),
    COMMUNITY_THEMES(R.string.kuro_community_themes),
}

/** KuroMusic's scannable full-width category cards with color-coded badges. */
@Composable
private fun SettingsCategoryList(
    kuroTheme: KuroTheme,
    dynamicAurora: Boolean,
    onOpen: (SettingsCategory) -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val tileShape = RoundedCornerShape(18.dp)
    Text(
        text = stringResource(R.string.kuro_settings_section),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = primary.copy(alpha = 0.9f),
        modifier = Modifier.padding(
            start = GROUP_INSET + 4.dp,
            end = GROUP_INSET,
            top = 12.dp,
            bottom = 10.dp,
        ),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GROUP_INSET),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SettingsCategory.entries.forEach { category ->
            val subtitle = when (category) {
                SettingsCategory.AUDIO_QUALITY -> "Streaming Wi-Fi, datos, fuentes y Atmos"
                SettingsCategory.DOWNLOADS -> "Offline, formato y calidad de descarga"
                SettingsCategory.PLAYBACK -> "MiniReproductor, reproductor y audio"
                SettingsCategory.CONTENT_PREFERENCES -> "Pestaña inicial, barra inferior e inicio"
                SettingsCategory.APPEARANCE -> if (dynamicAurora) {
                    "Aurora dinámica • Colores de carátula"
                } else {
                    "${kuroTheme.label} • Oscuro/Claro y barra"
                }
                SettingsCategory.PERFORMANCE -> "FPS, blur y caché de audio"
                SettingsCategory.LOCAL_MUSIC -> "Carpetas del dispositivo y filtros"
                SettingsCategory.STORAGE -> "Espacio usado y limpieza"
                SettingsCategory.YOUR_DATA -> "Backup JSON, historial y privacidad"
                SettingsCategory.MISCELLANEOUS -> "Opciones avanzadas del sistema"
                SettingsCategory.LANGUAGE -> "Idioma de la interfaz"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tileShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f))
                    .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), tileShape)
                    .clickable { onOpen(category) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(category.title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * One of [SettingsChoiceKind]'s settings as a page: its options in a card,
 * the one in force ticked, and what the choice is about in the footer. A pick
 * is saved at once and [onChosen] then leaves the page, as the drawer this
 * replaces closed on one.
 */
@Composable
fun SettingsChoicePage(
    choice: SettingsChoiceKind,
    onChosen: () -> Unit,
    /** Asks before a bit-perfect mode is turned on — see [SettingsScreen]. */
    onConfirmBitPerfect: (BitPerfectMode) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
    ) {
        SettingsPageTitle(choice.customTitle ?: stringResource(choice.title))
        when (choice) {
            SettingsChoiceKind.AUDIO_QUALITY_WIFI, SettingsChoiceKind.AUDIO_QUALITY_CELLULAR -> {
                val wifi = choice == SettingsChoiceKind.AUDIO_QUALITY_WIFI
                val wifiQuality by AppSettings.audioQualityWifi.collectAsStateWithLifecycle()
                val cellularQuality by AppSettings.audioQualityCellular.collectAsStateWithLifecycle()
                ChoiceGroup(
                    // Best first — the option most people want shouldn't be last.
                    options = AudioQuality.entries.reversed(),
                    selected = if (wifi) wifiQuality else cellularQuality,
                    label = { it.localizedLabel() },
                    detail = { stringResource(R.string.quality_hourly, it.detail, it.hourly) },
                    footer = stringResource(
                        R.string.audio_quality_connection,
                        stringResource(if (wifi) R.string.wifi else R.string.mobile_data).lowercase(Locale.getDefault()),
                    ),
                ) { quality ->
                    // Writes the one ceiling being edited and nothing else —
                    // which sources a rung consults is read per stream off the
                    // connection in force; see [AudioQuality.permits].
                    if (wifi) AppSettings.setAudioQualityWifi(quality) else AppSettings.setAudioQualityCellular(quality)
                    onChosen()
                }
            }

            // Priced per track rather than per hour, unlike the streaming
            // ceilings: a stream is paid for again on every replay, a download
            // once. Same list, different question.
            SettingsChoiceKind.DOWNLOAD_QUALITY -> {
                val selected by AppSettings.downloadQuality.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = DownloadQuality.entries.reversed(),
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { stringResource(R.string.quality_per_track, it.detail, it.perTrack) },
                    footer = stringResource(R.string.download_quality_dialog_subtitle),
                ) { quality ->
                    AppSettings.setDownloadQuality(quality)
                    onChosen()
                }
            }

            SettingsChoiceKind.AUTOMIX_PERFORMANCE -> {
                val selected by AppSettings.automixPerformanceMode.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = AutomixPerformanceMode.entries,
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = {
                        stringResource(
                            when (it) {
                                AutomixPerformanceMode.EFFICIENT -> R.string.automix_mode_efficient_subtitle
                                AutomixPerformanceMode.BALANCED -> R.string.automix_mode_balanced_subtitle
                                AutomixPerformanceMode.PERFORMANCE -> R.string.automix_mode_performance_subtitle
                            },
                        )
                    },
                    footer = stringResource(R.string.automix_performance_warning),
                ) { mode ->
                    AppSettings.setAutomixPerformanceMode(mode)
                    onChosen()
                }
            }

            SettingsChoiceKind.BIT_PERFECT -> {
                val selected by AppSettings.bitPerfectMode.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = BitPerfectMode.entries,
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { it.description() },
                    footer = stringResource(R.string.bit_perfect_sheet_warning),
                    enabled = { it.isSupported },
                ) { mode ->
                    onChosen()
                    // Leaving the mode needs no warning; entering it hands
                    // volume to the DAC, at full scale.
                    if (mode == BitPerfectMode.OFF) AppSettings.setBitPerfectMode(mode) else onConfirmBitPerfect(mode)
                }
            }

            SettingsChoiceKind.FONT -> {
                val selected by AppSettings.appFont.collectAsStateWithLifecycle()
                val context = LocalContext.current
                val fontPicker = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument(),
                ) { uri ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    val ok = AppSettings.setCustomFont(context, uri)
                    Toast.makeText(
                        context,
                        if (ok) "Fuente personalizada aplicada" else "No se pudo cargar ese archivo de fuente",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
                SettingsGroup(header = "Vista previa") {
                    Column(
                        modifier = Modifier.padding(horizontal = ROW_INSET, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "KuroMusic — Aa Bb Cc 123",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Audio Lossless · Letras sincronizadas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                ChoiceGroup(
                    options = AppFont.entries,
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { it.description() },
                    footer = stringResource(R.string.font_footer),
                ) { font ->
                    if (font == AppFont.CUSTOM && !AppSettings.customFontFile(context).isFile) {
                        fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream", "*/*"))
                    } else {
                        AppSettings.setAppFont(font)
                        onChosen()
                    }
                }
                SettingsGroup(header = "Fuente externa") {
                    SettingsRow(
                        icon = SfIcons.Font,
                        title = "Importar archivo (.ttf / .otf)",
                        subtitle = "Carga una tipografía desde tu dispositivo",
                        onClick = {
                            fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream", "*/*"))
                        },
                    )
                }
            }

            SettingsChoiceKind.COMMUNITY_THEMES -> {
                val context = LocalContext.current
                LaunchedEffect(Unit) { KuroSkinManager.init(context) }
                val installedSkins by KuroSkinManager.installedSkins.collectAsStateWithLifecycle()
                val activeSkinId by KuroSkinManager.activeSkinId.collectAsStateWithLifecycle()
                var configuringSkin by remember { mutableStateOf<InstalledSkinPack?>(null) }
                androidx.activity.compose.BackHandler(enabled = configuringSkin != null) {
                    configuringSkin = null
                }
                configuringSkin?.let { skin ->
                    var values by remember(skin.id) { mutableStateOf(KuroSkinManager.getSettingsValues(skin)) }
                    val isEnabled = activeSkinId == skin.id
                    val bannerFile = remember(skin.installDir, skin.bannerPath) {
                        skin.bannerPath?.takeIf { it.isNotBlank() }?.let { java.io.File(skin.installDir, it) }?.takeIf { it.exists() }
                    }
                    val iconFile = remember(skin.installDir, skin.iconPath) {
                        skin.iconPath?.takeIf { it.isNotBlank() }?.let { java.io.File(skin.installDir, it) }?.takeIf { it.exists() }
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (bannerFile != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(168.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            ) {
                                coil3.compose.AsyncImage(
                                    model = bannerFile,
                                    contentDescription = skin.name,
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                                listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.85f)),
                                            ),
                                        ),
                                )
                                if (iconFile != null) {
                                    coil3.compose.AsyncImage(
                                        model = iconFile,
                                        contentDescription = null,
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(14.dp)
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(14.dp)),
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = skin.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(if (isEnabled) Color(0xFF22C55E) else MaterialTheme.colorScheme.outlineVariant),
                            )
                        }
                        if (skin.description.isNotBlank()) {
                            Text(
                                text = skin.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                        }
                        SettingsGroup {
                            SettingsRow(
                                icon = Icons.Rounded.Check,
                                title = "Habilitar",
                                subtitle = "Su apariencia reemplaza tus ajustes mientras esté activo.",
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = isEnabled,
                                        onCheckedChange = { next ->
                                            if (next) KuroSkinManager.activateSkin(context, skin.id)
                                            else KuroSkinManager.deactivateSkin()
                                        },
                                    )
                                },
                                onClick = {
                                    if (isEnabled) KuroSkinManager.deactivateSkin()
                                    else KuroSkinManager.activateSkin(context, skin.id)
                                },
                            )
                            RowDivider()
                            SettingsRow(
                                icon = Icons.Rounded.Palette,
                                title = "Volver a Temas de la comunidad",
                                subtitle = "Guardar cambios y regresar",
                                value = "Volver",
                                onClick = { configuringSkin = null },
                            )
                        }
                        SettingsGroup(header = "Información del módulo") {
                            if (skin.installedAtMs > 0L) {
                                val dateStr = remember(skin.installedAtMs) {
                                    java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM)
                                        .format(java.util.Date(skin.installedAtMs))
                                }
                                SettingsRow(
                                    icon = Icons.Rounded.Palette,
                                    title = "Añadido",
                                    value = dateStr,
                                    onClick = {},
                                )
                                RowDivider()
                            }
                            if (skin.sourceFile.isNotBlank()) {
                                SettingsRow(
                                    icon = Icons.Rounded.Tune,
                                    title = "Fuente",
                                    value = skin.sourceFile,
                                    onClick = {},
                                )
                                RowDivider()
                            }
                            SettingsRow(
                                icon = Icons.Rounded.Tune,
                                title = "Versión",
                                value = skin.version,
                                onClick = {},
                            )
                            if (skin.author.isNotBlank()) {
                                RowDivider()
                                SettingsRow(
                                    icon = Icons.Rounded.Person,
                                    title = "Autor",
                                    value = skin.author,
                                    onClick = {},
                                )
                            }
                        }
                    }
                    if (skin.settings.isNotEmpty()) {
                        SettingsGroup(header = "Opciones del paquete") {
                            skin.settings.forEachIndexed { idx, spec ->
                                if (idx > 0) RowDivider()
                                val curVal = values[spec.key] ?: spec.defaultValue
                                if (spec.type.equals("toggle", ignoreCase = true)) {
                                    val checked = curVal.equals("true", ignoreCase = true)
                                    SettingsRow(
                                        icon = Icons.Rounded.Tune,
                                        title = spec.label,
                                        subtitle = spec.description.ifBlank { null },
                                        trailing = {
                                            androidx.compose.material3.Switch(
                                                checked = checked,
                                                onCheckedChange = { next: Boolean ->
                                                    val s = next.toString()
                                                    values = values + (spec.key to s)
                                                    KuroSkinManager.updateSetting(context, skin.id, spec.key, s)
                                                },
                                            )
                                        },
                                        onClick = {
                                            val s = (!checked).toString()
                                            values = values + (spec.key to s)
                                            KuroSkinManager.updateSetting(context, skin.id, spec.key, s)
                                        },
                                    )
                                } else if (spec.options.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = spec.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (spec.description.isNotBlank()) {
                                            Text(
                                                text = spec.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            spec.options.forEach { opt ->
                                                val selected = opt.value == curVal
                                                androidx.compose.material3.FilterChip(
                                                    selected = selected,
                                                    onClick = {
                                                        values = values + (spec.key to opt.value)
                                                        KuroSkinManager.updateSetting(context, skin.id, spec.key, opt.value)
                                                    },
                                                    label = { Text(opt.label) },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    return@SettingsChoicePage
                }
                val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
                var showPasteDialog by remember { mutableStateOf(false) }
                var pasteJson by remember { mutableStateOf("") }
                var pasteError by remember { mutableStateOf<String?>(null) }

                val readErrorText = stringResource(R.string.kuro_file_read_error)
                val invalidJsonText = stringResource(R.string.kuro_invalid_json)
                val copiedText = stringResource(R.string.kuro_theme_copied)

                val jsonFilePicker = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument(),
                ) { uri ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    val bytes = runCatching {
                        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    }.getOrNull()
                    if (bytes == null) {
                        Toast.makeText(context, readErrorText, Toast.LENGTH_SHORT).show()
                        return@rememberLauncherForActivityResult
                    }
                    val isZip = bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()
                    if (isZip) {
                        val fileName = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "skin.zip"
                        KuroSkinManager.installZip(context, bytes, sourceFileName = fileName).onSuccess { installed ->
                            Toast.makeText(
                                context,
                                context.getString(R.string.kuro_theme_applied, installed.name),
                                Toast.LENGTH_SHORT,
                            ).show()
                        }.onFailure { err ->
                            Toast.makeText(context, err.message ?: invalidJsonText, Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        CommunityThemeManager.parseThemeFromBytes(bytes).onSuccess { parsed ->
                            CommunityThemeManager.applyTheme(parsed)
                            Toast.makeText(
                                context,
                                context.getString(R.string.kuro_theme_applied, parsed.name),
                                Toast.LENGTH_SHORT,
                            ).show()
                            onChosen()
                        }.onFailure { err ->
                            Toast.makeText(context, err.message ?: invalidJsonText, Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                SettingsGroup(header = stringResource(R.string.kuro_community_import_header)) {
                    SettingsRow(
                        icon = Icons.Rounded.FileUpload,
                        title = stringResource(R.string.kuro_community_import_file),
                        subtitle = stringResource(R.string.kuro_community_import_file_sub),
                        onClick = { jsonFilePicker.launch(arrayOf("*/*")) },
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Rounded.Palette,
                        title = stringResource(R.string.kuro_community_paste_json),
                        subtitle = stringResource(R.string.kuro_community_paste_mochy_hint),
                        onClick = {
                            pasteJson = ""
                            pasteError = null
                            showPasteDialog = true
                        },
                    )
                }

                if (installedSkins.isNotEmpty()) {
                    SettingsGroup(header = "Skins instalados (.zip)") {
                        installedSkins.forEachIndexed { idx, skin ->
                            if (idx > 0) RowDivider()
                            val isActive = skin.id == activeSkinId
                            val authorText = if (skin.author.isNotBlank()) " · ${skin.author}" else ""
                            SettingsRow(
                                icon = Icons.Rounded.Palette,
                                title = skin.name,
                                subtitle = "v${skin.version}$authorText",
                                value = if (isActive) "Activo" else "Activar",
                                onClick = {
                                    if (isActive) {
                                        KuroSkinManager.deactivateSkin()
                                    } else {
                                        KuroSkinManager.activateSkin(context, skin.id)
                                    }
                                },
                                trailing = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        if (skin.settings.isNotEmpty()) {
                                            androidx.compose.material3.IconButton(
                                                onClick = { configuringSkin = skin },
                                                modifier = Modifier.size(32.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Tune,
                                                    contentDescription = "Configurar",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        androidx.compose.material3.IconButton(
                                            onClick = { KuroSkinManager.deleteSkin(context, skin.id) },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "Eliminar",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                },
                            )
                        }
                    }
                }

                SettingsGroup(header = stringResource(R.string.kuro_community_share_header)) {
                    SettingsRow(
                        icon = Icons.Rounded.FileDownload,
                        title = stringResource(R.string.kuro_community_export_json),
                        subtitle = stringResource(R.string.kuro_community_export_json_sub),
                        onClick = {
                            val exported = CommunityThemeManager.exportCurrentTheme("Mi Tema Kuro", "")
                            clipboard.setText(androidx.compose.ui.text.AnnotatedString(exported))
                            Toast.makeText(context, copiedText, Toast.LENGTH_SHORT).show()
                        },
                    )
                }

                SettingsGroup(
                    header = stringResource(R.string.kuro_community_hub_header),
                    footer = stringResource(R.string.kuro_community_hub_footer),
                ) {
                    SettingsRow(
                        icon = Icons.Rounded.Groups,
                        title = stringResource(R.string.kuro_community_hub_title),
                        subtitle = stringResource(R.string.kuro_community_hub_sub),
                        value = stringResource(R.string.kuro_coming_soon),
                        enabled = false,
                    )
                }

                if (showPasteDialog) {
                    TextInputAlert(
                        title = stringResource(R.string.kuro_community_paste_json),
                        subtitle = stringResource(R.string.kuro_community_paste_json_sub),
                        value = pasteJson,
                        onValueChange = {
                            pasteJson = it
                            pasteError = null
                        },
                        placeholder = stringResource(R.string.kuro_community_paste_placeholder),
                        error = pasteError,
                        confirmLabel = stringResource(R.string.kuro_apply),
                        confirmEnabled = pasteJson.isNotBlank(),
                        onConfirm = {
                            CommunityThemeManager.parseTheme(pasteJson).onSuccess { parsed ->
                                CommunityThemeManager.applyTheme(parsed)
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.kuro_theme_applied, parsed.name),
                                    Toast.LENGTH_SHORT,
                                ).show()
                                showPasteDialog = false
                                onChosen()
                            }.onFailure { err ->
                                pasteError = err.message ?: invalidJsonText
                            }
                        },
                        onDismiss = { showPasteDialog = false },
                    )
                }
            }

            SettingsChoiceKind.KURO_THEME -> {
                val selected by AppSettings.kuroTheme.collectAsStateWithLifecycle()
                val themeMode by AppSettings.themeMode.collectAsStateWithLifecycle()
                val customPrimaryArgb by AppSettings.customPrimaryColor.collectAsStateWithLifecycle()
                val customSecondaryArgb by AppSettings.customSecondaryColor.collectAsStateWithLifecycle()
                val customSingleColor by AppSettings.customSingleColor.collectAsStateWithLifecycle()
                val customPrimary = Color(customPrimaryArgb)
                val customSecondary = Color(if (customSingleColor) customPrimaryArgb else customSecondaryArgb)
                val isDark = when (themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
                val groups = remember {
                    KuroTheme.entries.groupBy { it.group }
                }
                groups.forEach { (groupName, themes) ->
                    SettingsGroup(header = groupName) {
                        themes.forEachIndexed { index, item ->
                            if (index > 0) RowDivider()
                            val (p, s) = kuroThemePalette(
                                theme = item,
                                darkTheme = isDark,
                                customPrimary = customPrimary,
                                customSecondary = customSecondary,
                            )
                            val active = item == selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        AppSettings.setKuroTheme(item)
                                        if (item != KuroTheme.CUSTOM) {
                                            onChosen()
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(p, s)))
                                        .border(
                                            width = if (active) 2.dp else 0.75.dp,
                                            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                            shape = CircleShape,
                                        ),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (item == KuroTheme.CUSTOM) {
                                        Text(
                                            text = "Elige tus propios colores primario y secundario",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                if (active) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = stringResource(R.string.selected),
                                        tint = p,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                if (selected == KuroTheme.CUSTOM) {
                    CustomThemeColorEditor(
                        primaryColor = customPrimary,
                        secondaryColor = customSecondary,
                        singleColor = customSingleColor,
                        onSingleColorChange = AppSettings::setCustomSingleColor,
                        onPrimaryChange = { AppSettings.setCustomPrimaryColor(it.toArgb().toLong() and 0xFFFFFFFFL) },
                        onSecondaryChange = { AppSettings.setCustomSecondaryColor(it.toArgb().toLong() and 0xFFFFFFFFL) },
                    )
                }
            }

            SettingsChoiceKind.APP_BAR_STYLE -> {
                val selected by AppSettings.appBarStyle.collectAsStateWithLifecycle()
                val selectedSize by AppSettings.appBarSize.collectAsStateWithLifecycle()
                val selectedCorner by AppSettings.appBarCornerStyle.collectAsStateWithLifecycle()
                val selectedLabelMode by AppSettings.appBarLabelMode.collectAsStateWithLifecycle()
                SettingsGroup(header = "Diseños Kuro") {
                    AppBarStyle.entries.forEachIndexed { index, style ->
                        if (index > 0) RowDivider()
                        val active = style == selected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    AppSettings.setAppBarStyle(style)
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            AppBarStyleMiniPreview(style = style, active = active)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = style.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (active) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = stringResource(R.string.selected),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
                SettingsGroup(header = "Ajuste manual de barra") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Tamaño y altura",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SegmentedControl(
                            options = AppBarSize.entries.map { it.label },
                            selectedIndex = selectedSize.ordinal,
                            onSelect = { AppSettings.setAppBarSize(AppBarSize.entries[it]) },
                        )
                        Text(
                            text = "Esquinas y forma",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SegmentedControl(
                            options = AppBarCornerStyle.entries.map { it.label },
                            selectedIndex = selectedCorner.ordinal,
                            onSelect = { AppSettings.setAppBarCornerStyle(AppBarCornerStyle.entries[it]) },
                        )
                        Text(
                            text = "Etiquetas de texto",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SegmentedControl(
                            options = AppBarLabelMode.entries.map { it.label },
                            selectedIndex = selectedLabelMode.ordinal,
                            onSelect = { AppSettings.setAppBarLabelMode(AppBarLabelMode.entries[it]) },
                        )
                    }
                }
            }

            SettingsChoiceKind.PLAYER_SEEK_BAR_STYLE -> {
                val selected by AppSettings.playerSeekBarStyle.collectAsStateWithLifecycle()
                PlayerMiniPreviewCard()
                Spacer(Modifier.height(14.dp))
                ChoiceGroup(
                    options = PlayerSeekBarStyle.entries,
                    selected = selected,
                    label = { it.label },
                    detail = { it.description },
                    footer = "Se aplica en la barra de progreso del reproductor expandido.",
                ) { style ->
                    AppSettings.setPlayerSeekBarStyle(style)
                }
            }

            SettingsChoiceKind.PLAYER_CONTROLS_STYLE -> {
                val selected by AppSettings.playerControlsStyle.collectAsStateWithLifecycle()
                PlayerMiniPreviewCard()
                Spacer(Modifier.height(14.dp))
                ChoiceGroup(
                    options = PlayerControlsStyle.entries,
                    selected = selected,
                    label = { it.label },
                    detail = { it.description },
                    footer = "Personaliza el estilo de los botones Play/Pausa, Anterior y Siguiente.",
                ) { style ->
                    AppSettings.setPlayerControlsStyle(style)
                }
            }

            SettingsChoiceKind.PLAYER_THEME -> {
                val selected by AppSettings.playerTheme.collectAsStateWithLifecycle()
                PlayerMiniPreviewCard()
                Spacer(Modifier.height(14.dp))
                ChoiceGroup(
                    options = PlayerTheme.entries,
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { it.description() },
                    footer = stringResource(R.string.kuro_player_theme_footer),
                ) { theme ->
                    AppSettings.setPlayerTheme(theme)
                }
            }

            SettingsChoiceKind.PLAYER_COVER_STYLE -> {
                val selected by AppSettings.playerCoverStyle.collectAsStateWithLifecycle()
                PlayerMiniPreviewCard()
                Spacer(Modifier.height(14.dp))
                ChoiceGroup(
                    options = PlayerCoverStyle.entries,
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { it.localizedDescription() },
                    footer = stringResource(R.string.kuro_player_cover_style_footer),
                ) { style ->
                    AppSettings.setPlayerCoverStyle(style)
                }
            }

            SettingsChoiceKind.PLAYER_QUICK_ACTION -> {
                val selected by AppSettings.playerQuickAction.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = PlayerQuickAction.entries,
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { it.localizedDescription() },
                    footer = stringResource(R.string.kuro_player_quick_action_footer),
                ) { action ->
                    AppSettings.setPlayerQuickAction(action)
                    onChosen()
                }
            }

            SettingsChoiceKind.SONG_MENU_STYLE -> {
                val selected by AppSettings.songMenuStyle.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = SongMenuStyle.entries,
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { it.localizedDescription() },
                    footer = stringResource(R.string.kuro_song_menu_style_footer),
                ) { style ->
                    AppSettings.setSongMenuStyle(style)
                    onChosen()
                }
            }

            SettingsChoiceKind.HOME_STYLE -> {
                val selected by AppSettings.homeHeaderStyle.collectAsStateWithLifecycle()
                ChoiceGroup(
                    options = HomeHeaderStyle.entries,
                    selected = selected,
                    label = { it.localizedLabel() },
                    detail = { it.localizedDescription() },
                    footer = stringResource(R.string.kuro_home_style_footer),
                ) { style ->
                    AppSettings.setHomeHeaderStyle(style)
                    onChosen()
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun PlayerMiniPreviewCard() {
    val playerTheme by AppSettings.playerTheme.collectAsStateWithLifecycle()
    val coverStyle by AppSettings.playerCoverStyle.collectAsStateWithLifecycle()
    val coverRadiusDp by AppSettings.coverCornerRadiusDp.collectAsStateWithLifecycle()
    val seekBarStyle by AppSettings.playerSeekBarStyle.collectAsStateWithLifecycle()
    val controlsStyle by AppSettings.playerControlsStyle.collectAsStateWithLifecycle()
    val primary = MaterialTheme.colorScheme.primary

    val bgBrush = when (playerTheme) {
        PlayerTheme.OLED -> Brush.verticalGradient(listOf(Color.Black, Color.Black))
        PlayerTheme.DARK_GRADIENT -> Brush.verticalGradient(
            listOf(Color(0xFF1A1826), Color(0xFF0A0A0E), Color.Black),
        )
        PlayerTheme.SIMPLE -> Brush.verticalGradient(
            listOf(primary.copy(alpha = 0.25f), Color(0xFF121216)),
        )
        PlayerTheme.LEGACY -> Brush.linearGradient(
            listOf(primary.copy(alpha = 0.45f), Color(0xFF181424), Color(0xFF0D0D12)),
        )
        PlayerTheme.DEFAULT -> Brush.linearGradient(
            listOf(primary.copy(alpha = 0.35f), primary.copy(alpha = 0.14f), Color(0xFF111116)),
        )
    }

    val coverShape = when (coverStyle) {
        PlayerCoverStyle.VINYL -> CircleShape
        PlayerCoverStyle.EDGE_TO_EDGE -> RoundedCornerShape(4.dp)
        PlayerCoverStyle.CLASSIC -> RoundedCornerShape(coverRadiusDp.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bgBrush)
            .border(0.75.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(if (coverStyle == PlayerCoverStyle.EDGE_TO_EDGE) 72.dp else 64.dp)
                .clip(coverShape)
                .background(
                    Brush.linearGradient(listOf(primary.copy(alpha = 0.85f), primary.copy(alpha = 0.35f))),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SfIcons.MusicNote,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
        // Seekbar preview matching the actual ThinSlider geometry
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .height(18.dp),
        ) {
            val fraction = 0.58f
            val filled = size.width * fraction
            val inactive = Color.White.copy(alpha = 0.22f)
            when (seekBarStyle) {
                PlayerSeekBarStyle.WAVE -> {
                    val barCount = 24
                    val step = size.width / barCount
                    val barWidth = (step * 0.54f).coerceAtLeast(1.8.dp.toPx())
                    for (i in 0 until barCount) {
                        val amp = 0.30f + 0.70f * kotlin.math.abs(kotlin.math.sin((i * 0.95f + 0.3f).toDouble())).toFloat()
                        val barH = (size.height * amp).coerceAtLeast(2.5.dp.toPx())
                        val x = i * step + (step - barWidth) / 2f
                        val y = (size.height - barH) / 2f
                        val isPlayed = (x + barWidth / 2f) <= filled
                        drawRoundRect(
                            color = if (isPlayed) primary else inactive,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(barWidth / 2f),
                        )
                    }
                }
                PlayerSeekBarStyle.GLOW -> {
                    val trackH = 3.5.dp.toPx()
                    val trackTop = (size.height - trackH) / 2f
                    val radius = CornerRadius(trackH / 2f)
                    drawRoundRect(color = inactive, topLeft = Offset(0f, trackTop), size = Size(size.width, trackH), cornerRadius = radius)
                    val outerGlowH = trackH * 3.0f
                    val innerGlowH = trackH * 1.8f
                    drawRoundRect(color = primary.copy(alpha = 0.24f), topLeft = Offset(0f, (size.height - outerGlowH) / 2f), size = Size(filled, outerGlowH), cornerRadius = CornerRadius(outerGlowH / 2f))
                    drawRoundRect(color = primary.copy(alpha = 0.45f), topLeft = Offset(0f, (size.height - innerGlowH) / 2f), size = Size(filled, innerGlowH), cornerRadius = CornerRadius(innerGlowH / 2f))
                    drawRoundRect(brush = Brush.horizontalGradient(listOf(primary, Color.White)), topLeft = Offset(0f, trackTop), size = Size(filled, trackH), cornerRadius = radius)
                    drawCircle(color = primary.copy(alpha = 0.55f), radius = 6.dp.toPx(), center = Offset(filled, size.height / 2f))
                    drawCircle(color = Color.White, radius = 3.dp.toPx(), center = Offset(filled, size.height / 2f))
                }
                PlayerSeekBarStyle.YOUTUBE_DOT -> {
                    val trackH = 2.8.dp.toPx()
                    val trackTop = (size.height - trackH) / 2f
                    val radius = CornerRadius(trackH / 2f)
                    drawRoundRect(color = inactive, topLeft = Offset(0f, trackTop), size = Size(size.width, trackH), cornerRadius = radius)
                    drawRoundRect(color = primary, topLeft = Offset(0f, trackTop), size = Size(filled, trackH), cornerRadius = radius)
                    drawCircle(color = primary, radius = 4.8.dp.toPx(), center = Offset(filled, size.height / 2f))
                    drawCircle(color = Color.White, radius = 2.3.dp.toPx(), center = Offset(filled, size.height / 2f))
                }
                PlayerSeekBarStyle.SPOTIFY_PILL -> {
                    val trackH = 8.5.dp.toPx()
                    val trackTop = (size.height - trackH) / 2f
                    val radius = CornerRadius(trackH / 2f)
                    drawRoundRect(color = inactive, topLeft = Offset(0f, trackTop), size = Size(size.width, trackH), cornerRadius = radius)
                    drawRoundRect(color = primary, topLeft = Offset(0f, trackTop), size = Size(filled, trackH), cornerRadius = radius)
                    val capW = 2.5.dp.toPx()
                    val capH = trackH * 0.55f
                    drawRoundRect(color = Color.White.copy(alpha = 0.9f), topLeft = Offset(filled - capW * 1.8f, (size.height - capH) / 2f), size = Size(capW, capH), cornerRadius = CornerRadius(capW / 2f))
                }
                PlayerSeekBarStyle.THIN -> {
                    val trackH = 1.6.dp.toPx()
                    val trackTop = (size.height - trackH) / 2f
                    val radius = CornerRadius(trackH / 2f)
                    drawRoundRect(color = inactive, topLeft = Offset(0f, trackTop), size = Size(size.width, trackH), cornerRadius = radius)
                    drawRoundRect(color = primary, topLeft = Offset(0f, trackTop), size = Size(filled, trackH), cornerRadius = radius)
                }
                PlayerSeekBarStyle.CLASSIC -> {
                    val trackH = 4.8.dp.toPx()
                    val trackTop = (size.height - trackH) / 2f
                    val radius = CornerRadius(trackH / 2f)
                    drawRoundRect(color = inactive, topLeft = Offset(0f, trackTop), size = Size(size.width, trackH), cornerRadius = radius)
                    drawRoundRect(color = primary, topLeft = Offset(0f, trackTop), size = Size(filled, trackH), cornerRadius = radius)
                }
            }
        }
        // Transport preview
        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
            val playBg = when (controlsStyle) {
                PlayerControlsStyle.SPOTIFY_CIRCLE -> Color.White
                PlayerControlsStyle.PILL_ACCENT -> primary
                PlayerControlsStyle.CIRCLE_GLASS -> Color.White.copy(alpha = 0.16f)
                PlayerControlsStyle.SQUIRCLE_PRO -> Color.White.copy(alpha = 0.14f)
                PlayerControlsStyle.CLASSIC -> Color.Transparent
            }
            val playTint = if (controlsStyle == PlayerControlsStyle.SPOTIFY_CIRCLE || controlsStyle == PlayerControlsStyle.PILL_ACCENT) {
                Color.Black
            } else {
                Color.White
            }
            val playShape = if (controlsStyle == PlayerControlsStyle.SQUIRCLE_PRO) RoundedCornerShape(10.dp) else CircleShape
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(playShape)
                    .background(playBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, null, tint = playTint, modifier = Modifier.size(24.dp))
            }
            Icon(Icons.Rounded.SkipNext, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
        }
    }
}

/**
 * A card of options, one of them ticked: the body of every choice page. A
 * label and a dimmer line under it per option; [enabled] greys out the ones
 * this device can't take.
 */
@Composable
internal fun <T> ChoiceGroup(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    footer: String?,
    detail: (@Composable (T) -> String)? = null,
    enabled: (T) -> Boolean = { true },
    /** Set where the card is one of several on its page rather than the whole of it. */
    header: String? = null,
    onSelect: (T) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    // Every page it is the body of leads with its large heading — see
    // [SettingsPageTitle], whose own bottom padding is all the room it needs.
    SettingsGroup(header = header, footer = footer, topSpacing = 0.dp) {
        options.forEachIndexed { index, option ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = ROW_INSET),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
            val available = enabled(option)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = available) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(option)
                    }
                    .alpha(if (available) 1f else 0.45f)
                    .background(
                        if (option == selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                        else Color.Transparent,
                    )
                    .heightIn(min = 52.dp)
                    .padding(horizontal = ROW_INSET, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = label(option),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (option == selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    detail?.let {
                        Text(
                            text = it(option),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (option == selected) {
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            SfIcons.Check,
                            contentDescription = stringResource(R.string.selected),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomThemeColorEditor(
    primaryColor: Color,
    secondaryColor: Color,
    singleColor: Boolean,
    onSingleColorChange: (Boolean) -> Unit,
    onPrimaryChange: (Color) -> Unit,
    onSecondaryChange: (Color) -> Unit,
) {
    var editingPrimary by remember { mutableStateOf(true) }
    val effectiveEditingPrimary = if (singleColor) true else editingPrimary
    val activeColor = if (effectiveEditingPrimary) primaryColor else secondaryColor
    val hsv = remember(activeColor) {
        FloatArray(3).apply {
            android.graphics.Color.colorToHSV(activeColor.toArgb(), this)
        }
    }
    var hue by remember(effectiveEditingPrimary, activeColor) { mutableStateOf(hsv[0]) }
    var sat by remember(effectiveEditingPrimary, activeColor) { mutableStateOf(hsv[1]) }
    var value by remember(effectiveEditingPrimary, activeColor) { mutableStateOf(hsv[2].coerceAtLeast(0.25f)) }

    val applyHsv: (Float, Float, Float) -> Unit = { h, s, v ->
        val color = Color(android.graphics.Color.HSVToColor(floatArrayOf(h, s, v)))
        if (effectiveEditingPrimary) onPrimaryChange(color) else onSecondaryChange(color)
    }

    val swatchCategories = remember {
        listOf(
            "Pasteles" to listOf(
                Color(0xFFD8B4FE),
                Color(0xFFE9D5FF),
                Color(0xFFFBCFE8),
                Color(0xFFFCA5A5),
                Color(0xFFFED7AA),
                Color(0xFFFEF08A),
                Color(0xFFA7F3D0),
                Color(0xFFBAE6FD),
            ),
            "Eléctricos & Neón" to listOf(
                Color(0xFFA855F7),
                Color(0xFFFF2A85),
                Color(0xFFFF1744),
                Color(0xFFFF5E1A),
                Color(0xFFEAB308),
                Color(0xFF00FF87),
                Color(0xFF00F0FF),
                Color(0xFF3B82F6),
            ),
            "Kuro & Clásicos" to listOf(
                Color(0xFF7C3AED),
                Color(0xFF6366F1),
                Color(0xFF2563EB),
                Color(0xFF10B981),
                Color(0xFFF472B6),
                Color(0xFFF4F4F5),
            ),
        )
    }

    SettingsGroup(header = "Personaliza tus colores") {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SegmentedControl(
                options = listOf("1 Color", "2 Colores"),
                selectedIndex = if (singleColor) 0 else 1,
                onSelect = { onSingleColorChange(it == 0) },
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (singleColor) {
                            Brush.horizontalGradient(listOf(primaryColor, primaryColor))
                        } else {
                            Brush.horizontalGradient(listOf(primaryColor, secondaryColor))
                        },
                    )
                    .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Vista previa KuroMusic",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (primaryColor.luminance() > 0.55f) Color.Black else Color.White,
                )
            }

            if (!singleColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    listOf(
                        true to ("Primario / Aurora" to primaryColor),
                        false to ("Secundario" to secondaryColor),
                    ).forEach { (isPrim, labelAndColor) ->
                        val (label, chipColor) = labelAndColor
                        val selectedSlot = editingPrimary == isPrim
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selectedSlot) chipColor.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                )
                                .border(
                                    width = if (selectedSlot) 1.5.dp else 0.75.dp,
                                    color = if (selectedSlot) chipColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { editingPrimary = isPrim }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(chipColor),
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selectedSlot) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            swatchCategories.forEach { (categoryName, swatches) ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        swatches.forEach { swatch ->
                            val isCurrent = swatch.toArgb() == activeColor.toArgb()
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (isCurrent) 2.5.dp else 0.75.dp,
                                        color = if (isCurrent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                        shape = CircleShape,
                                    )
                                    .clickable {
                                        if (effectiveEditingPrimary) onPrimaryChange(swatch) else onSecondaryChange(swatch)
                                    },
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Matiz (${hue.toInt()}°)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = hue,
                    onValueChange = {
                        hue = it
                        applyHsv(it, sat, value)
                    },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = activeColor,
                        activeTrackColor = activeColor,
                    ),
                )
                Text(
                    text = "Saturación (${(sat * 100).toInt()}%)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = sat,
                    onValueChange = {
                        sat = it
                        applyHsv(hue, it, value)
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = activeColor,
                        activeTrackColor = activeColor,
                    ),
                )
                Text(
                    text = "Brillo (${(value * 100).toInt()}%)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = value,
                    onValueChange = {
                        value = it
                        applyHsv(hue, sat, it)
                    },
                    valueRange = 0.25f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = activeColor,
                        activeTrackColor = activeColor,
                    ),
                )
            }
        }
    }
}

@Composable
private fun AppBarStyleMiniPreview(
    style: AppBarStyle,
    active: Boolean,
) {
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val shape = when (style) {
        AppBarStyle.KURO_PILL -> RoundedCornerShape(10.dp)
        AppBarStyle.CLASSIC -> RoundedCornerShape(14.dp)
        AppBarStyle.SPLIT_DOCK -> RoundedCornerShape(14.dp)
        AppBarStyle.FULL_BAR -> RoundedCornerShape(0.dp)
        AppBarStyle.FULL_ROUNDED -> RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
        AppBarStyle.SQUARE_DOCK -> RoundedCornerShape(4.dp)
        AppBarStyle.NEON_GLOW -> RoundedCornerShape(12.dp)
        AppBarStyle.COMPACT -> CircleShape
        AppBarStyle.MODERN_DOCK -> RoundedCornerShape(6.dp)
    }
    Row(
        modifier = Modifier
            .width(68.dp)
            .height(28.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .border(
                width = if (active) 1.5.dp else 0.75.dp,
                color = if (active) primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = shape,
            )
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        when (style) {
            AppBarStyle.KURO_PILL -> {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(primary.copy(alpha = 0.85f)),
                )
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
            }
            AppBarStyle.SPLIT_DOCK -> {
                Row(
                    modifier = Modifier
                        .width(38.dp)
                        .height(16.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(primary))
                    Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(muted))
                    Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(muted))
                }
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.45f)),
                )
            }
            AppBarStyle.FULL_BAR, AppBarStyle.FULL_ROUNDED -> {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(primary.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(primary))
                }
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
            }
            AppBarStyle.SQUARE_DOCK -> {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(primary.copy(alpha = 0.40f))
                        .border(0.75.dp, primary, RoundedCornerShape(3.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(modifier = Modifier.size(5.dp).clip(RoundedCornerShape(1.5.dp)).background(primary))
                }
                Box(modifier = Modifier.size(6.dp).clip(RoundedCornerShape(1.5.dp)).background(muted))
                Box(modifier = Modifier.size(6.dp).clip(RoundedCornerShape(1.5.dp)).background(muted))
            }
            AppBarStyle.NEON_GLOW -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(primary))
                    Spacer(Modifier.height(3.dp))
                    Box(modifier = Modifier.width(12.dp).height(2.dp).background(primary))
                }
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
            }
            AppBarStyle.CLASSIC -> {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(16.dp)
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(primary))
                }
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
            }
            AppBarStyle.COMPACT -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(primary))
                    Spacer(Modifier.height(2.dp))
                    Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(primary))
                }
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
            }
            AppBarStyle.MODERN_DOCK -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.width(12.dp).height(2.dp).background(primary))
                    Spacer(Modifier.height(3.dp))
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(primary))
                }
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(muted))
            }
        }
    }
}


