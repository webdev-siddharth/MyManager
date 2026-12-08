package com.core2studio.mymanager.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.core2studio.mymanager.MyManagerApplication
import com.core2studio.mymanager.R
import com.core2studio.mymanager.data.auth.AuthRepository
import com.core2studio.mymanager.data.local.entity.Client
import com.core2studio.mymanager.data.local.entity.Product
import com.core2studio.mymanager.data.firestore.SyncManager
import com.core2studio.mymanager.data.repository.ClientRepository
import com.core2studio.mymanager.data.repository.OrderRepository
import com.core2studio.mymanager.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class DashboardUiState(
    val totalRevenue: Double = 0.0,
    val pendingBalance: Double = 0.0,
    val orderCount: Int = 0,
    val completedCount: Int = 0,
    val recentProducts: List<Product> = emptyList(),
    val totalProductCount: Int = 0,
    val clients: Map<String, Client> = emptyMap(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

class DashboardViewModel(
    private val orderRepository: OrderRepository,
    private val clientRepository: ClientRepository,
    private val productRepository: ProductRepository,
    private val syncManager: SyncManager,
    private val authRepository: AuthRepository,
    private val context: MyManagerApplication,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            launch {
                combine(
                    orderRepository.getTotalRevenue(),
                    orderRepository.getPendingBalance(),
                    orderRepository.getOrderCount(),
                    orderRepository.getCompletedCount()
                ) { revenue, pending, orderCount, completedCount ->
                    Stats(revenue ?: 0.0, pending ?: 0.0, orderCount, completedCount)
                }.collect { stats ->
                    _uiState.value = _uiState.value.copy(
                        totalRevenue = stats.totalRevenue,
                        pendingBalance = stats.pendingBalance,
                        orderCount = stats.orderCount,
                        completedCount = stats.completedCount,
                        isLoading = false
                    )
                }
            }
            launch {
                productRepository.getRecentProducts().collect { products ->
                    _uiState.value = _uiState.value.copy(recentProducts = products)
                }
            }
            launch {
                productRepository.getAllProducts().collect { allProducts ->
                    _uiState.value = _uiState.value.copy(totalProductCount = allProducts.size)
                }
            }
            launch {
                clientRepository.getAllClients().collect { clientList ->
                    _uiState.value = _uiState.value.copy(
                        clients = clientList.associateBy { it.id }
                    )
                }
            }
        }
    }

    fun refresh() {
        val uid = authRepository.userId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true, errorMessage = null)
            syncManager.syncAllFromFirestore(uid)
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        errorMessage = context.getString(R.string.dashboard_sync_failed)
                    )
                }
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isRefreshing = false)
                }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private data class Stats(
        val totalRevenue: Double,
        val pendingBalance: Double,
        val orderCount: Int,
        val completedCount: Int
    )
}
