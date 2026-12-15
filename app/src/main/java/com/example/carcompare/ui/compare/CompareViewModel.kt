package com.example.carcompare.ui.compare

import androidx.lifecycle.ViewModel
import com.example.carcompare.data.model.CarVariantItem
import com.example.carcompare.data.repository.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CompareUiState(
    val selectedCars: List<CarVariantItem> = listOf(
        CarRepository.sampleCars[0], // Corolla Cross
        CarRepository.sampleCars[1]  // Vezel e:HEV
    ),
    val expandedReviewCarId: Int? = null
)

class CompareViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CompareUiState())
    val uiState: StateFlow<CompareUiState> = _uiState.asStateFlow()

    fun setupComparisonForCar(carId: Int) {
        val car = CarRepository.getCarById(carId) ?: CarRepository.sampleCars[0]
        val rival = CarRepository.getRivalCarFor(carId) ?: CarRepository.sampleCars.first { it.id != car.id }
        _uiState.update {
            it.copy(selectedCars = listOf(car, rival))
        }
    }

    fun setupPair(carId1: Int, carId2: Int) {
        val car1 = CarRepository.getCarById(carId1) ?: CarRepository.sampleCars[0]
        val car2 = CarRepository.getCarById(carId2) ?: CarRepository.sampleCars[1]
        _uiState.update {
            it.copy(selectedCars = listOf(car1, car2))
        }
    }

    fun setupComparisonForCars(carIds: List<Int>) {
        val cars = carIds.distinct().mapNotNull { CarRepository.getCarById(it) }
        if (cars.size >= 2) _uiState.update { it.copy(selectedCars = cars) }
    }

    fun swapCarAt(index: Int, newCar: CarVariantItem) {
        _uiState.update { state ->
            val current = state.selectedCars.toMutableList()
            if (index in current.indices) {
                current[index] = newCar
            }
            state.copy(selectedCars = current)
        }
    }

    fun toggleReviewExpand(carId: Int) {
        _uiState.update { state ->
            val next = if (state.expandedReviewCarId == carId) null else carId
            state.copy(expandedReviewCarId = next)
        }
    }
}
