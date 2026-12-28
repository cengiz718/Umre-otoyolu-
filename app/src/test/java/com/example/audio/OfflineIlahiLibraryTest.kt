package com.example.audio

import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineIlahiLibraryTest {
    @Test
    fun sanitizesFileNamesAndRemovesExtension() {
        assertEquals("Mekke İlahi", OfflineIlahiLibrary.sanitizeDisplayName("Mekke İlahi.mp3"))
    }

    @Test
    fun replacesFilesystemUnsafeCharacters() {
        assertEquals("dua____", OfflineIlahiLibrary.sanitizeDisplayName("dua:/?*.mp3"))
    }

    @Test
    fun providesFallbackForBlankNames() {
        assertEquals("İsimsiz İlahi", OfflineIlahiLibrary.sanitizeDisplayName("   .mp3"))
    }
}
