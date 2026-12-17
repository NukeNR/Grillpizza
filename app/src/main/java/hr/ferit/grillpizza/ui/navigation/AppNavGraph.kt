package hr.ferit.grillpizza.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import hr.ferit.grillpizza.ui.auth.SplashScreen
import hr.ferit.grillpizza.ui.auth.LoginScreen
import hr.ferit.grillpizza.ui.auth.RegisterScreen
import hr.ferit.grillpizza.ui.auth.ForgotPasswordScreen
import hr.ferit.grillpizza.ui.customer.MenuScreen
import hr.ferit.grillpizza.ui.customer.ProductDetailsScreen
import hr.ferit.grillpizza.ui.customer.CartScreen
import hr.ferit.grillpizza.ui.customer.CheckoutScreen
import hr.ferit.grillpizza.ui.customer.OrderConfirmationScreen
import hr.ferit.grillpizza.ui.customer.OrdersScreen
import hr.ferit.grillpizza.ui.customer.OrderDetailsScreen
import hr.ferit.grillpizza.ui.customer.ProfileScreen
import hr.ferit.grillpizza.ui.admin.AdminOrdersScreen
import hr.ferit.grillpizza.ui.admin.AdminOrderDetailsScreen
import hr.ferit.grillpizza.ui.admin.AdminMenuScreen
import hr.ferit.grillpizza.ui.admin.EditMenuItemScreen

@Composable
fun AppNavGraph() {

    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Screens that display the bottom navigation
    val customerRoutes = listOf(
        Screen.Menu.route,
        Screen.Cart.route,
        Screen.Orders.route,
        Screen.Profile.route
    )

    val adminRoutes = listOf(
        Screen.AdminOrders.route,
        Screen.AdminMenu.route
    )

    val showBottomBar =
        currentRoute in customerRoutes || currentRoute in adminRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomBar(
                    navController = navController,
                    isAdmin = currentRoute in adminRoutes
                )
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(paddingValues)
        ) {

            // AUTHENTICATION

            composable(Screen.Splash.route) {
                SplashScreen(
                    onContinue = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    onLogin = { email, password ->
                        // Temporary navigation for UI testing.
                        navController.navigate(Screen.Menu.route) {
                            popUpTo(Screen.Login.route) {
                                inclusive = true
                            }
                        }
                    },
                    onRegisterClick = {
                        navController.navigate(Screen.Register.route)
                    },
                    onForgotPasswordClick = {
                        navController.navigate(Screen.ForgotPassword.route)
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegister = { fullName, email, phone, password ->
                        // Firebase registration will be implemented later.
                        navController.navigate(Screen.Menu.route) {
                            popUpTo(Screen.Login.route) {
                                inclusive = true
                            }
                        }
                    },
                    onLoginClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    onResetPassword = { email ->
                        // Firebase password reset will be implemented later.
                        navController.popBackStack()
                    },
                    onBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // CUSTOMER SCREENS

            composable(Screen.Menu.route) {
                MenuScreen(
                    onProductClick = { productId ->
                        navController.navigate(
                            Screen.ProductDetails.createRoute(productId)
                        )
                    },
                    onAddToCart = { productId ->
                        // Cart functionality will be implemented later.
                    }
                )
            }

            composable(
                route = Screen.ProductDetails.route,
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val productId = backStackEntry.arguments?.getString("productId") ?: ""

                ProductDetailsScreen(
                    productId = productId,
                    onBack = {
                        navController.popBackStack()
                    },
                    onAddToCart = { id, quantity ->
                        // Cart functionality will be connected later.
                        navController.navigate(Screen.Cart.route)
                    }
                )
            }

            composable(Screen.Cart.route) {
                CartScreen(
                    onCheckout = {
                        navController.navigate(Screen.Checkout.route)
                    }
                )
            }

            composable(Screen.Checkout.route) {
                CheckoutScreen(
                    totalPrice = 25.50,
                    itemCount = 4,
                    onPlaceOrder = { customerName, phone, address, orderType ->

                        // Temporary order ID until we implement order creation.
                        navController.navigate(
                            Screen.OrderConfirmation.createRoute("demo-order-001")
                        )
                    }
                )
            }
            composable(
                route = Screen.OrderConfirmation.route,
                arguments = listOf(
                    navArgument("orderId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""

                OrderConfirmationScreen(
                    orderId = orderId,
                    totalPrice = 25.50,
                    onViewOrder = { id ->
                        navController.navigate(
                            Screen.OrderDetails.createRoute(id)
                        )
                    },
                    onReturnToMenu = {
                        navController.navigate(Screen.Menu.route) {
                            popUpTo(Screen.Menu.route) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.Orders.route) {
                OrdersScreen(
                    onOrderClick = { orderId ->
                        navController.navigate(
                            Screen.OrderDetails.createRoute(orderId)
                        )
                    }
                )
            }

            composable(
                route = Screen.OrderDetails.route,
                arguments = listOf(
                    navArgument("orderId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""

                OrderDetailsScreen(
                    orderId = orderId
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    onOrdersClick = {
                        navController.navigate(Screen.Orders.route)
                    },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // ADMIN SCREENS

            composable(Screen.AdminOrders.route) {
                AdminOrdersScreen(
                    onOrderClick = { orderId ->
                        navController.navigate(
                            Screen.AdminOrderDetails.createRoute(orderId)
                        )
                    }
                )
            }

            composable(
                route = Screen.AdminOrderDetails.route,
                arguments = listOf(
                    navArgument("orderId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""

                AdminOrderDetailsScreen(
                    orderId = orderId,
                    onBack = {
                        navController.popBackStack()
                    },
                    onStatusChange = { id, newStatus ->
                        // The status will be saved to Firebase later.
                    }
                )
            }

            composable(Screen.AdminMenu.route) {
                AdminMenuScreen(
                    onAddProduct = {
                        navController.navigate(
                            Screen.EditMenuItem.createRoute("new")
                        )
                    },
                    onEditProduct = { productId ->
                        navController.navigate(
                            Screen.EditMenuItem.createRoute(productId)
                        )
                    },
                    onDeleteProduct = { productId ->
                        // Product deletion will be connected to Firebase later.
                    }
                )
            }

            composable(
                route = Screen.EditMenuItem.route,
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: "new"

                EditMenuItemScreen(
                    productId = productId,
                    onBack = {
                        navController.popBackStack()
                    },
                    onSave = { id, name, description, price, category, available ->
                        // Save the product to Firebase later.
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    description: String,
    buttonText: String = "Go Back",
    onButtonClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = description,
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
            style = MaterialTheme.typography.bodyMedium
        )

        Button(
            onClick = onButtonClick
        ) {
            Text(buttonText)
        }
    }
}