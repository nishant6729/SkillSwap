package com.example.skillswaps

import android.app.Activity
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.skillswaps.Screens.AIAssistantScreen
import com.example.skillswaps.Screens.CommunityHomeScreen
import com.example.skillswaps.Screens.CardDetailsPage
import com.example.skillswaps.Screens.ChatPage
import com.example.skillswaps.Screens.CreatePostScreen
import com.example.skillswaps.Screens.FriendRequestsPage
import com.example.skillswaps.Screens.HistoryScreen
import com.example.skillswaps.Screens.ImageUploadScreen
import com.example.skillswaps.Screens.LikedUsersScreen
import com.example.skillswaps.Screens.OnBoardingScreen
import com.example.skillswaps.Screens.PersonalCoachingScreen
import com.example.skillswaps.Screens.PersonalDetails
import com.example.skillswaps.Screens.PersonalDetailsScreen
import com.example.skillswaps.Screens.PortfolioScreen
import com.example.skillswaps.Screens.PostDetailScreen
import com.example.skillswaps.Screens.PremiumScreen
import com.example.skillswaps.Screens.RequestPage
import com.example.skillswaps.Screens.SPersonalDetails
import com.example.skillswaps.Screens.SignInPage
import com.example.skillswaps.Screens.SignUpPage
import com.example.skillswaps.Screens.SwapDone
import com.example.skillswaps.Screens.TimeTableScreen
import com.example.skillswaps.Screens.UploadPictureScreen
import com.example.skillswaps.Screens.UserListScreen
import com.example.skillswaps.Screens.SkillMatchScreen
import com.example.skillswaps.Screens.AnalyticsDashboardScreen

import com.example.skillswaps.backend.FirestoreHelper
import com.example.skillswaps.ui.theme.Dimens
import com.example.skillswaps.ui.theme.SkillSwapTheme

