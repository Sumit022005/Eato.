package com.example.project261.domain

import com.google.firebase.database.PropertyName
import java.io.Serializable

class FoodModel : Serializable {
    @PropertyName("BestFood")     var bestFood: Boolean = false
    @PropertyName("CategoryId")   var categoryId: String = ""
    @PropertyName("Description")  var description: String = ""
    @PropertyName("Id")           var id: Int = 0
    @PropertyName("ImagePath")    var imagePath: String = ""
    @PropertyName("LocationId")   var locationId: Int = 0
    @PropertyName("Price")        var price: Double = 0.0
    @PropertyName("PriceId")      var priceId: Int = 0
    @PropertyName("Star")         var star: Double = 0.0
    @PropertyName("TimeId")       var timeId: Int = 0
    @PropertyName("TimeValue")    var timeValue: Int = 0
    @PropertyName("Title")        var title: String = ""
    @PropertyName("Calorie")      var calorie: Int = 0

    // ✅ Fix: Removed @PropertyName — this field is local only (not in Firebase)
    // Gson was ignoring it during TinyDB save/load, causing numberInCart to always be 0
    var numberInCart: Int = 0

    // Not stored in Firebase - managed locally
    @Transient var isFavorite: Boolean = false
}