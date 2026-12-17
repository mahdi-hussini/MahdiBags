package ir.mahdi.mahdibags.model.data

import androidx.room.Entity
import androidx.room.PrimaryKey

data class ProductResponse(
    val success: Boolean,
    val products: List<Product>
)

@Entity("product_table")
data class Product(

    @PrimaryKey
    val productId: String,

    val name: String,
    val imgUrl: String,
    val detailText: String,
    val price: String,
    val soldItem: String,
    val category: String,
    val material: String,
    val tags: String,
    val quantity: String?,
    // real values calculated by the server
    val rating: Float = 0f,
    val ratingCount: Int = 0,
    val discount: Int = 0,
    val oldPrice: String = "",
    val premium: Boolean = false,
    val createdAt: Long = 0

)