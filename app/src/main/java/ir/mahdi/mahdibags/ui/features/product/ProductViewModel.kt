package ir.mahdi.mahdibags.ui.features.product

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.mahdi.mahdibags.model.data.Comment
import ir.mahdi.mahdibags.model.data.Product
import ir.mahdi.mahdibags.model.repository.cart.CartRepository
import ir.mahdi.mahdibags.model.repository.comment.CommentRepository
import ir.mahdi.mahdibags.model.repository.product.ProductRepository
import ir.mahdi.mahdibags.util.EMPTY_PRODUCT
import ir.mahdi.mahdibags.util.coroutineExceptionHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ProductViewModel(
    private val productRepository: ProductRepository,
    private val commentRepository: CommentRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    val thisProduct = mutableStateOf(EMPTY_PRODUCT)
    val comments = mutableStateOf(listOf<Comment>())
    val isAddingProduct = mutableStateOf(false)
    val badgeNumber = mutableStateOf(0)

    fun loadData(productId: String, isInternetConnected: Boolean) {

        loadProductFromCache(productId)

        if (isInternetConnected) {
            loadAllComments(productId)
            loadBadgeNumber()
        }

    }

    private fun loadProductFromCache(productId: String) {

        viewModelScope.launch(coroutineExceptionHandler) {
            thisProduct.value = productRepository.getProductById(productId)
        }

    }

    private fun loadBadgeNumber() {

        viewModelScope.launch(coroutineExceptionHandler) {
            badgeNumber.value = cartRepository.getCartSize()
        }

    }

    private fun loadAllComments(productId: String) {

        viewModelScope.launch(coroutineExceptionHandler) {
            comments.value = commentRepository.getAllComments(productId)
        }

    }

    fun addNewComment(productId: String, text: String, IsSuccess: (String) -> Unit) {
        viewModelScope.launch(coroutineExceptionHandler) {
            commentRepository.addNewComment(productId, text, IsSuccess)
            delay(100)
            comments.value = commentRepository.getAllComments(productId)
        }
    }

    fun rateProduct(productId: String, stars: Int, result: (String) -> Unit) {
        viewModelScope.launch(coroutineExceptionHandler) {
            val message = productRepository.rateProduct(productId, stars)
            productRepository.getAllProducts(true) // refresh the saved copy
            loadProductFromCache(productId)
            result(message)
        }
    }

    fun addProductToCart(productId: String , AddingToCartResult :(String) -> Unit) {

        viewModelScope.launch(coroutineExceptionHandler) {

            isAddingProduct.value = true

            val result = cartRepository.addToCart(productId)
            delay(500)

            isAddingProduct.value = false

            if(result) {
                AddingToCartResult.invoke("Product Added to Cart")
            } else {
                AddingToCartResult.invoke("Product not Added")
            }


        }

    }

}