package com.example.medibook.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.medibook.R
import com.example.medibook.ui.navigation.AppDestinations
import com.example.medibook.ui.theme.CardBackground
import com.example.medibook.ui.theme.PrimaryBlue
import com.example.medibook.ui.theme.TextSecondary

@Composable
fun MediBookBottomBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    val items = listOf(
        BottomNavItem("Home", AppDestinations.Home, R.drawable.home_fill, R.drawable.home_fill),
        BottomNavItem("Calendar", AppDestinations.Calendar, R.drawable.calender, R.drawable.calender),
        BottomNavItem("Favorite", AppDestinations.Favorite, R.drawable.favourite, R.drawable.favourite_fill),
        BottomNavItem("Profile", AppDestinations.Profile, R.drawable.profile, R.drawable.profile_fill)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        shape = RectangleShape,
        color = CardBackground,
        shadowElevation = 8.dp,
        tonalElevation = 0.dp
    ) {
        NavigationBar(
            modifier = Modifier.height(78.dp),
            containerColor = CardBackground
        ) {
            items.forEach { item ->
                val selected = item.route == selectedTab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onTabSelected(item.route) },
                    icon = {
                        Image(
                            painter = painterResource(if (selected) item.selectedIconRes else item.iconRes),
                            contentDescription = item.label,
                            colorFilter = if (selected && item.route == AppDestinations.Home) null else ColorFilter.tint(
                                if (selected) PrimaryBlue else TextSecondary
                            )
                        )
                    },
                    label = null,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryBlue,
                        selectedTextColor = PrimaryBlue,
                        indicatorColor = PrimaryBlue.copy(alpha = 0.10f),
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    }
}

private data class BottomNavItem(
    val label: String,
    val route: String,
    val iconRes: Int,
    val selectedIconRes: Int
)
