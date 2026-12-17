package ir.mahdi.mahdibags.model.repository.product

import ir.mahdi.mahdibags.model.data.Ads
import ir.mahdi.mahdibags.model.data.Product
import ir.mahdi.mahdibags.model.db.ProductDao
import ir.mahdi.mahdibags.model.net.ApiService

class ProductRepositoryImpl(
    private val apiService: ApiService,
    private val productDao: ProductDao
) : ProductRepository {

    override suspend fun getAllProducts(isInternetConnected: Boolean): List<Product> {

        if (isInternetConnected) {

            // get data from net
            val dataFromServer = apiService.getAllProducts()
            if (dataFromServer.success) {
                productDao.deleteAll() // drop products deleted on the server
                productDao.insertOrUpdate(dataFromServer.products)
                return dataFromServer.products
            }

        } else {

            // get data from local
            return productDao.getAll()

        }

        return listOf()
    }

    override suspend fun getAllAds(isInternetConnected: Boolean): List<Ads> {

        if (isInternetConnected) {

            // get ads

            val dataFromServer = apiService.getAllAds()
            if (dataFromServer.success) {
                return dataFromServer.ads
            }

        }


        return listOf()
    }

    override suspend fun getAllProductsByCategory(category: String): List<Product> {
        return productDao.getAllByCategory(category)
    }

    override suspend fun rateProduct(productId: String, stars: Int): String {
        val body = com.google.gson.JsonObject().apply {
            addProperty("productId", productId)
            addProperty("stars", stars)
        }
        return apiService.rateProduct(body).get("message").asString
    }

    override suspend fun getProductById(productId: String): Product {
        return productDao.getProductById(productId)
    }


}