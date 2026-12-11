package com.flowerlauncher.theme

enum class IosEra(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val badgeText: String,
    val releaseYear: String
) {
    IOS_10(
        id = "ios_10",
        displayName = "iOS 10",
        subtitle = "Classic bright frosted glass & ocean wave era",
        badgeText = "10",
        releaseYear = "2016"
    ),
    IOS_11(
        id = "ios_11",
        displayName = "iOS 11",
        subtitle = "Bold titles & dense translucent dock",
        badgeText = "11",
        releaseYear = "2017"
    ),
    IOS_12(
        id = "ios_12",
        displayName = "iOS 12",
        subtitle = "Crisp frosted blur & vivid wave palette",
        badgeText = "12",
        releaseYear = "2018"
    ),
    IOS_13(
        id = "ios_13",
        displayName = "iOS 13",
        subtitle = "Dark Mode debut & rich high-contrast glass",
        badgeText = "13",
        releaseYear = "2019"
    ),
    IOS_14(
        id = "ios_14",
        displayName = "iOS 14",
        subtitle = "App Library era & clean translucent pills",
        badgeText = "14",
        releaseYear = "2020"
    ),
    IOS_15(
        id = "ios_15",
        displayName = "iOS 15",
        subtitle = "Soft acrylic surfaces & airy spacing",
        badgeText = "15",
        releaseYear = "2021"
    ),
    IOS_16(
        id = "ios_16",
        displayName = "iOS 16",
        subtitle = "Classic frosted acrylic glass & crisp depth",
        badgeText = "16",
        releaseYear = "2022"
    ),
    IOS_17(
        id = "ios_17",
        displayName = "iOS 17",
        subtitle = "Refined satin glass & softer elevated surfaces",
        badgeText = "17",
        releaseYear = "2023"
    ),
    IOS_18(
        id = "ios_18",
        displayName = "iOS 18",
        subtitle = "Adaptive tinted glass & modern geometry",
        badgeText = "18",
        releaseYear = "2024"
    ),
    IOS_26(
        id = "ios_26",
        displayName = "iOS 26",
        subtitle = "Liquid Glass optical refraction & specular rims",
        badgeText = "26",
        releaseYear = "2025"
    );

    companion object {
        fun fromId(id: String?): IosEra =
            entries.firstOrNull { it.id == id } ?: IOS_26
    }
}
