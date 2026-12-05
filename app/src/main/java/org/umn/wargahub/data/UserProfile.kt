package org.umn.wargahub.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String,

    @SerialName("display_name")
    val displayName: String,

    val username: String? = null,

    val location: String? = null,

    @SerialName("avatar_url")
    val avatarUrl: String? = null
)