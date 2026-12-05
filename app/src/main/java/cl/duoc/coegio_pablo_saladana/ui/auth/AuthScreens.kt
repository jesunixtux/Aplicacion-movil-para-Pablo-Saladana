package cl.duoc.coegio_pablo_saladana.ui.auth

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.coegio_pablo_saladana.data.local.NotebookEntity
import cl.duoc.coegio_pablo_saladana.data.local.StudentEntryEntity
import cl.duoc.coegio_pablo_saladana.domain.model.ChileanHoliday
import cl.duoc.coegio_pablo_saladana.domain.model.NotebookDraft
import cl.duoc.coegio_pablo_saladana.domain.model.SchoolCourses
import cl.duoc.coegio_pablo_saladana.domain.model.StudentEntryDraft
import cl.duoc.coegio_pablo_saladana.domain.model.UserAccount
import cl.duoc.coegio_pablo_saladana.domain.model.UserGender
import cl.duoc.coegio_pablo_saladana.domain.model.UserRole
import cl.duoc.coegio_pablo_saladana.ui.components.AppMotionDefaults
import cl.duoc.coegio_pablo_saladana.ui.navigation.AuthDestination
import cl.duoc.coegio_pablo_saladana.ui.profile.ProfileScreen
import cl.duoc.coegio_pablo_saladana.ui.roles.CoordinatorDashboard
import cl.duoc.coegio_pablo_saladana.ui.roles.AdminDashboard
import cl.duoc.coegio_pablo_saladana.ui.navigation.homeFor
import cl.duoc.coegio_pablo_saladana.ui.student.StudentDashboard
import cl.duoc.coegio_pablo_saladana.ui.student.StudentEntryForm
import cl.duoc.coegio_pablo_saladana.ui.student.StudentHistory
import cl.duoc.coegio_pablo_saladana.ui.student.StudentNotebookDetail
import cl.duoc.coegio_pablo_saladana.ui.teacher.TeacherCreateNotebook
import cl.duoc.coegio_pablo_saladana.ui.teacher.TeacherDashboard

