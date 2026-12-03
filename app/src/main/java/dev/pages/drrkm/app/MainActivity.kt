package dev.pages.drrkm.app

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.pages.drrkm.app.data.HubData
import dev.pages.drrkm.app.data.RouteItem
import dev.pages.drrkm.app.data.RouteSection
import dev.pages.drrkm.app.data.RoutesRepository
import dev.pages.drrkm.app.data.ThemeMode
import dev.pages.drrkm.app.data.ThemePreferences
import dev.pages.drrkm.app.data.ThemeState
import dev.pages.drrkm.app.ui.AppearanceSheet
import dev.pages.drrkm.app.ui.QrBottomSheet
import dev.pages.drrkm.app.ui.QrRequest
import dev.pages.drrkm.app.ui.RouteMetadata
import dev.pages.drrkm.app.util.LinkOpener
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AmoledDarkColors = darkColorScheme(
    primary = Color(0xFF22D3EE),
    onPrimary = Color(0xFF002026),
    secondary = Color(0xFF3B82F6),
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0A0D12),
    surfaceContainer = Color(0xFF11161F),
    surfaceContainerHigh = Color(0xFF19202C),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF94A3B8),
    outlineVariant = Color(0xFF1E293B)
)

private val ArchitecturalLightColors = lightColorScheme(
    primary = Color(0xFF0891B2),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF2563EB),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFF8FAFC),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceContainerHigh = Color(0xFFE2E8F0),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569),
    outlineVariant = Color(0xFFE2E8F0)
)

