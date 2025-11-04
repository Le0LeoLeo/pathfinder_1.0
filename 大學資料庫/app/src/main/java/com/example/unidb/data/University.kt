package com.example.unidb.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "universities")
data class University(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val city: String,
    val ranking: Int,
    val tuition: Int,
    val externalRank: Int? = null,
    val externalScore: Double? = null,
    val rankUpdatedAt: Long? = null,
    val rankSourcesJson: String? = null,
    val imageUrl: String? = null,
    val imageDescription: String? = null,
    val imageUpdatedAt: Long? = null
)


