package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FormatUtils
import com.example.data.ForumCategories
import com.example.data.ForumPost
import com.example.data.ForumRepository
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutGoogle
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MetallicCard
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldTintBg
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftCrimson
import com.example.viewmodel.ForumUiState
import com.example.viewmodel.ForumViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

@Composable
fun ForumScreen(
    isOffline: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var authError by remember { mutableStateOf<String?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }
    var showAnalyzerSheet by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (!isOffline && currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("forum_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri", tint = GoldBright)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Deneyim Forumu", style = MaterialTheme.typography.titleLarge, color = IvoryText, fontWeight = FontWeight.Bold)
                Text("Yolcuların gerçek sınır, yakıt ve otel tecrübeleri", style = MaterialTheme.typography.labelSmall, color = SlateText)
            }
            IconButton(
                onClick = { showAnalyzerSheet = true },
                modifier = Modifier.testTag("forum_open_analyzer")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = "Yorum ve deneyim değerlendirici", tint = GoldBright)
            }
            IconButton(
                onClick = { showAnalyzerSheet = true },
                modifier = Modifier.testTag("forum_open_analyzer")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = "Yorum ve deneyim değerlendirici", tint = GoldBright)
            }
            if (currentUser != null) {
                IconButton(
                    onClick = {
                        signOutGoogle(credentialManager, scope) {
                            currentUser = null
                        }
                    },
                    modifier = Modifier.testTag("forum_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Çıkış yap", tint = SlateText)
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { showAnalyzerSheet = true }
                .testTag("forum_analyzer_banner"),
            shape = RoundedCornerShape(14.dp),
            color = GoldTintBg,
            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Facebook & Yolcu Yorumlarını Değerlendir",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Kaydedilen bağlantıyı açıp yorumları yapıştırarak özet çıkarın",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateText
                    )
                }
            }
        }

        if (currentUser == null) {
            ForumAuthGate(
                isOffline = isOffline,
                isLoading = isSigningIn,
                error = authError,
                onSignInClick = {
                    isSigningIn = true
                    authError = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isSigningIn = false
                            currentUser = Firebase.auth.currentUser
                        },
                        onAuthError = { msg ->
                            isSigningIn = false
                            authError = msg
                        },
                        scope = scope,
                        onAuthCancelled = { isSigningIn = false }
                    )
                }
            )
        } else {
            val uid = currentUser!!.uid
            key(uid) {
                val repo = remember(uid) { ForumRepository(context) }
                val vm: ForumViewModel = viewModel(
                    key = "forum_$uid",
                    factory = viewModelFactory {
                        initializer { ForumViewModel(repo) }
                    }
                )
                AuthenticatedForumContent(
                    currentUserId = uid,
                    viewModel = vm
                )
            }
        }
    }

    if (showAnalyzerSheet) {
        ExperienceAnalyzerSheet(onDismiss = { showAnalyzerSheet = false })
    }
}

