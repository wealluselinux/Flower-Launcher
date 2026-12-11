package com.flowerlauncher.theme

enum class IosEra(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val badgeText: String
) {
    IOS_16(
        id = "ios_16",
        displayName = "iOS 16",
        subtitle = "Classic frosted acrylic glass & crisp depth",
        badgeText = "16"
    ),
    IOS_17(
        id = "ios_17",
        displayName = "iOS 17",
        subtitle = "Refined satin glass & softer elevated surfaces",
        badgeText = "17"
    ),
    IOS_26(
        id = "ios_26",
        displayName = "iOS 26",
        subtitle = "Liquid Glass optical refraction & specular rims",
        badgeText = "26"
    );

    companion object {
        fun fromId(id: String?): IosEra =
            entries.firstOrNull { it.id == id } ?: IOS_26
    }
}
