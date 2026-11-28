package com.example.ca4.config

object EnvConfig {
    var MAP_API_KEY: String = "cb1_5dvj_1_2fb2af38c990f77cfe1ad252"
    const val MAP_STYLE_BASE_URL = "https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json?key="

    fun getFullMapStyleUrl(): String {
        return "$MAP_STYLE_BASE_URL$MAP_API_KEY"
    }

    // Default Coordinates for Lovely Professional University (LPU), Punjab
    const val DEFAULT_LPU_LATITUDE = 31.2536
    const val DEFAULT_LPU_LONGITUDE = 75.7037
    const val DEFAULT_CAMPUS_NAME = "Lovely Professional University (LPU), Punjab"

    // Comprehensive Searchable LPU Campus Places & Buildings
    val LPU_ALL_PLACES = listOf(
        LpuLandmark("Central Library - LPU", 31.2542, 75.7042),
        LpuLandmark("Block 34 (Computer Science & Engineering)", 31.2531, 75.7028),
        LpuLandmark("Block 33 (Electronics & Electrical)", 31.2529, 75.7024),
        LpuLandmark("Block 36 (Mechanical Dept)", 31.2535, 75.7031),
        LpuLandmark("Block 38 (Civil Engineering)", 31.2539, 75.7034),
        LpuLandmark("Block 25 (School of Management / MBA)", 31.2522, 75.7015),
        LpuLandmark("Block 13 (Fashion & Design)", 31.2515, 75.7010),
        LpuLandmark("Unimall & Student Center", 31.2538, 75.7050),
        LpuLandmark("Unihall Auditorium", 31.2540, 75.7052),
        LpuLandmark("Block C Cafeteria & Food Street", 31.2525, 75.7019),
        LpuLandmark("Robo Park & Robotics Hub", 31.2548, 75.7035),
        LpuLandmark("Sports Complex & Indoor Stadium", 31.2555, 75.7062),
        LpuLandmark("Football Ground Bleachers", 31.2558, 75.7065),
        LpuLandmark("Boys Hostel Block BH-1", 31.2562, 75.7070),
        LpuLandmark("Girls Hostel Block GH-1", 31.2568, 75.7075),
        LpuLandmark("LPU Hospital & Health Center", 31.2520, 75.7008),
        LpuLandmark("Main Gate 1 (Phagwara GT Road)", 31.2518, 75.7005),
        LpuLandmark("Gate 2 (Jalandhar Highway)", 31.2512, 75.7001)
    )

    val LPU_LANDMARKS = LPU_ALL_PLACES.take(7)
}

data class LpuLandmark(
    val name: String,
    val latitude: Double,
    val longitude: Double
)
