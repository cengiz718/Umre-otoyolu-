package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.data.FormatUtils
import com.example.data.GroupMemberLocation
import com.example.data.GroupSafetyRepository
import com.example.data.TravelGroup
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.onGoogleSignInClicked
import com.example.ui.components.CrimsonAlertCard
import com.example.ui.components.GoldAccentCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MetallicCard
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldTintBg
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftCrimson
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun GroupSafetyScreen(
    isDeviceOnline: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null && isDeviceOnline) {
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
        Surface(color = MidnightNavy, shadowElevation = 6.dp) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("group_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri", tint = GoldBright)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Grup & Arkadaş Konumu",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Davet koduyla güvenli karşılıklı takip",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateText
                        )
                    }
                }
                HorizontalDivider(color = MetallicGold.copy(alpha = 0.25f))
            }
        }

        val uid = currentUser?.uid
        if (uid.isNullOrBlank()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                GoldAccentCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(EmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(30.dp))
                        }
                        Text(
                            text = "Güvenli Grup Bağlantısı",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Konumunuz sadece sizin Google hesabınızla doğrulanan ve özel davet kodunuzu paylaştığınız grup arkadaşlarınızla karşılıklı olarak paylaşılır. İstediğiniz an paylaşımı kapatabilirsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.9f)
                        )
                        if (!authError.isNullOrBlank()) {
                            CrimsonAlertCard(title = "Giriş Hatası", message = authError!!)
                        }
                        if (!isDeviceOnline) {
                            Text(
                                text = "Grup bağlantısı için internet bağlantısı gereklidir.",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftCrimson
                            )
                        }
                        GoldPrimaryButton(
                            text = if (isSigningIn) "Giriş yapılıyor..." else "Google ile Güvenli Giriş Yap",
                            icon = Icons.Rounded.Person,
                            enabled = !isSigningIn && isDeviceOnline,
                            onClick = {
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
                                    onAuthCancelled = {
                                        isSigningIn = false
                                    },
                                    scope = scope
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "group_google_signin_button"
                        )
                    }
                }
            }
        } else {
            val defaultName = currentUser?.displayName?.takeIf { it.trim().length >= 2 } ?: "Umre Yolcusu"
            GroupSafetyAuthenticatedContent(
                uid = uid,
                defaultDisplayName = defaultName,
                isDeviceOnline = isDeviceOnline
            )
        }
    }
}

