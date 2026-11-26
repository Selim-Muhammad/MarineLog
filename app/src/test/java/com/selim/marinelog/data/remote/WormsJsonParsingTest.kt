package com.selim.marinelog.data.remote

import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WormsJsonParsingTest {

    private val json = WormsJson.instance

    @Test
    fun recordWithNullsMissingAndUnknownFields_parses() {
        val body = """
            [{"AphiaID":137094,"scientificname":"Delphinus delphis","authority":null,
              "class":"Mammalia","isMarine":1,"isExtinct":null,"someNewField":"ignored"}]
        """.trimIndent()

        val records = json.decodeFromString<List<AphiaRecordDto>>(body)

        assertEquals(1, records.size)
        assertEquals(137094, records[0].aphiaId)
        assertEquals("Mammalia", records[0].className)
        assertNull(records[0].authority)
        assertNull(records[0].family)
        assertEquals(1, records[0].isMarine)
        assertNull(records[0].isExtinct)
    }

    @Test
    fun nestedClassificationWithNullDeepestChild_flattensInOrder() {
        val body = """
            {"AphiaID":1,"rank":"Superdomain","scientificname":"Biota","child":
              {"AphiaID":2,"rank":"Kingdom","scientificname":"Animalia","child":
                {"AphiaID":1821,"rank":"Phylum","scientificname":"Chordata","child":null}}}
        """.trimIndent()

        val ranks = json.decodeFromString<ClassificationDto>(body).flatten()

        assertEquals(
            listOf("Biota", "Animalia", "Chordata"),
            ranks.map { it.name }
        )

        assertEquals("Phylum", ranks.last().rank)
    }

    @Test(expected = SerializationException::class)
    fun malformedJson_throwsSerializationException() {
        json.decodeFromString<List<AphiaRecordDto>>(
            """[{"AphiaID":"not-a-number"}]"""
        )
    }
}