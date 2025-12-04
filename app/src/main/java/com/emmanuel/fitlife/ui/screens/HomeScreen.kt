package com.emmanuel.fitlife.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.emmanuel.fitlife.ui.navigation.Destinations
import com.emmanuel.fitlife.ui.theme.FitLifeTheme
import com.emmanuel.fitlife.util.SessionManager

// ---------------------- Runtime Screen ----------------------

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    nav: NavController
) {
    val userEmail = SessionManager.currentUserEmail

    HomeScreenContent(
        currentUserEmail = userEmail,
        onLoginClick = { nav.navigate(Destinations.Login.route) },
        onSignupClick = { nav.navigate(Destinations.Signup.route) },
        onBrowseRoutinesClick = { nav.navigate(Destinations.RoutineList.route) },
        onChecklistClick = { nav.navigate(Destinations.Checklist.route) },
        onDelegationClick = { nav.navigate(Destinations.Delegation.route) },
        onMapClick = { nav.navigate(Destinations.Map.route) }
    )
}

// ---------------------- Pure UI Content ----------------------

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreenContent(
    currentUserEmail: String?,
    onLoginClick: () -> Unit,
    onSignupClick: () -> Unit,
    onBrowseRoutinesClick: () -> Unit,
    onChecklistClick: () -> Unit,
    onDelegationClick: () -> Unit,
    onMapClick: () -> Unit
) {
    val featureSlides = listOf(
        Triple(
            "Plan your full week",
            "Design strength, cardio and recovery sessions that fit your schedule.",
            "Workout planner"
        ),
        Triple(
            "Never forget your gear",
            "Smart checklists for dumbbells, mats, bands and accessories.",
            "Equipment checklist"
        ),
        Triple(
            "Train together",
            "Share sessions and send SMS reminders to your workout partner.",
            "Delegation & reminders"
        ),
        Triple(
            "Pin your favourite spots",
            "Link routines to gyms, parks and studios with geotagging.",
            "Geotagged workouts"
        )
    )

    val pagerState = rememberPagerState(pageCount = { featureSlides.size })

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        buildAnnotatedString {
                            append("Fit")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Life") }
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // HERO
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    currentUserEmail?.let { email ->
                        val name = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                        Text(
                            text = "Welcome, $name 👋",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        "Your week. Your workouts.",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Plan sessions, track equipment, geotag locations and stay accountable in one app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onSignupClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Get Started")
                        }
                        OutlinedButton(
                            onClick = onLoginClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("I already train")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // FEATURE CAROUSEL
            Text(
                text = "Why FitLife?",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(top = 8.dp),
            ) { page ->
                val (title, desc, tag) = featureSlides[page]
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Visual banner (swap for Image if you add drawables)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = tag,
                                modifier = Modifier.padding(horizontal = 10.dp),
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Pager dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(featureSlides.size) { index ->
                    val selected = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .padding(3.dp)
                            .size(if (selected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider()

            // QUICK ACTION GRID
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Jump into your tools",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickLinkCard(
                        title = "Routines",
                        subtitle = "Create & manage workouts",
                        onClick = onBrowseRoutinesClick,
                        modifier = Modifier.weight(1f)
                    )
                    QuickLinkCard(
                        title = "Checklist",
                        subtitle = "Equipment & tasks",
                        onClick = onChecklistClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickLinkCard(
                        title = "Delegate",
                        subtitle = "Send SMS reminders",
                        onClick = onDelegationClick,
                        modifier = Modifier.weight(1f)
                    )
                    QuickLinkCard(
                        title = "Spots Map",
                        subtitle = "Gyms • Parks • Studios",
                        onClick = onMapClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // BOTTOM STRIP
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBrowseRoutinesClick) {
                    Text("Routines", style = MaterialTheme.typography.labelLarge)
                }
                TextButton(onClick = onChecklistClick) {
                    Text("Checklist", style = MaterialTheme.typography.labelLarge)
                }
                TextButton(onClick = onMapClick) {
                    Text("Map", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun QuickLinkCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ---------------------- Preview ----------------------

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    FitLifeTheme {
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = "homePreview"
        ) {
            composable("homePreview") {
                HomeScreenContent(
                    currentUserEmail = "don@fitlife.com", // 👈 fake logged-in user for preview
                    onLoginClick = { navController.navigate("loginPreview") },
                    onSignupClick = { navController.navigate("signupPreview") },
                    onBrowseRoutinesClick = { navController.navigate("routinesPreview") },
                    onChecklistClick = { navController.navigate("checklistPreview") },
                    onDelegationClick = { navController.navigate("delegationPreview") },
                    onMapClick = { navController.navigate("mapPreview") }
                )
            }

            fun simple(label: String) = @Composable {
                Scaffold(
                    topBar = { TopAppBar(title = { Text(label) }) }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Preview-only placeholder for $label.")
                        OutlinedButton(onClick = { navController.popBackStack() }) {
                            Text("Back to Home")
                        }
                    }
                }
            }

            composable("loginPreview") { simple("Login") }
            composable("signupPreview") { simple("Sign up") }
            composable("routinesPreview") { simple("Routines") }
            composable("checklistPreview") { simple("Checklist") }
            composable("delegationPreview") { simple("Delegate via SMS") }
            composable("mapPreview") { simple("Workout Spots Map") }
        }
    }
}
