package com.sabrina.gooline.feature.profile.presentation

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.feature.profile.R

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onNavigateToMyCargo: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
){

    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val publishSuccessMessage = stringResource(R.string.profile_publish_success)
    val shipperRoleLabel = stringResource(R.string.profile_role_shipper)
    val driverRoleLabel = stringResource(R.string.profile_role_driver)
    val profileNameFallback = stringResource(R.string.profile_name_fallback)
    val profileErrorMessage = when (state.error) {
        "Barcha maydonlarni to'ldiring" -> stringResource(R.string.profile_validation_error)
        "Xatolik yuz berdi" -> stringResource(R.string.profile_load_error)
        "Yukni joylashda xatolik" -> stringResource(R.string.profile_publish_error)
        "Chiqishda xatolik yuz berdi" -> stringResource(R.string.profile_logout_error)
        else -> state.error?.let { stringResource(R.string.error_unknown) }
    }
    val profileRoleLabel = when (state.userRole.trim().lowercase()) {
        "", "shipper", "yuk beruvchi", "грузоотправитель" -> shipperRoleLabel
        "driver", "haydovchi", "водитель" -> driverRoleLabel
        else -> state.userRole
    }

    var fromLocation by remember { mutableStateOf("") }
    var toLocation by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("20") }
    var volume by remember { mutableStateOf("86") }
    var selectedTransport by remember { mutableStateOf("Tent") }
    var price by remember { mutableStateOf("") }

    // Keep backend values stable; only localize the labels shown to the user.
    val transportTypes = listOf(
        "Tent" to R.string.transport_tent,
        "Refrigerator" to R.string.transport_refrigerator,
        "Bort" to R.string.transport_truck,
        "Izoterm" to R.string.transport_isotherm
    )

    LaunchedEffect(state.isLoggedOut) {
        if (state.isLoggedOut) {
            onLogoutClick()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.handleIntent(ProfileIntent.LoadProfileData)
    }

    LaunchedEffect(state.isCargoPublishedSuccess) {
        if (state.isCargoPublishedSuccess){
            Toast.makeText(context, publishSuccessMessage, Toast.LENGTH_LONG).show()
            fromLocation = ""
            toLocation = ""
            price = ""
            viewModel.handleIntent(ProfileIntent.ResetPublishState)
        }
    }

    LaunchedEffect(state.error) {
        profileErrorMessage?.let { errorMessage ->
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            viewModel.handleIntent(ProfileIntent.ResetPublishState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B121F))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .border(2.dp, GooLineSecondary, CircleShape)
                        .clip(CircleShape)
                ){
                    Image(
                        painter = painterResource(id = R.drawable.bg_login),
                        contentDescription = stringResource(R.string.profile_avatar_desc),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = state.userName.ifEmpty { profileNameFallback },
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "⭐ ${ if (state.userRating > 0.0) state.userRating else 4.9}", color = Color(0xFFF59E0B),fontSize = 13.sp)
                        Text(text = " • $profileRoleLabel", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }

            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .background(Color(0xFF1E293B), CircleShape)
                    .size(42.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.profile_settings_desc),
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFF9800), Color(0xFFFF5722))
                        )
                    )
                    .padding(20.dp)
            ){
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.profile_balance_title),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Icon(
                            imageVector = Icons.Default.Wallet,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${state.balance} UZS",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {},
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.profile_top_up),
                                color = Color(0xFFFF5722),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Button(
                            onClick = onNavigateToHistory,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.profile_history),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Create New Cargo Section Title
        Text(
            text = stringResource(R.string.profile_add_cargo),
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Form Container Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF10172A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // From Location Field
                OutlinedTextField(
                    value = fromLocation,
                    onValueChange = { fromLocation = it},
                    placeholder = { Text(stringResource(R.string.profile_from_placeholder), color = TextSecondary, fontSize = 14.sp) },
                    leadingIcon = {
                        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center){
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(GooLineSecondary, CircleShape)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1E293B),
                        unfocusedContainerColor = Color(0xFF1E293B),
                        focusedBorderColor = GooLineSecondary,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // to location field
                OutlinedTextField(
                    value = toLocation,
                    onValueChange = {toLocation = it},
                    placeholder = { Text(stringResource(R.string.profile_to_placeholder), color = TextSecondary, fontSize = 14.sp) },
                    leadingIcon = {
                        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center){
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color(0xFFFF9800), CircleShape)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1E293B),
                        unfocusedContainerColor = Color(0xFF1E293B),
                        focusedBorderColor = GooLineSecondary,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Weight and Volume Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.profile_weight_tons),
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF1E293B),
                                unfocusedContainerColor = Color(0xFF1E293B),
                                focusedBorderColor = GooLineSecondary,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.profile_volume),
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        OutlinedTextField(
                            value = volume,
                            onValueChange = { volume = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF1E293B),
                                unfocusedContainerColor = Color(0xFF1E293B),
                                focusedBorderColor = GooLineSecondary,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Transport Type Selection
                Text(
                    text = stringResource(R.string.profile_transport_type),
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    transportTypes.forEach { (type, labelRes)->
                        val isSelected = selectedTransport == type
                        Button(
                            onClick = { selectedTransport = type },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) GooLineSecondary else Color(0xFF1E293B)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(0.dp)
                        ){
                            Text(
                                text = stringResource(labelRes),
                                color = if (isSelected) Color.White else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Price Offer Field
                Text(
                    text = stringResource(R.string.profile_price_offer),
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text(stringResource(R.string.profile_price_placeholder), color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1E293B),
                        unfocusedContainerColor = Color(0xFF1E293B),
                        focusedBorderColor = GooLineSecondary,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val parsedWeight = weight.toDoubleOrNull() ?: 0.0
                        val parsedVolume = volume.toDoubleOrNull() ?: 0.0
                        val parsedPrice = price.toDoubleOrNull() ?: 0.0

                        viewModel.handleIntent(
                            ProfileIntent.CreateCargo(
                                fromLocation = fromLocation,
                                toLocation = toLocation,
                                weight = parsedWeight,
                                volume = parsedVolume,
                                transportType = selectedTransport,
                                price = parsedPrice
                            )
                        )
                    },
                    enabled = !state.isPublishing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (state.isPublishing){
                        CircularProgressIndicator(
                            color = Color(0xFF0B121F),
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    }else{
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color(0xFF0B121F),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.profile_publish_cargo),
                            color = Color(0xFF0B121F),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.profile_management),
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF10172A))
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                ProfileMenuItem(
                    icon = Icons.Default.Inventory2,
                    iconTint = GooLineSecondary,
                    title = stringResource(R.string.profile_my_cargos),
                    badge = stringResource(R.string.profile_active_badge, state.myCargoCount),
                    onClick = onNavigateToMyCargo
                )
                ProfileMenuItem(
                    icon = Icons.Default.History,
                    iconTint = Color(0xFF9333EA),
                    title = stringResource(R.string.profile_payment_history),
                    onClick = onNavigateToHistory
                )
                ProfileMenuItem(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    iconTint = Color(0xFFEF4444),
                    title = stringResource(R.string.profile_logout),
                    titleColor = Color(0xFFEF4444),
                    showChevron = false,
                    onClick = {viewModel.handleIntent(ProfileIntent.Logout)}
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

























