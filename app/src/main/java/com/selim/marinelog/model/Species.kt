package com.selim.marinelog.model

data class SpeciesSummary(
    val aphiaId: Int,
    val scientificName: String,
    val authority: String?,
    val rank: String?,
    val family: String?,
    val className: String?,
    val phylum: String?,
    val group: SpeciesGroup,
)

data class SpeciesDetail(
    val aphiaId: Int,
    val scientificName: String,
    val authority: String?,
    val rank: String?,
    val status: String?,
    val group: SpeciesGroup,
    val habitat: Habitat,
    val classification: List<TaxonRank>,
    val classificationIsPartial: Boolean = false,
)

data class Habitat(
    val marine: Boolean?,
    val brackish: Boolean?,
    val freshwater: Boolean?,
    val terrestrial: Boolean?,
)

data class TaxonRank(
    val rank: String,
    val name: String
)

enum class SpeciesGroup {
    MAMMALS,
    FISH,
    SHARKS_RAYS,
    REPTILES,
    BIRDS,
    MOLLUSCS,
    CNIDARIANS,
    ARTHROPODS,
    OTHER;

    companion object {
        private val sharkAndRayClasses = setOf(
            "elasmobranchii",
            "holocephali",
            "chondrichthyes"
        )

        private val fishClasses = setOf(
            "actinopteri",
            "actinopterygii",
            "teleostei",
            "sarcopterygii",
            "myxini",
            "petromyzonti",
            "cephalaspidomorphi",
        )

        fun fromTaxonomy(
            phylum: String?,
            className: String?
        ): SpeciesGroup {
            val c = className?.trim()?.lowercase()
            val p = phylum?.trim()?.lowercase()

            return when {
                c == "mammalia" -> MAMMALS
                c in sharkAndRayClasses -> SHARKS_RAYS
                c in fishClasses -> FISH
                c == "reptilia" -> REPTILES
                c == "aves" -> BIRDS
                p == "mollusca" -> MOLLUSCS
                p == "cnidaria" -> CNIDARIANS
                p == "arthropoda" -> ARTHROPODS
                else -> OTHER
            }
        }
    }
}