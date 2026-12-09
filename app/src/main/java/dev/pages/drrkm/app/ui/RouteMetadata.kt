package dev.pages.drrkm.app.ui

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector
import dev.pages.drrkm.app.data.RouteItem
import dev.pages.drrkm.app.data.RoutesRepository

data class RouteVisual(
    val title: String,
    val icon: ImageVector,
    val placeholder: String = "name"
)

data class HeroSpec(
    val path: String,
    val kicker: String,
    val title: String,
    val tagline: String
)

data class StarProjectSpec(
    val path: String,
    val defaultTarget: String,
    val badge: String,
    val title: String,
    val tagline: String
)

data class PreviewMetaEntry(
    val title: String,
    val desc: String,
    val platform: String,
    val accentColor: Long,
    val imageUrl: String? = null
)

data class PreviewInfo(
    val paths: List<String>,
    val primary: String,
    val shortUrl: String,
    val targetUrl: String,
    val title: String,
    val desc: String,
    val platform: String,
    val accentColor: Long,
    val imageUrl: String?,
    val isStaticPage: Boolean,
    val isCurated: Boolean
)

data class TargetParts(
    val host: String,
    val path: String
)

object RouteMetadata {

    val FEATURED_PATHS: Set<String> = setOf("/web", "/gh", "/slate", "/dereddit", "/mygists")

    val SECTION_CHIP_LABELS: Map<String, String> = mapOf(
        "Identity & Main Hubs" to "Hubs",
        "Socials" to "Socials",
        "Gaming, Media & Reviews" to "Media",
        "Messaging & Contact" to "Contact",
        "Projects & Web Tools" to "Tools",
        "Dynamic Shortcuts" to "Shortcuts"
    )

    val HERO_SPECS: List<HeroSpec> = listOf(
        HeroSpec(
            path = "/web",
            kicker = "Primary Website",
            title = "Personal Website",
            tagline = "Portfolio, bio & UPI hub"
        ),
        HeroSpec(
            path = "/gh",
            kicker = "Code & Projects",
            title = "GitHub Profile",
            tagline = "Open-source tools, scripts & repos"
        )
    )

    val STAR_PROJECTS: List<StarProjectSpec> = listOf(
        StarProjectSpec(
            path = "/slate",
            defaultTarget = "https://rishabhkrmahato.github.io/slate/",
            badge = "App",
            title = "DRRKM Slate",
            tagline = "Local-first multi-pad scratchpad with checklists, images & PWA share"
        ),
        StarProjectSpec(
            path = "/dereddit",
            defaultTarget = "https://rishabhkrmahato.github.io/de-reddit/",
            badge = "Tool",
            title = "de-reddit",
            tagline = "Client-side Reddit export auditor & wipe script generator"
        ),
        StarProjectSpec(
            path = "/mygists",
            defaultTarget = "https://github.com/rishabhkrmahato/my-gists/blob/main/README.md",
            badge = "Guides",
            title = "my-gists",
            tagline = "Curated PowerShell utilities, Windows tweaks & dev guides"
        )
    )

