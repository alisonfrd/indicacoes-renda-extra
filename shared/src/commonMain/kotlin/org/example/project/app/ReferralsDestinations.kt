package org.example.project.app

import kotlinx.serialization.Serializable

@Serializable
sealed interface ReferralsDestination {

    @Serializable
    data object List : ReferralsDestination

    @Serializable
    data class Detail(val id: String) : ReferralsDestination
}
