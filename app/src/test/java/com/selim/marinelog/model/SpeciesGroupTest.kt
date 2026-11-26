package com.selim.marinelog.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeciesGroupTest {

    @Test
    fun classesAndPhylaMapToExpectedGroups() {
        assertEquals(SpeciesGroup.MAMMALS, SpeciesGroup.fromTaxonomy("Chordata", "Mammalia"))
        assertEquals(SpeciesGroup.SHARKS_RAYS, SpeciesGroup.fromTaxonomy("Chordata", "Elasmobranchii"))
        assertEquals(SpeciesGroup.FISH, SpeciesGroup.fromTaxonomy("Chordata", "Teleostei"))
        assertEquals(SpeciesGroup.FISH, SpeciesGroup.fromTaxonomy("Chordata", "Actinopteri"))
        assertEquals(SpeciesGroup.BIRDS, SpeciesGroup.fromTaxonomy("Chordata", "Aves"))
        assertEquals(SpeciesGroup.REPTILES, SpeciesGroup.fromTaxonomy("Chordata", "Reptilia"))
        assertEquals(SpeciesGroup.MOLLUSCS, SpeciesGroup.fromTaxonomy("Mollusca", "Cephalopoda"))
        assertEquals(SpeciesGroup.CNIDARIANS, SpeciesGroup.fromTaxonomy("Cnidaria", "Scyphozoa"))
        assertEquals(SpeciesGroup.ARTHROPODS, SpeciesGroup.fromTaxonomy("Arthropoda", "Malacostraca"))
    }

    @Test
    fun matchingIsCaseInsensitiveAndNullSafe() {
        assertEquals(SpeciesGroup.MAMMALS, SpeciesGroup.fromTaxonomy(null, " mammalia "))
        assertEquals(SpeciesGroup.OTHER, SpeciesGroup.fromTaxonomy(null, null))
        assertEquals(SpeciesGroup.OTHER, SpeciesGroup.fromTaxonomy("Porifera", "Demospongiae"))
    }
}