@Composable
private fun ForumAuthGate(
    isOffline: Boolean,
    isLoading: Boolean,
    error: String?,
    onSignInClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GoldAccentCard {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(GoldTintBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Forum, contentDescription = null, tint = GoldBright, modifier = Modifier.size(30.dp))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Yolcu Topluluğuna Katılın",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Daha önce kendi aracıyla Umre'ye giden yolcuların sınır geçiş süresi, yakıt, otel ve yol tavsiyelerini okumak ve kendi deneyiminizi paylaşmak için Google hesabınızla giriş yapın.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateText
                )
                Spacer(modifier = Modifier.height(18.dp))
                GoldPrimaryButton(
                    text = if (isLoading) "Giriş Yapılıyor..." else "Google ile Giriş Yap",
                    icon = Icons.Rounded.Login,
                    enabled = !isLoading && !isOffline,
                    onClick = onSignInClick,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "forum_google_signin_button"
                )
            }
        }
        if (isOffline) {
            item {
                CrimsonAlertCard(
                    title = "İnternet Bağlantısı Yok",
                    message = "Forum paylaşımlarını görmek ve yeni deneyim yazmak için internet bağlantısı gerekir."
                )
            }
        }
        if (!error.isNullOrBlank()) {
            item {
                CrimsonAlertCard(title = "Giriş Hatası", message = error)
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedForumContent(
    currentUserId: String,
    viewModel: ForumViewModel
) {
    val postsState by viewModel.postsState.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val activePostId by viewModel.activePostId.collectAsStateWithLifecycle()
    val commentsState by viewModel.commentsState.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!actionError.isNullOrBlank()) {
                item {
                    CrimsonAlertCard(
                        title = "İşlem Uyarısı",
                        message = actionError!!
                    )
                }
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForumCategories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { viewModel.selectCategory(cat) },
                            label = { Text(cat, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MetallicGold,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
            }

            when (val state = postsState) {
                is ForumUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MetallicGold)
                        }
                    }
                }
                is ForumUiState.Error -> {
                    item {
                        CrimsonAlertCard(title = "Paylaşımlar Yüklenemedi", message = state.message)
                    }
                }
                is ForumUiState.Success -> {
                    val filtered = if (selectedCategory == "Tümü") state.data
                    else state.data.filter { it.category == selectedCategory }

                    if (filtered.isEmpty()) {
                        item {
                            MetallicCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Rounded.Forum, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(38.dp))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("İlk deneyimi siz paylaşın!", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Sağ alttaki '+' butonuna dokunarak sınır geçişi, otel veya yakıt tecrübelerinizi diğer yolcularla paylaşabilirsiniz.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateText
                                    )
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { post ->
                            val isLiked = likedIds.contains(post.id)
                            val isOwner = post.authorId == currentUserId
                            ForumPostCard(
                                post = post,
                                isLiked = isLiked,
                                isOwner = isOwner,
                                onOpenComments = { viewModel.openPost(post.id) },
                                onToggleLike = { viewModel.toggleLike(post) },
                                onDelete = { viewModel.deletePost(post.id) }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = MetallicGold,
            contentColor = ObsidianBlack,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("forum_new_post_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Yeni paylaşım ekle")
        }
    }

    if (showCreateDialog) {
        CreatePostDialog(
            isSubmitting = isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSubmit = { title, body, category, year, vehicle ->
                viewModel.createPost(title, body, category, year, vehicle) {
                    showCreateDialog = false
                }
            }
        )
    }

    val activePost = (postsState as? ForumUiState.Success)?.data?.firstOrNull { it.id == activePostId }
    if (activePost != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var commentText by remember(activePost.id) { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { viewModel.openPost(null) },
            sheetState = sheetState,
            containerColor = NavyElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(activePost.title, style = MaterialTheme.typography.titleMedium, color = GoldBright, fontWeight = FontWeight.Bold)
                Text(activePost.body, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                HorizontalDivider(color = NavyOutline)
                Text("Yorumlar (${activePost.commentsCount})", style = MaterialTheme.typography.titleSmall, color = IvoryText)

                when (val cState = commentsState) {
                    is ForumUiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = MetallicGold)
                    }
                    is ForumUiState.Error -> {
                        Text(cState.message, color = SoftCrimson, style = MaterialTheme.typography.bodySmall)
                    }
                    is ForumUiState.Success -> {
                        if (cState.data.isEmpty()) {
                            Text("Henüz yorum yapılmadı.", color = SlateText, style = MaterialTheme.typography.bodySmall)
                        } else {
                            cState.data.forEach { comment ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MidnightNavy,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(comment.authorName, style = MaterialTheme.typography.labelMedium, color = GoldBright)
                                            Text(comment.body, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                                        }
                                        if (comment.authorId == currentUserId) {
                                            IconButton(
                                                onClick = { viewModel.deleteComment(activePost.id, comment.id, activePost.commentsCount) }
                                            ) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Yorumu sil", tint = SoftCrimson, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Yorum yazın...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = NavyOutline
                        )
                    )
                    IconButton(
                        onClick = {
                            val txt = commentText.trim()
                            if (txt.length >= 2) {
                                viewModel.addComment(activePost.id, txt) { commentText = "" }
                            }
                        },
                        enabled = !isSubmitting
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MetallicGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Yorum gönder", tint = ObsidianBlack, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForumPostCard(
    post: ForumPost,
    isLiked: Boolean,
    isOwner: Boolean,
    onOpenComments: () -> Unit,
    onToggleLike: () -> Unit,
    onDelete: () -> Unit
) {
    MetallicCard(onClick = onOpenComments, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GoldTintBg,
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = post.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                if (post.vehicleType.isNotBlank()) {
                    Text(post.vehicleType, style = MaterialTheme.typography.labelSmall, color = SlateText)
                }
                if (post.travelYear.isNotBlank()) {
                    Text(post.travelYear, style = MaterialTheme.typography.labelSmall, color = SlateText)
                }
            }
            if (isOwner) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Paylaşımı sil", tint = SoftCrimson, modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(post.title, style = MaterialTheme.typography.titleMedium, color = IvoryText, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = post.body,
            style = MaterialTheme.typography.bodySmall,
            color = IvoryText.copy(alpha = 0.88f),
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${post.authorName} • ${post.createdAt?.toDate()?.time?.let { FormatUtils.formatShortDate(it) } ?: "Şimdi"}",
                style = MaterialTheme.typography.labelSmall,
                color = SlateText
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleLike() }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Beğen",
                        tint = if (isLiked) SoftCrimson else SlateText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(post.likesCount.toString(), style = MaterialTheme.typography.labelMedium, color = IvoryText)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenComments() }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "Yorumlar", tint = MetallicGold, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(post.commentsCount.toString(), style = MaterialTheme.typography.labelMedium, color = IvoryText)
                }
            }
        }
    }
}

@Composable
private fun CreatePostDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String) -> Unit
) {
    val cats = ForumCategories.filter { it != "Tümü" }
    var category by remember { mutableStateOf(cats.first()) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("2026") }
    var vehicle by remember { mutableStateOf("SUV") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        title = { Text("Deneyimini Paylaş", color = GoldBright, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    cats.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MetallicGold,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Başlık (en az 5 karakter)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Deneyiminiz (en az 10 karakter)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Yıl") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = vehicle,
                        onValueChange = { vehicle = it },
                        label = { Text("Araç Tipi") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = { onSubmit(title, body, category, year, vehicle) }
            ) {
                Text(if (isSubmitting) "Gönderiliyor..." else "Paylaş", color = GoldBright, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = SlateText) }
        }
    )
}
