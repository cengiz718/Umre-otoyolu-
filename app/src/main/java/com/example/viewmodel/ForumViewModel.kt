package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ForumComment
import com.example.data.ForumPost
import com.example.data.ForumRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ForumUiState<out T> {
    data object Loading : ForumUiState<Nothing>
    data class Success<T>(val data: T) : ForumUiState<T>
    data class Error(val message: String) : ForumUiState<Nothing>
}

class ForumViewModel(
    private val repository: ForumRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("Tümü")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _activePostId = MutableStateFlow<String?>(null)
    val activePostId: StateFlow<String?> = _activePostId.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    val postsState: StateFlow<ForumUiState<List<ForumPost>>> = repository.observePosts()
        .map<List<ForumPost>, ForumUiState<List<ForumPost>>> { ForumUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(ForumUiState.Error(rootError.message ?: "Paylaşımlar yüklenemedi."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ForumUiState.Loading)

    val likedPostIds: StateFlow<Set<String>> = repository.observeLikedPostIds()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    @OptIn(ExperimentalCoroutinesApi::class)
    val commentsState: StateFlow<ForumUiState<List<ForumComment>>> = _activePostId
        .flatMapLatest { postId ->
            if (postId.isNullOrBlank()) {
                flowOf(ForumUiState.Success(emptyList()))
            } else {
                repository.observeComments(postId)
                    .map<List<ForumComment>, ForumUiState<List<ForumComment>>> { ForumUiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        emit(ForumUiState.Error(rootError.message ?: "Yorumlar yüklenemedi."))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ForumUiState.Success(emptyList()))

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun openPost(postId: String?) {
        _activePostId.value = postId
    }

    fun clearError() {
        _actionError.value = null
    }

    fun createPost(
        title: String,
        body: String,
        category: String,
        travelYear: String,
        vehicleType: String,
        onSuccess: () -> Unit
    ) {
        if (title.trim().length < 5) {
            _actionError.value = "Başlık en az 5 karakter olmalıdır."
            return
        }
        if (body.trim().length < 10) {
            _actionError.value = "Deneyim metni en az 10 karakter olmalıdır."
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.createPost(title, body, category, travelYear, vehicleType)
            _isSubmitting.value = false
            result.onSuccess {
                onSuccess()
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Paylaşım gönderilemedi."
            }
        }
    }

    fun deletePost(postId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.deletePost(postId)
            result.onSuccess {
                if (_activePostId.value == postId) _activePostId.value = null
                onSuccess()
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Paylaşım silinemedi."
            }
        }
    }

    fun toggleLike(post: ForumPost) {
        val currentlyLiked = likedPostIds.value.contains(post.id)
        viewModelScope.launch {
            val result = repository.toggleLike(post, currentlyLiked)
            result.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Beğeni güncellenemedi."
            }
        }
    }

    fun addComment(postId: String, body: String, onSuccess: () -> Unit) {
        if (body.trim().length < 2) {
            _actionError.value = "Yorum en az 2 karakter olmalıdır."
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.addComment(postId, body)
            _isSubmitting.value = false
            result.onSuccess {
                onSuccess()
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Yorum gönderilemedi."
            }
        }
    }

    fun deleteComment(postId: String, commentId: String, currentCommentsCount: Long) {
        viewModelScope.launch {
            val result = repository.deleteComment(postId, commentId, currentCommentsCount)
            result.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Yorum silinemedi."
            }
        }
    }
}
