package com.example.project261.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.project261.domain.CategoryModel
import com.example.project261.domain.FoodModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainRepository {
    private val firebaseDatabase = FirebaseDatabase.getInstance()

    // Cache — ek baar load hone ke baad dobara nahi load hoga
    private val categoriesCache = MutableLiveData<MutableList<CategoryModel>>()
    private val bestFoodCache   = MutableLiveData<MutableList<FoodModel>>()

    fun loadCategory(): LiveData<MutableList<CategoryModel>> {
        if (categoriesCache.value != null) return categoriesCache
        firebaseDatabase.getReference("Category")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<CategoryModel>()
                    for (childSnapshot in snapshot.children) {
                        val item = childSnapshot.getValue(CategoryModel::class.java)
                        if (item != null) list.add(item)
                    }
                    categoriesCache.value = list.toMutableList()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        return categoriesCache
    }

    fun loadBestFood(): LiveData<MutableList<FoodModel>> {
        if (bestFoodCache.value != null) return bestFoodCache
        firebaseDatabase.getReference("Foods")
            .orderByChild("BestFood").equalTo(true)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<FoodModel>()
                    for (childSnapshot in snapshot.children) {
                        val item = childSnapshot.getValue(FoodModel::class.java)
                        if (item != null) list.add(item)
                    }
                    bestFoodCache.value = list.toMutableList()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        return bestFoodCache
    }

    fun loadfiltered(id: String): LiveData<MutableList<FoodModel>> {
        val liveData = MutableLiveData<MutableList<FoodModel>>()
        firebaseDatabase.getReference("Foods")
            .orderByChild("CategoryId").equalTo(id)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<FoodModel>()
                    for (childSnapshot in snapshot.children) {
                        val item = childSnapshot.getValue(FoodModel::class.java)
                        if (item != null) list.add(item)
                    }
                    liveData.value = list.toMutableList()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        return liveData
    }
}