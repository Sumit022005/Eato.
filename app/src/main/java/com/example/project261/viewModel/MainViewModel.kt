package com.example.project261

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.project261.domain.CategoryModel
import com.example.project261.domain.FoodModel
import com.example.project261.repository.MainRepository

class MainViewModel : ViewModel() {
    private val repository = MainRepository()

    val categories: LiveData<MutableList<CategoryModel>> = repository.loadCategory()
    val bestFood: LiveData<MutableList<FoodModel>> = repository.loadBestFood()

    private val _selectedFood = MutableLiveData<FoodModel?>()
    val selectedFood: LiveData<FoodModel?> = _selectedFood

    fun selectFood(food: FoodModel?) {
        _selectedFood.value = food
    }

    fun loadfiltered(id: String): LiveData<MutableList<FoodModel>> {
        return repository.loadfiltered(id)
    }

    fun loadFiltered(id: String): LiveData<MutableList<FoodModel>> {
        return repository.loadfiltered(id)
    }
}