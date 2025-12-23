package com.youthcareerguide.core.data.firebase.model

data class FirebaseUniversity(
    val id: String = "",
    val name: String = "",
    val nameEn: String? = null,
    val city: String = "",
    val type: String = "", // e.g., "公立", "私立"
    val ranking: FirebaseRanking? = null,
    val departments: List<String>? = null // 假設是科系ID列表
)

data class FirebaseRanking(
    val domestic: Int? = null,
    val qs: Int? = null
)



