/** Enruta las pantallas según el estado de sesión y las acciones del usuario. */
@Composable
fun AuthScreens(
    destination: AuthDestination,
    authViewModel: AuthViewModel,
    currentAccount: UserAccount?,
    notebooks: List<NotebookEntity>,
    availableStudents: List<UserAccount> = emptyList(),
    selectedNotebook: NotebookEntity?,
    editingEntry: StudentEntryEntity?,
    studentEntries: List<StudentEntryEntity>,
    teacherEntries: List<StudentEntryEntity>,
    holidays: List<ChileanHoliday>,
    profilePhotoUri: Uri?,
    profilePhotoError: String? = null,
    darkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    onDestinationChange: (AuthDestination) -> Unit,
    onUserLoggedIn: (UserAccount) -> Unit,
    onNotebookSelected: (NotebookEntity) -> Unit,
    onStartNewEntry: () -> Unit,
    onEditDraftEntry: (StudentEntryEntity) -> Unit,
    onDeleteDraftEntry: suspend (Long) -> String? = { "No se pudo borrar el borrador." },
    onNotebookPublished: suspend (NotebookDraft) -> String?,
    onAssignCourse: suspend (String, String) -> String?,
    onUpdateNotebookAssignments: suspend (Long, String, Set<String>) -> String? = { _, _, _ -> null },
    onCloseNotebook: suspend (Long) -> String?,
    onSetNotebookReminders: suspend (Long, Boolean) -> String?,
    onStudentEntrySaved: suspend (StudentEntryDraft, Boolean) -> String?,
    onReviewEntry: suspend (Long, String) -> String?,
    onPhotoEdited: (Bitmap) -> Unit,
    onUpdateProfileName: suspend (String) -> String? = { "La edición de perfil no está disponible." },
    onUserLoggedOut: () -> Unit
) {
    AnimatedContent(
        targetState = destination,
        transitionSpec = {
            (fadeIn(tween(AppMotionDefaults.NavigationDurationMillis)) +
                slideInHorizontally(tween(AppMotionDefaults.NavigationDurationMillis)) { it / 7 } +
                scaleIn(initialScale = 0.985f)) togetherWith
                (fadeOut(tween(AppMotionDefaults.NavigationDurationMillis / 2)) +
                    slideOutHorizontally(tween(AppMotionDefaults.NavigationDurationMillis)) { -it / 10 } +
                    scaleOut(targetScale = 0.99f))
        },
        label = "auth_navigation"
    ) { currentDestination ->
        when (currentDestination) {
            AuthDestination.Welcome -> WelcomeScreen(onDestinationChange)
            AuthDestination.Login -> LoginScreen(authViewModel, onDestinationChange, onUserLoggedIn)
            AuthDestination.Register -> RegisterScreen(authViewModel, onDestinationChange, onUserLoggedIn)
            AuthDestination.PasswordRecovery -> PasswordRecoveryScreen {
                onDestinationChange(AuthDestination.Login)
            }
            AuthDestination.StudentDashboard -> StudentDashboard(
                fullName = currentAccount?.fullName ?: "Estudiante",
                rut = currentAccount?.rut ?: "RUT no disponible",
                course = currentAccount?.course ?: SchoolCourses.DEFAULT_STUDENT_COURSE,
                gender = currentAccount?.gender ?: UserGender.Other,
                profilePhotoUri = profilePhotoUri,
                notebooks = notebooks.filter { notebook ->
                    currentAccount?.let { account -> notebook.isAccessibleBy(account) } == true
                },
                entries = studentEntries.filter { it.studentEmail.equals(currentAccount?.email, ignoreCase = true) },
                holidays = holidays,
                onLogout = onUserLoggedOut,
                onOpenProfile = { onDestinationChange(AuthDestination.Profile) },
                onOpenNotebook = onNotebookSelected,
                onOpenHistory = { onDestinationChange(AuthDestination.StudentHistory) }
            )
            AuthDestination.StudentNotebook -> StudentNotebookDetail(
                notebook = selectedNotebook?.takeIf {
                    currentAccount != null && it.isAccessibleBy(currentAccount)
                },
                onBack = { onDestinationChange(AuthDestination.StudentDashboard) },
                onCreateEntry = onStartNewEntry
            )
            AuthDestination.StudentEntry -> StudentEntryForm(
                initialEntry = editingEntry?.takeIf {
                    it.studentEmail.equals(currentAccount?.email, ignoreCase = true)
                },
                notebookPeriod = selectedNotebook?.periodLabel,
                holidays = holidays,
                onBack = {
                    onDestinationChange(
                        if (editingEntry != null) AuthDestination.StudentHistory
                        else AuthDestination.StudentNotebook
                    )
                },
                onSave = onStudentEntrySaved,
                onSaved = { onDestinationChange(AuthDestination.StudentHistory) }
            )
            AuthDestination.StudentHistory -> StudentHistory(
                entries = studentEntries.filter { it.studentEmail.equals(currentAccount?.email, ignoreCase = true) },
                onEditDraft = onEditDraftEntry,
                onDeleteDraft = onDeleteDraftEntry,
                onBack = { onDestinationChange(AuthDestination.StudentDashboard) }
            )
            AuthDestination.TeacherDashboard -> TeacherDashboard(
                fullName = currentAccount?.fullName ?: "Docente",
                rut = currentAccount?.rut ?: "RUT no disponible",
                gender = currentAccount?.gender ?: UserGender.Other,
                profilePhotoUri = profilePhotoUri,
                assignedCourse = currentAccount?.assignedCourse,
                assignedSubject = currentAccount?.assignedSubject,
                availableCourses = SchoolCourses.STUDENT_COURSES,
                notebooks = notebooks.filter { it.teacherEmail.equals(currentAccount?.email, ignoreCase = true) &&
                    it.course == currentAccount?.assignedCourse && it.subject == currentAccount?.assignedSubject },
                availableStudents = availableStudents,
                submittedEntries = teacherEntries.filter { entry ->
                    notebooks.any { notebook ->
                        notebook.id == entry.notebookId &&
                            notebook.teacherEmail.equals(currentAccount?.email, ignoreCase = true) &&
                            notebook.course == currentAccount?.assignedCourse &&
                            notebook.subject == currentAccount?.assignedSubject
                    }
                },
                holidays = holidays,
                onLogout = onUserLoggedOut,
                onOpenProfile = { onDestinationChange(AuthDestination.Profile) },
                onCreateNotebook = { onDestinationChange(AuthDestination.TeacherCreateNotebook) },
                onAssignCourse = onAssignCourse,
                onUpdateNotebookAssignments = onUpdateNotebookAssignments,
                onCloseNotebook = onCloseNotebook,
                onSetNotebookReminders = onSetNotebookReminders,
                onReviewEntry = onReviewEntry
            )
            AuthDestination.TeacherCreateNotebook -> TeacherCreateNotebook(
                availableStudents = availableStudents,
                teacherCourse = currentAccount?.assignedCourse,
                teacherSubject = currentAccount?.assignedSubject,
                onBack = { onDestinationChange(AuthDestination.TeacherDashboard) },
                onPublish = onNotebookPublished,
                onPublished = { onDestinationChange(AuthDestination.TeacherDashboard) }
            )
            AuthDestination.CoordinatorDashboard -> CoordinatorDashboard(
                onProfile = { onDestinationChange(AuthDestination.Profile) },
                onLogout = onUserLoggedOut
            )
            AuthDestination.AdminDashboard -> AdminDashboard(
                currentUserId = currentAccount?.remoteId,
                onProfile = { onDestinationChange(AuthDestination.Profile) },
                onLogout = onUserLoggedOut
            )
            AuthDestination.Profile -> ProfileScreen(
                fullName = currentAccount?.fullName ?: "Usuario",
                rut = currentAccount?.rut.orEmpty(),
                role = currentAccount?.role ?: UserRole.Student,
                course = currentAccount?.course ?: SchoolCourses.DEFAULT_STUDENT_COURSE,
                photoUri = profilePhotoUri,
                photoError = profilePhotoError,
                darkMode = darkMode,
                onToggleDarkMode = onToggleDarkMode,
                onBack = {
                    onDestinationChange(currentAccount?.role?.let(::homeFor) ?: AuthDestination.Welcome)
                },
                onUpdateName = onUpdateProfileName,
                onPhotoEdited = onPhotoEdited,
                onLogout = onUserLoggedOut
            )
        }
    }
}

@Composable
private fun WelcomeScreen(onDestinationChange: (AuthDestination) -> Unit) {
    AuthContainer {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "TU ESPACIO DE APRENDIZAJE",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Bitácora",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Registra y acompaña el aprendizaje de cada clase.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50))
                        )
                        Text(
                            text = "REGISTRO DE CLASE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Cada aprendizaje\nmerece quedar escrito.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                    Text(
                        text = "Ideas  ·  avances  ·  reflexiones",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { onDestinationChange(AuthDestination.Login) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Iniciar sesión", style = MaterialTheme.typography.titleSmall)
            }
            OutlinedButton(
                onClick = { onDestinationChange(AuthDestination.Register) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Crear una cuenta", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
internal fun AuthContainer(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.tertiaryContainer
                )))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 40.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    content()
                }
            }
        }
    }
}
