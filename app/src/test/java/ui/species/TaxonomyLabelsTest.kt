package com.selim.marinelog.ui.species

import com.selim.marinelog.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TaxonomyLabelsTest {

    @Test
    fun kingdomMapsToCorrectResource() {
        assertEquals(
            R.string.rank_kingdom,
            TaxonomyLabels.rankLabelRes("Kingdom")
        )
    }

    @Test
    fun speciesMapsToCorrectResource() {
        assertEquals(
            R.string.rank_species,
            TaxonomyLabels.rankLabelRes("Species")
        )
    }

    @Test
    fun rankMatchingIgnoresCaseAndWhitespace() {
        assertEquals(
            R.string.rank_family,
            TaxonomyLabels.rankLabelRes("  FAMILY  ")
        )
    }

    @Test
    fun acceptedStatusMapsToCorrectResource() {
        assertEquals(
            R.string.status_accepted,
            TaxonomyLabels.statusLabelRes("accepted")
        )
    }

    @Test
    fun unknownRankReturnsNull() {
        assertNull(
            TaxonomyLabels.rankLabelRes("Unknown rank")
        )
    }

    @Test
    fun unknownStatusReturnsNull() {
        assertNull(
            TaxonomyLabels.statusLabelRes("Unknown status")
        )
    }
}