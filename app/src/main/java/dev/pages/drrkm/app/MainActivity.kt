package dev.pages.drrkm.app

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import dev.pages.drrkm.app.ui.CompactRouteCard
import dev.pages.drrkm.app.ui.HeroRouteCard
import dev.pages.drrkm.app.ui.HeroSpec
import dev.pages.drrkm.app.ui.PreviewBottomSheet
import dev.pages.drrkm.app.ui.PreviewInfo
import dev.pages.drrkm.app.ui.QrBottomSheet
import dev.pages.drrkm.app.ui.QrRequest
import dev.pages.drrkm.app.ui.RouteMetadata
import dev.pages.drrkm.app.ui.StarProjectCard
import dev.pages.drrkm.app.ui.StarProjectSpec
import dev.pages.drrkm.app.ui.railBloom
import dev.pages.drrkm.app.util.LinkOpener
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val UiV11DarkColors = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF04101C),
    secondary = Color(0xFFA78BFA),
    background = Color(0xFF090B10),
    surface = Color(0xFF090B10),
    surfaceContainerLow = Color(0xFF11151E),
    surfaceContainer = Color(0xFF171C28),
    surfaceContainerHigh = Color(0xFF1E2536),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF94A3B8),
    outlineVariant = Color(0x14FFFFFF)
)

private val UiV11LightColors = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    secondary = Color(0xFF7C3AED),
    background = Color(0xFFF6F7F9),
    surface = Color(0xFFF6F7F9),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFEEF1F5),
    surfaceContainerHigh = Color(0xFFE5EAF1),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569),
    outlineVariant = Color(0x170F172A)
)

private data class DynamicRule(
    val path: String,
    val prefix: String,
    val target: String,
    val placeholder: String
)

private data class CategoryChipSpec(
    val id: String,
    val label: String
)

private data class ResolvedHero(
    val spec: HeroSpec,
    val item: RouteItem,
    val sectionTitle: String
)

private data class ResolvedProject(
    val spec: StarProjectSpec,
    val targetUrl: String,
    val paths: List<String>,
    val isStaticPage: Boolean,
    val sectionTitle: String
)

