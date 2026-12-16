package com.sabrina.gooline

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sabrina.gooline.core.theme.GooLineTheme
import com.sabrina.gooline.feature.auth.navigation.AuthGraph
import com.sabrina.gooline.feature.auth.navigation.authNavGraph
import com.sabrina.gooline.feature.chat.presentation.ChatScreen
import com.sabrina.gooline.features.cargo_detail.presentation.CargoDetailsScreen
import com.sabrina.gooline.features.cargo_detail.presentation.CargoDetailsViewModel
import com.sabrina.gooline.main.presentation.MainScreen
import com.sabrina.gooline.features.my_cargos.presentation.MyCargosScreen
import com.sabrina.gooline.feature.settings.presentation.AboutAppScreen
import com.sabrina.gooline.feature.settings.presentation.SettingsScreen
import com.sabrina.gooline.features.wallet.presentation.topup.TopUpScreenRoot
import com.sabrina.gooline.navigation.AboutAppRoute
import com.sabrina.gooline.navigation.CargoDetailsRoute
import com.sabrina.gooline.navigation.ChatRoute
import com.sabrina.gooline.navigation.MainGraph
import com.sabrina.gooline.navigation.MyCargosRoute
import com.sabrina.gooline.navigation.SettingsRoute
import com.sabrina.gooline.navigation.TopUpRoute
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.cancel
import javax.inject.Inject
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.google.firebase.messaging.FirebaseMessaging
import com.sabrina.gooline.notifications.domain.PushTokenRepository
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject lateinit var supabaseClient: SupabaseClient
    @Inject lateinit var pushTokenRepository: PushTokenRepository

    private val pendingChatCargoId = mutableStateOf<String?>(null)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pendingChatCargoId.value = cargoIdFromIntent(intent)

        setContent {
            GooLineTheme {
                RequestNotificationPermission()
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val rootNavController = rememberNavController()

                    var startRoute by remember { mutableStateOf<Any?>(null) }

                    LaunchedEffect(Unit) {
                        supabaseClient.auth.sessionStatus.collect{ status ->
                            when(status) {
                                is SessionStatus.Authenticated ->{
                                    Log.d(
                                        "AUTH_DEBUG",
                                        "Authenticated. Source: ${status.source}"
                                    )

                                    startRoute = MainGraph
                                    registerFcmTokenSignedUser()
                                }
                                SessionStatus.Initializing -> {
                                    Log.d(
                                        "AUTH_DEBUG",
                                        "Initializing auth..."
                                    )
                                }
                                is SessionStatus.NotAuthenticated -> {
                                    Log.d(
                                        "AUTH_DEBUG",
                                        "Not authenticated"
                                    )

                                    startRoute = AuthGraph
                                }
                                is SessionStatus.RefreshFailure -> {
                                    Log.e("AUTH_DEBUG", "Session refresh failed")
                                }
                            }
                        }
                    }

                    LaunchedEffect(startRoute,pendingChatCargoId.value) {
                        val cargoId = pendingChatCargoId.value
                        if (startRoute == MainGraph && !cargoId.isNullOrBlank()){
                            rootNavController.navigate(ChatRoute(cargoId)){
                                launchSingleTop = true
                            }
                            pendingChatCargoId.value = null
                        }
                    }

                    if (startRoute == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }else{
                        NavHost(
                            navController = rootNavController,
                            startDestination = startRoute!!
                        ) {

                            authNavGraph(
                                navController = rootNavController,
                                onAuthSuccess = {
                                    registerFcmTokenSignedUser()

                                    rootNavController.navigate(MainGraph) {
                                        popUpTo<AuthGraph> { inclusive = true }
                                    }
                                }
                            )

                            composable<MainGraph> {
                                MainScreen(rootNavController = rootNavController)
                            }
                            composable<CargoDetailsRoute> { backStackEntry->
                                val route: CargoDetailsRoute = backStackEntry.toRoute()
                                val detailsViewModel: CargoDetailsViewModel = hiltViewModel()

                                CargoDetailsScreen(
                                    cargoId = route.cargoId,
                                    viewModel = detailsViewModel,
                                    onBackClick = {
                                        rootNavController.popBackStack()
                                    }
                                )
                            }
                            composable<MyCargosRoute> {
                                MyCargosScreen(
                                    onBackClick = {
                                        rootNavController.popBackStack()
                                    },
                                    onCargoClick = { cargoId ->
                                        rootNavController.navigate(
                                            CargoDetailsRoute(cargoId = cargoId)
                                        )
                                    },
                                    onChatClick = {cargoId->
                                        rootNavController.navigate(ChatRoute(cargoId = cargoId))
                                    }
                                )
                            }
                            composable<TopUpRoute> {
                                TopUpScreenRoot(
                                    onBackClick = {rootNavController.popBackStack()},
                                    onPaymentCompleted = { rootNavController.popBackStack()}
                                )
                            }
                            composable<AboutAppRoute> {
                                AboutAppScreen(
                                    onBackClick = {
                                        rootNavController.popBackStack()
                                    },
                                    versionName = BuildConfig.VERSION_NAME
                                )
                            }
                            composable<SettingsRoute> {
                                SettingsScreen(
                                    onBackClick = { rootNavController.popBackStack() },
                                    onAboutClick = { rootNavController.navigate(AboutAppRoute) }
                                )
                            }
                            composable<ChatRoute> { backStackEntry ->
                                val route: ChatRoute = backStackEntry.toRoute()

                                val context = LocalContext.current

                                ChatScreen(
                                    cargoId = route.cargoId,
                                    onBack = { rootNavController.popBackStack() },
                                    onCallClick = {phone->
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_CHAT_CARGO_ID = "com.sabrina.gooline.extra.CHAT_CARGO_ID"
    }

    private fun cargoIdFromIntent(intent: Intent?): String? =
        intent?.getStringExtra(EXTRA_CHAT_CARGO_ID) ?: intent?.getStringExtra("cargo_id")

    private fun registerFcmTokenSignedUser() {
        FirebaseMessaging.getInstance().register()
            .addOnFailureListener { error->
                Log.e("FCM_DEBUG", "Could not get FCM token", error)
            }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingChatCargoId.value = cargoIdFromIntent(intent)
    }

}

@Composable
private fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    LaunchedEffect(Unit) {
        val permission = Manifest.permission.POST_NOTIFICATIONS
        val isGranted = ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED

        if (!isGranted){
            permissionLauncher.launch(permission)
        }
    }
}