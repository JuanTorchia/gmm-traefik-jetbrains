package net.gmmhub.traefik

import com.intellij.openapi.vfs.VirtualFile

internal object TraefikFiles {
    private const val MAX_DETECTION_BYTES = 2 * 1024 * 1024

    fun isTraefikConfig(file: VirtualFile): Boolean {
        if (file.isDirectory || !file.isInLocalFileSystem || file.length > MAX_DETECTION_BYTES || !TraefikDetection.matchesByName(file.name)) return false
        val text = runCatching {
            file.inputStream.use { input -> String(input.readNBytes(MAX_DETECTION_BYTES), Charsets.UTF_8) }
        }.getOrNull() ?: return false
        return TraefikDetection.isTraefik(file.name, text)
    }
}