    val PREVIEW_META: Map<String, PreviewMetaEntry> = mapOf(
        "/web" to PreviewMetaEntry(
            title = "Personal Website",
            desc = "Portfolio, bio, projects & UPI hub on GitHub Pages",
            platform = "GitHub Pages",
            accentColor = 0xFF34D399L,
            imageUrl = "https://rishabhkrmahato.github.io/assets/img/og-banner.jpg"
        ),
        "/gh" to PreviewMetaEntry(
            title = "GitHub Profile",
            desc = "Open-source tools, Android apps, scripts & repos",
            platform = "GitHub",
            accentColor = 0xFFA78BFAL
        ),
        "/slate" to PreviewMetaEntry(
            title = "DRRKM Slate",
            desc = "Local-first multi-pad scratchpad with checklists, images & PWA share",
            platform = "Web App",
            accentColor = 0xFF38BDF8L,
            imageUrl = "https://rishabhkrmahato.github.io/slate/og-preview.png"
        ),
        "/dereddit" to PreviewMetaEntry(
            title = "de-reddit",
            desc = "Client-side Reddit export auditor & wipe script generator",
            platform = "Privacy Tool",
            accentColor = 0xFFFB7185L,
            imageUrl = "https://rishabhkrmahato.github.io/de-reddit/og-preview.png"
        ),
        "/mygists" to PreviewMetaEntry(
            title = "my-gists",
            desc = "Curated PowerShell utilities, Windows tweaks & dev guides",
            platform = "GitHub Gists",
            accentColor = 0xFFA78BFAL
        ),
        "/me" to PreviewMetaEntry(
            title = "Gravatar Profile",
            desc = "Unified identity card, avatar & verified links",
            platform = "Gravatar",
            accentColor = 0xFF38BDF8L
        ),
        "/lt" to PreviewMetaEntry(
            title = "Linktree Hub",
            desc = "External Linktree bio directory",
            platform = "Linktree",
            accentColor = 0xFF34D399L
        ),
        "/upi" to PreviewMetaEntry(
            title = "UPI & Payment Page",
            desc = "Scan-ready UPI QR & instant payment handles",
            platform = "UPI / Pay",
            accentColor = 0xFF34D399L,
            imageUrl = "https://rishabhkrmahato.github.io/assets/img/og-banner.jpg"
        ),
        "/yt" to PreviewMetaEntry(
            title = "YouTube Channel",
            desc = "Videos, demos & playlists by @rishabhkrm",
            platform = "YouTube",
            accentColor = 0xFFEF4444L
        ),
        "/ig/pixels" to PreviewMetaEntry(
            title = "Instagram \u00B7 Pixels",
            desc = "Photography, mobile shots & visual frames",
            platform = "Instagram",
            accentColor = 0xFFF472B6L
        ),
        "/ig" to PreviewMetaEntry(
            title = "Instagram",
            desc = "Personal profile @rishabhkrm",
            platform = "Instagram",
            accentColor = 0xFFF472B6L
        ),
        "/x" to PreviewMetaEntry(
            title = "X (Twitter)",
            desc = "Updates, dev notes & threads by @rishabhkrm",
            platform = "X",
            accentColor = 0xFF94A3B8L
        ),
        "/li" to PreviewMetaEntry(
            title = "LinkedIn",
            desc = "Professional profile & background",
            platform = "LinkedIn",
            accentColor = 0xFF38BDF8L
        ),
        "/th" to PreviewMetaEntry(
            title = "Threads",
            desc = "Short updates & posts @rishabhkrm",
            platform = "Threads",
            accentColor = 0xFF94A3B8L
        ),
        "/fb" to PreviewMetaEntry(
            title = "Facebook",
            desc = "Personal profile on Facebook",
            platform = "Facebook",
            accentColor = 0xFF60A5FAL
        ),
        "/pin" to PreviewMetaEntry(
            title = "Pinterest",
            desc = "Saved visual boards & design inspiration",
            platform = "Pinterest",
            accentColor = 0xFFFB7185L
        ),
        "/tw" to PreviewMetaEntry(
            title = "Twitch",
            desc = "Livestreams & channel @rishabhkrm",
            platform = "Twitch",
            accentColor = 0xFFA78BFAL
        ),
        "/stk" to PreviewMetaEntry(
            title = "Stack Overflow",
            desc = "Developer Q&A profile & answers",
            platform = "Stack Overflow",
            accentColor = 0xFFFBBF24L
        ),
        "/gitl" to PreviewMetaEntry(
            title = "GitLab",
            desc = "GitLab repositories & profile",
            platform = "GitLab",
            accentColor = 0xFFFB923CL
        ),
        "/steam" to PreviewMetaEntry(
            title = "Steam Profile",
            desc = "PC gaming library, activity & Steam ID",
            platform = "Steam",
            accentColor = 0xFF60A5FAL
        ),
        "/simkl" to PreviewMetaEntry(
            title = "Simkl Watchlist",
            desc = "Tracked movies, TV series & anime history",
            platform = "Simkl",
            accentColor = 0xFF38BDF8L
        ),
        "/ytm" to PreviewMetaEntry(
            title = "YouTube Music",
            desc = "Music profile & playlists on YouTube Music",
            platform = "YT Music",
            accentColor = 0xFFEF4444L
        ),
        "/gmaps" to PreviewMetaEntry(
            title = "Google Maps",
            desc = "Local Guide reviews, photos & contributions",
            platform = "Google Maps",
            accentColor = 0xFF34D399L
        ),
        "/tg" to PreviewMetaEntry(
            title = "Telegram",
            desc = "Direct chat with @rishabhkrm on Telegram",
            platform = "Telegram",
            accentColor = 0xFF38BDF8L
        ),
        "/dc" to PreviewMetaEntry(
            title = "Discord",
            desc = "Discord user profile & direct contact",
            platform = "Discord",
            accentColor = 0xFF818CF8L
        ),
        "/wa" to PreviewMetaEntry(
            title = "WhatsApp",
            desc = "Direct WhatsApp message link",
            platform = "WhatsApp",
            accentColor = 0xFF34D399L
        ),
        "/mail" to PreviewMetaEntry(
            title = "Direct Email Helper",
            desc = "One-tap mailto launcher & address copy page",
            platform = "Email",
            accentColor = 0xFF38BDF8L
        )
    )

