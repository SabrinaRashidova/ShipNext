package com.sabrina.shipnext.feature.settings.presentation

import com.sabrina.shipnext.core.theme.TextPrimary

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import com.sabrina.shipnext.core.theme.ShipNextBackground
import com.sabrina.shipnext.core.theme.ShipNextSecondary
import com.sabrina.shipnext.feature.settings.R

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onAboutClick: () -> Unit
){
    val selectedLanguage = AppCompatDelegate.getApplicationLocales().toLanguageTags().ifBlank { "uz" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShipNextBackground)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = TextPrimary
                )
            }
            Text(
                text = stringResource(R.string.settings_title),
                color = TextPrimary,
                fontSize = 22.sp
            )
        }

        Text(
            text = stringResource(R.string.settings_language),
            color = ShipNextSecondary,
            modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 8.dp)
        )

        LanguageOption(
            label = stringResource(R.string.language_uzbek),
            tag = "uz",
            selectedLanguage = selectedLanguage
        )
        LanguageOption(
            label = stringResource(R.string.language_russian),
            tag = "ru",
            selectedLanguage = selectedLanguage
        )
        LanguageOption(
            label = stringResource(R.string.language_english),
            tag = "en",
            selectedLanguage = selectedLanguage
        )

        Text(
            text = stringResource(R.string.settings_about_app),
            color = TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onAboutClick)
                .padding(20.dp)
        )
    }
}

@Composable
private fun LanguageOption(
    label: String,
    tag: String,
    selectedLanguage: String
) {
    val isSelected = selectedLanguage.startsWith(tag)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(tag)
                )
            }
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = {
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(tag)
                )
            }
        )
        Text(
            text = label,
            color = TextPrimary,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}