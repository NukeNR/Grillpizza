package hr.ferit.grillpizza.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.getValue
import hr.ferit.grillpizza.ui.theme.PrimaryRed

private data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun BottomBar(
    navController: NavController,
    isAdmin: Boolean
) {
    val customerItems = listOf(
        BottomNavItem("Menu", Screen.Menu.route, Icons.Default.Home),
        BottomNavItem("Cart", Screen.Cart.route, Icons.Default.ShoppingCart),
        BottomNavItem("Orders", Screen.Orders.route, Icons.Default.Receipt),
        BottomNavItem("Profile", Screen.Profile.route, Icons.Default.Person)
    )

    val adminItems = listOf(
        BottomNavItem("Orders", Screen.AdminOrders.route, Icons.Default.Receipt),
        BottomNavItem("Menu", Screen.AdminMenu.route, Icons.Default.Inventory)
    )

    val items = if (isAdmin) adminItems else customerItems

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(
                            if (isAdmin) Screen.AdminOrders.route
                            else Screen.Menu.route
                        ) {
                            saveState = true
                        }

                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(item.label)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryRed,
                    selectedTextColor = PrimaryRed,
                    indicatorColor = PrimaryRed.copy(alpha = 0.12f),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}