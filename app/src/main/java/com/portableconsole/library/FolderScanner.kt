package com.portableconsole.library

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.portableconsole.domain.model.ScannedGameEntry

/**
 * Scans a SAF tree URI (picked via ACTION_OPEN_DOCUMENT_TREE) for files whose
 * extension maps to a known platform. Only the top level and one level of
 * subfolders are scanned — deep recursive scanning isn't needed for the
 * common "one folder per platform" layout and keeps this fast on a phone.
 *
 * This does not request any storage permission beyond what SAF's folder
 * picker itself grants (Scoped Storage friendly, per the project's Android
 * constraints).
 */
object FolderScanner {

    fun scan(context: Context, treeUri: Uri): List<ScannedGameEntry> {
        val root = DocumentFile.fromTreeUri(context, treeUri) ?: return emptyList()
        val results = mutableListOf<ScannedGameEntry>()
        scanLevel(root, results, depth = 0)
        return results
    }

    private fun scanLevel(folder: DocumentFile, out: MutableList<ScannedGameEntry>, depth: Int) {
        if (depth > 1) return // top level + one level of subfolders only
        for (child in folder.listFiles()) {
            when {
                child.isDirectory -> scanLevel(child, out, depth + 1)
                child.isFile -> {
                    val name = child.name ?: continue
                    val platform = RomExtensionMapper.platformFor(name) ?: continue
                    out += ScannedGameEntry(
                        title = name.substringBeforeLast('.'),
                        platform = platform,
                        contentUri = child.uri.toString(),
                    )
                }
            }
        }
    }
}
