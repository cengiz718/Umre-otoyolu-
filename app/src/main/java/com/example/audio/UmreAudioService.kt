package com.example.audio

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import com.example.data.IlahiTrack
import com.example.data.LiveRadioStation
import com.example.data.QuranReciter
import com.example.data.SpiritualAudioCatalog
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Media3 MediaLibraryService providing background playback, lock-screen media controls,
 * Bluetooth AVRCP steering-wheel controls, live HLS/MP3 radio playback,
 * offline downloaded Quran playback, and Android Auto USB/Wireless browse tree.
 */
@OptIn(UnstableApi::class)
class UmreAudioService : MediaLibraryService() {

    private var mediaLibrarySession: MediaLibrarySession? = null
    private lateinit var player: ExoPlayer
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val libraryCallback = object : MediaLibrarySession.Callback {

        override fun onGetLibraryRoot(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<MediaItem>> {
            val root = MediaItem.Builder()
                .setMediaId(SpiritualAudioCatalog.ROOT_ID)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Arabanla Umre Sesli Kütüphane")
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                        .build()
                )
                .build()
            return Futures.immediateFuture(LibraryResult.ofItem(root, params))
        }

        override fun onGetChildren(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            parentId: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
            val artworkUri = appArtworkUri(this@UmreAudioService)
            val children = when (parentId) {
                SpiritualAudioCatalog.ROOT_ID -> listOf(
                    folderItem(
                        SpiritualAudioCatalog.QURAN_ROOT_ID,
                        "Kur'an-ı Kerim Tilaveti",
                        "Yolculuk sureleri & çevrimdışı kayıtlar",
                        artworkUri
                    ),
                    folderItem(
                        SpiritualAudioCatalog.RADIO_ROOT_ID,
                        "Canlı Radyolar (Vav, Diyanet)",
                        "Kur'an, İlahi & Sohbet yayınları",
                        artworkUri
                    ),
                    folderItem(
                        SpiritualAudioCatalog.ILAHI_ROOT_ID,
                        "İlahiler (Çevrimdışı)",
                        "Hicaz, Uşşak & Rast Ney",
                        artworkUri
                    )
                )

                SpiritualAudioCatalog.QURAN_ROOT_ID -> {
                    SpiritualAudioCatalog.quranSurahs.map { surah ->
                        buildQuranMediaItem(
                            this@UmreAudioService,
                            surah.number,
                            QuranReciter.ALAFASY,
                            artworkUri
                        )
                    }
                }

                SpiritualAudioCatalog.RADIO_ROOT_ID -> {
                    SpiritualAudioCatalog.liveRadios.map { station ->
                        buildRadioMediaItem(station, artworkUri)
                    }
                }

                SpiritualAudioCatalog.ILAHI_ROOT_ID -> {
                    IlahiTrack.entries.map { track ->
                        buildIlahiMediaItem(this@UmreAudioService, track, artworkUri)
                    }
                }

                else -> emptyList()
            }
            return Futures.immediateFuture(
                LibraryResult.ofItemList(ImmutableList.copyOf(children), params)
            )
        }

        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>
        ): ListenableFuture<MutableList<MediaItem>> {
            val artworkUri = appArtworkUri(this@UmreAudioService)
            val resolved = mediaItems.map { item ->
                if (item.localConfiguration != null) {
                    item
                } else {
                    resolveByMediaId(this@UmreAudioService, item.mediaId, artworkUri) ?: item
                }
            }.toMutableList()
            return Futures.immediateFuture(resolved)
        }
    }

    override fun onCreate() {
        super.onCreate()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build().apply {
                repeatMode = Player.REPEAT_MODE_ALL
            }

        mediaLibrarySession = MediaLibrarySession.Builder(this, player, libraryCallback)
            .build()

        serviceScope.launch {
            IlahiTrack.entries.forEach { track ->
                IlahiWavGenerator.getOrCreateWavFile(this@UmreAudioService, track)
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        return mediaLibrarySession
    }

    override fun onDestroy() {
        serviceScope.cancel()
        mediaLibrarySession?.run {
            player.release()
            release()
            mediaLibrarySession = null
        }
        super.onDestroy()
    }

    companion object {
        fun appArtworkUri(context: Context): Uri = Uri.Builder()
            .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(context.packageName)
            .appendPath("drawable")
            .appendPath("img_hero_journey")
            .build()

        private fun folderItem(id: String, title: String, subtitle: String, artworkUri: Uri): MediaItem =
            MediaItem.Builder()
                .setMediaId(id)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(title)
                        .setSubtitle(subtitle)
                        .setArtworkUri(artworkUri)
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_PLAYLISTS)
                        .build()
                )
                .build()

        fun buildQuranMediaItem(
            context: Context,
            surahNumber: Int,
            reciter: QuranReciter,
            artworkUri: Uri
        ): MediaItem {
            val surah = SpiritualAudioCatalog.findSurah(surahNumber)
                ?: SpiritualAudioCatalog.quranSurahs.first()
            val isOffline = OfflineAudioDownloader.isSurahDownloaded(context, reciter, surah.number)
            val uri = if (isOffline) {
                Uri.fromFile(OfflineAudioDownloader.localSurahFile(context, reciter, surah.number))
            } else {
                Uri.parse(reciter.surahUrl(surah.number))
            }
            return MediaItem.Builder()
                .setMediaId(surah.mediaId(reciter))
                .setUri(uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("${surah.number}. ${surah.turkishName} Suresi")
                        .setArtist(if (isOffline) "${reciter.displayName} • Çevrimdışı" else reciter.displayName)
                        .setAlbumTitle("Kur'an-ı Kerim Tilaveti")
                        .setSubtitle("${surah.ayahCount} ayet • ${surah.note}")
                        .setArtworkUri(artworkUri)
                        .setIsBrowsable(false)
                        .setIsPlayable(true)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                        .build()
                )
                .build()
        }

        fun buildRadioMediaItem(
            station: LiveRadioStation,
            artworkUri: Uri,
            useFallback: Boolean = false
        ): MediaItem {
            val chosenUrl = if (useFallback && !station.fallbackUrl.isNullOrBlank()) {
                station.fallbackUrl
            } else {
                station.streamUrl
            }
            val builder = MediaItem.Builder()
                .setMediaId(station.id)
                .setUri(chosenUrl)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(station.name)
                        .setArtist("Canlı Yayın • ${station.category}")
                        .setAlbumTitle("İslami Radyolar")
                        .setSubtitle(station.description)
                        .setArtworkUri(artworkUri)
                        .setIsBrowsable(false)
                        .setIsPlayable(true)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_RADIO_STATION)
                        .build()
                )
            if (station.isHls || chosenUrl.endsWith(".m3u8", ignoreCase = true)) {
                builder.setMimeType(MimeTypes.APPLICATION_M3U8)
            }
            return builder.build()
        }

        fun buildIlahiMediaItem(context: Context, track: IlahiTrack, artworkUri: Uri): MediaItem {
            val wavFile = IlahiWavGenerator.getOrCreateWavFile(context, track)
            return MediaItem.Builder()
                .setMediaId("ilahi_${track.name.lowercase()}")
                .setUri(Uri.fromFile(wavFile))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setArtist("Arabanla Umre Ney")
                        .setAlbumTitle("Çevrimdışı İlahiler")
                        .setSubtitle(track.subtitle)
                        .setArtworkUri(artworkUri)
                        .setIsBrowsable(false)
                        .setIsPlayable(true)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                        .build()
                )
                .build()
        }

        private fun resolveByMediaId(context: Context, mediaId: String, artworkUri: Uri): MediaItem? {
            if (mediaId.startsWith("quran_")) {
                val parts = mediaId.split("_")
                val reciterId = parts.getOrNull(1)
                val number = parts.getOrNull(2)?.toIntOrNull() ?: return null
                val reciter = QuranReciter.entries.firstOrNull { it.id == reciterId } ?: QuranReciter.ALAFASY
                return buildQuranMediaItem(context, number, reciter, artworkUri)
            }
            if (mediaId.startsWith("radio_")) {
                val station = SpiritualAudioCatalog.findRadio(mediaId) ?: return null
                return buildRadioMediaItem(station, artworkUri)
            }
            if (mediaId.startsWith("ilahi_")) {
                val track = SpiritualAudioCatalog.findIlahi(mediaId) ?: return null
                return buildIlahiMediaItem(context, track, artworkUri)
            }
            return null
        }
    }
}
