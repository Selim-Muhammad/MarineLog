package com.selim.marinelog.ui.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.ui.settings.AppLanguage

@Composable
internal fun LanguageSection(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingsSectionHeader(
            titleRes = R.string.settings_section_language,
            iconRes = R.drawable.ic_language,
        )

        SettingsCard {
            Column(
                modifier = Modifier.selectableGroup()
            ) {
                AppLanguage.entries.forEachIndexed { index, language ->
                    if (index > 0) {
                        SettingsCardDivider()
                    }

                    LanguageOption(
                        language = language,
                        selected = language == currentLanguage,
                        onSelect = {
                            onSelectLanguage(language)
                        },
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.settings_language_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun LanguageOption(
    language: AppLanguage,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val nameRes: Int
    val descriptionRes: Int

    when (language) {
        AppLanguage.ENGLISH -> {
            nameRes = R.string.language_name_english
            descriptionRes = R.string.settings_lang_english_desc
        }

        AppLanguage.ARABIC -> {
            nameRes = R.string.language_name_arabic
            descriptionRes = R.string.settings_lang_arabic_desc
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onSelect,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        RadioButton(
            selected = selected,
            onClick = null
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(nameRes),
                style = MaterialTheme.typography.bodyLarge.copy(
                    localeList = LocaleList(language.languageTag)
                ),
                fontWeight = if (selected)
                    FontWeight.SemiBold
                else
                    FontWeight.Normal,
            )

            Text(
                text = stringResource(descriptionRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (selected) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}