import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    // Google Auth client
    private val googleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(this, gso)
    }

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onCreate(savedInstanceState: Bundle?) {
        FirebaseApp.initializeApp(this)
        val viewModel by viewModels<DelayClass>()
        super.onCreate(savedInstanceState)
        val firstLaunchManager = FirstLaunchManager(this)
        installSplashScreen().apply {
            setKeepOnScreenCondition {
                !viewModel.isResult.value
            }
        }

        val isUserAuthenticated = FirebaseAuth.getInstance().currentUser != null
        val activityRef: Activity = this
        enableEdgeToEdge()

        setContent {
            SkillSwapTheme {
                val navController = rememberNavController()
                val isFirstLaunch by firstLaunchManager.isFirstLaunch.collectAsState(initial = true)
                val startDestination = if (isUserAuthenticated) "home" else "signin"

                NavHost(
                    navController = navController,
                    startDestination = if (isFirstLaunch) "onboarding" else startDestination
                ) {
                    // ─── Auth & Onboarding ────────────────────────
                    composable("onboarding") {
                        OnBoardingScreen(
                            onContinue = {
                                lifecycleScope.launch {
                                    firstLaunchManager.setLaunched()
                                    navController.navigate("signin") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            }
                        )
                    }
                    composable("signup") {
                        SignUpPage(navController)
                    }
                    composable("signin") {
                        SignInPage(navController, googleSignInClient, activityRef)
                    }

                    // ─── Profile Setup ────────────────────────────
                    composable("pdetails1") {
                        PersonalDetails(navController)
                    }
                    composable("pdetails2") {
                        SPersonalDetails(navController)
                    }
                    composable("UploadPhoto") {
                        UploadPictureScreen(navController)
                    }
                    composable("PersonalDetails") {
                        PersonalDetailsScreen(navController)
                    }
                    composable("PersonalDetailsScreen") {
                        PersonalDetailsScreen(navController)
                    }

                    // ─── Main Screens ─────────────────────────────
                    composable("home") {
                        UserListScreen(navController, 4, {
                            navController.navigate("settings")
                        })
                    }
                    composable("settings") {
                        SettingsPage(navController)
                    }
                    composable("mainpage") {
                        SettingsPage(navController)
                    }

                    // ─── Drawer Menu Screens (previously empty) ───
                    composable("Community") {
                        CommunityHomeScreen(navController)
                    }
                    composable("Premium") {
                        PremiumScreen(navController)
                    }
                    composable("TimeTable") {
                        TimeTableScreen(navController)
                    }
                    composable("History") {
                        HistoryScreen(navController)
                    }
                    composable("Portfolio") {
                        PortfolioScreen(navController)
                    }
                    composable("PersonalCoaching") {
                        PersonalCoachingScreen(navController)
                    }

                    // ─── AI Assistant ─────────────────────────────
                    composable("aiAssistant") {
                        AIAssistantScreen(navController)
                    }

                    // ─── Standout Features ────────────────────────
                    composable("skillMatch") {
                        SkillMatchScreen(navController)
                    }
                    composable("analytics") {
                        AnalyticsDashboardScreen(navController)
                    }

                    // ─── Bottom Nav Screens ───────────────────────
                    composable("likedUser") {
                        LikedUsersScreen(navController = navController) {
                            navController.navigate("settings")
                        }
                    }
                    composable("requestPage") {
                        RequestPage(navController)
                    }
                    composable("SwapDonePage") {
                        SwapDone(navController)
                    }

                    // ─── Community ────────────────────────────────
                    composable("communityHome") {
                        CommunityHomeScreen(navController)
                    }
                    composable("createPost/{type}") { backStackEntry ->
                        val type = backStackEntry.arguments?.getString("type") ?: "exchange"
                        CreatePostScreen(navController, postType = type)
                    }
                    composable("postDetail/{postId}") { backStackEntry ->
                        val postId = backStackEntry.arguments?.getString("postId") ?: ""
                        PostDetailScreen(postId = postId, navController = navController)
                    }
                    composable("imageupload/{postId}") {
                        val postId = it.arguments?.getString("postId") ?: ""
                        ImageUploadScreen(navController, postId)
                    }

                    // ─── User Detail & Social ─────────────────────
                    composable("detailsPage/{uid}") {
                        val uid = it.arguments?.getString("uid") ?: ""
                        CardDetailsPage(navController, uid)
                    }
                    composable("requestMemberDetails/{uid}") {
                        val uid = it.arguments?.getString("uid") ?: ""
                        CardDetailsPage(navController, uid, false)
                    }
                    composable("ChatPage/{uid}") {
                        val uid = it.arguments?.getString("uid") ?: ""
                        ChatPage(uid, navController)
                    }
                    composable("FriendRequest") {
                        FriendRequestsPage(navController)
                    }
                }
            }
        }
    }
}

/**
 * Settings / Account page — replaces the old MainPage that was just a logout button.
 */
@Composable
fun SettingsPage(navController: NavController) {
    val firestoreHelper = FirestoreHelper()
    val context = LocalContext.current

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.PaddingScreen)
    ) {
        Text(
            "⚙️",
            style = MaterialTheme.typography.displayMedium
        )
        Spacer(Modifier.height(Dimens.SpacingLg))
        Text(
            "Account Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(Dimens.SpacingXl))

        // Edit profile button
        Button(
            onClick = { navController.navigate("PersonalDetailsScreen") },
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.ButtonHeight),
            shape = RoundedCornerShape(Dimens.RadiusMd),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("Edit Profile", fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.height(Dimens.SpacingMd))

        // Portfolio button
        Button(
            onClick = { navController.navigate("Portfolio") },
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.ButtonHeight),
            shape = RoundedCornerShape(Dimens.RadiusMd),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text("My Portfolio", fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.height(Dimens.SpacingXxl))

        // Logout button
        Button(
            onClick = {
                firestoreHelper.logoutUser(context, navController)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.ButtonHeight),
            shape = RoundedCornerShape(Dimens.RadiusMd),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = null,
                tint = Color.White
            )
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text("Logout", fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}
