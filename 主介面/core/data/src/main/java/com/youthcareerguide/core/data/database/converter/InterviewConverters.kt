package com.youthcareerguide.core.data.database.converter

import androidx.room.TypeConverter
import com.youthcareerguide.core.data.model.Difficulty
import com.youthcareerguide.core.data.model.QuestionType

/**
 * Room type converters for interview-related enums.
 */
class InterviewConverters {

    @TypeConverter
    fun fromQuestionType(value: QuestionType?): String? = value?.name

    @TypeConverter
    fun toQuestionType(value: String?): QuestionType? =
        value?.let { runCatching { QuestionType.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun fromDifficulty(value: Difficulty?): String? = value?.name

    @TypeConverter
    fun toDifficulty(value: String?): Difficulty? =
        value?.let { runCatching { Difficulty.valueOf(it) }.getOrNull() }
}


