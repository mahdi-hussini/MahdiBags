package ir.mahdi.mahdibags.ui.features.main

import ir.mahdi.mahdibags.model.data.Product

// Every product list of the shop. The values come from the server (sales, ratings, discounts).
enum class Section(val route: String, val title: String, val empty: String) {
    NEWEST("newest", "Newest", "No products yet"),
    BEST_SELLERS("bestsellers", "Best Sellers", "Nothing has been sold yet"),
    TOP_RATED("toprated", "Top Rated", "No product has been rated yet"),
    OFFERS("offers", "Special Offers", "No active discounts right now"),
    PREMIUM("premium", "Premium Collection", "No premium products yet"),
    RECENT("recent", "Recently Viewed", "You have not opened any product yet"),
    FAVORITES("favorites", "My Favorites", "Tap the heart on a product to save it");

    fun select(all: List<Product>): List<Product> = when (this) {
        NEWEST -> all.sortedByDescending { it.createdAt }
        BEST_SELLERS -> all.filter { (it.soldItem.toIntOrNull() ?: 0) > 0 }
            .sortedByDescending { it.soldItem.toIntOrNull() ?: 0 }
        TOP_RATED -> all.filter { it.ratingCount > 0 }
            .sortedWith(compareByDescending<Product> { it.rating }.thenByDescending { it.ratingCount })
        OFFERS -> all.filter { it.discount > 0 }.sortedByDescending { it.discount }
        PREMIUM -> all.filter { it.premium }
        RECENT -> RecentlyViewed.ids.mapNotNull { id -> all.firstOrNull { it.productId == id } }
        FAVORITES -> all.filter { it.productId in Favorites.ids }
    }

    companion object {
        fun from(route: String) = values().firstOrNull { it.route == route } ?: NEWEST
    }
}
