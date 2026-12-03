package com.ruraam.bmorph.apps

import androidx.compose.ui.graphics.ImageBitmap
import com.ruraam.bmorph.core.AppKey

/**
 * Small LRU cache for native launcher icons. The size is bounded in bytes rather than
 * entries because icons can vary with density and badges. It is only a memory cache:
 * clearing it never loses data and icons can always be reloaded from the platform.
 */
class BoundedIconCache(private val maxBytes: Long = DEFAULT_MAX_BYTES) {
    private val entries = LinkedHashMap<AppKey, ImageBitmap>(16, 0.75f, true)
    private var currentBytes = 0L

    @Synchronized
    fun get(key: AppKey): ImageBitmap? = entries[key]

    @Synchronized
    fun put(key: AppKey, icon: ImageBitmap) {
        val bytes = icon.sizeInBytes()
        if (bytes > maxBytes) {
            return
        }
        entries.remove(key)?.let { currentBytes -= it.sizeInBytes() }
        entries[key] = icon
        currentBytes += bytes
        trimToSize()
    }

    @Synchronized
    fun removePackage(packageName: String, userSerial: Long) {
        val iterator = entries.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.key.packageName == packageName && entry.key.userSerial == userSerial) {
                currentBytes -= entry.value.sizeInBytes()
                iterator.remove()
            }
        }
    }

    @Synchronized
    fun clear() {
        entries.clear()
        currentBytes = 0L
    }

    private fun trimToSize() {
        val iterator = entries.entries.iterator()
        while (currentBytes > maxBytes && iterator.hasNext()) {
            currentBytes -= iterator.next().value.sizeInBytes()
            iterator.remove()
        }
    }

    private fun ImageBitmap.sizeInBytes(): Long = width.toLong() * height.toLong() * BYTES_PER_PIXEL

    companion object {
        const val DEFAULT_MAX_BYTES: Long = 8L * 1024L * 1024L
        private const val BYTES_PER_PIXEL = 4L
    }
}
