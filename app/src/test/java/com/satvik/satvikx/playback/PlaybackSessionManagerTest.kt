package com.satvik.satvikx.playback

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.satvik.satvikx.data.local.dao.TrackDao
import com.satvik.satvikx.data.local.entity.TrackEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.lang.reflect.Proxy

/**
 * Unit tests for [PlaybackSessionManager] verifying that playing multiple tracks
 * inside a playlist preserves the exact last played track, queue index, timestamp,
 * and full playlist queue across app restarts.
 */
class PlaybackSessionManagerTest {

    private lateinit var store: MutableMap<String, Any?>
    private lateinit var tracksDb: MutableMap<String, TrackEntity>
    private lateinit var sessionManager: PlaybackSessionManager

    @Before
    fun setup() {
        store = mutableMapOf()
        tracksDb = mutableMapOf()

        val editorProxy = Proxy.newProxyInstance(
            SharedPreferences.Editor::class.java.classLoader,
            arrayOf(SharedPreferences.Editor::class.java)
        ) { proxy, method, args ->
            when (method.name) {
                "putString" -> {
                    store[args[0] as String] = args[1]
                    proxy
                }
                "putLong" -> {
                    store[args[0] as String] = args[1]
                    proxy
                }
                "putInt" -> {
                    store[args[0] as String] = args[1]
                    proxy
                }
                "putBoolean" -> {
                    store[args[0] as String] = args[1]
                    proxy
                }
                "clear" -> {
                    store.clear()
                    proxy
                }
                "remove" -> {
                    store.remove(args[0] as String)
                    proxy
                }
                "commit" -> true
                "apply" -> Unit
                else -> proxy
            }
        } as SharedPreferences.Editor

        val prefsProxy = Proxy.newProxyInstance(
            SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences::class.java)
        ) { _, method, args ->
            when (method.name) {
                "getString" -> (store[args[0] as String] as? String) ?: (args[1] as? String)
                "getLong" -> (store[args[0] as String] as? Long) ?: (args[1] as Long)
                "getInt" -> (store[args[0] as String] as? Int) ?: (args[1] as Int)
                "getBoolean" -> (store[args[0] as String] as? Boolean) ?: (args[1] as Boolean)
                "edit" -> editorProxy
                else -> null
            }
        } as SharedPreferences

        val contextStub: Context = object : ContextWrapper(null) {
            override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences {
                return prefsProxy
            }
        }

        val trackDaoProxy = Proxy.newProxyInstance(
            TrackDao::class.java.classLoader,
            arrayOf(TrackDao::class.java)
        ) { _, method, args ->
            when (method.name) {
                "getTrackByIdSync" -> {
                    val id = args[0] as String
                    tracksDb[id]
                }
                else -> null
            }
        } as TrackDao

        sessionManager = PlaybackSessionManager(contextStub, trackDaoProxy)
    }

    @Test
    fun playlistPlayback_advancingSixTracks_restoresSixthTrackAndFullQueue() = runBlocking {
        val playlist = (1..10).map { idx ->
            TrackEntity(
                id = "track_$idx",
                title = "Song $idx",
                artist = "Artist $idx",
                durationSeconds = 200L + idx,
                thumbnailUrl = "https://example.com/$idx.jpg"
            ).also { tracksDb[it.id] = it }
        }

        // 1. Start playlist from first track (index 0)
        sessionManager.saveSession(
            track = playlist[0],
            queue = playlist,
            queueIndex = 0,
            positionMs = 0L,
            isPlaylist = true,
            activePlaylistId = 42L
        )

        // 2. User listens through tracks 2..6 (background transitions via PlaybackService or PlaybackConnectionManager)
        for (idx in 1..5) {
            sessionManager.updateCurrentTrack(
                track = playlist[idx],
                queueIndex = idx,
                positionMs = 0L
            )
            sessionManager.savePosition(45_000L)
        }

        // 3. Simulate swiping/closing app mid-way through track 6 (index 5 at 82_500ms)
        sessionManager.savePositionAndIndex(queueIndex = 5, positionMs = 82_500L)

        // 4. Reopen app and restore session
        val restored = sessionManager.getLastPlaybackSession()
        val restoredQueue = sessionManager.restoreFullQueue()

        assertNotNull(restored)
        assertEquals("track_6", restored!!.track.id)
        assertEquals("Song 6", restored.track.title)
        assertEquals(5, restored.queueIndex)
        assertEquals(82_500L, restored.positionMs)
        assertTrue(restored.isPlaylist)
        assertEquals(42L, restored.activePlaylistId)

        assertEquals(10, restoredQueue.size)
        assertEquals("track_1", restoredQueue.first().id)
        assertEquals("track_6", restoredQueue[5].id)
        assertEquals("track_10", restoredQueue.last().id)
    }

    @Test
    fun updateCurrentTrack_doesNotOverwritePersistedQueueOrPlaylistFlag() = runBlocking {
        val playlist = (1..5).map { idx ->
            TrackEntity(
                id = "pl_$idx",
                title = "Title $idx",
                artist = "Artist $idx",
                durationSeconds = 180L
            ).also { tracksDb[it.id] = it }
        }

        sessionManager.saveSession(
            track = playlist[0],
            queue = playlist,
            queueIndex = 0,
            positionMs = 0L,
            isPlaylist = true,
            activePlaylistId = 7L
        )

        sessionManager.updateCurrentTrack(
            track = playlist[4],
            queueIndex = 4,
            positionMs = 31_000L
        )

        val restored = sessionManager.getLastPlaybackSession()!!
        val fullQueue = sessionManager.restoreFullQueue()

        assertEquals("pl_5", restored.track.id)
        assertEquals(4, restored.queueIndex)
        assertEquals(31_000L, restored.positionMs)
        assertTrue(restored.isPlaylist)
        assertEquals(7L, restored.activePlaylistId)
        assertEquals(5, fullQueue.size)
    }
}
