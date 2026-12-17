package hr.ferit.grillpizza.ui.navigation

sealed class Screen(val route: String) {

    // Authentication
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object ForgotPassword : Screen("forgot_password")

    // Customer screens
    data object Menu : Screen("menu")
    data object ProductDetails : Screen("product_details/{productId}") {
        fun createRoute(productId: String) = "product_details/$productId"
    }

    data object Cart : Screen("cart")
    data object Checkout : Screen("checkout")
    data object OrderConfirmation : Screen("order_confirmation/{orderId}") {
        fun createRoute(orderId: String) = "order_confirmation/$orderId"
    }

    data object Orders : Screen("orders")
    data object OrderDetails : Screen("order_details/{orderId}") {
        fun createRoute(orderId: String) = "order_details/$orderId"
    }

    data object Profile : Screen("profile")

    // Admin screens
    data object AdminOrders : Screen("admin_orders")
    data object AdminOrderDetails : Screen("admin_order_details/{orderId}") {
        fun createRoute(orderId: String) = "admin_order_details/$orderId"
    }

    data object AdminMenu : Screen("admin_menu")
    data object EditMenuItem : Screen("edit_menu_item/{productId}") {
        fun createRoute(productId: String) = "edit_menu_item/$productId"
    }
}