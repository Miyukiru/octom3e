package io.github.miyukiru.octonya.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 真正的矢量图标（ImageVector），不再用子集字体渲染字符。
 * 此前字体只含 34 个字形，新增图标的 codepoint 缺失，导致「开源声明 / 概览 / 导入图片」
 * 等位置显示不出图标。改用 material-icons-extended 后所有枚举都有轮廓，且可随主题 tint。
 */
enum class M3EIconGlyph { 
    HOME, SEARCH, SETTINGS, PERSON, STAR, FOLDER, CODE, CALL_MERGE, ARCHIVE, PUBLIC,
    NOTIFICATIONS, PALETTE, LOGIN, LOGOUT, REFRESH, OPEN_IN_NEW, ARROW_BACK, DARK_MODE,
    LIGHT_MODE, CHECK_CIRCLE, MORE_VERT, FAVORITE, PLAY_ARROW, ACCOUNT_CIRCLE, INFO,
    CLOSE, MENU, BOOKMARKS, HISTORY, LANGUAGE, VISIBILITY, VISIBILITY_OFF, CONTENT_COPY,
    DOWNLOAD, SHARE, UPLOAD, DELETE, ATTACH_FILE, CHECK, ARROW_FORWARD, EDIT, DESCRIPTION,
    IMAGE, TUNE, GRID_VIEW, TERMINAL, EXIT_TO_APP, BOOKMARK, DONE, ADD, LOCK,
    // 文件树按扩展名区分的矢量图标
    FONT_FILE, TEXT_FILE, MARKDOWN_FILE, PDF_FILE, AUDIO_FILE, VIDEO_FILE, DATA_FILE,
    EXPAND_MORE, EXPAND_LESS, FORUM, ADD_COMMENT
}

private fun M3EIconGlyph.vector(): ImageVector = when (this) {
    M3EIconGlyph.HOME -> Icons.Rounded.Home
    M3EIconGlyph.SEARCH -> Icons.Rounded.Search
    M3EIconGlyph.SETTINGS -> Icons.Rounded.Settings
    M3EIconGlyph.PERSON -> Icons.Rounded.Person
    M3EIconGlyph.STAR -> Icons.Rounded.Star
    M3EIconGlyph.FOLDER -> Icons.Rounded.Folder
    M3EIconGlyph.CODE -> Icons.Rounded.Code
    M3EIconGlyph.CALL_MERGE -> Icons.Rounded.CallMerge
    M3EIconGlyph.ARCHIVE -> Icons.Rounded.Archive
    M3EIconGlyph.PUBLIC -> Icons.Rounded.Public
    M3EIconGlyph.NOTIFICATIONS -> Icons.Rounded.Notifications
    M3EIconGlyph.PALETTE -> Icons.Rounded.Palette
    M3EIconGlyph.LOGIN -> Icons.Rounded.Login
    M3EIconGlyph.LOGOUT -> Icons.Rounded.Logout
    M3EIconGlyph.REFRESH -> Icons.Rounded.Refresh
    M3EIconGlyph.OPEN_IN_NEW -> Icons.Rounded.OpenInNew
    M3EIconGlyph.ARROW_BACK -> Icons.Rounded.ArrowBack
    M3EIconGlyph.DARK_MODE -> Icons.Rounded.DarkMode
    M3EIconGlyph.LIGHT_MODE -> Icons.Rounded.LightMode
    M3EIconGlyph.CHECK_CIRCLE -> Icons.Rounded.CheckCircle
    M3EIconGlyph.MORE_VERT -> Icons.Rounded.MoreVert
    M3EIconGlyph.FAVORITE -> Icons.Rounded.Favorite
    M3EIconGlyph.PLAY_ARROW -> Icons.Rounded.PlayArrow
    M3EIconGlyph.ACCOUNT_CIRCLE -> Icons.Rounded.AccountCircle
    M3EIconGlyph.INFO -> Icons.Rounded.Info
    M3EIconGlyph.CLOSE -> Icons.Rounded.Close
    M3EIconGlyph.MENU -> Icons.Rounded.Menu
    M3EIconGlyph.BOOKMARKS -> Icons.Rounded.Bookmarks
    M3EIconGlyph.HISTORY -> Icons.Rounded.History
    M3EIconGlyph.LANGUAGE -> Icons.Rounded.Language
    M3EIconGlyph.VISIBILITY -> Icons.Rounded.Visibility
    M3EIconGlyph.VISIBILITY_OFF -> Icons.Rounded.VisibilityOff
    M3EIconGlyph.CONTENT_COPY -> Icons.Rounded.ContentCopy
    M3EIconGlyph.DOWNLOAD -> Icons.Rounded.ArrowDownward
    M3EIconGlyph.SHARE -> Icons.Rounded.Share
    M3EIconGlyph.UPLOAD -> Icons.Rounded.ArrowUpward
    M3EIconGlyph.DELETE -> Icons.Rounded.Delete
    M3EIconGlyph.ATTACH_FILE -> Icons.Rounded.AttachFile
    M3EIconGlyph.CHECK -> Icons.Rounded.Check
    M3EIconGlyph.ARROW_FORWARD -> Icons.Rounded.ArrowForward
    M3EIconGlyph.EDIT -> Icons.Rounded.Edit
    M3EIconGlyph.DESCRIPTION -> Icons.Rounded.Description
    M3EIconGlyph.IMAGE -> Icons.Rounded.Image
    M3EIconGlyph.TUNE -> Icons.Rounded.Tune
    M3EIconGlyph.GRID_VIEW -> Icons.Rounded.GridView
    M3EIconGlyph.TERMINAL -> Icons.Rounded.Code
    M3EIconGlyph.EXIT_TO_APP -> Icons.Rounded.ExitToApp
    M3EIconGlyph.BOOKMARK -> Icons.Rounded.Bookmark
    M3EIconGlyph.DONE -> Icons.Rounded.Done
    M3EIconGlyph.ADD -> Icons.Rounded.Add
    M3EIconGlyph.LOCK -> Icons.Rounded.Lock
    M3EIconGlyph.FORUM -> Icons.Rounded.Forum
    M3EIconGlyph.ADD_COMMENT -> Icons.Rounded.AddComment
    M3EIconGlyph.FONT_FILE -> Icons.Rounded.FontDownload
    M3EIconGlyph.TEXT_FILE -> Icons.Rounded.Article
    M3EIconGlyph.MARKDOWN_FILE -> Icons.Rounded.Notes
    M3EIconGlyph.PDF_FILE -> Icons.Rounded.PictureAsPdf
    M3EIconGlyph.AUDIO_FILE -> Icons.Rounded.AudioFile
    M3EIconGlyph.VIDEO_FILE -> Icons.Rounded.VideoFile
    M3EIconGlyph.DATA_FILE -> Icons.Rounded.DataObject
    M3EIconGlyph.EXPAND_MORE -> Icons.Rounded.ExpandMore
    M3EIconGlyph.EXPAND_LESS -> Icons.Rounded.ExpandLess
}

enum class M3EIconSize(val dp: Dp) { INLINE(16.dp), LABEL(20.dp), NAV(24.dp), HERO(32.dp) }

@Composable
fun M3EIcon(
    glyph: M3EIconGlyph,
    modifier: Modifier = Modifier,
    size: M3EIconSize = M3EIconSize.NAV,
    active: Boolean = false,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val a by animateFloatAsState(if (active) 1f else 0.82f,
        spring(stiffness = 300f), label = "m3e-icon-active")
    Icon(imageVector = glyph.vector(), contentDescription = null,
        modifier = modifier.size(size.dp).alpha(a), tint = tint)
}