private val SPOTLIGHT_PATHS = setOf("/web", "/gh")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeState by remember { mutableStateOf(ThemePreferences.load(this)) }
            val systemDark = isSystemInDarkTheme()
            val isDark = when (themeState.mode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }

            LaunchedEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            DrRkmApp(
                themeState = themeState,
                isDark = isDark,
                onThemeChange = { updated ->
                    themeState = updated
                    ThemePreferences.save(this, updated)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DrRkmApp(
    themeState: ThemeState,
    isDark: Boolean,
    onThemeChange: (ThemeState) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val colorScheme = if (themeState.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (isDark) {
            val dynamicDark = dynamicDarkColorScheme(context)
            if (themeState.useAmoledBlack) {
                dynamicDark.copy(background = Color.Black, surface = Color.Black)
            } else {
                dynamicDark
            }
        } else {
            dynamicLightColorScheme(context)
        }
    } else {
        if (isDark) {
            if (themeState.useAmoledBlack) {
                AmoledDarkColors
            } else {
                AmoledDarkColors.copy(background = Color(0xFF0B0F17), surface = Color(0xFF0B0F17))
            }
        } else {
            ArchitecturalLightColors
        }
    }

    val emeraldAccent = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val violetAccent = if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)

    var hubData by remember { mutableStateOf<HubData?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isOfflineError by remember { mutableStateOf(false) }
    var routerQuery by remember { mutableStateOf("") }
    var selectedSection by remember { mutableStateOf<String?>(null) }
    var activeQrRequest by remember { mutableStateOf<QrRequest?>(null) }
    var showAppearanceSheet by remember { mutableStateOf(false) }

    fun showToast(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    fun syncRoutes(userInitiated: Boolean) {
        scope.launch {
            isRefreshing = true
            val result = RoutesRepository.fetchLive(context)
            result.onSuccess { live ->
                hubData = live
                isOfflineError = false
                if (userInitiated) showToast("Synced ${live.count} live links")
            }.onFailure {
                isOfflineError = true
                if (userInitiated) {
                    showToast(
                        if (hubData != null) "Offline \u2014 showing cached links"
                        else "Could not reach drrkm.pages.dev"
                    )
                }
            }
            isRefreshing = false
        }
    }

    LaunchedEffect(Unit) {
        val cached = RoutesRepository.loadCached(context)
        if (cached != null) {
            hubData = cached
        }
        syncRoutes(userInitiated = false)
    }

    val baseUrl = hubData?.baseUrl ?: RoutesRepository.BASE_URL
    val cleanQuery = routerQuery.trim().trimStart('/')
    val isSearching = cleanQuery.isNotBlank()

    val allItems = remember(hubData) {
        hubData?.sections?.flatMap { it.items }.orEmpty()
    }
    val webSpotlight = remember(allItems) {
        allItems.firstOrNull { it.paths.any { p -> p.equals("/web", true) } }
    }
    val ghSpotlight = remember(allItems) {
        allItems.firstOrNull { it.paths.any { p -> p.equals("/gh", true) } }
    }

    val filteredSections = remember(hubData, cleanQuery, selectedSection) {
        val source = hubData?.sections.orEmpty()
        source.mapNotNull { section ->
            if (!isSearching && selectedSection != null && section.title != selectedSection) {
                return@mapNotNull null
            }
            val visibleItems = section.items.filter { item ->
                val isSpotlight = item.paths.any { it.lowercase() in SPOTLIGHT_PATHS }
                if (!isSearching && isSpotlight) return@filter false

                if (!isSearching) {
                    true
                } else {
                    val q = cleanQuery.lowercase()
                    val visual = RouteMetadata.visualFor(item)
                    item.paths.any { it.lowercase().contains(q) } ||
                        visual.title.lowercase().contains(q) ||
                        item.target.lowercase().contains(q) ||
                        section.title.lowercase().contains(q)
                }
            }
            if (visibleItems.isEmpty()) null else RouteSection(section.title, visibleItems)
        }
    }

    fun launchRouterSlug() {
        val slug = cleanQuery.trim('/')
        if (slug.isEmpty()) return
        focusManager.clearFocus()
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        LinkOpener.openUrl(context, "$baseUrl/$slug", isDark = isDark, preferBrowser = true)
    }

    fun openRouteItem(item: RouteItem) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (item.isStaticPage) {
            LinkOpener.openUrl(context, "$baseUrl${item.primaryPath}", isDark = isDark, preferBrowser = true)
        } else {
            LinkOpener.openUrl(context, item.target, isDark = isDark, preferBrowser = false)
        }
    }

    fun copyShortLink(path: String) {
        val normalized = if (path.startsWith("/")) path else "/$path"
        val url = "$baseUrl$normalized"
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        LinkOpener.copyToClipboard(context, "DR.RKM Link", url)
        showToast("Copied $url")
    }

    fun copyRawUrl(url: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        LinkOpener.copyToClipboard(context, "DR.RKM Link", url)
        showToast("Copied $url")
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive()
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { syncRoutes(userInitiated = true) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Header
                    item(key = "header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "DR.RKM",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    val dotColor = when {
                                        hubData == null -> MaterialTheme.colorScheme.outlineVariant
                                        isOfflineError || hubData?.isFromCache == true -> Color(0xFFF59E0B)
                                        else -> emeraldAccent
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                }
                                Text(
                                    text = "Geek x Dr. \u00B7 @rishabhkrm",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilledTonalIconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        activeQrRequest = QrRequest(
                                            title = "DR.RKM Link Hub",
                                            paths = listOf("")
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCode2,
                                        contentDescription = "Hub QR code"
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { syncRoutes(userInitiated = true) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Refresh links"
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { showAppearanceSheet = true }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = "Appearance settings"
                                    )
                                }
                            }
                        }
                    }

                    // 2. Command / Router Bar (drrkm.pages.dev/...)
                    item(key = "router_bar") {
                        RouterCommandBar(
                            query = routerQuery,
                            onQueryChange = { routerQuery = it },
                            onGo = { launchRouterSlug() },
                            onClear = { routerQuery = "" }
                        )
                    }

                    // Direct Go + QR Banner when typing a custom or unlisted KV slug
                    if (isSearching) {
                        item(key = "direct_jump") {
                            val cleanSlug = cleanQuery.trim('/')
                            Surface(
                                onClick = { launchRouterSlug() },
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Open /$cleanSlug directly",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Works for public & unlisted quick links",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            focusManager.clearFocus()
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            activeQrRequest = QrRequest(
                                                title = "Quick Link",
                                                paths = listOf("/$cleanSlug")
                                            )
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.QrCode2,
                                            contentDescription = "QR for /$cleanSlug",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Go",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // 3. Offline empty state (first launch with zero cache)
                    if (hubData == null && isOfflineError) {
                        item(key = "offline_empty") {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "No cached links yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Connect once to sync drrkm.pages.dev/routes.json for instant offline access.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(onClick = { syncRoutes(userInitiated = true) }) {
                                        Text("Retry Sync")
                                    }
                                }
                            }
                        }
                    }

                    // 4. Pinned Spotlight Bento Row (/web & /gh)
                    if (!isSearching && (webSpotlight != null || ghSpotlight != null)) {
                        item(key = "spotlight_row") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                webSpotlight?.let { item ->
                                    SpotlightCard(
                                        title = "Website",
                                        alias = "/web",
                                        subtitle = "Portfolio & Profile",
                                        icon = Icons.Rounded.Language,
                                        accent = emeraldAccent,
                                        modifier = Modifier.weight(1f),
                                        onOpen = { openRouteItem(item) },
                                        onCopy = { copyShortLink("/web") },
                                        onQr = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            activeQrRequest = QrRequest("Personal Website", item.paths)
                                        }
                                    )
                                }
                                ghSpotlight?.let { item ->
                                    SpotlightCard(
                                        title = "GitHub",
                                        alias = "/gh",
                                        subtitle = "@rishabhkrmahato",
                                        icon = Icons.Rounded.Code,
                                        accent = violetAccent,
                                        modifier = Modifier.weight(1f),
                                        onOpen = { openRouteItem(item) },
                                        onCopy = { copyShortLink("/gh") },
                                        onQr = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            activeQrRequest = QrRequest("GitHub Profile", item.paths)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 5. Category Filter Chips
                    val allSections = hubData?.sections.orEmpty()
                    if (!isSearching && allSections.isNotEmpty()) {
                        item(key = "section_chips") {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedSection == null,
                                        onClick = { selectedSection = null },
                                        label = { Text("All (${hubData?.count ?: 0})") },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                                items(allSections, key = { it.title }) { sec ->
                                    val shortLabel = sec.title.substringBefore(" &")
                                    FilterChip(
                                        selected = selectedSection == sec.title,
                                        onClick = {
                                            selectedSection = if (selectedSection == sec.title) null else sec.title
                                        },
                                        label = { Text(shortLabel) },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // 6. Categorized Route Cards & Wildcard Launchers
                    filteredSections.forEach { section ->
                        item(key = "sec_header_${section.title}") {
                            Text(
                                text = section.title.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp, start = 4.dp, bottom = 2.dp)
                            )
                        }

                        items(
                            items = section.items,
                            key = { "${section.title}_${it.primaryPath}" }
                        ) { routeItem ->
                            if (routeItem.dynamic) {
                                WildcardLauncherCard(
                                    item = routeItem,
                                    baseUrl = baseUrl,
                                    onOpen = { fullUrl ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        LinkOpener.openUrl(context, fullUrl, isDark = isDark)
                                    },
                                    onCopy = { shortPath -> copyShortLink(shortPath) },
                                    onQr = { label, shortPath ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        activeQrRequest = QrRequest(label, listOf(shortPath))
                                    },
                                    modifier = Modifier.animateItem()
                                )
                            } else {
                                ExpressiveRouteCard(
                                    item = routeItem,
                                    baseUrl = baseUrl,
                                    onOpen = { openRouteItem(routeItem) },
                                    onCopy = { copyShortLink(routeItem.primaryPath) },
                                    onQr = { title ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        activeQrRequest = QrRequest(title, routeItem.paths)
                                    },
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }

                    // 7. Subtle Footer with Source Link
                    item(key = "footer") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp, bottom = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            val syncText = hubData?.let { data ->
                                val time = SimpleDateFormat("HH:mm", Locale.getDefault())
                                    .format(Date(data.lastUpdatedMillis))
                                val mode = if (isOfflineError || data.isFromCache) "cached" else "synced"
                                "${data.count} routes \u00B7 $mode $time"
                            } ?: "Connecting..."

                            Text(
                                text = "DR.RKM v${BuildConfig.VERSION_NAME} \u00B7 $syncText",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        LinkOpener.openUrl(
                                            context,
                                            "$baseUrl/gh/my-links",
                                            isDark = isDark
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "source",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = "Open source",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Offline QR Bottom Sheet
        activeQrRequest?.let { req ->
            QrBottomSheet(
                request = req,
                baseUrl = baseUrl,
                onDismiss = { activeQrRequest = null },
                onCopyUrl = { url -> copyRawUrl(url) },
                onMessage = { msg -> showToast(msg) }
            )
        }

        // Appearance Settings Bottom Sheet
        if (showAppearanceSheet) {
            AppearanceSheet(
                state = themeState,
                onUpdate = onThemeChange,
                onDismiss = { showAppearanceSheet = false }
            )
        }
    }
}

@Composable
private fun RouterCommandBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onGo: () -> Unit,
    onClear: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "drrkm.pages.dev/",
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "search or slug...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { onGo() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            AnimatedVisibility(visible = query.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClear, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Surface(
                        onClick = onGo,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Go",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotlightCard(
    title: String,
    alias: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onQr: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "spotlightScale"
    )

    Surface(
        onClick = onOpen,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(28.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
            .height(152.dp)
            .scale(scale)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onQr,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = "QR for $alias",
                            tint = accent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy $alias",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$alias \u00B7 $subtitle",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ExpressiveRouteCard(
    item: RouteItem,
    baseUrl: String,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onQr: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = remember(item) { RouteMetadata.visualFor(item) }
    val subtitle = remember(item, baseUrl) { RouteMetadata.cleanSubtitle(item, baseUrl) }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardScale"
    )

    Surface(
        onClick = onOpen,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = visual.title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = visual.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    item.paths.forEach { alias ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = alias,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilledTonalIconButton(
                    onClick = { onQr(visual.title) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "QR for ${item.primaryPath}",
                        modifier = Modifier.size(18.dp)
                    )
                }
                FilledTonalIconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy ${item.primaryPath}",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WildcardLauncherCard(
    item: RouteItem,
    baseUrl: String,
    onOpen: (String) -> Unit,
    onCopy: (String) -> Unit,
    onQr: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = remember(item) { RouteMetadata.visualFor(item) }
    var input by remember { mutableStateOf("") }
    val prefix = item.wildcardPrefix

    fun launch() {
        val clean = input.trim().trimStart('/')
        if (clean.isNotEmpty()) {
            onOpen("$baseUrl$prefix$clean")
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = visual.title,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = visual.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.primaryPath,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prefix,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (input.isEmpty()) {
                                Text(
                                    text = visual.placeholder,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                )
                            }
                            BasicTextField(
                                value = input,
                                onValueChange = { input = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(onGo = { launch() }),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                FilledTonalIconButton(
                    onClick = {
                        val clean = input.trim().trimStart('/')
                        if (clean.isNotEmpty()) onQr("${visual.title} ($clean)", "$prefix$clean")
                    },
                    enabled = input.isNotBlank(),
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "QR for wildcard URL",
                        modifier = Modifier.size(18.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = {
                        val clean = input.trim().trimStart('/')
                        if (clean.isNotEmpty()) onCopy("$prefix$clean")
                    },
                    enabled = input.isNotBlank(),
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy wildcard URL",
                        modifier = Modifier.size(16.dp)
                    )
                }

                Surface(
                    onClick = { launch() },
                    enabled = input.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (input.isNotBlank()) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(
                        modifier = Modifier.size(38.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open wildcard URL",
                            tint = if (input.isNotBlank()) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}