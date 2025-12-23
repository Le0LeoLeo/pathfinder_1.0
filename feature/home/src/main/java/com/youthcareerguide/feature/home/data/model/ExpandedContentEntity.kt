package com.youthcareerguide.feature.home.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.youthcareerguide.feature.home.service.ExpandedContent

@Entity(tableName = "expanded_content")
data class ExpandedContentEntity(
    @PrimaryKey
    @ColumnInfo(name = "detail_url") val detailUrl: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "summary") val summary: String,
    @ColumnInfo(name = "bullets_json") val bulletsJson: String,
    @ColumnInfo(name = "quotes_json") val quotesJson: String,
    @ColumnInfo(name = "references_json") val referencesJson: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
) {
    fun toExpandedContent(): ExpandedContent {
        val moshi = Moshi.Builder().build()
        val listType = Types.newParameterizedType(List::class.java, String::class.java)
        val adapter = moshi.adapter<List<String>>(listType)
        val bullets = runCatching { adapter.fromJson(bulletsJson) }.getOrNull() ?: emptyList()
        val quotes = runCatching { adapter.fromJson(quotesJson) }.getOrNull() ?: emptyList()
        val refs = runCatching { adapter.fromJson(referencesJson) }.getOrNull() ?: emptyList()
        return ExpandedContent(summary = summary, bullets = bullets, quotes = quotes, references = refs)
    }

    companion object {
        fun from(detailUrl: String, title: String, content: ExpandedContent, createdAt: Long = System.currentTimeMillis()): ExpandedContentEntity {
            val moshi = Moshi.Builder().build()
            val listType = Types.newParameterizedType(List::class.java, String::class.java)
            val adapter = moshi.adapter<List<String>>(listType)
            return ExpandedContentEntity(
                detailUrl = detailUrl,
                title = title,
                summary = content.summary,
                bulletsJson = adapter.toJson(content.bullets),
                quotesJson = adapter.toJson(content.quotes),
                referencesJson = adapter.toJson(content.references),
                createdAt = createdAt
            )
        }
    }
}




















