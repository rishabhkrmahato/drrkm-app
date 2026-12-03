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

data class RouteVisual(
    val title: String,
    val icon: ImageVector,
    val placeholder: String = "name"
)

object RouteMetadata {

    fun visualFor(item: RouteItem): RouteVisual {
        val p = item.primaryPath.lowercase()
        return when {
            p == "/web" -> RouteVisual("Personal Website", Icons.Rounded.Language)
            p == "/gh" -> RouteVisual("GitHub Profile", Icons.Rounded.Code)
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
            p == "/gh/*" -> RouteVisual("GitHub Repo Launcher", Icons.Rounded.FolderCopy, "repo-name")
            p == "/io/*" -> RouteVisual("GitHub Pages Launcher", Icons.Rounded.Web, "project-name")
            else -> {
                val cleaned = item.primaryPath.trim('/').replace("/", " \u00B7 ")
                    .replaceFirstChar { it.uppercase() }
                RouteVisual(cleaned.ifBlank { "Link" }, Icons.Rounded.Link)
            }
        }
    }

    fun cleanSubtitle(item: RouteItem, baseUrl: String): String {
        if (item.isStaticPage) {
            return "${baseUrl.removePrefix("https://")}${item.primaryPath}"
        }
        val uri = runCatching { Uri.parse(item.target) }.getOrNull()
        val host = uri?.host?.removePrefix("www.") ?: return item.target
        val path = uri.encodedPath.orEmpty().trimEnd('/')
        return if (path.isBlank() || path == "/") host else "$host$path"
    }
}