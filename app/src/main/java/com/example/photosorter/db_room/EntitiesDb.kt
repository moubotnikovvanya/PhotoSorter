package com.example.photosorter.db_room

import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter


class Converters {
    @TypeConverter
    fun fromUri(uri: Uri?): String? {
        return uri?.toString()
    }

    @TypeConverter
    fun toUri(uriString: String?): Uri? {
        return uriString?.let { Uri.parse(it) }
    }
}

@Entity("ButtonSettings")
data class ButtonSettings(
    @PrimaryKey(autoGenerate = true)val id:Int?,
    @ColumnInfo(name = "title") val title:String,
    @ColumnInfo(name = "uri") val uri: Uri,
    @ColumnInfo(name = "position_right") val position_right:Boolean,
    @ColumnInfo(name = "section_number") val section_number:Int
)

