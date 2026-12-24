package com.example.pulsepath

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import java.text.DateFormat

private data class CommunityPost(val id: String, val ownerId: String, val glasses: Long, val sharedAt: String)

@Composable
fun CommunityScreen(viewModel: WaterEntryViewModel, onBack: () -> Unit) {
    val entries by viewModel.waterEntries.collectAsState()
    val newest = entries.firstOrNull()
    val auth = remember { FirebaseAuth.getInstance() }
    val collection = remember { FirebaseFirestore.getInstance().collection("community_water_entries") }
    var userId by remember { mutableStateOf<String?>(null) }
    var posts by remember { mutableStateOf<List<CommunityPost>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var sharing by remember { mutableStateOf(false) }
    var deletingId by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var fromCache by remember { mutableStateOf(false) }
    var reload by remember { mutableIntStateOf(0) }

    DisposableEffect(reload) {
        var active = true
        var listener: ListenerRegistration? = null
        loading = true
        message = null
        fun subscribe(uid: String) {
            if (!active) return
            userId = uid
            listener = collection.orderBy("sharedAt", Query.Direction.DESCENDING).limit(30)
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { snapshot, error ->
                    if (!active) return@addSnapshotListener
                    loading = false
                    if (error != null) {
                        message = "Could not load community posts. Check your connection and Firestore rules."
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        fromCache = snapshot.metadata.isFromCache
                        posts = snapshot.documents.mapNotNull { doc ->
                            val glasses = doc.getLong("glasses") ?: return@mapNotNull null
                            val ownerId = doc.getString("ownerId") ?: return@mapNotNull null
                            val time = doc.getTimestamp("sharedAt")?.toDate()?.let {
                                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(it)
                            } ?: "Sending…"
                            CommunityPost(doc.id, ownerId, glasses, time)
                        }
                    }
                }
        }
        val user = auth.currentUser
        if (user != null) subscribe(user.uid) else auth.signInAnonymously()
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                if (uid != null) subscribe(uid)
                else if (active) { loading = false; message = "Sign-in returned no user. Please try again." }
            }
            .addOnFailureListener {
                if (active) { loading = false; message = "Sign-in failed. Check your connection and Firebase Authentication settings." }
            }
        onDispose { active = false; listener?.remove() }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding()
            .navigationBarsPadding().padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("‹  Cloud backup") }
        Text("Community hydration", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Share a little encouragement with other PulsePath users.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Share your latest record", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(if (newest == null) "Add a water record first." else "${newest.glasses} ${if (newest.glasses == 1) "glass" else "glasses"} ready to share")
                Text("Other users can see the number of glasses and sharing time. Your personal note is not shared.", style = MaterialTheme.typography.bodySmall)
                Button(enabled = newest != null && userId != null && !sharing, modifier = Modifier.fillMaxWidth(), onClick = {
                    val entry = newest ?: return@Button
                    val uid = userId ?: return@Button
                    sharing = true
                    message = "Sharing…"
                    val post = collection.document()
                    // Confirm connectivity before writing, so an offline queued write is not presented as a success.
                    FirebaseFirestore.getInstance().collection("community_water_entries").limit(1).get(Source.SERVER)
                        .addOnSuccessListener {
                            post.set(mapOf("ownerId" to uid, "glasses" to entry.glasses, "sharedAt" to FieldValue.serverTimestamp()))
                                .addOnSuccessListener { sharing = false; message = "Shared with the community." }
                                .addOnFailureListener { sharing = false; message = "Could not share. Check your connection and Firestore rules." }
                        }
                        .addOnFailureListener { sharing = false; message = "Connect to the internet to share." }
                }) { Text(if (sharing) "Sharing…" else "Share latest record") }
            }
        }
        Text("Recent community shares", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (fromCache) Text("Showing cached posts; connect to refresh.", style = MaterialTheme.typography.bodySmall)
        if (loading) CircularProgressIndicator()
        if (message != null) Text(message!!, style = MaterialTheme.typography.bodyMedium)
        if (!loading && message != null && userId == null) {
            OutlinedButton(onClick = { reload++ }) { Text("Try again") }
        }
        if (!loading && posts.isEmpty() && message == null) Text("No shares yet. Be the first to share!")
        posts.forEach { post ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${post.glasses} ${if (post.glasses == 1L) "glass" else "glasses"} of water", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(if (post.ownerId == userId) "Shared by you" else "Shared by a community member", style = MaterialTheme.typography.bodySmall)
                    Text(post.sharedAt, style = MaterialTheme.typography.bodySmall)
                    if (post.ownerId == userId) {
                        TextButton(enabled = deletingId == null, onClick = {
                            deletingId = post.id
                            collection.document(post.id).delete()
                                .addOnSuccessListener { deletingId = null; message = "Your community share was deleted." }
                                .addOnFailureListener { deletingId = null; message = "Could not delete the share. Check your connection and Firestore rules." }
                        }) { Text(if (deletingId == post.id) "Deleting…" else "Delete my share") }
                    }
                }
            }
        }
    }
}
