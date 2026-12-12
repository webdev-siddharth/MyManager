package com.core2studio.mymanager.ui.screens.products

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.core2studio.mymanager.MyManagerApplication
import com.core2studio.mymanager.R
import com.core2studio.mymanager.data.auth.AuthRepository
import com.core2studio.mymanager.data.auth.UserProfileRepository
import com.core2studio.mymanager.data.firestore.FirestoreProductRepository
import com.core2studio.mymanager.data.local.entity.Product
import com.core2studio.mymanager.data.repository.CategoryRepository
import com.core2studio.mymanager.data.repository.ProductRepository
import com.core2studio.mymanager.data.repository.ProductShareGenerator
import com.core2studio.mymanager.data.storage.CloudCleanupClient
import com.core2studio.mymanager.data.storage.CloudinaryStorage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val categoryName: String = "",
    val isLoading: Boolean = true,
    val selectedProduct: Product? = null,
    val isDetailLoading: Boolean = true,
    val errorMessage: String? = null
)

data class ShareUiState(
    val shareUri: Uri? = null,
    val isSharing: Boolean = false
)

class ProductViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val firestoreProductRepository: FirestoreProductRepository,
    private val authRepository: AuthRepository,
    private val cloudinaryStorage: CloudinaryStorage,
    private val cloudCleanupClient: CloudCleanupClient,
    private val shareGenerator: ProductShareGenerator,
    private val userProfileRepository: UserProfileRepository,
    private val context: MyManagerApplication,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    private val _shareUiState = MutableStateFlow(ShareUiState())
    val shareUiState: StateFlow<ShareUiState> = _shareUiState.asStateFlow()

    private var loadProductsJob: Job? = null

    fun loadProducts(categoryId: String) {
        loadProductsJob?.cancel()
        loadProductsJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                products = emptyList(),
                isLoading = true
            )
            val category = categoryRepository.getCategoryById(categoryId)
            _uiState.value = _uiState.value.copy(
                categoryName = category?.name ?: context.getString(R.string.products_title)
            )

            productRepository.getProductsByCategory(categoryId).collect { products ->
                _uiState.value = _uiState.value.copy(products = products, isLoading = false)
            }
        }
    }

    fun loadProductDetail(productId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedProduct = null,
                isDetailLoading = true
            )
            val product = productRepository.getProductById(productId)
            _uiState.value = _uiState.value.copy(
                selectedProduct = product,
                isDetailLoading = false
            )
        }
    }

    fun addProduct(
        categoryId: String,
        name: String,
        description: String,
        price: Double,
        imageUris: List<Uri>,
        context: Context,
        hsnSacCode: String = "",
        hsnSacType: String = "HSN"
    ) {
        viewModelScope.launch {
            val uid = authRepository.userId ?: return@launch
            val productId = UUID.randomUUID().toString()

            val urls = mutableListOf<String>()
            val publicIds = mutableListOf<String>()
            val errors = mutableListOf<String>()
            for (uri in imageUris) {
                cloudinaryStorage.uploadImage(uri, context, uid)
                    .onSuccess { (url, publicId) ->
                        urls.add(url)
                        publicIds.add(publicId)
                    }
                    .onFailure { e ->
                        errors.add(e.message ?: context.getString(R.string.product_unknown_error))
                    }
            }

            firestoreProductRepository.insertProduct(
                uid,
                Product(
                    id = productId,
                    categoryId = categoryId,
                    name = name,
                    description = description,
                    price = price,
                    imageUrls = urls,
                    cloudinaryPublicIds = publicIds,
                    hsnSacCode = hsnSacCode,
                    hsnSacType = hsnSacType
                )
            ).onFailure { e ->
                Log.e(TAG, "Failed to add product", e)
                _uiState.value = _uiState.value.copy(errorMessage = context.getString(R.string.product_save_failed, e.message ?: ""))
            }
        }
    }

    fun addImagesToProduct(product: Product, imageUris: List<Uri>, context: Context) {
        viewModelScope.launch {
            val uid = authRepository.userId ?: return@launch

            val newUrls = mutableListOf<String>()
            val newPublicIds = mutableListOf<String>()
            for (uri in imageUris) {
                cloudinaryStorage.uploadImage(uri, context, uid)
                    .onSuccess { (url, publicId) ->
                        newUrls.add(url)
                        newPublicIds.add(publicId)
                    }
                    .onFailure { e ->
                        Log.e(TAG, "Image upload failed", e)
                    }
            }

            if (newUrls.isNotEmpty()) {
                val updated = product.copy(
                    imageUrls = product.imageUrls + newUrls,
                    cloudinaryPublicIds = product.cloudinaryPublicIds + newPublicIds
                )
                firestoreProductRepository.updateProduct(uid, updated).onFailure { e ->
                    Log.e(TAG, "Failed to add images", e)
                    _uiState.value = _uiState.value.copy(errorMessage = context.getString(R.string.product_update_failed, e.message ?: ""))
                }
            }
        }
    }

    fun removeImageFromProduct(product: Product, imageUrl: String) {
        viewModelScope.launch {
            val uid = authRepository.userId ?: return@launch
            val index = product.imageUrls.indexOf(imageUrl)
            val newUrls = product.imageUrls.toMutableList().apply { remove(imageUrl) }
            val newPublicIds = product.cloudinaryPublicIds.toMutableList().apply {
                if (index in indices) removeAt(index)
            }
            val updated = product.copy(
                imageUrls = newUrls,
                cloudinaryPublicIds = newPublicIds
            )
            val removedPublicId = product.cloudinaryPublicIds.getOrNull(index)
            firestoreProductRepository.updateProduct(uid, updated)
                .onSuccess {
                    if (removedPublicId != null) {
                        deleteCloudAssets(listOf(removedPublicId))
                    }
                }
                .onFailure { e ->
                    Log.e(TAG, "Failed to remove image", e)
                    _uiState.value = _uiState.value.copy(errorMessage = context.getString(R.string.product_update_failed, e.message ?: ""))
                }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            val uid = authRepository.userId ?: return@launch
            firestoreProductRepository.deleteProduct(uid, product)
                .onSuccess {
                    deleteCloudAssets(product.cloudinaryPublicIds)
                }
                .onFailure { e ->
                    Log.e(TAG, "Failed to delete product", e)
                    _uiState.value = _uiState.value.copy(errorMessage = context.getString(R.string.product_delete_failed, e.message ?: ""))
                }
        }
    }

    fun deleteProducts(products: List<Product>) {
        viewModelScope.launch {
            val uid = authRepository.userId ?: return@launch
            val deletedPublicIds = mutableListOf<String>()
            products.forEach { product ->
                firestoreProductRepository.deleteProduct(uid, product)
                    .onSuccess {
                        deletedPublicIds.addAll(product.cloudinaryPublicIds)
                    }
                    .onFailure { e ->
                        Log.e(TAG, "Failed to delete product: ${product.name}", e)
                    }
            }
            deleteCloudAssets(deletedPublicIds)
        }
    }

    /** Best-effort removal of Cloudinary assets after their Firestore references are gone. */
    private suspend fun deleteCloudAssets(publicIds: List<String>) {
        if (publicIds.isEmpty()) return
        val token = authRepository.getIdToken().getOrElse { e ->
            Log.w(TAG, "Skipping Cloudinary cleanup: no ID token", e)
            return
        }
        cloudCleanupClient.deleteAssets(token, publicIds)
            .onFailure { e -> Log.w(TAG, "Cloudinary cleanup failed", e) }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            val uid = authRepository.userId ?: return@launch
            firestoreProductRepository.updateProduct(uid, product).onFailure { e ->
                Log.e(TAG, "Failed to update product", e)
                _uiState.value = _uiState.value.copy(errorMessage = context.getString(R.string.product_update_failed, e.message ?: ""))
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun shareProduct(context: Context, product: Product) {
        viewModelScope.launch {
            _shareUiState.value = _shareUiState.value.copy(isSharing = true)
            val prefs = getBusinessPrefs(context)
            val uri = shareGenerator.generateSingleProductPdf(
                product = product,
                businessName = prefs.name,
                businessEmail = prefs.email,
                businessPhone = prefs.phone,
                businessAddress = prefs.address,
                businessWebsite = prefs.website
            )
            _shareUiState.value = _shareUiState.value.copy(shareUri = uri, isSharing = false)
        }
    }

    fun shareProducts(context: Context, products: List<Product>) {
        viewModelScope.launch {
            _shareUiState.value = _shareUiState.value.copy(isSharing = true)
            val prefs = getBusinessPrefs(context)
            val uri = shareGenerator.generateMultiProductPdf(
                products = products,
                businessName = prefs.name,
                businessEmail = prefs.email,
                businessPhone = prefs.phone,
                businessAddress = prefs.address,
                businessWebsite = prefs.website
            )
            _shareUiState.value = _shareUiState.value.copy(shareUri = uri, isSharing = false)
        }
    }

    fun clearShareUri() {
        _shareUiState.value = _shareUiState.value.copy(shareUri = null)
    }

    private suspend fun getBusinessPrefs(context: Context): BusinessPrefs {
        val uid = authRepository.userId ?: return BusinessPrefs("", "", "", "", "")

        val prefs: SharedPreferences = context.getSharedPreferences(
            "mymanager_settings_$uid",
            Context.MODE_PRIVATE
        )

        val name = prefs.getString("business_name", "") ?: ""
        val email = prefs.getString("business_email", "") ?: ""
        val phone = prefs.getString("business_phone", "") ?: ""
        val address = prefs.getString("business_address", "") ?: ""
        val website = prefs.getString("business_website", "") ?: ""

        if (name.isNotBlank() || email.isNotBlank() || phone.isNotBlank() || address.isNotBlank()) {
            return BusinessPrefs(name, email, phone, address, website)
        }

        return try {
            val profile = userProfileRepository.getProfile(uid)
            BusinessPrefs(
                name = profile?.businessName ?: "",
                email = profile?.businessEmail ?: "",
                phone = profile?.businessPhone ?: "",
                address = profile?.businessAddress ?: "",
                website = profile?.website ?: ""
            )
        } catch (e: Exception) {
            BusinessPrefs("", "", "", "", "")
        }
    }

    private data class BusinessPrefs(
        val name: String,
        val email: String,
        val phone: String,
        val address: String,
        val website: String
    )

    companion object {
        private const val TAG = "ProductViewModel"
    }
}
