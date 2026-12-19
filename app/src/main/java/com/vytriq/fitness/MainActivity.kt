package com.vytriq.fitness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF17191D)
private val Panel = Color(0xFF252930)
private val PanelRaised = Color(0xFF2D323B)
private val Coral = Color(0xFFFF795E)
private val Peach = Color(0xFFFFB18E)
private val Muted = Color(0xFF9BA2AD)
private val White = Color(0xFFF6F7F9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VytriqTheme {
                VytriqApp()
            }
        }
    }
}

@Composable
private fun VytriqTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Coral,
            secondary = Peach,
            background = Ink,
            surface = Panel,
            onPrimary = Ink,
            onBackground = White,
            onSurface = White
        ),
        content = content
    )
}

private data class TabItem(val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem("Today", Icons.Filled.Home),
    TabItem("Train", Icons.Filled.DirectionsRun),
    TabItem("Fuel", Icons.Filled.LocalDining),
    TabItem("Progress", Icons.Filled.ShowChart),
    TabItem("Coach", Icons.Filled.AutoAwesome)
)

@Composable
private fun VytriqApp() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            NavigationBar(
                containerColor = Panel,
                contentColor = White
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Coral,
                            selectedTextColor = Coral,
                            indicatorColor = Coral.copy(alpha = 0.14f),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Ink)
        ) {
            when (selectedTab) {
                0 -> TodayScreen()
                1 -> PlaceholderScreen("Your training", "Workout plans and exercise sessions will live here.", Icons.Filled.DirectionsRun)
                2 -> PlaceholderScreen("Fuel your day", "Meals, nutrition targets and food logging will live here.", Icons.Filled.LocalDining)
                3 -> PlaceholderScreen("See your progress", "Your activity, strength and consistency trends will live here.", Icons.Filled.ShowChart)
                else -> PlaceholderScreen("Your AI coach", "A supportive coach for training, recovery and everyday habits.", Icons.Filled.AutoAwesome)
            }
        }
    }
}

@Composable
private fun TodayScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("VYTRIQ", color = Coral, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                Spacer(Modifier.height(5.dp))
                Text("Build your momentum.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PanelRaised),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MonitorHeart, contentDescription = "Your health", tint = Peach)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("YOUR DAY, YOUR PACE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(12.dp))
                Text("Start with one good decision.", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(7.dp))
                Text("Small steps add up. Your next session is waiting when you are.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Coral)
                        .clickable { }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Ink)
                    Spacer(Modifier.width(7.dp))
                    Text("Explore workouts", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        Text("TODAY AT A GLANCE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard("WATER", "0", "glasses", Modifier.weight(1f))
            MetricCard("MOVEMENT", "0", "minutes", Modifier.weight(1f))
            MetricCard("SLEEP", "—", "hours", Modifier.weight(1f))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PanelRaised)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Coral.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Coral)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("A balanced start", color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Choose a goal and we'll shape your plan around it.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }

        Spacer(Modifier.height(2.dp))
        Text("TRAIN  •  FUEL  •  TRACK  •  IMPROVE", color = Muted, fontSize = 10.sp, letterSpacing = 1.1.sp)
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(title, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            Spacer(Modifier.height(10.dp))
            Text(value, color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(unit, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String, icon: ImageVector) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Panel),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Coral, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text(title, color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
    }
}
