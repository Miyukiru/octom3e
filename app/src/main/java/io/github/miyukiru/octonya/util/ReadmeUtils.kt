package io.github.miyukiru.octonya.util

/** README 多语言候选：从仓库根目录文件列表里挑出符合 GitHub 常见命名约定的文件。 */
fun isReadmeVariant(name: String): Boolean {
    val n = name.lowercase()
    if (!n.startsWith("readme")) return false
    return n.matches(Regex("""readme([._\-][a-z0-9\-_]+)?\.(md|markdown|txt|rst|adoc)""")) ||
        n == "readme" || n.endsWith(".md")
}

/** 把 README.zh-CN.md / README_en.md / README-ja.md 之类的路径转成可读语言名。 */
fun readmeLanguageLabel(path: String): String {
    val name = path.substringAfterLast('/')
    val core = name.substringBeforeLast('.', name).removePrefix("README").removePrefix("readme")
        .trim('_', '-', '.', ' ')
    if (core.isBlank()) return "默认"
    val key = core.lowercase()
    val known = mapOf(
        "zh" to "简体中文", "zh-cn" to "简体中文", "zh_cn" to "简体中文",
        "zh-hans" to "简体中文", "cn" to "简体中文", "chinese" to "简体中文",
        "zh-tw" to "繁體中文", "zh_tw" to "繁體中文", "zh-hk" to "繁體中文",
        "en" to "English", "en-us" to "English", "en_us" to "English", "english" to "English",
        "ja" to "日本語", "jp" to "日本語", "japanese" to "日本語",
        "ko" to "한국어", "kr" to "한국어", "fr" to "Français", "de" to "Deutsch",
        "es" to "Español", "ru" to "Русский", "pt" to "Português", "pt-br" to "Português (BR)",
        "it" to "Italiano", "tr" to "Türkçe", "vi" to "Tiếng Việt", "id" to "Bahasa Indonesia",
        "ar" to "العربية", "hi" to "हिन्दी", "nl" to "Nederlands", "pl" to "Polski",
        "uk" to "Українська", "th" to "ไทย", "fa" to "فارسی")
    return known[key] ?: core.replace('_', '-').uppercase()
}
