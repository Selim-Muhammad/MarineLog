package com.selim.marinelog.ui.settings

import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val currentLanguage = AppLanguage.fromLocale(
        LocalConfiguration.current.locales[0]
    )

    val versionName = remember(context) {
        context.appVersionName()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.title_settings))
                }
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader(
                titleRes = R.string.settings_section_language,
                iconRes = R.drawable.ic_language,
            )

            SettingsCard {
                Column(modifier = Modifier.selectableGroup()) {
                    AppLanguage.entries.forEachIndexed { index, language ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(
                                    horizontal = 16.dp
                                ),
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                        }

                        LanguageOption(
                            language = language,
                            selected = language == currentLanguage,
                            onSelect = {
                                context.applyAppLanguage(language)
                            },
                        )
                    }
                }
            }

            Text(
                text = stringResource(
                    R.string.settings_language_note
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            Spacer(Modifier.height(8.dp))

            SectionHeader(
                titleRes = R.string.settings_section_privacy
            )

            SettingsCard {
                InfoRow(
                    iconRes = R.drawable.ic_lock,
                    title = stringResource(
                        R.string.settings_privacy_storage_title
                    ),
                    body = stringResource(
                        R.string.settings_privacy_storage_body
                    ),
                )

                CardDivider()

                InfoRow(
                    iconRes = R.drawable.ic_location_on,
                    title = stringResource(
                        R.string.settings_privacy_location_title
                    ),
                    body = stringResource(
                        R.string.settings_privacy_location_body
                    ),
                )

                CardDivider()

                InfoRow(
                    iconRes = R.drawable.ic_explore,
                    title = stringResource(
                        R.string.settings_privacy_network_title
                    ),
                    body = stringResource(
                        R.string.settings_privacy_network_body
                    ),
                )
            }

            Spacer(Modifier.height(8.dp))

            SectionHeader(
                titleRes = R.string.settings_section_about
            )

            SettingsCard {
                InfoRow(
                    iconRes = R.drawable.ic_info,
                    title = stringResource(
                        R.string.settings_about_version,
                        versionName
                    ),
                    body = stringResource(
                        R.string.settings_about_body
                    ),
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    @StringRes titleRes: Int,
    @DrawableRes iconRes: Int? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 4.dp),
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(18.dp),
            )
        }

        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun SettingsCard(
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        ),
        content = content,
    )
}

@Composable
private fun CardDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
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
            onClick = null,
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

@Composable
private fun InfoRow(
    @DrawableRes iconRes: Int,
    title: String,
    body: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
            )

            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun Context.appVersionName(): String =
    try {
        packageManager
            .getPackageInfo(
                packageName,
                PackageManager.PackageInfoFlags.of(0)
            )
            .versionName
            .orEmpty()
    } catch (e: PackageManager.NameNotFoundException) {
        ""
    }