    fun visualFor(item: RouteItem): RouteVisual {
        val p = item.primaryPath.lowercase()
        return when {
            p == "/web" -> RouteVisual("Personal Website", Icons.Rounded.Language)
            p == "/gh" -> RouteVisual("GitHub Profile", Icons.Rounded.Code)
            p == "/slate" -> RouteVisual("DRRKM Slate", Icons.Rounded.EditNote)
            p == "/dereddit" -> RouteVisual("de-reddit", Icons.Rounded.DeleteSweep)
            p == "/mygists" -> RouteVisual("my-gists", Icons.Rounded.Description)
            p == "/me" -> RouteVisual("Gravatar Hub", Icons.Rounded.Badge)
            p == "/lt" -> RouteVisual("Linktree", Icons.Rounded.AccountTree)
            p == "/yt" -> RouteVisual("YouTube", Icons.Rounded.PlayCircle)
            p == "/ig/pixels" -> RouteVisual("Instagram \u00B7 Pixels", Icons.Rounded.PhotoCamera)
            p == "/ig" -> RouteVisual("Instagram", Icons.Rounded.CameraAlt)
            p == "/x" -> RouteVisual("X (Twitter)", Icons.Rounded.Tag)
            p == "/li" -> RouteVisual("LinkedIn", Icons.Rounded.Work)
            p == "/th" -> RouteVisual("Threads", Icons.Rounded.AlternateEmail)
            p == "/fb" -> RouteVisual("Facebook", Icons.Rounded.Groups)
            p == "/pin" -> RouteVisual("Pinterest", Icons.Rounded.PushPin)
            p == "/tw" -> RouteVisual("Twitch", Icons.Rounded.LiveTv)
            p == "/stk" -> RouteVisual("Stack Overflow", Icons.Rounded.Terminal)
            p == "/gitl" -> RouteVisual("GitLab", Icons.Rounded.DataObject)
            p == "/steam" -> RouteVisual("Steam", Icons.Rounded.SportsEsports)
            p == "/simkl" -> RouteVisual("Simkl", Icons.Rounded.Movie)
            p == "/ytm" -> RouteVisual("YouTube Music", Icons.Rounded.MusicNote)
            p == "/gmaps" -> RouteVisual("Google Maps", Icons.Rounded.Map)
            p == "/tg" -> RouteVisual("Telegram", Icons.AutoMirrored.Rounded.Send)
            p == "/dc" -> RouteVisual("Discord", Icons.Rounded.Forum)
            p == "/wa" -> RouteVisual("WhatsApp", Icons.Rounded.Chat)
            p == "/mail" -> RouteVisual("Email & Contact", Icons.Rounded.Mail)
            item.paths.any { it.equals("/upi", true) || it.equals("/pay", true) } ->
                RouteVisual("UPI Payment", Icons.Rounded.CurrencyRupee)
            p == "/gh/*" -> RouteVisual("GitHub Repo Launcher", Icons.Rounded.FolderCopy, "my-links")
            p == "/io/*" -> RouteVisual("GitHub Pages Launcher", Icons.Rounded.Web, "slate")
            else -> {
                val cleaned = item.primaryPath.trim('/').replace("/", " \u00B7 ")
                    .replaceFirstChar { it.uppercase() }
                RouteVisual(cleaned.ifBlank { "Link" }, Icons.Rounded.Link)
            }
        }
    }

