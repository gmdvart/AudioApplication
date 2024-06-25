package com.example.audioapplication.data.content

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.example.audioapplication.data.model.TrackItem
import javax.inject.Inject

class TrackResolverHelper @Inject constructor (private val context: Context) {
    private val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    private val projection = arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.TITLE,
        MediaStore.Audio.Media.DURATION,
    )
    private val selection = "${MediaStore.Audio.AudioColumns.IS_MUSIC} == ?"
    private val selectionArgs = arrayOf("1")
    private val sortOrder = "${MediaStore.Audio.Media._ID} DESC"

    fun resolveTracks(): List<TrackItem> {
        val resolvedContent = mutableListOf<TrackItem>()

        context.applicationContext.contentResolver.query(
            uri,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                val artist = cursor.getString(artistColumn)
                val title = cursor.getString(titleColumn)
                val duration = cursor.getLong(durationColumn)

                resolvedContent.add(
                    TrackItem(
                        id = id,
                        uri = uri,
                        artist = artist,
                        title = title,
                        duration = duration
                    )
                )
            }
        }

        return resolvedContent
    }
}