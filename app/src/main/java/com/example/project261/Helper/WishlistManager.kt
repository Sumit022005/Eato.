package com.example.project261.Helper

import android.content.Context
import com.example.project261.domain.FoodModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class WishlistManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("wishlist_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val KEY = "wishlist_items"

    fun getWishlist(): ArrayList<FoodModel> {
        val json = prefs.getString(KEY, null) ?: return arrayListOf()
        return try {
            val type = object : TypeToken<ArrayList<FoodModel>>() {}.type
            gson.fromJson(json, type) ?: arrayListOf()
        } catch (e: Exception) {
            arrayListOf()
        }
    }

    fun isInWishlist(food: FoodModel): Boolean {
        return getWishlist().any { it.id == food.id && it.title == food.title }
    }

    fun addToWishlist(food: FoodModel) {
        val list = getWishlist()
        if (!isInWishlist(food)) {
            list.add(food)
            save(list)
        }
    }

    fun removeFromWishlist(food: FoodModel) {
        val list = getWishlist()
        list.removeAll { it.id == food.id && it.title == food.title }
        save(list)
    }

    fun toggleWishlist(food: FoodModel): Boolean {
        return if (isInWishlist(food)) {
            removeFromWishlist(food)
            false
        } else {
            addToWishlist(food)
            true
        }
    }

    private fun save(list: ArrayList<FoodModel>) {
        prefs.edit().putString(KEY, gson.toJson(list)).apply()
    }
}