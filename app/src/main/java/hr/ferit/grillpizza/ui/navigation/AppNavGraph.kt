package hr.ferit.grillpizza.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.delay
import hr.ferit.grillpizza.model.Order
import hr.ferit.grillpizza.ui.admin.AdminMenuScreen
import hr.ferit.grillpizza.ui.admin.AdminOrderDetailsScreen
import hr.ferit.grillpizza.ui.admin.AdminOrdersScreen
import hr.ferit.grillpizza.ui.admin.EditMenuItemScreen
import hr.ferit.grillpizza.ui.auth.ForgotPasswordScreen
import hr.ferit.grillpizza.ui.auth.LoginScreen
import hr.ferit.grillpizza.ui.auth.RegisterScreen
import hr.ferit.grillpizza.ui.auth.SplashScreen
import hr.ferit.grillpizza.ui.customer.CartScreen
import hr.ferit.grillpizza.ui.customer.CheckoutScreen
import hr.ferit.grillpizza.ui.customer.MenuScreen
import hr.ferit.grillpizza.ui.customer.OrderConfirmationScreen
import hr.ferit.grillpizza.ui.customer.OrderDetailsScreen
import hr.ferit.grillpizza.ui.customer.OrdersScreen
import hr.ferit.grillpizza.ui.customer.ProductDetailsScreen
import hr.ferit.grillpizza.ui.customer.ProfileScreen
import hr.ferit.grillpizza.viewmodel.AuthViewModel
import hr.ferit.grillpizza.viewmodel.CartViewModel
import hr.ferit.grillpizza.viewmodel.MenuViewModel
import hr.ferit.grillpizza.viewmodel.OrderViewModel
import hr.ferit.grillpizza.viewmodel.AdminViewModel

