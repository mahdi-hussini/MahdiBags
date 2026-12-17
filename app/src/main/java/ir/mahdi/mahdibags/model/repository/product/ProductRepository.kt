package ir.mahdi.mahdibags.model.repository.product

import ir.mahdi.mahdibags.model.data.Ads
import ir.mahdi.mahdibags.model.data.Product

interface ProductRepository {

    suspend fun getAllProducts(isInternetConnected :Boolean): List<Product>
    suspend fun getAllAds(isInternetConnected :Boolean): List<Ads>
    suspend fun getAllProductsByCategory(category :String) :List<Product>
    suspend fun getProductById(productId :String) :Product
    suspend fun rateProduct(productId: String, stars: Int): String

}