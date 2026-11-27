package com.selim.marinelog.ui.species

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.selim.marinelog.R
import java.util.Locale

object TaxonomyLabels {

    private val rankLabels: Map<String, Int> = mapOf(
        "kingdom" to R.string.rank_kingdom,
        "subkingdom" to R.string.rank_subkingdom,
        "infrakingdom" to R.string.rank_infrakingdom,
        "phylum" to R.string.rank_phylum,
        "subphylum" to R.string.rank_subphylum,
        "infraphylum" to R.string.rank_infraphylum,
        "superclass" to R.string.rank_superclass,
        "class" to R.string.rank_class,
        "subclass" to R.string.rank_subclass,
        "infraclass" to R.string.rank_infraclass,
        "superorder" to R.string.rank_superorder,
        "order" to R.string.rank_order,
        "suborder" to R.string.rank_suborder,
        "infraorder" to R.string.rank_infraorder,
        "superfamily" to R.string.rank_superfamily,
        "family" to R.string.rank_family,
        "subfamily" to R.string.rank_subfamily,
        "tribe" to R.string.rank_tribe,
        "genus" to R.string.rank_genus,
        "subgenus" to R.string.rank_subgenus,
        "species" to R.string.rank_species,
        "subspecies" to R.string.rank_subspecies,
    )

    private val statusLabels: Map<String, Int> = mapOf(
        "accepted" to R.string.status_accepted,
        "unaccepted" to R.string.status_unaccepted,
        "uncertain" to R.string.status_uncertain,
        "temporary name" to R.string.status_temporary_name,
        "nomen dubium" to R.string.status_nomen_dubium,
        "alternate representation" to
                R.string.status_alternate_representation,
    )

    @StringRes
    fun rankLabelRes(rank: String): Int? =
        rankLabels[normalize(rank)]

    @StringRes
    fun statusLabelRes(status: String): Int? =
        statusLabels[normalize(status)]

    internal fun normalize(value: String): String =
        value.trim().lowercase(Locale.ROOT)
}

@Composable
internal fun localizedRank(rank: String): String =
    TaxonomyLabels.rankLabelRes(rank)
        ?.let { stringResource(it) } ?: rank

@Composable
internal fun localizedStatus(status: String): String =
    TaxonomyLabels.statusLabelRes(status)
        ?.let { stringResource(it) } ?: status