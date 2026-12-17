package ir.mahdi.mahdibags.model.repository.comment

import ir.mahdi.mahdibags.model.data.Comment

interface CommentRepository {

    suspend fun getAllComments(productId :String) :List<Comment>
    suspend fun addNewComment(productId: String , text :String , IsSuccess :(String) -> Unit)

}