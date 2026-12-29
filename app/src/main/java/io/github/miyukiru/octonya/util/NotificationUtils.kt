package io.github.miyukiru.octonya.util

import io.github.miyukiru.octonya.data.Notification

/** 把 API 形式的 subject.url 转成可在网页打开的 github.com 链接。 */
fun subjectHtmlUrl(raw: String?, repoFullName: String): String = when {
    raw.isNullOrBlank() -> if (repoFullName.isBlank()) "https://github.com/notifications"
        else "https://github.com/$repoFullName"
    raw.contains("api.github.com/repos") -> raw
        .replace("https://api.github.com/repos", "https://github.com")
        .replace("/pulls/", "/pull/")
    raw.startsWith("https://api.github.com/") ->
        raw.replace("https://api.github.com/", "https://github.com/")
    raw.startsWith("http") -> raw
    else -> "https://github.com/notifications"
}

fun Notification.subjectType(): String = when (subject.type.orEmpty().lowercase()) {
    "issue" -> "Issue"
    "pullrequest" -> "Pull Request"
    "commit" -> "提交"
    "release" -> "Release"
    else -> subject.type.orEmpty().ifBlank { "通知" }
}
