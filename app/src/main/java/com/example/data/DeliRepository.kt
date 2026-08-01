package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DeliRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val cartDao = db.cartDao()
    private val favoriteDao = db.favoriteDao()
    private val orderDao = db.orderDao()

    // 1. Static Catalog Access
    fun getCategories(): List<Category> = MockData.categories
    fun getProducts(): List<Product> = MockData.products
    fun getBranches(): List<Branch> = MockData.branches
    fun getCoupons(): List<Pair<String, String>> = MockData.coupons

    fun getProductsByCategory(categoryId: String): List<Product> {
        return MockData.products.filter { it.categoryId == categoryId }
    }

    fun getProductById(productId: String): Product? {
        return MockData.products.find { it.id == productId }
    }

    fun searchProducts(query: String): List<Product> {
        if (query.isBlank()) return emptyList()
        val trimmed = query.trim()
        return MockData.products.filter {
            it.nameHe.contains(trimmed, ignoreCase = true) ||
            it.descriptionHe.contains(trimmed, ignoreCase = true) ||
            it.ingredientsHe.contains(trimmed, ignoreCase = true) ||
            it.kosherHe.contains(trimmed, ignoreCase = true)
        }
    }

    // 2. Room Cart Operations
    val cartItems: Flow<List<CartItem>> = cartDao.getCartItems()

    suspend fun addToCart(product: Product, quantity: Int, notes: String = "") {
        val cartItem = CartItem(
            id = product.id,
            nameHe = product.nameHe,
            price = product.price,
            weightHe = product.weightHe,
            quantity = quantity,
            notes = notes,
            categoryId = product.categoryId
        )
        cartDao.insertOrUpdate(cartItem)
    }

    suspend fun updateCartQuantity(item: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.delete(item)
        } else {
            cartDao.update(item.copy(quantity = newQuantity))
        }
    }

    suspend fun removeFromCart(productId: String) {
        cartDao.deleteById(productId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    // 3. Room Favorites Operations
    val favoriteItems: Flow<List<FavoriteItem>> = favoriteDao.getFavoriteItems()

    suspend fun toggleFavorite(product: Product, isFav: Boolean) {
        if (isFav) {
            favoriteDao.insert(
                FavoriteItem(
                    id = product.id,
                    nameHe = product.nameHe,
                    price = product.price,
                    categoryId = product.categoryId
                )
            )
        } else {
            favoriteDao.deleteById(product.id)
        }
    }

    fun isProductFavorite(productId: String): Flow<Boolean> {
        return favoriteDao.isFavorite(productId)
    }

    // 4. Room Orders Operations
    val orderHistory: Flow<List<DeliOrder>> = orderDao.getOrders()

    suspend fun placeOrder(order: DeliOrder) {
        orderDao.insertOrder(order)
    }
}
