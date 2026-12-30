package io.github.miyukiru.octonya.ui

import io.github.miyukiru.octonya.ui.components.M3EIconGlyph

/**
 * 文件树里的矢量图标按扩展名区分：字体、Markdown、纯文本、图片、音视频、数据文件等。
 * 全部走真矢量图标（material-icons-extended），不再用字符/文字图标。
 */
fun glyphForPath(path: String, isDir: Boolean): M3EIconGlyph {
    if (isDir) return M3EIconGlyph.FOLDER
    val name = path.substringAfterLast('/')
    val ext = name.substringAfterLast('.', "").lowercase()
    return when (ext) {
        // 字体文件
        "ttf", "otf", "ttc", "woff", "woff2", "eot", "fon", "pfb" -> M3EIconGlyph.FONT_FILE
        // Markdown
        "md", "markdown", "mdown", "mkd", "mdx", "rst", "adoc", "asciidoc" -> M3EIconGlyph.MARKDOWN_FILE
        // 纯文本 / 文档
        "txt", "log", "cfg", "conf", "ini", "env", "properties", "toml", "yml", "yaml",
        "csv", "tsv", "json", "xml", "gradle", "kts", "sh", "bat", "ps1", "gitignore",
        "gitattributes", "editorconfig", "license", "nfo" -> M3EIconGlyph.TEXT_FILE
        // 代码
        "kt", "java", "py", "js", "ts", "tsx", "jsx", "go", "rs", "c", "h", "cpp", "hpp",
        "cs", "swift", "rb", "php", "dart", "lua", "sql", "html", "css", "scss", "vue",
        "svelte", "groovy", "scala", "m", "mm", "r", "pl", "ex", "exs", "erl", "hs",
        "vb", "asm", "s", "proto", "graphql", "cmake", "make", "mk" -> M3EIconGlyph.CODE
        // 图片
        "png", "jpg", "jpeg", "gif", "webp", "bmp", "svg", "ico", "avif", "heic", "tiff" -> M3EIconGlyph.IMAGE
        // 文档 / PDF
        "pdf" -> M3EIconGlyph.PDF_FILE
        "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "pages" -> M3EIconGlyph.DESCRIPTION
        // 音视频
        "mp3", "wav", "flac", "aac", "ogg", "m4a", "wma", "opus", "mid", "midi" -> M3EIconGlyph.AUDIO_FILE
        "mp4", "mkv", "avi", "mov", "webm", "flv", "wmv", "m4v", "3gp" -> M3EIconGlyph.VIDEO_FILE
        // 压缩包 / 二进制 / 数据
        "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "apk", "aar", "jar", "so", "dll",
        "exe", "bin", "dat", "db", "sqlite", "class", "dex", "pdb", "wasm" -> M3EIconGlyph.ARCHIVE
        "patch", "diff" -> M3EIconGlyph.CALL_MERGE
        else -> if (name.startsWith(".") || name.equals("license", true) ||
            name.equals("makefile", true)) M3EIconGlyph.TEXT_FILE else M3EIconGlyph.DATA_FILE
    }
}
