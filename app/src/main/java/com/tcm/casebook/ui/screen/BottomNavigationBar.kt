package com.tcm.casebook.ui.screen

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.tcm.casebook.ui.component.LocalNavBarHeight
import com.tcm.casebook.ui.theme.Ochre

@Composable
fun BottomNavigationBar(navController: NavController, current: String) {
    val navBarHeight = LocalNavBarHeight.current
    BottomAppBar(
        modifier = Modifier
            .height(56.dp + navBarHeight + 8.dp)
            .padding(bottom = navBarHeight + 8.dp),
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        val selectedColors = NavigationBarItemDefaults.colors(
            indicatorColor = Ochre.copy(alpha = 0.15f),
            selectedIconColor = Ochre,
            selectedTextColor = Ochre,
            unselectedIconColor = Color.Gray,
            unselectedTextColor = Color.Gray
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "首页") },
            label = { Text("首页") },
            selected = current == "home",
            onClick = { if (current != "home") navController.navigate("home") { popUpTo("home") { inclusive = true } } },
            colors = selectedColors
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Groups, contentDescription = "社区") },
            label = { Text("社区") },
            selected = current == "community",
            onClick = { if (current != "community") navController.navigate("community") { popUpTo("home") } },
            colors = selectedColors
        )
        // 中央凸起 + 按钮
        NavigationBarItem(
            icon = {
                Surface(
                    shape = CircleShape,
                    color = Ochre,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "录入", tint = Color.White)
                }
            },
            label = { Text("录入") },
            selected = false,
            onClick = { navController.navigate("visit_workshop?patientId=0") },
            colors = selectedColors
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.CollectionsBookmark, contentDescription = "经典") },
            label = { Text("经典") },
            selected = current == "classic",
            onClick = { if (current != "classic") navController.navigate("classic") { popUpTo("home") } },
            colors = selectedColors
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "我的") },
            label = { Text("我的") },
            selected = current == "profile",
            onClick = { if (current != "profile") navController.navigate("profile") { popUpTo("home") } },
            colors = selectedColors
        )
    }
}
