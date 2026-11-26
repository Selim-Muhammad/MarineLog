package com.selim.marinelog.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AphiaRecordDto(
    @SerialName("AphiaID")
    val aphiaId: Int? = null,

    @SerialName("scientificname")
    val scientificName: String? = null,

    @SerialName("authority")
    val authority: String? = null,

    @SerialName("status")
    val status: String? = null,

    @SerialName("rank")
    val rank: String? = null,

    @SerialName("valid_AphiaID")
    val validAphiaId: Int? = null,

    @SerialName("valid_name")
    val validName: String? = null,

    @SerialName("valid_authority")
    val validAuthority: String? = null,

    @SerialName("kingdom")
    val kingdom: String? = null,

    @SerialName("phylum")
    val phylum: String? = null,

    @SerialName("class")
    val className: String? = null,

    @SerialName("order")
    val order: String? = null,

    @SerialName("family")
    val family: String? = null,

    @SerialName("genus")
    val genus: String? = null,

    @SerialName("isMarine")
    val isMarine: Int? = null,

    @SerialName("isBrackish")
    val isBrackish: Int? = null,

    @SerialName("isFreshwater")
    val isFreshwater: Int? = null,

    @SerialName("isTerrestrial")
    val isTerrestrial: Int? = null,

    @SerialName("isExtinct")
    val isExtinct: Int? = null,
)

@Serializable
data class ClassificationDto(
    @SerialName("AphiaID")
    val aphiaId: Int? = null,

    @SerialName("rank")
    val rank: String? = null,

    @SerialName("scientificname")
    val scientificName: String? = null,

    @SerialName("child")
    val child: ClassificationDto? = null,
)