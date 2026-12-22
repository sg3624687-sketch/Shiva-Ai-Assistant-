package com.example.data.model

object UltraFeaturesCatalog {
    val allFeatures: List<UltraFeature> by lazy {
        UltraFeaturesPart1.features + UltraFeaturesPart2.features
    }

    val totalCount: Int get() = allFeatures.size
    val chaluCount: Int get() = allFeatures.count { it.status == FeatureStatus.CHALU }
    val nayaCount: Int get() = allFeatures.count { it.status == FeatureStatus.NAYA }
    val appAiCount: Int get() = allFeatures.count { it.status == FeatureStatus.APP_AI }

    val categories: List<String> by lazy {
        allFeatures.map { it.category }.distinct()
    }
}
