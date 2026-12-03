package cl.duoc.coegio_pablo_saladana.ui.roles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import cl.duoc.coegio_pablo_saladana.data.remote.ActiveInput
import cl.duoc.coegio_pablo_saladana.data.remote.AdminUserInput
import cl.duoc.coegio_pablo_saladana.data.remote.SchoolBackend
import cl.duoc.coegio_pablo_saladana.data.remote.backendMessage
import cl.duoc.coegio_pablo_saladana.data.remote.auth.AssignmentDto
import cl.duoc.coegio_pablo_saladana.data.remote.auth.RemoteUserDto
import cl.duoc.coegio_pablo_saladana.data.remote.dto.NotebookDto
import cl.duoc.coegio_pablo_saladana.data.remote.dto.StudentEntryDto
import cl.duoc.coegio_pablo_saladana.domain.model.SchoolCourses
import cl.duoc.coegio_pablo_saladana.domain.model.SchoolSubjects
import kotlinx.coroutines.launch

private class CoordinatorData {
    var notebooks by mutableStateOf<List<NotebookDto>>(emptyList())
    var entries by mutableStateOf<List<StudentEntryDto>>(emptyList())
    var error by mutableStateOf<String?>(null)
    suspend fun refresh() {
        runCatching {
            notebooks = SchoolBackend.api.notebooks()
            entries = SchoolBackend.api.entries()
            error = null
        }.onFailure { error = backendMessage("coordinación", it) }
    }
}

@Composable
internal fun CoordinatorDashboard(onProfile: () -> Unit, onLogout: () -> Unit) {
    val data = remember { CoordinatorData() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        data.refresh()
        if (!SchoolBackend.hasSession()) onLogout()
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Coordinación", style = MaterialTheme.typography.headlineMedium)
        Text("Consulta de bitácoras y entregas de todos los cursos.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onProfile) { Text("Mi perfil") }
            OutlinedButton(onClick = onLogout) { Text("Salir") }
            OutlinedButton(onClick = { scope.launch {
                data.refresh()
                if (!SchoolBackend.hasSession()) onLogout()
            } }) { Text("Actualizar") }
        }
        data.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text("Bitácoras (" + data.notebooks.size + ")", style = MaterialTheme.typography.titleLarge)
        data.notebooks.forEach { notebook ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(notebook.title.orEmpty(), style = MaterialTheme.typography.titleMedium)
                    Text(notebook.course.orEmpty() + " · " + notebook.subject.orEmpty() +
                        " · " + notebook.month + "/" + notebook.year)
                    Text("Docente: " + notebook.teacherName.orEmpty())
                    Text(if (notebook.isClosed == true) "Cerrada"
                        else if (notebook.publishedAt != null) "Publicada" else "Borrador")
                }
            }
        }
        Text("Entregas (" + data.entries.size + ")", style = MaterialTheme.typography.titleLarge)
        data.entries.forEach { entry ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(entry.notebookTitle.orEmpty(), style = MaterialTheme.typography.titleMedium)
                    Text(entry.studentName.orEmpty() + " · " + entry.classDate.orEmpty())
                    Text(entry.content.orEmpty())
                    Text(if (entry.isReviewed) "Revisada" else "Pendiente de revisión")
                    entry.teacherFeedback?.takeIf(String::isNotBlank)?.let { Text("Comentario: " + it) }
                }
            }
        }
    }
}

private class AdminData {
    var users by mutableStateOf<List<RemoteUserDto>>(emptyList())
    var message by mutableStateOf<String?>(null)
    suspend fun refresh() {
        runCatching { users = SchoolBackend.api.users(); message = null }
            .onFailure { message = backendMessage("administración", it) }
    }
    suspend fun setActive(user: RemoteUserDto) {
        runCatching {
            SchoolBackend.api.setUserActive(user.id, ActiveInput(!user.active))
            refresh()
        }.onFailure { message = backendMessage("administración", it) }
    }
    suspend fun create(input: AdminUserInput): Boolean =
        runCatching {
            SchoolBackend.api.createUser(input)
            refresh()
            message = "Cuenta creada."
            true
        }.getOrElse {
            message = backendMessage("administración", it)
            false
        }
}

@Composable
internal fun AdminDashboard(currentUserId: Long?, onProfile: () -> Unit, onLogout: () -> Unit) {
    val data = remember { AdminData() }
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("STUDENT") }
    var course by remember { mutableStateOf(SchoolCourses.STUDENT_COURSES.first()) }
    var subject by remember { mutableStateOf(SchoolSubjects.ALL.first()) }
    var showCreate by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        data.refresh()
        if (!SchoolBackend.hasSession()) onLogout()
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Administración", style = MaterialTheme.typography.headlineMedium)
        Text("Cuentas y acceso al sistema.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onProfile) { Text("Mi perfil") }
            OutlinedButton(onClick = onLogout) { Text("Salir") }
            OutlinedButton(onClick = { scope.launch {
                data.refresh()
                if (!SchoolBackend.hasSession()) onLogout()
            } }) { Text("Actualizar") }
        }
        data.message?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        OutlinedButton(onClick = { showCreate = !showCreate }) {
            Text(if (showCreate) "Ver cuentas" else "Crear cuenta")
        }
        if (showCreate) {
        Text("Crear cuenta", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Contraseña inicial") },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        listOf("STUDENT" to "Estudiante", "TEACHER" to "Docente",
            "COORDINATOR" to "Coordinación", "ADMIN" to "Administración")
            .chunked(2).forEach { options ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { (option, label) ->
                    FilterChip(selected = role == option, onClick = { role = option },
                        label = { Text(label) })
                }
            }
        }
        if (role == "STUDENT" || role == "TEACHER") {
            Text("Curso")
            SchoolCourses.STUDENT_COURSES.chunked(2).forEach { options ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { option ->
                        FilterChip(selected = course == option, onClick = { course = option },
                            label = { Text(option) })
                    }
                }
            }
        }
        if (role == "TEACHER") {
            Text("Asignatura")
            SchoolSubjects.ALL.chunked(2).forEach { options ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { option ->
                        FilterChip(selected = subject == option, onClick = { subject = option },
                            label = { Text(option) })
                    }
                }
            }
        }
        Button(
            onClick = {
                scope.launch {
                    val input = AdminUserInput(
                        name.trim(), email.trim(), password, role,
                        if (role == "STUDENT") course else null,
                        if (role == "TEACHER") listOf(AssignmentDto(course, subject)) else emptyList()
                    )
                    if (data.create(input)) {
                        name = ""; email = ""; password = ""
                        showCreate = false
                    }
                    if (!SchoolBackend.hasSession()) onLogout()
                }
            },
            enabled = name.isNotBlank() && email.contains("@") && password.length >= 8,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Crear cuenta") }
        } else {
        Text("Usuarios (" + data.users.size + ")", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(query, { query = it }, label = { Text("Buscar cuenta") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        data.users.filter { user ->
            user.name.orEmpty().contains(query, ignoreCase = true) ||
                user.email.orEmpty().contains(query, ignoreCase = true)
        }.forEach { user ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(user.name.orEmpty(), style = MaterialTheme.typography.titleMedium)
                    Text(user.email.orEmpty() + " · " + user.role.orEmpty())
                    Text(if (user.active) "Activa" else "Desactivada")
                    if (user.id != currentUserId) {
                        OutlinedButton(onClick = { scope.launch {
                            data.setActive(user)
                            if (!SchoolBackend.hasSession()) onLogout()
                        } }) {
                            Text(if (user.active) "Desactivar" else "Activar")
                        }
                    }
                }
            }
        }
        }
    }
}
