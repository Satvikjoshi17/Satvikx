package com.satvik.satvikx.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.satvik.satvikx.data.repository.SyncState
import com.satvik.satvikx.data.repository.UserProfile
import com.satvik.satvikx.ui.theme.AccentPink
import com.satvik.satvikx.ui.theme.SpotifyGreen
import com.satvik.satvikx.ui.theme.SurfaceDark
import com.satvik.satvikx.ui.theme.SurfaceElevated
import com.satvik.satvikx.ui.theme.SurfaceVariantDark
import com.satvik.satvikx.ui.theme.TextPrimary
import com.satvik.satvikx.ui.theme.TextSecondary
import com.satvik.satvikx.ui.viewmodel.AuthViewModel

private val PROFILE_AVATAR_OPTIONS = listOf("🎧", "🎵", "🔥", "⚡", "🌙", "💿", "🎸", "✨")

/**
 * Theme-matched Profile & Cloud Sync management dialog shown when the user taps
 * their avatar from the Home screen.
 */
@Composable
fun StarkAuthDialog(
    authViewModel: AuthViewModel,
    isMandatory: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val user by authViewModel.currentUser.collectAsStateWithLifecycle()
    val syncState by authViewModel.syncState.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = {
            if (!isMandatory && user != null) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isMandatory && user != null,
            dismissOnClickOutside = !isMandatory && user != null,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = BorderStroke(1.dp, Color(0xFF2D2D2D)),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 440.dp)
                .heightIn(max = 620.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SpotifyGreen.copy(alpha = 0.14f))
                                .border(1.5.dp, SpotifyGreen.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = SpotifyGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Your Profile",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = if (user?.isGuest == false) "SatvikX Cloud Sync Active" else "Local Listening Profile",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (user?.isGuest == false) SpotifyGreen else TextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SurfaceVariantDark)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                user?.let { activeUser ->
                    ActiveProfileView(
                        user = activeUser,
                        syncState = syncState,
                        onSyncNow = { authViewModel.syncNow() },
                        onUpdateProfile = { newName, newAvatar ->
                            authViewModel.updateProfile(newName, newAvatar) { success, error ->
                                if (success) {
                                    Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, error ?: "Failed to update profile", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        onSignOut = {
                            authViewModel.signOut {
                                Toast.makeText(context, "Signed out", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }
                        },
                        onClose = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveProfileView(
    user: UserProfile,
    syncState: SyncState,
    onSyncNow: () -> Unit,
    onUpdateProfile: (name: String, avatar: String) -> Unit,
    onSignOut: () -> Unit,
    onClose: () -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var editName by remember(user.displayName) { mutableStateOf(user.displayName) }
    var editAvatar by remember(user.avatarUrl) { mutableStateOf(user.avatarUrl.ifBlank { "🎧" }) }

    LaunchedEffect(user.displayName, user.avatarUrl) {
        editName = user.displayName
        editAvatar = user.avatarUrl.ifBlank { "🎧" }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Identity Card
        Surface(
            color = SurfaceElevated,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFF323232)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(SpotifyGreen.copy(alpha = 0.14f))
                            .border(2.dp, SpotifyGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.avatarUrl.ifBlank { "🎧" },
                            fontSize = 26.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (user.isGuest) Color(0xFFFFB300) else SpotifyGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (user.isGuest) "Quick Profile (Device)" else (user.email ?: "Cloud Account"),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (user.isGuest) TextSecondary else SpotifyGreen
                            )
                        }
                    }

                    IconButton(
                        onClick = { isEditing = !isEditing },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = SpotifyGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = isEditing) {
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                        HorizontalDivider(color = Color(0xFF333333), modifier = Modifier.padding(bottom = 12.dp))
                        Text(
                            text = "Display Name",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SpotifyGreen,
                                unfocusedBorderColor = Color(0xFF383838),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Choose Avatar",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PROFILE_AVATAR_OPTIONS.take(6).forEach { avatar ->
                                val isSel = editAvatar == avatar
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (isSel) SpotifyGreen.copy(alpha = 0.2f) else SurfaceDark)
                                        .border(
                                            width = if (isSel) 2.dp else 1.dp,
                                            color = if (isSel) SpotifyGreen else Color(0xFF383838),
                                            shape = CircleShape
                                        )
                                        .clickable { editAvatar = avatar },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(avatar, fontSize = 18.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                if (editName.trim().isNotBlank()) {
                                    onUpdateProfile(editName.trim(), editAvatar)
                                    isEditing = false
                                }
                            },
                            enabled = editName.trim().isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SpotifyGreen,
                                contentColor = Color.Black
                            ),
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Changes", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Cloud Backup Card
        Surface(
            color = SurfaceElevated,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF323232)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = when (syncState) {
                            is SyncState.Syncing -> Icons.Default.Sync
                            is SyncState.Success -> Icons.Default.CloudDone
                            else -> Icons.Default.CloudSync
                        },
                        contentDescription = null,
                        tint = when (syncState) {
                            is SyncState.Syncing -> Color(0xFFFFB300)
                            is SyncState.Success -> SpotifyGreen
                            is SyncState.Error -> AccentPink
                            else -> TextSecondary
                        },
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = when (syncState) {
                                is SyncState.Syncing -> "Syncing library..."
                                is SyncState.Success -> "Library synced"
                                is SyncState.Error -> "Sync failed • Tap Sync"
                                is SyncState.Idle -> "Cloud Backup Ready"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Playlists, liked songs & listening history",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = TextSecondary
                        )
                    }
                }

                TextButton(onClick = onSyncNow) {
                    Text("Sync", color = SpotifyGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariantDark),
                shape = CircleShape,
                modifier = Modifier.weight(1f)
            ) {
                Text("Done", color = TextPrimary, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26181C)),
                border = BorderStroke(1.dp, AccentPink.copy(alpha = 0.5f)),
                shape = CircleShape,
                modifier = Modifier.weight(1.2f)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = AccentPink, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Log out", color = AccentPink, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
