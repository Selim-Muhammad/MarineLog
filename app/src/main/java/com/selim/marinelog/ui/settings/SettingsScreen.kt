package com.selim.marinelog.ui.settings

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.selim.marinelog.R
import com.selim.marinelog.ui.settings.components.LanguageSection
import com.selim.marinelog.ui.settings.components.SettingsCard
import com.selim.marinelog.ui.settings.components.SettingsCardDivider
import com.selim.marinelog.ui.settings.components.SettingsInfoRow
import com.selim.marinelog.ui.settings.components.SettingsSectionHeader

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
            LanguageSection(
                currentLanguage = currentLanguage,
                onSelectLanguage = { language ->
                    context.applyAppLanguage(language)
                },
            )

            Spacer(Modifier.height(8.dp))

            SettingsSectionHeader(
                titleRes = R.string.settings_section_privacy
            )

            SettingsCard {
                SettingsInfoRow(
                    iconRes = R.drawable.ic_lock,
                    title = stringResource(
                        R.string.settings_privacy_storage_title
                    ),
                    body = stringResource(
                        R.string.settings_privacy_storage_body
                    ),
                )

                SettingsCardDivider()

                SettingsInfoRow(
                    iconRes = R.drawable.ic_location_on,
                    title = stringResource(
                        R.string.settings_privacy_location_title
                    ),
                    body = stringResource(
                        R.string.settings_privacy_location_body
                    ),
                )

                SettingsCardDivider()

                SettingsInfoRow(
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

            SettingsSectionHeader(
                titleRes = R.string.settings_section_about
            )

            SettingsCard {
                SettingsInfoRow(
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