private data class IndexedRoute(
    val item: RouteItem,
    val sectionTitle: String
)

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
    val listState = rememberLazyListState()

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
                UiV11DarkColors.copy(background = Color.Black, surface = Color.Black)
            } else {
                UiV11DarkColors
            }
        } else {
            UiV11LightColors
        }
    }

    val emeraldAccent = if (isDark) Color(0xFF34D399) else Color(0xFF059669)

    var hubData by remember { mutableStateOf<HubData?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isOfflineError by remember { mutableStateOf(false) }
    var routerQuery by remember { mutableStateOf("") }
    var activePrefix by remember { mutableStateOf("") }
    var activeCategory by remember { mutableStateOf("all") }
    var activeQrRequest by remember { mutableStateOf<QrRequest?>(null) }
    var activePreviewInfo by remember { mutableStateOf<PreviewInfo?>(null) }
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

    val dynamicRules = remember(hubData) {
        val out = mutableListOf<DynamicRule>()
        hubData?.sections.orEmpty().forEach { section ->
            section.items.filter { it.dynamic }.forEach { item ->
                item.paths.forEach { rawPath ->
                    val rawPrefix = rawPath.replace(Regex("\\*.*$"), "")
                    val trimmed = rawPrefix.trim('/')
                    val prefix = if (trimmed.isEmpty()) "/" else "/$trimmed/"
                    out.add(
                        DynamicRule(
                            path = rawPath,
                            prefix = prefix,
                            target = item.target,
                            placeholder = RouteMetadata.wildcardPlaceholder(prefix)
                        )
                    )
                }
            }
        }
        out
    }

    val staticItemsByPath = remember(hubData) {
        val map = linkedMapOf<String, IndexedRoute>()
        hubData?.sections.orEmpty().forEach { section ->
            section.items.filter { !it.dynamic }.forEach { item ->
                item.paths.forEach { path ->
                    map[path.lowercase()] = IndexedRoute(item = item, sectionTitle = section.title)
                }
            }
        }
        map
    }

    val staticRoutePaths = remember(staticItemsByPath) { staticItemsByPath.keys }

    val effectivePrefix = if (hubData == null || dynamicRules.any { it.prefix == activePrefix }) {
        activePrefix
    } else {
        ""
    }
    val activeRule = remember(dynamicRules, effectivePrefix) {
        if (effectivePrefix.isEmpty()) null
        else dynamicRules.firstOrNull { it.prefix == effectivePrefix }
    }

    val cleanSegment = remember(routerQuery, effectivePrefix) {
        val normalized = RouteMetadata.normalizeRoute(routerQuery)
        if (effectivePrefix.isNotEmpty()) {
            val prefixNoSlash = effectivePrefix.removePrefix("/").lowercase()
            if (normalized.lowercase().startsWith(prefixNoSlash)) {
                normalized.substring(prefixNoSlash.length)
            } else {
                normalized
            }
        } else {
            normalized
        }
    }

    val cleanRootQuery = if (effectivePrefix.isEmpty()) cleanSegment else ""
    val isSearchingRoot = cleanRootQuery.isNotEmpty()

    val categoryChips = remember(hubData) {
        buildList {
            add(CategoryChipSpec("all", "All"))
            add(CategoryChipSpec("projects", "Star Projects"))
            hubData?.sections.orEmpty().forEach { sec ->
                val visible = sec.items.filter { item ->
                    !item.dynamic && item.paths.none { p -> p.lowercase() in RouteMetadata.FEATURED_PATHS }
                }
                if (visible.isNotEmpty()) {
                    add(
                        CategoryChipSpec(
                            id = "section:${sec.title}",
                            label = RouteMetadata.SECTION_CHIP_LABELS[sec.title] ?: sec.title
                        )
                    )
                }
            }
        }
    }

    val effectiveCategory = if (categoryChips.any { it.id == activeCategory }) {
        activeCategory
    } else {
        "all"
    }

    val isOverview = cleanRootQuery.isEmpty() && effectiveCategory == "all"

    BackHandler(
        enabled = routerQuery.isNotEmpty() || effectivePrefix.isNotEmpty() || effectiveCategory != "all"
    ) {
        when {
            routerQuery.isNotEmpty() -> routerQuery = ""
            effectivePrefix.isNotEmpty() -> activePrefix = ""
            else -> activeCategory = "all"
        }
    }

    val allHeroes = remember(staticItemsByPath) {
        RouteMetadata.HERO_SPECS.mapNotNull { spec ->
            staticItemsByPath[spec.path.lowercase()]?.let { indexed ->
                ResolvedHero(spec = spec, item = indexed.item, sectionTitle = indexed.sectionTitle)
            }
        }
    }

    val visibleHeroes = remember(allHeroes, cleanRootQuery) {
        val q = cleanRootQuery.lowercase()
        if (q.isEmpty()) {
            allHeroes
        } else {
            allHeroes.filter { hero ->
                hero.item.paths.any { it.lowercase().contains(q) } ||
                    hero.item.target.lowercase().contains(q) ||
                    hero.spec.title.lowercase().contains(q) ||
                    hero.spec.kicker.lowercase().contains(q) ||
                    hero.spec.tagline.lowercase().contains(q)
            }
        }
    }

    val allProjects = remember(staticItemsByPath) {
        RouteMetadata.STAR_PROJECTS.map { spec ->
            val live = staticItemsByPath[spec.path.lowercase()]
            ResolvedProject(
                spec = spec,
                targetUrl = live?.item?.target?.takeIf { it.isNotBlank() } ?: spec.defaultTarget,
                paths = live?.item?.paths ?: listOf(spec.path),
                isStaticPage = live?.item?.isStaticPage ?: false,
                sectionTitle = live?.sectionTitle ?: "Projects & Web Tools"
            )
        }
    }

    val visibleProjects = remember(allProjects, cleanRootQuery, effectiveCategory) {
        val q = cleanRootQuery.lowercase()
        if (q.isEmpty() && effectiveCategory != "all" && effectiveCategory != "projects") {
            emptyList()
        } else if (q.isEmpty()) {
            allProjects
        } else {
            allProjects.filter { project ->
                project.spec.path.lowercase().contains(q) ||
                    project.targetUrl.lowercase().contains(q) ||
                    project.spec.title.lowercase().contains(q) ||
                    project.spec.badge.lowercase().contains(q) ||
                    project.spec.tagline.lowercase().contains(q) ||
                    "star projects".contains(q)
            }
        }
    }

    val visibleSections = remember(hubData, cleanRootQuery, effectiveCategory) {
        val q = cleanRootQuery.lowercase()
        hubData?.sections.orEmpty().mapNotNull { section ->
            if (q.isEmpty() && effectiveCategory != "all" && effectiveCategory != "section:${section.title}") {
                return@mapNotNull null
            }
            val baseVisible = section.items.filter { item ->
                !item.dynamic && item.paths.none { p -> p.lowercase() in RouteMetadata.FEATURED_PATHS }
            }
            if (baseVisible.isEmpty()) return@mapNotNull null

            val matched = if (q.isEmpty()) {
                baseVisible
            } else {
                baseVisible.filter { item ->
                    val visual = RouteMetadata.visualFor(item)
                    item.paths.any { it.lowercase().contains(q) } ||
                        item.target.lowercase().contains(q) ||
                        visual.title.lowercase().contains(q) ||
                        section.title.lowercase().contains(q)
                }
            }
            if (matched.isEmpty()) null else RouteSection(section.title, matched)
        }
    }

    fun openRouteItem(item: RouteItem, aliasOverride: String? = null) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (item.isStaticPage) {
            val path = aliasOverride ?: item.primaryPath
            LinkOpener.openUrl(context, "$baseUrl$path", isDark = isDark, preferBrowser = true)
        } else {
            LinkOpener.openUrl(context, item.target, isDark = isDark, preferBrowser = false)
        }
    }

    fun copyShortSilent(path: String) {
        val normalized = if (path.startsWith("/")) path else "/$path"
        val url = if (normalized == "/") baseUrl else "$baseUrl$normalized"
        LinkOpener.copyToClipboard(context, "DR.RKM Link", url)
    }

    fun openCommandTarget() {
        val rule = activeRule
        if (rule != null) {
            if (cleanSegment.isEmpty()) {
                showToast("Type a path after ${rule.prefix}")
                return
            }
            focusManager.clearFocus()
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val resolved = RouteMetadata.resolveDynamicDestination(rule.target, cleanSegment)
            val destination = resolved.ifBlank { "$baseUrl${rule.prefix}$cleanSegment" }
            LinkOpener.openUrl(context, destination, isDark = isDark, preferBrowser = false)
            return
        }

        if (cleanSegment.isEmpty()) return
        focusManager.clearFocus()
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        val fullPath = "/$cleanSegment"
        val exactStatic = staticItemsByPath[fullPath.lowercase()]
        if (exactStatic != null) {
            openRouteItem(exactStatic.item, aliasOverride = fullPath)
            return
        }

        val autoRule = dynamicRules.firstOrNull { fullPath.lowercase().startsWith(it.prefix.lowercase()) }
        if (autoRule != null) {
            val seg = fullPath.substring(autoRule.prefix.length).trimStart('/')
            val resolved = RouteMetadata.resolveDynamicDestination(autoRule.target, seg)
            LinkOpener.openUrl(context, resolved, isDark = isDark, preferBrowser = false)
            return
        }

        LinkOpener.openUrl(context, "$baseUrl$fullPath", isDark = isDark, preferBrowser = true)
    }

    fun previewCommandTarget() {
        val rule = activeRule
        if (rule != null) {
            if (cleanSegment.isEmpty()) {
                showToast("Type a path after ${rule.prefix}")
                return
            }
            focusManager.clearFocus()
            val fullPath = "${rule.prefix}$cleanSegment"
            val resolved = RouteMetadata.resolveDynamicDestination(rule.target, cleanSegment)
            activePreviewInfo = RouteMetadata.previewFor(
                paths = listOf(fullPath),
                target = resolved.ifBlank { "$baseUrl$fullPath" },
                section = rule.path,
                isStaticPage = false,
                baseUrl = baseUrl,
                fallbackTitle = fullPath
            )
            return
        }

        if (cleanSegment.isEmpty()) return
        focusManager.clearFocus()
        val fullPath = "/$cleanSegment"
        val exactStatic = staticItemsByPath[fullPath.lowercase()]
        if (exactStatic != null) {
            activePreviewInfo = RouteMetadata.previewFor(
                paths = exactStatic.item.paths,
                target = exactStatic.item.target,
                section = exactStatic.sectionTitle,
                isStaticPage = exactStatic.item.isStaticPage,
                baseUrl = baseUrl
            )
            return
        }

        val autoRule = dynamicRules.firstOrNull { fullPath.lowercase().startsWith(it.prefix.lowercase()) }
        if (autoRule != null) {
            val seg = fullPath.substring(autoRule.prefix.length).trimStart('/')
            val resolved = RouteMetadata.resolveDynamicDestination(autoRule.target, seg)
            activePreviewInfo = RouteMetadata.previewFor(
                paths = listOf(fullPath),
                target = resolved,
                section = autoRule.path,
                isStaticPage = false,
                baseUrl = baseUrl,
                fallbackTitle = fullPath
            )
            return
        }

        activePreviewInfo = RouteMetadata.previewFor(
            paths = listOf(fullPath),
            target = "$baseUrl$fullPath",
            section = "Unlisted Link",
            isStaticPage = false,
            baseUrl = baseUrl,
            fallbackTitle = fullPath
        )
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive()
    ) {
        val primaryGlow = MaterialTheme.colorScheme.primary
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .drawBehind {
                    val glowColor = primaryGlow.copy(alpha = if (isDark) 0.12f else 0.07f)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor, Color.Transparent),
                            center = Offset(size.width / 2f, 0f),
                            radius = (size.width * 0.9f).coerceAtLeast(1f)
                        )
                    )
                }
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val isWide = maxWidth >= 600.dp

                    PullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = { syncRoutes(userInitiated = true) },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .widthIn(max = 920.dp)
                                    .fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // 1. Topbar & Identity Header
                                item(key = "header") {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 2.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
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
                                                Text(
                                                    text = "drrkm.pages.dev",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                                ) {
                                                    val badgeText = hubData?.takeIf { it.count > 0 }
                                                        ?.let { "${it.count} routes" } ?: "URL Router"
                                                    Text(
                                                        text = badgeText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    )
                                                }

                                                FilledTonalIconButton(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        activeQrRequest = QrRequest(
                                                            title = "DR.RKM Link Hub",
                                                            paths = listOf("")
                                                        )
                                                    },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.QrCode2,
                                                        contentDescription = "Hub QR code",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                FilledTonalIconButton(
                                                    onClick = { syncRoutes(userInitiated = true) },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Refresh,
                                                        contentDescription = "Refresh links",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                FilledTonalIconButton(
                                                    onClick = { showAppearanceSheet = true },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Palette,
                                                        contentDescription = "Appearance settings",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = "Dr. Rishabh Kumar Mahato",
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            val identitySub = buildAnnotatedString {
                                                withStyle(
                                                    SpanStyle(
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                ) {
                                                    append("@rishabhkrm")
                                                }
                                                append(" \u00B7 Geek x Dr. \u2014 Personal link hub & URL router.")
                                            }
                                            Text(
                                                text = identitySub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                // 2. Tier 1 — Two Undisputed Heroes (/web & /gh) ABOVE Command Bar
                                if (visibleHeroes.isNotEmpty()) {
                                    item(key = "heroes") {
                                        if (isWide) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .animateItem(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                visibleHeroes.forEach { hero ->
                                                    HeroRouteCard(
                                                        spec = hero.spec,
                                                        item = hero.item,
                                                        isDark = isDark,
                                                        onOpen = { openRouteItem(hero.item) },
                                                        onPreview = {
                                                            activePreviewInfo = RouteMetadata.previewFor(
                                                                paths = hero.item.paths,
                                                                target = hero.item.target,
                                                                section = hero.sectionTitle,
                                                                isStaticPage = hero.item.isStaticPage,
                                                                baseUrl = baseUrl
                                                            )
                                                        },
                                                        onQr = {
                                                            activeQrRequest = QrRequest(hero.spec.title, hero.item.paths)
                                                        },
                                                        onCopy = { copyShortSilent(hero.spec.path) },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                                if (visibleHeroes.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        } else {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .animateItem(),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                visibleHeroes.forEach { hero ->
                                                    HeroRouteCard(
                                                        spec = hero.spec,
                                                        item = hero.item,
                                                        isDark = isDark,
                                                        onOpen = { openRouteItem(hero.item) },
                                                        onPreview = {
                                                            activePreviewInfo = RouteMetadata.previewFor(
                                                                paths = hero.item.paths,
                                                                target = hero.item.target,
                                                                section = hero.sectionTitle,
                                                                isStaticPage = hero.item.isStaticPage,
                                                                baseUrl = baseUrl
                                                            )
                                                        },
                                                        onQr = {
                                                            activeQrRequest = QrRequest(hero.spec.title, hero.item.paths)
                                                        },
                                                        onCopy = { copyShortSilent(hero.spec.path) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // 3. Tier 2 — Unified Command / Router Bar
                                item(key = "router_bar") {
                                    RouterCommandCard(
                                        query = routerQuery,
                                        cleanSegment = cleanSegment,
                                        activePrefix = effectivePrefix,
                                        activeRule = activeRule,
                                        dynamicRules = dynamicRules,
                                        staticRoutePaths = staticRoutePaths,
                                        staticItemsByPath = staticItemsByPath,
                                        isDark = isDark,
                                        onSelectPrefix = { nextPrefix ->
                                            if (nextPrefix.isNotEmpty() && effectivePrefix.isEmpty() && routerQuery.isNotEmpty()) {
                                                val pNoSlash = nextPrefix.removePrefix("/").lowercase()
                                                val norm = RouteMetadata.normalizeRoute(routerQuery)
                                                if (norm.lowercase().startsWith(pNoSlash)) {
                                                    routerQuery = norm.substring(pNoSlash.length)
                                                }
                                            }
                                            activePrefix = nextPrefix
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        onQueryChange = { updated ->
                                            routerQuery = updated
                                            val seg = RouteMetadata.normalizeRoute(updated)
                                            if (effectivePrefix.isEmpty() && seg.isNotEmpty() && activeCategory != "all") {
                                                activeCategory = "all"
                                            }
                                        },
                                        onClear = { routerQuery = "" },
                                        onPreview = { previewCommandTarget() },
                                        onQr = {
                                            val seg = cleanSegment
                                            if (activeRule != null && seg.isEmpty()) {
                                                showToast("Type a path after ${activeRule.prefix}")
                                            } else if (seg.isNotEmpty()) {
                                                focusManager.clearFocus()
                                                val path = (activeRule?.prefix ?: "/") + seg
                                                val exactStatic = staticItemsByPath[path.lowercase()]
                                                activeQrRequest = if (exactStatic != null) {
                                                    QrRequest(
                                                        title = RouteMetadata.visualFor(exactStatic.item).title,
                                                        paths = exactStatic.item.paths
                                                    )
                                                } else {
                                                    QrRequest(title = "Quick Link", paths = listOf(path))
                                                }
                                            }
                                        },
                                        onCopy = {
                                            val seg = cleanSegment
                                            if (activeRule != null && seg.isEmpty()) {
                                                showToast("Type a path after ${activeRule.prefix}")
                                                false
                                            } else if (seg.isNotEmpty()) {
                                                val path = (activeRule?.prefix ?: "/") + seg
                                                copyShortSilent(path)
                                                true
                                            } else {
                                                false
                                            }
                                        },
                                        onOpen = { openCommandTarget() }
                                    )
                                }

                                // 4. Category Filter Chips
                                item(key = "category_chips") {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(vertical = 2.dp)
                                    ) {
                                        items(categoryChips, key = { it.id }) { chip ->
                                            val selected = chip.id == effectiveCategory
                                            FilterChip(
                                                selected = selected,
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    activeCategory = chip.id
                                                    if (effectivePrefix.isEmpty() && routerQuery.isNotEmpty()) {
                                                        routerQuery = ""
                                                    }
                                                },
                                                label = {
                                                    Text(
                                                        text = chip.label,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                },
                                                shape = CircleShape,
                                                colors = FilterChipDefaults.filterChipColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = selected,
                                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                                    selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                                )
                                            )
                                        }
                                    }
                                }

                                // 5. Offline empty state (first launch with zero cache)
                                if (hubData == null && isOfflineError) {
                                    item(key = "offline_empty") {
                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .animateItem()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(22.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CloudOff,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(32.dp)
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

                                // 6. Star Projects Shelf
                                if (visibleProjects.isNotEmpty()) {
                                    item(key = "star_projects") {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .animateItem(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            SectionHeaderRow(
                                                title = "Star Projects",
                                                count = visibleProjects.size
                                            )

                                            AnimatedContent(
                                                targetState = isOverview,
                                                transitionSpec = {
                                                    fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(150))
                                                },
                                                label = "projectsMode"
                                            ) { overviewMode ->
                                                if (overviewMode) {
                                                    val railState = rememberLazyListState()
                                                    LazyRow(
                                                        state = railState,
                                                        flingBehavior = rememberSnapFlingBehavior(
                                                            lazyListState = railState,
                                                            snapPosition = SnapPosition.Start
                                                        ),
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                        contentPadding = PaddingValues(horizontal = 2.dp)
                                                    ) {
                                                        items(visibleProjects, key = { it.spec.path }) { project ->
                                                            StarProjectCard(
                                                                spec = project.spec,
                                                                targetUrl = project.targetUrl,
                                                                isDark = isDark,
                                                                onOpen = {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    LinkOpener.openUrl(
                                                                        context = context,
                                                                        url = project.targetUrl,
                                                                        isDark = isDark,
                                                                        preferBrowser = false
                                                                    )
                                                                },
                                                                onPreview = {
                                                                    activePreviewInfo = RouteMetadata.previewFor(
                                                                        paths = project.paths,
                                                                        target = project.targetUrl,
                                                                        section = project.sectionTitle,
                                                                        isStaticPage = project.isStaticPage,
                                                                        baseUrl = baseUrl,
                                                                        fallbackTitle = project.spec.title,
                                                                        fallbackDesc = project.spec.tagline
                                                                    )
                                                                },
                                                                onQr = {
                                                                    activeQrRequest = QrRequest(project.spec.title, project.paths)
                                                                },
                                                                onCopy = { copyShortSilent(project.spec.path) },
                                                                modifier = Modifier
                                                                    .width(292.dp)
                                                                    .railBloom(railState, project.spec.path)
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    ResponsiveCardsGrid(
                                                        items = visibleProjects,
                                                        isWide = isWide
                                                    ) { project, cardModifier ->
                                                        StarProjectCard(
                                                            spec = project.spec,
                                                            targetUrl = project.targetUrl,
                                                            isDark = isDark,
                                                            onOpen = {
                                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                LinkOpener.openUrl(
                                                                    context = context,
                                                                    url = project.targetUrl,
                                                                    isDark = isDark,
                                                                    preferBrowser = false
                                                                )
                                                            },
                                                            onPreview = {
                                                                activePreviewInfo = RouteMetadata.previewFor(
                                                                    paths = project.paths,
                                                                    target = project.targetUrl,
                                                                    section = project.sectionTitle,
                                                                    isStaticPage = project.isStaticPage,
                                                                    baseUrl = baseUrl,
                                                                    fallbackTitle = project.spec.title,
                                                                    fallbackDesc = project.spec.tagline
                                                                )
                                                            },
                                                            onQr = {
                                                                activeQrRequest = QrRequest(project.spec.title, project.paths)
                                                            },
                                                            onCopy = { copyShortSilent(project.spec.path) },
                                                            modifier = cardModifier
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 7. Directory Sections (Overview Horizontal Rails <-> Filtered/Search Grid)
                                items(
                                    items = visibleSections,
                                    key = { "section_${it.title}" }
                                ) { section ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                            .animateItem(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        SectionHeaderRow(
                                            title = section.title,
                                            count = section.items.size
                                        )

                                        AnimatedContent(
                                            targetState = isOverview,
                                            transitionSpec = {
                                                fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(150))
                                            },
                                            label = "sectionMode_${section.title}"
                                        ) { overviewMode ->
                                            if (overviewMode) {
                                                val railState = rememberLazyListState()
                                                LazyRow(
                                                    state = railState,
                                                    flingBehavior = rememberSnapFlingBehavior(
                                                        lazyListState = railState,
                                                        snapPosition = SnapPosition.Start
                                                    ),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    contentPadding = PaddingValues(horizontal = 2.dp)
                                                ) {
                                                    items(section.items, key = { it.primaryPath }) { routeItem ->
                                                        CompactRouteCard(
                                                            item = routeItem,
                                                            isDark = isDark,
                                                            onOpen = { openRouteItem(routeItem) },
                                                            onOpenAlias = { alt -> openRouteItem(routeItem, aliasOverride = alt) },
                                                            onPreview = {
                                                                activePreviewInfo = RouteMetadata.previewFor(
                                                                    paths = routeItem.paths,
                                                                    target = routeItem.target,
                                                                    section = section.title,
                                                                    isStaticPage = routeItem.isStaticPage,
                                                                    baseUrl = baseUrl
                                                                )
                                                            },
                                                            onQr = {
                                                                val visual = RouteMetadata.visualFor(routeItem)
                                                                activeQrRequest = QrRequest(visual.title, routeItem.paths)
                                                            },
                                                            onCopy = { copyShortSilent(routeItem.primaryPath) },
                                                            modifier = Modifier
                                                                .width(248.dp)
                                                                .railBloom(railState, routeItem.primaryPath)
                                                        )
                                                    }
                                                }
                                            } else {
                                                ResponsiveCardsGrid(
                                                    items = section.items,
                                                    isWide = isWide
                                                ) { routeItem, cardModifier ->
                                                    CompactRouteCard(
                                                        item = routeItem,
                                                        isDark = isDark,
                                                        onOpen = { openRouteItem(routeItem) },
                                                        onOpenAlias = { alt -> openRouteItem(routeItem, aliasOverride = alt) },
                                                        onPreview = {
                                                            activePreviewInfo = RouteMetadata.previewFor(
                                                                paths = routeItem.paths,
                                                                target = routeItem.target,
                                                                section = section.title,
                                                                isStaticPage = routeItem.isStaticPage,
                                                                baseUrl = baseUrl
                                                            )
                                                        },
                                                        onQr = {
                                                            val visual = RouteMetadata.visualFor(routeItem)
                                                            activeQrRequest = QrRequest(visual.title, routeItem.paths)
                                                        },
                                                        onCopy = { copyShortSilent(routeItem.primaryPath) },
                                                        modifier = cardModifier
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // 8. Empty Search State
                                if (isSearchingRoot &&
                                    visibleHeroes.isEmpty() &&
                                    visibleProjects.isEmpty() &&
                                    visibleSections.isEmpty()
                                ) {
                                    item(key = "empty_search") {
                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .animateItem()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(20.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "No public route matches /$cleanRootQuery.",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Tap Open \u2192 above to try drrkm.pages.dev/$cleanRootQuery directly (works for unlisted private links too).",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                // 9. Footer
                                item(key = "footer") {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 14.dp, bottom = 24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                            modifier = Modifier.padding(bottom = 4.dp)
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
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        LinkOpener.openUrl(
                                                            context = context,
                                                            url = "$baseUrl/gh/my-links",
                                                            isDark = isDark
                                                        )
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = "source",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontFamily = FontFamily.Monospace,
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

                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceContainer,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        scope.launch { listState.animateScrollToItem(0) }
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.ArrowUpward,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = "Top",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Destination Preview Bottom Sheet (Option A Live OG)
        activePreviewInfo?.let { info ->
            PreviewBottomSheet(
                info = info,
                isDark = isDark,
                onDismiss = { activePreviewInfo = null },
                onOpen = {
                    val preferBrowser = info.isStaticPage || info.targetUrl == info.shortUrl
                    LinkOpener.openUrl(context, info.targetUrl, isDark = isDark, preferBrowser = preferBrowser)
                },
                onQr = { title, paths ->
                    activeQrRequest = QrRequest(title = title, paths = paths)
                },
                onCopyShort = { shortUrl ->
                    LinkOpener.copyToClipboard(context, "DR.RKM Link", shortUrl)
                }
            )
        }

        // Offline QR Bottom Sheet
        activeQrRequest?.let { req ->
            QrBottomSheet(
                request = req,
                baseUrl = baseUrl,
                onDismiss = { activeQrRequest = null },
                onCopyUrl = { url -> LinkOpener.copyToClipboard(context, "DR.RKM Link", url) },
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
private fun SectionHeaderRow(
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun <T> ResponsiveCardsGrid(
    items: List<T>,
    isWide: Boolean,
    cardContent: @Composable (item: T, modifier: Modifier) -> Unit
) {
    if (isWide) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { entry ->
                        cardContent(entry, Modifier.weight(1f))
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { entry ->
                cardContent(entry, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun RouterCommandCard(
    query: String,
    cleanSegment: String,
    activePrefix: String,
    activeRule: DynamicRule?,
    dynamicRules: List<DynamicRule>,
    staticRoutePaths: Set<String>,
    staticItemsByPath: Map<String, IndexedRoute>,
    isDark: Boolean,
    onSelectPrefix: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onPreview: () -> Unit,
    onQr: () -> Unit,
    onCopy: () -> Boolean,
    onOpen: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }
    val emerald = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    var isFocused by remember { mutableStateOf(false) }
    var copiedCmd by remember(query, activePrefix) { mutableStateOf(false) }

    LaunchedEffect(copiedCmd) {
        if (copiedCmd) {
            delay(1500)
            copiedCmd = false
        }
    }

    val showExtras = activePrefix.isNotEmpty() || cleanSegment.isNotEmpty()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Mode Pills Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 1.dp)
            ) {
                item(key = "mode_root") {
                    ModePill(
                        label = "Root (/)",
                        selected = activePrefix.isEmpty(),
                        onClick = { onSelectPrefix("") }
                    )
                }
                items(dynamicRules, key = { it.prefix }) { rule ->
                    ModePill(
                        label = rule.path,
                        selected = activePrefix == rule.prefix,
                        onClick = { onSelectPrefix(rule.prefix) }
                    )
                }
            }

            // 2. Input Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isFocused) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "drrkm.pages.dev",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = activeRule?.prefix ?: "/",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp, vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = activeRule?.placeholder
                                    ?: "type alias or search (e.g. upi, yt, mail)...",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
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
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = { onOpen() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onFocusChanged { isFocused = it.isFocused }
                        )
                    }

                    AnimatedVisibility(visible = query.isNotEmpty()) {
                        IconButton(
                            onClick = onClear,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // 3. Action Row (i | QR | Copy | Open ->)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(visible = showExtras) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (activeRule != null && cleanSegment.isEmpty()) {
                                        focusRequester.requestFocus()
                                    }
                                    onPreview()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "Preview typed destination",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .height(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (activeRule != null && cleanSegment.isEmpty()) {
                                        focusRequester.requestFocus()
                                    }
                                    onQr()
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "QR",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (copiedCmd) {
                                emerald.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            },
                            border = if (copiedCmd) {
                                BorderStroke(1.dp, emerald.copy(alpha = 0.45f))
                            } else {
                                null
                            },
                            modifier = Modifier
                                .height(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (activeRule != null && cleanSegment.isEmpty()) {
                                        focusRequester.requestFocus()
                                    }
                                    if (onCopy()) {
                                        copiedCmd = true
                                    }
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (copiedCmd) "Copied \u2713" else "Copy",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = if (copiedCmd) emerald else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                FilledTonalButton(
                    onClick = {
                        if (cleanSegment.isEmpty()) {
                            focusRequester.requestFocus()
                        }
                        onOpen()
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(38.dp)
                ) {
                    Text(
                        text = "Open",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // 4. Live Hint Line
            val hintAnnotated = buildCommandHint(
                cleanSegment = cleanSegment,
                activeRule = activeRule,
                dynamicRules = dynamicRules,
                staticRoutePaths = staticRoutePaths,
                staticItemsByPath = staticItemsByPath,
                primaryColor = MaterialTheme.colorScheme.primary,
                mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = hintAnnotated,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}

private fun buildCommandHint(
    cleanSegment: String,
    activeRule: DynamicRule?,
    dynamicRules: List<DynamicRule>,
    staticRoutePaths: Set<String>,
    staticItemsByPath: Map<String, IndexedRoute>,
    primaryColor: Color,
    mutedColor: Color
) = buildAnnotatedString {
    if (activeRule != null) {
        if (cleanSegment.isNotEmpty()) {
            val resolved = RouteMetadata.resolveDynamicDestination(activeRule.target, cleanSegment)
            withStyle(SpanStyle(color = mutedColor)) { append("\u2192 ") }
            withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.SemiBold)) {
                append(RouteMetadata.cleanDisplayTarget(resolved))
            }
            withStyle(SpanStyle(color = mutedColor)) { append(" \u00B7 Go opens ") }
            withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.SemiBold)) {
                append("${activeRule.prefix}$cleanSegment")
            }
        } else {
            withStyle(SpanStyle(color = mutedColor)) { append("\u2192 ") }
            withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.SemiBold)) {
                append(RouteMetadata.cleanDisplayTarget(activeRule.target))
            }
            withStyle(SpanStyle(color = mutedColor)) { append(" \u00B7 type path or Back for Root") }
        }
        return@buildAnnotatedString
    }

    if (cleanSegment.isEmpty()) {
        withStyle(SpanStyle(color = mutedColor)) { append("zero tracking \u00B7 offline QR") }
        return@buildAnnotatedString
    }

    val fullCandidate = "/$cleanSegment"
    val fullLower = fullCandidate.lowercase()
    val exactStatic = staticItemsByPath[fullLower]
    if (exactStatic != null) {
        val targetDisplay = if (exactStatic.item.isStaticPage) {
            "Direct email helper"
        } else {
            RouteMetadata.cleanDisplayTarget(exactStatic.item.target)
        }
        withStyle(SpanStyle(color = mutedColor)) { append("\u2192 ") }
        withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.SemiBold)) {
            append(targetDisplay)
        }
        return@buildAnnotatedString
    }

    val matchedDyn = if (fullLower !in staticRoutePaths) {
        dynamicRules.firstOrNull { fullLower.startsWith(it.prefix.lowercase()) }
    } else {
        null
    }

    if (matchedDyn != null) {
        val seg = fullCandidate.substring(matchedDyn.prefix.length).trimStart('/')
        val resolved = if (seg.isNotEmpty()) {
            RouteMetadata.resolveDynamicDestination(matchedDyn.target, seg)
        } else {
            matchedDyn.target
        }
        withStyle(SpanStyle(color = mutedColor)) { append("\u2192 ") }
        withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.SemiBold)) {
            append(RouteMetadata.cleanDisplayTarget(resolved))
        }
    } else {
        withStyle(SpanStyle(color = mutedColor)) { append("Tap ") }
        withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.SemiBold)) { append("Open \u2192") }
        withStyle(SpanStyle(color = mutedColor)) {
            append(" to jump to /$cleanSegment directly (works for unlisted links)")
        }
    }
}
