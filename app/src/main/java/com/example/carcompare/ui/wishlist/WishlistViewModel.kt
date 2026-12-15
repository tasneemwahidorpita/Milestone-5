package com.example.carcompare.ui.wishlist

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.carcompare.data.model.CarVariantItem
import com.example.carcompare.data.repository.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class WishlistUiState(
    val wishlistCarIds: Set<Int> = emptySet(), // STARTS 100% EMPTY FOR ALL NEW USERS & GUESTS
    val selectedForCompareIds: Set<Int> = emptySet(),
    val activeTab: String = "Wishlist",
    val currentUserId: String? = null
)

class WishlistViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState: StateFlow<WishlistUiState> = _uiState.asStateFlow()

    fun loadWishlistForUser(userId: String?, context: Context) {
        val prefs = context.getSharedPreferences("car_compare_prefs", Context.MODE_PRIVATE)
        val isGuest = userId.isNullOrEmpty() || userId.startsWith("guest")

        val savedSet = if (!isGuest && userId != null) {
            val savedStr = prefs.getString("wishlist_$userId", "") ?: ""
            if (savedStr.isNotEmpty()) {
                savedStr.split(",").mapNotNull { it.toIntOrNull() }.toSet()
            } else {
                emptySet() // First time logged-in user starts with 0 items!
            }
        } else {
            emptySet() // Guest user always starts with 0 items on new session!
        }

        _uiState.update {
            it.copy(
                currentUserId = userId,
                wishlistCarIds = savedSet,
                selectedForCompareIds = savedSet.take(2).toSet()
            )
        }
    }

    fun toggleWishlist(carId: Int, context: Context) {
        _uiState.update { state ->
            val updated = state.wishlistCarIds.toMutableSet()
            if (updated.contains(carId)) {
                updated.remove(carId)
            } else {
                updated.add(carId)
            }

            // Persist for logged-in user
            val userId = state.currentUserId
            val isGuest = userId.isNullOrEmpty() || userId.startsWith("guest")
            if (!isGuest && userId != null) {
                val prefs = context.getSharedPreferences("car_compare_prefs", Context.MODE_PRIVATE)
                prefs.edit().putString("wishlist_$userId", updated.joinToString(",")).apply()
            }

            val updatedCompare = state.selectedForCompareIds.filter { updated.contains(it) }.toSet()
            state.copy(
                wishlistCarIds = updated,
                selectedForCompareIds = if (updatedCompare.isEmpty() && updated.isNotEmpty()) updated.take(2).toSet() else updatedCompare
            )
        }
    }

    fun toggleSelectForCompare(carId: Int) {
        _uiState.update { state ->
            val updated = state.selectedForCompareIds.toMutableSet()
            if (updated.contains(carId)) {
                updated.remove(carId)
            } else {
                if (updated.size < 2) {
                    updated.add(carId)
                }
            }
            state.copy(selectedForCompareIds = updated)
        }
    }

    fun toggleSelectAll() {
        _uiState.update { state ->
            val allWishlistIds = state.wishlistCarIds
            val isAllSelected = state.selectedForCompareIds.size == allWishlistIds.size && allWishlistIds.isNotEmpty()
            if (isAllSelected) {
                state.copy(selectedForCompareIds = emptySet())
            } else {
                state.copy(selectedForCompareIds = allWishlistIds.take(2).toSet())
            }
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedForCompareIds = emptySet()) }
    }

    fun removeFromWishlist(carId: Int, context: Context) {
        toggleWishlist(carId, context)
    }

    fun getWishlistCars(): List<CarVariantItem> {
        val ids = _uiState.value.wishlistCarIds
        return CarRepository.sampleCars.filter { ids.contains(it.id) }
    }
}
