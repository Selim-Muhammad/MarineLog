package com.selim.marinelog.data.remote

import com.selim.marinelog.model.SpeciesGroup
import com.selim.marinelog.model.TaxonRank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WormsMappersTest {

    private fun record(
        id: Int? = 1,
        name: String? = "Delphinus delphis",
        validId: Int? = id,
        validName: String? = name,
        marine: Int? = 1,
        extinct: Int? = 0,
    ) = AphiaRecordDto(
        aphiaId = id,
        scientificName = name,
        validAphiaId = validId,
        validName = validName,
        phylum = "Chordata",
        className = "Mammalia",
        family = "Delphinidae",
        isMarine = marine,
        isExtinct = extinct,
    )

    @Test
    fun nonMarineUnknownAndExtinctRecords_areRemoved() {
        val result = listOf(
            record(id = 1),
            record(id = 2, marine = 0),
            record(id = 3, marine = null),
            record(id = 4, extinct = 1),
        ).toMarineSummaries()

        assertEquals(listOf(1), result.map { it.aphiaId })
    }

    @Test
    fun unknownExtinctionStatus_isRetained() {
        val result = listOf(
            record(id = 1, extinct = null)
        ).toMarineSummaries()

        assertEquals(listOf(1), result.map { it.aphiaId })
    }

    @Test
    fun synonymsResolveToAcceptedName_andDuplicatesAreRemoved() {
        val result = listOf(
            record(
                id = 10,
                name = "Old synonym",
                validId = 1,
                validName = "Delphinus delphis"
            ),
            record(id = 1, name = "Delphinus delphis"),
        ).toMarineSummaries()

        assertEquals(1, result.size)
        assertEquals(1, result[0].aphiaId)
        assertEquals("Delphinus delphis", result[0].scientificName)
        assertEquals(SpeciesGroup.MAMMALS, result[0].group)
    }

    @Test
    fun recordsWithoutIdOrName_areSkipped() {
        assertNull(
            record(id = null, validId = null).toSummaryOrNull()
        )

        assertNull(
            record(name = " ", validName = null).toSummaryOrNull()
        )
    }

    @Test
    fun detailUsesRecordRanks_whenClassificationIsUnavailable() {
        val detail = record().copy(
            kingdom = "Animalia",
            genus = "Delphinus"
        ).toDetailOrNull(null)!!

        assertEquals(
            listOf(
                "Animalia",
                "Chordata",
                "Mammalia",
                "Delphinidae",
                "Delphinus"
            ),
            detail.classification.map { it.name },
        )

        assertEquals(true, detail.habitat.marine)
        assertNull(detail.habitat.brackish)
    }

    @Test
    fun detailPrefersFullClassification_whenAvailable() {
        val full = listOf(
            TaxonRank("Kingdom", "Animalia"),
            TaxonRank("Species", "Delphinus delphis")
        )

        val detail = record().toDetailOrNull(full)!!

        assertTrue(detail.classification == full)
    }
}