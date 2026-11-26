package com.selim.marinelog.data.remote

import com.selim.marinelog.model.Habitat
import com.selim.marinelog.model.SpeciesDetail
import com.selim.marinelog.model.SpeciesGroup
import com.selim.marinelog.model.SpeciesSummary
import com.selim.marinelog.model.TaxonRank

fun List<AphiaRecordDto>.toMarineSummaries(): List<SpeciesSummary> =
    asSequence()
        .filter { it.isMarine == 1 && it.isExtinct != 1 }
        .mapNotNull { it.toSummaryOrNull() }
        .distinctBy { it.aphiaId }
        .toList()

fun AphiaRecordDto.toSummaryOrNull(): SpeciesSummary? {
    val validId = validAphiaId
    val validSciName = validName

    val useAccepted = validId != null &&
            !validSciName.isNullOrBlank()

    val id = if (useAccepted) validId else aphiaId
    val name = if (useAccepted) validSciName else scientificName

    if (id == null || name.isNullOrBlank()) return null

    return SpeciesSummary(
        aphiaId = id,
        scientificName = name.trim(),
        authority = (if (useAccepted) validAuthority else authority)
            ?.takeIf { it.isNotBlank() },
        rank = rank?.takeIf { it.isNotBlank() },
        family = family?.takeIf { it.isNotBlank() },
        className = className?.takeIf { it.isNotBlank() },
        phylum = phylum?.takeIf { it.isNotBlank() },
        group = SpeciesGroup.fromTaxonomy(phylum, className),
    )
}

fun AphiaRecordDto.toDetailOrNull(
    classification: List<TaxonRank>?
): SpeciesDetail? {
    val id = aphiaId ?: return null
    val name = scientificName
        ?.takeIf { it.isNotBlank() } ?: return null

    return SpeciesDetail(
        aphiaId = id,
        scientificName = name.trim(),
        authority = authority?.takeIf { it.isNotBlank() },
        rank = rank?.takeIf { it.isNotBlank() },
        status = status?.takeIf { it.isNotBlank() },
        group = SpeciesGroup.fromTaxonomy(phylum, className),
        habitat = Habitat(
            marine = isMarine.toFlag(),
            brackish = isBrackish.toFlag(),
            freshwater = isFreshwater.toFlag(),
            terrestrial = isTerrestrial.toFlag(),
        ),
        classification = classification
            ?.takeIf { it.isNotEmpty() }
            ?: fallbackClassification(),
            classificationIsPartial = classification.isNullOrEmpty(),
    )
}

fun ClassificationDto.flatten(): List<TaxonRank> {
    val ranks = mutableListOf<TaxonRank>()
    var node: ClassificationDto? = this
    var depth = 0

    while (node != null && depth < MAX_CLASSIFICATION_DEPTH) {
        val r = node.rank
        val n = node.scientificName

        if (!r.isNullOrBlank() && !n.isNullOrBlank()) {
            ranks += TaxonRank(r.trim(), n.trim())
        }

        node = node.child
        depth++
    }

    return ranks
}

private fun AphiaRecordDto.fallbackClassification(): List<TaxonRank> =
    listOfNotNull(
        kingdom?.let { TaxonRank("Kingdom", it) },
        phylum?.let { TaxonRank("Phylum", it) },
        className?.let { TaxonRank("Class", it) },
        order?.let { TaxonRank("Order", it) },
        family?.let { TaxonRank("Family", it) },
        genus?.let { TaxonRank("Genus", it) },
    ).filter { it.name.isNotBlank() }

private fun Int?.toFlag(): Boolean? = when (this) {
    1 -> true
    0 -> false
    else -> null
}

private const val MAX_CLASSIFICATION_DEPTH = 100