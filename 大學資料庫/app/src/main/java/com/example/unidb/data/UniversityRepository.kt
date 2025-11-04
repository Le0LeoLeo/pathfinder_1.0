package com.example.unidb.data

import kotlinx.coroutines.flow.Flow

enum class SortOption {
    NAME_ASC, NAME_DESC, RANKING_ASC, RANKING_DESC, TUITION_ASC, TUITION_DESC,
    EXTERNAL_RANK_ASC, EXTERNAL_RANK_DESC, EXTERNAL_SCORE_DESC
}

class UniversityRepository(private val dao: UniversityDao) {

    fun search(query: String, sort: SortOption): Flow<List<University>> {
        val like = "%${query.trim()}%"
        return when (sort) {
            SortOption.NAME_ASC -> dao.searchByNameAsc(like)
            SortOption.NAME_DESC -> dao.searchByNameDesc(like)
            SortOption.RANKING_ASC -> dao.searchByRankingAsc(like)
            SortOption.RANKING_DESC -> dao.searchByRankingDesc(like)
            SortOption.TUITION_ASC -> dao.searchByTuitionAsc(like)
            SortOption.TUITION_DESC -> dao.searchByTuitionDesc(like)
            SortOption.EXTERNAL_RANK_ASC -> dao.searchByExternalRankAsc(like)
            SortOption.EXTERNAL_RANK_DESC -> dao.searchByExternalRankDesc(like)
            SortOption.EXTERNAL_SCORE_DESC -> dao.searchByExternalScoreDesc(like)
        }
    }

    fun all(): Flow<List<University>> = dao.getAll()
}