    fun previewFor(
        paths: List<String>,
        target: String,
        section: String? = null,
        isStaticPage: Boolean = false,
        baseUrl: String = RoutesRepository.BASE_URL,
        fallbackTitle: String? = null,
        fallbackDesc: String? = null
    ): PreviewInfo {
        val cleanPaths = paths
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { if (it.startsWith("/")) it else "/$it" }
            .ifEmpty { listOf("/") }

        val primary = cleanPaths.first()
        val cleanBase = baseUrl.trimEnd('/')
        val shortUrl = if (primary == "/") cleanBase else "$cleanBase$primary"
        val resolvedTarget = if (isStaticPage || target.isBlank()) shortUrl else target.trim()

        val meta = cleanPaths.firstNotNullOfOrNull { PREVIEW_META[it.lowercase()] }

        val baseHost = cleanBase.removePrefix("https://").removePrefix("http://")
        val hostname = if (isStaticPage) {
            baseHost
        } else {
            runCatching {
                Uri.parse(resolvedTarget).host?.let { stripWww(it) }
            }.getOrNull()?.takeIf { it.isNotBlank() } ?: baseHost
        }

        val defaultDesc = if (!section.isNullOrBlank()) {
            "$section \u00B7 Opens $hostname"
        } else {
            "Opens $hostname"
        }

        return PreviewInfo(
            paths = cleanPaths,
            primary = primary,
            shortUrl = shortUrl,
            targetUrl = resolvedTarget,
            title = meta?.title ?: fallbackTitle ?: primary,
            desc = meta?.desc ?: fallbackDesc ?: defaultDesc,
            platform = meta?.platform ?: hostname,
            accentColor = meta?.accentColor ?: 0xFF38BDF8L,
            imageUrl = meta?.imageUrl,
            isStaticPage = isStaticPage,
            isCurated = meta != null
        )
    }

    fun formatTargetParts(rawUrl: String): TargetParts {
        val raw = rawUrl.trim()
        val uri = runCatching { Uri.parse(raw) }.getOrNull()
        val host = uri?.host?.let { stripWww(it) }?.takeIf { it.isNotBlank() }
        if (host != null) {
            val encodedPath = uri.encodedPath.orEmpty().let { if (it == "/") "" else it }
            val query = uri.encodedQuery?.let { "?$it" }.orEmpty()
            val fragment = uri.encodedFragment?.let { "#$it" }.orEmpty()
            return TargetParts(host = host, path = encodedPath + query + fragment)
        }
        return TargetParts(host = "", path = raw)
    }

    fun cleanDisplayTarget(url: String): String {
        return url.trim()
            .replace(Regex("^https?://(www\\.)?", RegexOption.IGNORE_CASE), "")
            .trimEnd('/')
    }

    fun normalizeRoute(raw: String): String {
        return raw.trim()
            .replace(Regex("^https?://[^/]+", RegexOption.IGNORE_CASE), "")
            .trimStart('/')
    }

    fun wildcardPlaceholder(prefix: String): String {
        val normalized = "/" + prefix.trim('/') + "/"
        return when (normalized.lowercase()) {
            "/gh/" -> "my-links"
            "/io/" -> "slate"
            else -> "path"
        }
    }

    fun resolveDynamicDestination(targetTemplate: String, seg: String): String {
        val cleanSeg = seg.trim().trimStart('/')
        if (targetTemplate.contains(":splat")) {
            return targetTemplate.replace(":splat", cleanSeg)
        }
        if (targetTemplate.contains("*")) {
            return targetTemplate.replace("*", cleanSeg)
        }
        return if (cleanSeg.isNotEmpty()) {
            "${targetTemplate.trimEnd('/')}/$cleanSeg"
        } else {
            targetTemplate
        }
    }

    fun cleanSubtitle(item: RouteItem, baseUrl: String): String {
        if (item.isStaticPage) {
            return "${baseUrl.removePrefix("https://")}${item.primaryPath}"
        }
        val parts = formatTargetParts(item.target)
        return if (parts.host.isNotBlank()) "${parts.host}${parts.path}" else item.target
    }

    private fun stripWww(host: String): String {
        return if (host.startsWith("www.", ignoreCase = true)) host.substring(4) else host
    }
}
