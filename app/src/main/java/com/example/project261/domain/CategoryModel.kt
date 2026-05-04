package com.example.project261.domain

import com.google.firebase.database.PropertyName

class CategoryModel {
    @PropertyName("Id")        var id: Int = 0
    @PropertyName("ImagePath") var imagePath: String = ""
    @PropertyName("Name")      var name: String = ""
}