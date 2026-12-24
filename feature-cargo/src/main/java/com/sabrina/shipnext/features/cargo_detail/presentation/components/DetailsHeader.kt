package com.sabrina.shipnext.features.cargo_detail.presentation.components

import com.sabrina.shipnext.core.theme.TextPrimary

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.sabrina.shipnext.features.cargo.R

@Composable
fun DetailsHeader(
    cargoId: String,
    onBackClick: () -> Unit,
    onShareClick: (() -> Unit)? = null
) {
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.background(Color(0xFFE3EBE5).copy(alpha = 0.6f), CircleShape)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.cargo_detail_back), tint = TextPrimary)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.cargo_detail_header_tag), fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.cargo_detail_title_format, cargoId), fontSize = 18.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
        }

        IconButton(
            onClick = {
                if (onShareClick != null){
                    onShareClick()
                }else{
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            context.getString(R.string.cargo_detail_share_text, cargoId)
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.cargo_detail_share_chooser)))
                }
            },
            modifier = Modifier.background(Color(0xFFE3EBE5).copy(alpha = 0.6f), CircleShape)
        ) {
            Icon(Icons.Default.Share, contentDescription = stringResource(R.string.cargo_detail_share), tint = TextPrimary)
        }
    }
}
