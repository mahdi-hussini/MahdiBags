package ir.mahdi.mahdibags.di

import android.content.Context
import androidx.room.Room
import ir.mahdi.mahdibags.model.db.AppDatabase
import ir.mahdi.mahdibags.model.net.createApiService
import ir.mahdi.mahdibags.model.repository.cart.CartRepository
import ir.mahdi.mahdibags.model.repository.cart.CartRepositoryImpl
import ir.mahdi.mahdibags.model.repository.comment.CommentRepository
import ir.mahdi.mahdibags.model.repository.comment.CommentRepositoryImpl
import ir.mahdi.mahdibags.model.repository.product.ProductRepository
import ir.mahdi.mahdibags.model.repository.product.ProductRepositoryImpl
import ir.mahdi.mahdibags.model.repository.user.UserRepository
import ir.mahdi.mahdibags.model.repository.user.UserRepositoryImpl
import ir.mahdi.mahdibags.ui.features.cart.CategoryViewModel
import ir.mahdi.mahdibags.ui.features.category.CartViewModel
import ir.mahdi.mahdibags.ui.features.main.MainViewModel
import ir.mahdi.mahdibags.ui.features.product.ProductViewModel
import ir.mahdi.mahdibags.ui.features.profile.ProfileViewModel
import ir.mahdi.mahdibags.ui.features.signIn.SignInViewModel
import ir.mahdi.mahdibags.ui.features.signUp.SignUpViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val myModules = module {

    single { androidContext().getSharedPreferences("data", Context.MODE_PRIVATE) }
    single { createApiService() }

    single { Room.databaseBuilder(androidContext(), AppDatabase::class.java, "app_dataBase.db")
        .fallbackToDestructiveMigration() // the table is only a cache of the server
        .build() }

    single<UserRepository> { UserRepositoryImpl(get(), get()) }
    single<ProductRepository> { ProductRepositoryImpl(get(), get<AppDatabase>().productDao()) }
    single<CommentRepository> { CommentRepositoryImpl(get()) }
    single<CartRepository> { CartRepositoryImpl(get() , get()) }

 viewModel { CategoryViewModel(get()) }
    viewModel { ProfileViewModel(get()) }
    viewModel { ProductViewModel(get(), get(), get()) }
    viewModel { SignUpViewModel(get()) }
    viewModel { SignInViewModel(get()) }
    viewModel { (isNetConnected: Boolean) -> MainViewModel(get(), get() , isNetConnected) }
    viewModel { CartViewModel(get() , get()) }

}