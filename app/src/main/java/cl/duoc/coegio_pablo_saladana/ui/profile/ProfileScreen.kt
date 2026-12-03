package cl.duoc.coegio_pablo_saladana.ui.profile

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cl.duoc.coegio_pablo_saladana.domain.model.SchoolCourses
import cl.duoc.coegio_pablo_saladana.domain.model.UserRole
import kotlinx.coroutines.launch

/** Presenta los datos de la cuenta y permite cargar, capturar y ajustar su foto. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    fullName: String,
    rut: String,
    role: UserRole,
    course: String = SchoolCourses.DEFAULT_STUDENT_COURSE,
    photoUri: Uri?,
    photoError: String? = null,
    darkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    onBack: () -> Unit,
    onUpdateName: suspend (String) -> String? = { "La edición de perfil no está disponible." },
    onPhotoEdited: (Bitmap) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var editorUri by remember { mutableStateOf<Uri?>(null) }
    var editorBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var editableName by remember(fullName) { mutableStateOf(fullName) }
    var nameMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun openEditor(uri: Uri? = null, bitmap: Bitmap? = null) {
        editorUri = uri
        editorBitmap = bitmap
    }

    fun closeEditor() {
        editorUri = null
        editorBitmap = null
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { selectedUri ->
            if (selectedUri != null) openEditor(uri = selectedUri)
        }
    )
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bitmap ->
            if (bitmap != null) openEditor(bitmap = bitmap)
        }
    )
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) cameraLauncher.launch(null)
        }
    )

    fun openCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            cameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Atrás") } }
            )
        }
    ) { padding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(padding)) {
            val wideLayout = maxWidth >= 720.dp
            Column(
                modifier = Modifier
                    .widthIn(max = 1000.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (wideLayout) 28.dp else 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Mi espacio", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                if (wideLayout) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ProfileIdentityCard(
                            fullName, rut, role, course, photoUri,
                            Modifier.weight(1.1f)
                        )
                        ProfilePhotoCard(
                            photoUri = photoUri,
                            onPickGallery = { photoPicker.launch("image/*") },
                            onOpenCamera = ::openCamera,
                            onEditPhoto = { photoUri?.let { openEditor(uri = it) } },
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                } else {
                    ProfileIdentityCard(
                        fullName, rut, role, course, photoUri,
                        Modifier.fillMaxWidth()
                    )
                    ProfilePhotoCard(
                        photoUri = photoUri,
                        onPickGallery = { photoPicker.launch("image/*") },
                        onOpenCamera = ::openCamera,
                        onEditPhoto = { photoUri?.let { openEditor(uri = it) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                photoError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Preferencias y cuenta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = editableName,
                            onValueChange = { editableName = it; nameMessage = null },
                            label = { Text("Nombre visible") },
                            singleLine = true,
                            isError = editableName.isBlank() || editableName.length > 255,
                            modifier = Modifier.fillMaxWidth()
                        )
                        nameMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    nameMessage = onUpdateName(editableName)
                                        ?: "Nombre actualizado en el servidor."
                                }
                            },
                            enabled = editableName.isNotBlank() && editableName.length <= 255 &&
                                editableName.trim() != fullName,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Guardar nombre") }
                        OutlinedButton(
                            onClick = onToggleDarkMode,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (darkMode) "Cambiar a modo claro" else "Cambiar a modo oscuro")
                        }
                        Button(
                            onClick = onLogout,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar sesión")
                        }
                    }
                }
            }
        }
    }

    if (editorUri != null || editorBitmap != null) {
        ProfileImageEditor(
            sourceUri = editorUri,
            sourceBitmap = editorBitmap,
            onDismiss = ::closeEditor,
            onSave = { bitmap ->
                onPhotoEdited(bitmap)
                closeEditor()
            }
        )
    }
}

@Composable
private fun ProfileIdentityCard(
    fullName: String,
    rut: String,
    role: UserRole,
    course: String,
    photoUri: Uri?,
    modifier: Modifier
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.tertiaryContainer)))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ProfileAvatar(
                    photoUri = photoUri,
                    initials = fullName.take(1).uppercase(),
                    size = 80.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = colors.surface.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = when (role) {
                                UserRole.Student -> "Estudiante"
                                UserRole.Teacher -> "Docente"
                                UserRole.Coordinator -> "Coordinación"
                                UserRole.Admin -> "Administración"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.onPrimaryContainer.copy(alpha = 0.18f))
            if (rut.isNotBlank()) {
                Text("RUT", style = MaterialTheme.typography.labelMedium, color = colors.onPrimaryContainer.copy(alpha = 0.75f))
                Text(rut, style = MaterialTheme.typography.bodyLarge, color = colors.onPrimaryContainer)
            }
            if (role == UserRole.Student) {
                Text("CURSO", style = MaterialTheme.typography.labelMedium, color = colors.onPrimaryContainer.copy(alpha = 0.75f))
                Text(course, style = MaterialTheme.typography.bodyLarge, color = colors.onPrimaryContainer)
            }
        }
    }
}

@Composable
private fun ProfilePhotoCard(
    photoUri: Uri?,
    onPickGallery: () -> Unit,
    onOpenCamera: () -> Unit,
    onEditPhoto: () -> Unit,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Foto de perfil", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "Personaliza cómo te ven en Bitácora.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onPickGallery,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Galería")
                }
                OutlinedButton(
                    onClick = onOpenCamera,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Cámara")
                }
            }
            AnimatedVisibility(
                visible = photoUri != null,
                enter = fadeIn(tween(ProfilePhotoDefaults.AnimationDurationMillis)) +
                    expandVertically() + scaleIn(initialScale = 0.96f),
                exit = fadeOut(tween(ProfilePhotoDefaults.AnimationDurationMillis / 2)) +
                    shrinkVertically()
            ) {
                OutlinedButton(
                    onClick = onEditPhoto,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Editar foto")
                }
            }
        }
    }
}
