package com.cekdapur.app.data.repository

import com.cekdapur.app.data.model.FoodItem
import com.cekdapur.app.data.remote.AnonymousAuth
import java.util.UUID

object FoodTest {

    suspend fun insertDummyFood() {
        val userId = AnonymousAuth.ensureAnonymousUser()

        val dummyFood = FoodItem(
            id = UUID.randomUUID().toString(),
            userId = userId,
            name = "Susu UHT",
            category = "Minuman",
            quantity = 2.0,
            unit = "kotak",
            expiryDate = "2026-12-25",
            storageLocation = "Kulkas",
            notes = "Dummy testing",
            isDemo = true
        )

        FoodRepository.addFoodItem(dummyFood)
    }
}