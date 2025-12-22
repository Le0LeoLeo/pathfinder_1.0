package com.youthcareerguide.feature.university

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class UniversitySelectionViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _recommendations = MutableStateFlow<UniversityRecommendations?>(null)
    val recommendations: StateFlow<UniversityRecommendations?> = _recommendations

    fun getRecommendations(formData: UniversitySelectionFormData) {
        viewModelScope.launch {
            try {
                val querySnapshot = firestore.collection("universities").get().await()
                
                val allUniversities = querySnapshot.documents.mapNotNull { doc ->
                    doc.toObject(FirebaseUniversity::class.java)?.toRecommendation()
                }

                val result = generateTieredRecommendations(allUniversities, formData)
                _recommendations.value = result

            } catch (e: Exception) {
                // TODO: 處理錯誤
            }
        }
    }

    private fun generateTieredRecommendations(
        universities: List<UniversityRecommendation>,
        formData: UniversitySelectionFormData
    ): UniversityRecommendations {
        val userScore = formData.currentScore

        // 根據分數進行篩選和分級
        val reach = universities.filter { it.admissionRate in (userScore - 10)..(userScore + 5) }
        val target = universities.filter { it.admissionRate in (userScore - 20)..(userScore - 10) }
        val safety = universities.filter { it.admissionRate < (userScore - 20) }

        // 根據城市偏好進行排序
        val sortedReach = reach.sortedByDescending { if (formData.preferredCities.contains(it.city)) 1 else 0 }
        val sortedTarget = target.sortedByDescending { if (formData.preferredCities.contains(it.city)) 1 else 0 }
        val sortedSafety = safety.sortedByDescending { if (formData.preferredCities.contains(it.city)) 1 else 0 }

        return UniversityRecommendations(sortedReach, sortedTarget, sortedSafety)
    }
}

/**
 * 將 FirebaseUniversity 物件轉換為 UniversityRecommendation 物件
 */
private fun FirebaseUniversity.toRecommendation(): UniversityRecommendation {
    return UniversityRecommendation(
        id = this.id,
        name = this.name,
        recommendedMajor = "熱門科系", // TODO: 根據使用者興趣推薦
        admissionRate = this.ranking?.domestic ?: 0, // 暫時使用國內排名作為錄取分數
        city = this.city,
        advantageTags = listOf(this.type) // 暫時使用類型作為標籤
    )
}