@Composable
fun AppNavGraph() {

    val navController = rememberNavController()

    // Activity-scoped ViewModels shared by all screens
    val authViewModel: AuthViewModel = viewModel()
    val cartViewModel: CartViewModel = viewModel()
    val menuViewModel: MenuViewModel = viewModel()
    val orderViewModel: OrderViewModel = viewModel()

    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val authLoading by authViewModel.isLoading.collectAsStateWithLifecycle()
    val authError by authViewModel.error.collectAsStateWithLifecycle()
    val authSuccess by authViewModel.successMessage.collectAsStateWithLifecycle()

    val products by menuViewModel.products.collectAsStateWithLifecycle()
    val cart by cartViewModel.cart.collectAsStateWithLifecycle()
    val placing by orderViewModel.placing.collectAsStateWithLifecycle()

    val userId = currentUser?.id.orEmpty()
    val myOrders by remember(userId) { orderViewModel.myOrders(userId) }
        .collectAsStateWithLifecycle(initialValue = emptyList<Order>())

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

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
    val authRoutes = listOf(
        Screen.Splash.route,
        Screen.Login.route,
        Screen.Register.route,
        Screen.ForgotPassword.route
    )

    val showBottomBar = currentRoute in customerRoutes || currentRoute in adminRoutes

    val adminViewModel: AdminViewModel = viewModel()
    val adminSaving by adminViewModel.saving.collectAsStateWithLifecycle()
    val adminError by adminViewModel.error.collectAsStateWithLifecycle()

    // Route the user based on auth state and role
    LaunchedEffect(currentUser, currentRoute) {
        val user = currentUser
        when {
            user != null && currentRoute in authRoutes -> {
                val home = if (user.isAdmin) Screen.AdminOrders.route else Screen.Menu.route
                navController.navigate(home) {
                    popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                    launchSingleTop = true
                }
            }

            user == null && currentRoute != null && currentRoute !in authRoutes -> {
                navController.navigate(Screen.Login.route) {
                    popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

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
            modifier = Modifier
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
        ) {

            // AUTHENTICATION

            composable(Screen.Splash.route) {
                SplashScreen(onContinue = {})
                LaunchedEffect(Unit) {
                    delay(1200)
                    if (authViewModel.currentUser.value == null) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    isLoading = authLoading,
                    serverError = authError,
                    onLogin = { email, password -> authViewModel.login(email, password) },
                    onRegisterClick = {
                        authViewModel.clearError()
                        navController.navigate(Screen.Register.route)
                    },
                    onForgotPasswordClick = {
                        authViewModel.clearError()
                        navController.navigate(Screen.ForgotPassword.route)
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    isLoading = authLoading,
                    serverError = authError,
                    onRegister = { name, email, phone, password ->
                        authViewModel.register(
                            name = name,
                            email = email,
                            password = password,
                            phone = phone,
                            address = ""
                        )
                    },
                    onLoginClick = {
                        authViewModel.clearError()
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    message = authSuccess ?: authError,
                    isError = authSuccess == null,
                    onResetPassword = { authViewModel.resetPassword(it) },
                    onBackToLogin = {
                        authViewModel.clearError()
                        authViewModel.clearSuccessMessage()
                        navController.popBackStack()
                    }
                )
            }

            // CUSTOMER SCREENS

            composable(Screen.Menu.route) {
                MenuScreen(
                    products = products,
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetails.createRoute(productId))
                    },
                    onAddToCart = { product -> cartViewModel.add(product) }
                )
            }

            composable(
                route = Screen.ProductDetails.route,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: ""

                ProductDetailsScreen(
                    product = products.find { it.id == productId },
                    onBack = { navController.popBackStack() },
                    onAddToCart = { product, quantity ->
                        cartViewModel.add(product, quantity)
                        navController.navigate(Screen.Cart.route)
                    }
                )
            }

            composable(Screen.Cart.route) {
                CartScreen(
                    cart = cart,
                    onIncrease = cartViewModel::increase,
                    onDecrease = cartViewModel::decrease,
                    onRemove = cartViewModel::remove,
                    onCheckout = { navController.navigate(Screen.Checkout.route) }
                )
            }

            composable(Screen.Checkout.route) {
                CheckoutScreen(
                    totalPrice = cart.totalPrice,
                    itemCount = cart.totalItemCount,
                    enabled = !placing,
                    initialName = currentUser?.name.orEmpty(),
                    initialPhone = currentUser?.phone.orEmpty(),
                    initialAddress = currentUser?.address.orEmpty(),
                    onPlaceOrder = { name, phone, address, orderType ->
                        val user = currentUser
                        if (user != null && !cart.isEmpty) {
                            orderViewModel.placeOrder(
                                Order(
                                    userId = user.id,
                                    customerName = name,
                                    customerPhone = phone,
                                    deliveryAddress = address,
                                    orderType = orderType,
                                    items = cart.items,
                                    totalPrice = cart.totalPrice
                                )
                            ) { newOrderId ->
                                cartViewModel.clear()
                                navController.navigate(
                                    Screen.OrderConfirmation.createRoute(newOrderId)
                                ) {
                                    popUpTo(Screen.Cart.route) { inclusive = true }
                                }
                            }
                        }
                    }
                )
            }

            composable(
                route = Screen.OrderConfirmation.route,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""

                OrderConfirmationScreen(
                    orderId = orderId,
                    totalPrice = myOrders.find { it.id == orderId }?.totalPrice ?: 0.0,
                    onViewOrder = { id ->
                        navController.navigate(Screen.OrderDetails.createRoute(id))
                    },
                    onReturnToMenu = {
                        navController.navigate(Screen.Menu.route) {
                            popUpTo(Screen.Menu.route) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.Orders.route) {
                OrdersScreen(
                    orders = myOrders,
                    onOrderClick = { orderId ->
                        navController.navigate(Screen.OrderDetails.createRoute(orderId))
                    }
                )
            }

            composable(
                route = Screen.OrderDetails.route,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""

                OrderDetailsScreen(order = myOrders.find { it.id == orderId })
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    user = currentUser,
                    isSaving = authLoading,
                    error = authError,
                    onEditStart = { authViewModel.clearError() },
                    onSave = { name, phone, address, onDone ->
                        authViewModel.updateProfile(name, phone, address, onDone)
                    },
                    onOrdersClick = {
                        navController.navigate(Screen.Orders.route) {
                            popUpTo(Screen.Menu.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onLogout = { authViewModel.logout() }
                )
            }

            // ADMIN SCREENS

            composable(Screen.AdminOrders.route) {
                val allOrders by orderViewModel.allOrders.collectAsStateWithLifecycle()

                AdminOrdersScreen(
                    orders = allOrders,
                    onOrderClick = { orderId ->
                        navController.navigate(Screen.AdminOrderDetails.createRoute(orderId))
                    },
                    onLogout = { authViewModel.logout() }
                )
            }

            composable(
                route = Screen.AdminOrderDetails.route,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                val allOrders by orderViewModel.allOrders.collectAsStateWithLifecycle()

                AdminOrderDetailsScreen(
                    order = allOrders.find { it.id == orderId },
                    onBack = { navController.popBackStack() },
                    onStatusChange = { id, newStatus ->
                        orderViewModel.updateStatus(id, newStatus)
                    }
                )
            }

            composable(Screen.AdminMenu.route) {
                AdminMenuScreen(
                    products = products,
                    error = adminError,
                    onAddProduct = {
                        adminViewModel.clearError()
                        navController.navigate(Screen.EditMenuItem.createRoute("new"))
                    },
                    onEditProduct = { productId ->
                        adminViewModel.clearError()
                        navController.navigate(Screen.EditMenuItem.createRoute(productId))
                    },
                    onToggleAvailable = { product ->
                        adminViewModel.saveProduct(product.copy(available = !product.available))
                    },
                    onDeleteProduct = { productId -> adminViewModel.deleteProduct(productId) }
                )
            }

            composable(
                route = Screen.EditMenuItem.route,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: "new"
                val product = products.find { it.id == productId }

                if (productId == "new" || product != null) {
                    EditMenuItemScreen(
                        product = product,
                        saving = adminSaving,
                        error = adminError,
                        onBack = { navController.popBackStack() },
                        onSave = { updated ->
                            adminViewModel.saveProduct(updated) { navController.popBackStack() }
                        }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Product not found")
                    }
                }
            }
        }
    }
}
