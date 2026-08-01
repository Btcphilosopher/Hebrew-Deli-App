package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

data class Category(
    val id: String,
    val nameHe: String,
    val iconName: String,
    val descriptionHe: String
) : Serializable

data class Product(
    val id: String,
    val nameHe: String,
    val categoryId: String,
    val descriptionHe: String,
    val ingredientsHe: String,
    val nutritionHe: String,
    val weightHe: String,
    val price: Double,
    val kosherHe: String,
    val imageUrl: String = ""
) : Serializable

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey val id: String, // Product ID
    val nameHe: String,
    val price: Double,
    val weightHe: String,
    val quantity: Int,
    val notes: String = "",
    val categoryId: String
)

@Entity(tableName = "favorite_items")
data class FavoriteItem(
    @PrimaryKey val id: String, // Product ID
    val nameHe: String,
    val price: Double,
    val categoryId: String
)

@Entity(tableName = "deli_orders")
data class DeliOrder(
    @PrimaryKey(autoGenerate = true) val orderId: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val itemsSummary: String, // E.g., "3x פסטרמה סיילו, 1x חלה מתוקה"
    val totalPrice: Double,
    val orderType: String, // "איסוף עצמי" or "משלוח"
    val selectedTime: String,
    val status: String // "התקבלה", "בהכנה", "מוכן לאיסוף", "בדרך אליך", "נמסר"
)

data class Branch(
    val id: String,
    val nameHe: String,
    val cityHe: String,
    val addressHe: String,
    val phone: String,
    val hoursHe: String,
    val parkingHe: String,
    val accessibilityHe: String,
    val descriptionHe: String,
    val latitude: Double,
    val longitude: Double
)