@Composable
private fun GroupSafetyAuthenticatedContent(
    uid: String,
    defaultDisplayName: String,
    isDeviceOnline: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { GroupSafetyRepository(context.applicationContext) }

    var myGroups by remember(uid) { mutableStateOf<List<TravelGroup>>(emptyList()) }
    var selectedGroupId by remember(uid) { mutableStateOf<String?>(null) }
    var members by remember(selectedGroupId) { mutableStateOf<List<GroupMemberLocation>>(emptyList()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }
    var showLeaveDialog by remember { mutableStateOf<TravelGroup?>(null) }

    var myDisplayName by remember(uid) { mutableStateOf(defaultDisplayName) }
    var myStatusNote by remember { mutableStateOf("Tavaftayım") }
    var myCurrentLocation by remember { mutableStateOf<Location?>(null) }
    var pendingShareAfterPerm by remember { mutableStateOf(false) }

    // Observe my mutually connected groups
    LaunchedEffect(uid) {
        repo.observeMyGroups(uid)
            .catch { e ->
                if (e is CancellationException) throw e
                errorMsg = "Gruplar yüklenemedi: ${e.localizedMessage ?: "Bağlantı hatası"}"
            }
            .collect { list ->
                myGroups = list
                if (selectedGroupId == null || list.none { it.id == selectedGroupId }) {
                    selectedGroupId = list.firstOrNull()?.id
                }
            }
    }

    val activeGroup = myGroups.firstOrNull { it.id == selectedGroupId }

    // Observe members inside selected group
    LaunchedEffect(activeGroup?.id) {
        val gId = activeGroup?.id ?: run {
            members = emptyList()
            return@LaunchedEffect
        }
        repo.observeGroupMembers(gId)
            .catch { e ->
                if (e is CancellationException) throw e
                errorMsg = "Grup üyeleri okunamadı: ${e.localizedMessage ?: "Yetki veya ağ hatası"}"
            }
            .collect { list ->
                members = list
            }
    }

    @SuppressLint("MissingPermission")
    fun shareCurrentGpsToGroup(group: TravelGroup) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }
        if (providers.isEmpty()) {
            Toast.makeText(context, "GPS kapalı görünüyor. Lütfen konum servisini açın.", Toast.LENGTH_LONG).show()
            return
        }
        isBusy = true
        val handleLocation: (Location) -> Unit = { loc ->
            myCurrentLocation = loc
            scope.launch {
                val res = repo.updateMyLocation(
                    groupId = group.id,
                    displayName = myDisplayName,
                    statusNote = myStatusNote,
                    sharingEnabled = true,
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    accuracyMeters = loc.accuracy.toDouble()
                )
                isBusy = false
                if (res.isSuccess) {
                    Toast.makeText(context, "Konumunuz gruba güvenle güncellendi!", Toast.LENGTH_SHORT).show()
                } else {
                    errorMsg = res.exceptionOrNull()?.localizedMessage ?: "Konum gönderilemedi."
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                lm.getCurrentLocation(providers.first(), null, ContextCompat.getMainExecutor(context)) { loc ->
                    val chosen = loc ?: providers.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
                        .minByOrNull { it.accuracy }
                    if (chosen != null) handleLocation(chosen)
                    else {
                        isBusy = false
                        Toast.makeText(context, "GPS sinyali alınamadı. Açık alanda tekrar deneyin.", Toast.LENGTH_SHORT).show()
                    }
                }
            }.onFailure {
                isBusy = false
                Toast.makeText(context, "Konum alınamadı.", Toast.LENGTH_SHORT).show()
            }
        } else {
            val fallback = providers.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
                .minByOrNull { it.accuracy }
            if (fallback != null) {
                handleLocation(fallback)
            } else {
                isBusy = false
                Toast.makeText(context, "GPS sinyali alınamadı. Lütfen açık alanda tekrar deneyin.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { res ->
        val ok = res[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            res[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok && pendingShareAfterPerm && activeGroup != null) {
            shareCurrentGpsToGroup(activeGroup)
        } else if (!ok) {
            Toast.makeText(context, "Konum paylaşımı için konum izni gereklidir.", Toast.LENGTH_SHORT).show()
        }
        pendingShareAfterPerm = false
    }

    fun triggerShareLocation() {
        val group = activeGroup ?: return
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            shareCurrentGpsToGroup(group)
        } else {
            pendingShareAfterPerm = true
            permLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    val quickStatuses = listOf("Tavaftayım", "Saydayım", "Oteldeyim", "Kudai Otopark", "Yoldayım", "Buluşalım / Yardım")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!errorMsg.isNullOrBlank()) {
            item {
                CrimsonAlertCard(title = "Grup Bildirimi", message = errorMsg!!)
            }
        }

        // Create / Join Action Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoldPrimaryButton(
                    text = "Grup Oluştur",
                    icon = Icons.Rounded.Add,
                    enabled = !isBusy && isDeviceOnline,
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.weight(1f),
                    testTag = "group_create_button"
                )
                OutlinedButton(
                    onClick = { showJoinDialog = true },
                    enabled = !isBusy && isDeviceOnline,
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("group_join_button")
                ) {
                    Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kodla Katıl", color = EmeraldSuccess, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }

        // Group Switcher Chips
        if (myGroups.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    myGroups.forEach { grp ->
                        FilterChip(
                            selected = grp.id == activeGroup?.id,
                            onClick = { selectedGroupId = grp.id },
                            leadingIcon = {
                                Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("${grp.name} (${grp.memberUids.size})", maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MetallicGold,
                                selectedLabelColor = ObsidianBlack,
                                selectedLeadingIconColor = ObsidianBlack,
                                containerColor = MidnightNavy,
                                labelColor = SlateText
                            )
                        )
                    }
                }
            }
        }

        if (activeGroup == null) {
            item {
                MetallicCard(borderColor = MetallicGold.copy(alpha = 0.4f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Group, contentDescription = null, tint = GoldBright, modifier = Modifier.size(36.dp))
                        Text("Henüz bir gruba bağlı değilsiniz", style = MaterialTheme.typography.titleSmall, color = IvoryText, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Aileniz veya arkadaşlarınızla kaybolmamak için yeni bir grup oluşturup özel davet kodunu WhatsApp'tan paylaşın ya da size gönderilen kodla katılın.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                }
            }
        } else {
            // Active Group Card + Invite Code
            item {
                GoldAccentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activeGroup.name, style = MaterialTheme.typography.titleMedium, color = IvoryText, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${activeGroup.memberUids.size} üye • Uçtan uca davet kodu korumalı",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess
                            )
                        }
                        IconButton(
                            onClick = { showLeaveDialog = activeGroup },
                            modifier = Modifier.testTag("group_leave_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = "Gruptan ayrıl", tint = SoftCrimson)
                        }
                    }
                    if (activeGroup.meetingNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Buluşma noktası: ${activeGroup.meetingNote}", style = MaterialTheme.typography.bodySmall, color = GoldBright)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianBlack.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("ÖZEL DAVET KODU", style = MaterialTheme.typography.labelSmall, color = SlateText)
                                Text(
                                    text = activeGroup.id,
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Davet Kodu", activeGroup.id))
                                        Toast.makeText(context, "Davet kodu kopyalandı", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Kodu kopyala", tint = GoldBright)
                                }
                                IconButton(
                                    onClick = {
                                        FormatUtils.shareToWhatsApp(
                                            context,
                                            "Arabanla Umre güvenli grup davetimiz:\nGrup: ${activeGroup.name}\nDavet Kodu: ${activeGroup.id}\nUygulamada 'Grup & Arkadaş Konumu' > 'Kodla Katıl' bölümünden katılabilirsiniz."
                                        )
                                    }
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = "WhatsApp'ta paylaş", tint = EmeraldSuccess)
                                }
                            }
                        }
                    }
                }
            }

            // My Location Sharing Controls
            item {
                MetallicCard(borderColor = EmeraldSuccess.copy(alpha = 0.45f)) {
                    Text("Benim Konum & Durum Paylaşımım", style = MaterialTheme.typography.titleSmall, color = GoldBright, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = myDisplayName,
                        onValueChange = { myDisplayName = it },
                        label = { Text("Grupta Görünecek Adım") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = NavyOutline,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickStatuses.forEach { st ->
                            FilterChip(
                                selected = myStatusNote == st,
                                onClick = { myStatusNote = st },
                                label = { Text(st, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldTintBg,
                                    selectedLabelColor = GoldBright,
                                    containerColor = ObsidianBlack,
                                    labelColor = SlateText
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (isBusy) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(color = EmeraldSuccess, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Konum güncelleniyor...", color = EmeraldSuccess)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GoldPrimaryButton(
                                text = "Konumumu Gönder",
                                icon = Icons.Rounded.MyLocation,
                                onClick = { triggerShareLocation() },
                                modifier = Modifier.weight(1f),
                                testTag = "group_share_my_location_button"
                            )
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        repo.updateMyLocation(
                                            groupId = activeGroup.id,
                                            displayName = myDisplayName,
                                            statusNote = "Paylaşımı kapattı",
                                            sharingEnabled = false,
                                            latitude = 0.0,
                                            longitude = 0.0,
                                            accuracyMeters = 0.0
                                        )
                                        Toast.makeText(context, "Konum paylaşımınız gizlendi.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                border = BorderStroke(1.dp, SoftCrimson.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("group_stop_sharing_button")
                            ) {
                                Icon(Icons.Rounded.LocationOff, contentDescription = "Paylaşımı kapat", tint = SoftCrimson, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Gizle", color = SoftCrimson)
                            }
                        }
                    }
                }
            }

            // Member Locations List
            item {
                Text(
                    text = "Gruptaki Arkadaşlarım (${members.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
            }

            items(members, key = { it.uid.ifBlank { it.id } }) { member ->
                val isMe = member.uid == uid
                val distanceText = if (member.sharingEnabled && myCurrentLocation != null && !isMe) {
                    val dest = Location("m").apply {
                        latitude = member.latitude
                        longitude = member.longitude
                    }
                    val d = myCurrentLocation!!.distanceTo(dest)
                    if (d >= 1000f) String.format(Locale.US, "%.2f km uzaklıkta", d / 1000f)
                    else "${d.toInt()} m uzaklıkta"
                } else null
                val isSos = member.statusNote.contains("Yardım", ignoreCase = true) || member.statusNote.contains("Kayboldum", ignoreCase = true)

                MetallicCard(
                    borderColor = if (isSos) SoftCrimson else if (member.sharingEnabled) EmeraldSuccess.copy(alpha = 0.5f) else NavyOutline,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSos) CrimsonContainer
                                    else if (member.sharingEnabled) EmeraldContainer
                                    else MidnightNavy
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (member.sharingEnabled) Icons.Rounded.LocationOn else Icons.Rounded.LocationOff,
                                contentDescription = null,
                                tint = if (isSos) SoftCrimson else if (member.sharingEnabled) EmeraldSuccess else SlateText
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isMe) "${member.displayName} (Ben)" else member.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = member.statusNote.ifBlank { if (member.sharingEnabled) "Konum paylaşıyor" else "Paylaşım kapalı" },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSos) SoftCrimson else if (member.sharingEnabled) GoldBright else SlateText
                            )
                            member.updatedAt?.toDate()?.time?.let { ms ->
                                Text(
                                    text = buildString {
                                        append("Güncelleme: ${FormatUtils.formatDateTime(ms)}")
                                        if (member.sharingEnabled && member.accuracyMeters > 0) append(" • ±${member.accuracyMeters.toInt()}m")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateText
                                )
                            }
                            if (distanceText != null) {
                                Text(distanceText, style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (member.sharingEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                val navUri = Uri.parse("google.navigation:q=${member.latitude},${member.longitude}&mode=w")
                                val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${member.latitude},${member.longitude}&travelmode=walking")
                                try {
                                    val i = Intent(Intent.ACTION_VIEW, navUri)
                                    if (i.resolveActivity(context.packageManager) != null) context.startActivity(i)
                                    else context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                } catch (_: Exception) {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                                }
                            },
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isMe) "Konumumu Haritada Aç" else "Arkadaşıma Yürü (Haritalar)", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }

    if (showCreateDialog) {
        var groupName by remember { mutableStateOf("") }
        var meetingNote by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = MidnightNavy,
            title = { Text("Yeni Grup Oluştur", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Grup Adı (ör. Aile Umre 2026)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("create_group_name_input")
                    )
                    OutlinedTextField(
                        value = meetingNote,
                        onValueChange = { meetingNote = it },
                        label = { Text("Buluşma Noktası Notu (isteğe bağlı)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("İptal", color = SlateText) } },
            confirmButton = {
                TextButton(
                    enabled = groupName.trim().length >= 2 && !isBusy,
                    onClick = {
                        showCreateDialog = false
                        isBusy = true
                        scope.launch {
                            val res = repo.createGroup(groupName, meetingNote, myDisplayName)
                            isBusy = false
                            res.onSuccess { code ->
                                selectedGroupId = code
                                errorMsg = null
                                Toast.makeText(context, "Grup oluşturuldu! Kod: $code", Toast.LENGTH_LONG).show()
                            }.onFailure { e ->
                                errorMsg = e.localizedMessage ?: "Grup oluşturulamadı."
                            }
                        }
                    }
                ) {
                    Text("Oluştur", color = GoldBright, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showJoinDialog) {
        var inviteCode by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            containerColor = MidnightNavy,
            title = { Text("Davet Koduyla Katıl", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = inviteCode,
                    onValueChange = { inviteCode = it.uppercase() },
                    label = { Text("8 Haneli Grup Kodu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("join_group_code_input")
                )
            },
            dismissButton = { TextButton(onClick = { showJoinDialog = false }) { Text("İptal", color = SlateText) } },
            confirmButton = {
                TextButton(
                    enabled = inviteCode.trim().length >= 6 && !isBusy,
                    onClick = {
                        showJoinDialog = false
                        isBusy = true
                        scope.launch {
                            val res = repo.joinGroup(inviteCode, myDisplayName)
                            isBusy = false
                            res.onSuccess { code ->
                                selectedGroupId = code
                                errorMsg = null
                                Toast.makeText(context, "Gruba başarıyla katıldınız!", Toast.LENGTH_SHORT).show()
                            }.onFailure { e ->
                                errorMsg = e.localizedMessage ?: "Gruba katılınamadı."
                            }
                        }
                    }
                ) {
                    Text("Katıl", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    showLeaveDialog?.let { grp ->
        AlertDialog(
            onDismissRequest = { showLeaveDialog = null },
            containerColor = MidnightNavy,
            title = { Text("Gruptan Ayrıl", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = { Text("'${grp.name}' grubundan ayrılmak ve konum kaydınızı silmek istediğinize emin misiniz?", color = IvoryText) },
            dismissButton = { TextButton(onClick = { showLeaveDialog = null }) { Text("İptal", color = SlateText) } },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLeaveDialog = null
                        scope.launch {
                            repo.leaveGroup(grp)
                            Toast.makeText(context, "Gruptan ayrıldınız.", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Ayrıl", color = SoftCrimson, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
