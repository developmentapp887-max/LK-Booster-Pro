package com.example.data.repository

import com.example.data.local.FavoriteEntity
import com.example.data.local.MusicDao
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistTrackEntity
import com.example.data.local.RecentTrackEntity
import com.example.model.PlaylistUi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaylistRepository(private val dao: MusicDao) {

    val favoriteIdsFlow: Flow<Set<Long>> = dao.observeFavoriteIds().map { it.toSet() }

    val recentTrackIdsFlow: Flow<List<Long>> = dao.observeRecentTrackIds()

    val playlistsFlow: Flow<List<PlaylistUi>> = dao.observePlaylistsWithTracks().map { list ->
        list.map { item ->
            PlaylistUi(
                id = item.playlist.id,
                name = item.playlist.name,
                trackIds = item.tracks.sortedBy { it.position }.map { it.trackId },
                createdAt = item.playlist.createdAt
            )
        }
    }

    suspend fun toggleFavorite(trackId: Long, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.removeFavorite(trackId)
        } else {
            dao.addFavorite(FavoriteEntity(trackId = trackId))
        }
    }

    suspend fun recordRecentPlay(trackId: Long) {
        dao.upsertRecentTrack(RecentTrackEntity(trackId = trackId))
    }

    suspend fun createPlaylist(name: String): Long {
        return dao.insertPlaylist(PlaylistEntity(name = name.trim()))
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String) {
        dao.renamePlaylist(playlistId, newName.trim())
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deletePlaylist(playlistId)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, trackId: Long) {
        val count = dao.getPlaylistTrackCount(playlistId)
        dao.insertPlaylistTrack(
            PlaylistTrackEntity(
                playlistId = playlistId,
                trackId = trackId,
                position = count
            )
        )
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
        dao.removeTrackFromPlaylist(playlistId, trackId)
    }
}
