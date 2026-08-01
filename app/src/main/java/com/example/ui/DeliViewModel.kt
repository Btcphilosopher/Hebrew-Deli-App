package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Splash : Screen()
    object Home : Screen()
    data class CategoryDetail(val categoryId: String) : Screen()
    data class ProductDetail(val productId: String) : Screen()
    object Search : Screen()
    object Cart : Screen()
    object CustomerClub : Screen()
    object Branches : Screen()
    object Profile : Screen()
    object Notifications : Screen()
}

class DeliViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DeliRepository(application)

    // Navigation State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val navigationHistory = mutableListOf<Screen>()

    fun navigateTo(screen: Screen) {
        navigationHistory.add(_currentScreen.value)
        _currentScreen.value = screen
    }

    fun navigateBack() {
        if (navigationHistory.isNotEmpty()) {
            _currentScreen.value = navigationHistory.removeAt(navigationHistory.lastIndex)
        } else {
            _currentScreen.value = Screen.Home
        }
    }

    // Static Data
    val categories = repository.getCategories()
    val products = repository.getProducts()
    val branches = repository.getBranches()

    // Room Data Flows
    val cartItems = repository.cartItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteItems = repository.favoriteItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val orderHistory = repository.orderHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Search and Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedFilterCategory = MutableStateFlow<String?>(null)
    val selectedFilterCategory = _selectedFilterCategory.asStateFlow()

    private val _selectedFilterKosher = MutableStateFlow<String?>(null)
    val selectedFilterKosher = _selectedFilterKosher.asStateFlow()

    private val _selectedMaxPrice = MutableStateFlow<Float>(120f)
    val selectedMaxPrice = _selectedMaxPrice.asStateFlow()

    val filteredProducts = combine(
        _searchQuery,
        _selectedFilterCategory,
        _selectedFilterKosher,
        _selectedMaxPrice
    ) { query, cat, kosher, maxPrice ->
        products.filter { p ->
            val matchesQuery = query.isBlank() || (
                p.nameHe.contains(query, true) ||
                p.descriptionHe.contains(query, true) ||
                p.ingredientsHe.contains(query, true)
            )
            val matchesCategory = cat == null || p.categoryId == cat
            val matchesKosher = kosher == null || p.kosherHe.contains(kosher)
            val matchesPrice = p.price <= maxPrice
            matchesQuery && matchesCategory && matchesKosher && matchesPrice
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), products)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterCategory(catId: String?) {
        _selectedFilterCategory.value = catId
    }

    fun setFilterKosher(kosher: String?) {
        _selectedFilterKosher.value = kosher
    }

    fun setMaxPrice(price: Float) {
        _selectedMaxPrice.value = price
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedFilterCategory.value = null
        _selectedFilterKosher.value = null
        _selectedMaxPrice.value = 120f
    }

    // Cart Operations
    fun addToCart(product: Product, quantity: Int, notes: String = "") {
        viewModelScope.launch {
            repository.addToCart(product, quantity, notes)
            addNotification("סל הקניות עודכן", "המוצר ${product.nameHe} נוסף לסל בהצלחה.")
        }
    }

    fun updateCartQuantity(item: CartItem, change: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(item, item.quantity + change)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    // Favorites Operations
    fun toggleFavorite(product: Product) {
        viewModelScope.launch {
            val isCurrentlyFav = favoriteItems.value.any { it.id == product.id }
            repository.toggleFavorite(product, !isCurrentlyFav)
            if (!isCurrentlyFav) {
                addNotification("התווסף למועדפים", "המוצר ${product.nameHe} נשמר במועדפים שלך.")
            }
        }
    }

    fun isProductFavorite(productId: String): Flow<Boolean> {
        return repository.isProductFavorite(productId)
    }

    // Coupons
    private val _appliedCoupon = MutableStateFlow<Pair<String, Double>?>(null) // Name, Discount Percentage
    val appliedCoupon = _appliedCoupon.asStateFlow()

    private val _couponError = MutableStateFlow<String?>(null)
    val couponError = _couponError.asStateFlow()

    fun applyCoupon(code: String) {
        val normalized = code.trim().uppercase()
        if (normalized == "TRADITION10") {
            _appliedCoupon.value = Pair("TRADITION10", 0.10)
            _couponError.value = null
            addNotification("קופון הופעל", "קופון TRADITION10 הופעל - 10% הנחה על ההזמנה!")
        } else if (normalized == "WELCOME20") {
            _appliedCoupon.value = Pair("WELCOME20", 20.0) // Fixed discount represented as a negative absolute value during calc
            _couponError.value = null
            addNotification("קופון הופעל", "קופון WELCOME20 הופעל - 20 שקלים הנחה!")
        } else {
            _couponError.value = "קופון לא בתוקף"
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
        _couponError.value = null
    }

    // Checkout / Orders State
    private val _orderType = MutableStateFlow("איסוף עצמי") // "איסוף עצמי" or "משלוח"
    val orderType = _orderType.asStateFlow()

    private val _selectedTime = MutableStateFlow("הקדם האפשרי (היום)")
    val selectedTime = _selectedTime.asStateFlow()

    private val _orderNotes = MutableStateFlow("")
    val orderNotes = _orderNotes.asStateFlow()

    fun setOrderType(type: String) {
        _orderType.value = type
    }

    fun setSelectedTime(time: String) {
        _selectedTime.value = time
    }

    fun setOrderNotes(notes: String) {
        _orderNotes.value = notes
    }

    // Checkout Summary Calcs
    val cartSubtotal: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTotal: StateFlow<Double> = combine(cartSubtotal, appliedCoupon) { subtotal, coupon ->
        if (subtotal == 0.0) return@combine 0.0
        var total = subtotal
        if (coupon != null) {
            if (coupon.second <= 1.0) {
                total -= (total * coupon.second)
            } else {
                total -= coupon.second
            }
        }
        if (total < 0.0) 0.0 else total
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun placeOrder(addressHe: String = "") {
        val items = cartItems.value
        if (items.isEmpty()) return

        val summary = items.joinToString(", ") { "${it.quantity}x ${it.nameHe}" }
        val finalPrice = cartTotal.value
        val type = orderType.value
        val time = selectedTime.value

        viewModelScope.launch {
            val newOrder = DeliOrder(
                itemsSummary = summary,
                totalPrice = finalPrice,
                orderType = type,
                selectedTime = time,
                status = "התקבלה"
            )
            repository.placeOrder(newOrder)
            
            // Add Loyalty Points (1 point for every 10 NIS spent)
            val earnedPoints = (finalPrice / 10).toInt()
            addPoints(earnedPoints)

            // Clear Cart and Navigate to success
            repository.clearCart()
            removeCoupon()
            _orderNotes.value = ""

            addNotification(
                "הזמנתך התקבלה!",
                "הזמנה עבור $type בשעה $time אושרה. נצברו $earnedPoints נקודות מועדון!"
            )
            
            navigateTo(Screen.Profile)
        }
    }

    // Loyalty / Club State
    private val _clubPoints = MutableStateFlow(180) // default points balance
    val clubPoints = _clubPoints.asStateFlow()

    fun addPoints(amount: Int) {
        _clubPoints.value += amount
    }

    // Notifications System
    data class DeliNotification(
        val title: String,
        val message: String,
        val timestamp: Long = System.currentTimeMillis(),
        val isRead: Boolean = false
    )

    private val _notificationsList = MutableStateFlow<List<DeliNotification>>(
        listOf(
            DeliNotification("ברוכים הבאים לבית המעדנייה!", "טעם של מסורת, איכות של היום. תהנו מחווית קנייה ייחודית וכשרות ללא פשרות."),
            DeliNotification("מבצע מיוחד לסופ''ש!", "קנו 2 חלות שבת ירושלמיות וקבלו סלט ביצים קטן מתנה! המבצע בתוקף בימי שישי בלבד.")
        )
    )
    val notificationsList = _notificationsList.asStateFlow()

    fun addNotification(title: String, message: String) {
        val newList = listOf(DeliNotification(title, message)) + _notificationsList.value
        _notificationsList.value = newList
    }

    fun markAllNotificationsAsRead() {
        _notificationsList.value = _notificationsList.value.map { it.copy(isRead = true) }
    }
}
