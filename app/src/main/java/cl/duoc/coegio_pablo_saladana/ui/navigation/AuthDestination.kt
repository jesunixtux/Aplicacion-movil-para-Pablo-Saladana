package cl.duoc.coegio_pablo_saladana.ui.navigation

import cl.duoc.coegio_pablo_saladana.domain.model.UserRole

/** Destinos que puede mostrar el contenedor principal de Compose. */
enum class AuthDestination {
    Welcome,
    Login,
    Register,
    PasswordRecovery,
    StudentDashboard,
    StudentNotebook,
    StudentEntry,
    StudentHistory,
    TeacherDashboard,
    TeacherCreateNotebook,
    CoordinatorDashboard,
    AdminDashboard,
    Profile
}

internal fun destinationForSession(
    savedDestination: AuthDestination?,
    role: UserRole?,
    hasNotebook: Boolean
): AuthDestination = when (role) {
    null -> when (savedDestination) {
        AuthDestination.Login, AuthDestination.Register, AuthDestination.PasswordRecovery -> savedDestination
        else -> AuthDestination.Welcome
    }
    UserRole.Student -> when (savedDestination) {
        AuthDestination.StudentDashboard, AuthDestination.StudentHistory, AuthDestination.Profile -> savedDestination
        AuthDestination.StudentNotebook, AuthDestination.StudentEntry ->
            if (hasNotebook) savedDestination else AuthDestination.StudentDashboard
        else -> AuthDestination.StudentDashboard
    }
    UserRole.Teacher -> when (savedDestination) {
        AuthDestination.TeacherDashboard, AuthDestination.TeacherCreateNotebook, AuthDestination.Profile -> savedDestination
        else -> AuthDestination.TeacherDashboard
    }
    UserRole.Coordinator -> when (savedDestination) {
        AuthDestination.CoordinatorDashboard, AuthDestination.Profile -> savedDestination
        else -> AuthDestination.CoordinatorDashboard
    }
    UserRole.Admin -> when (savedDestination) {
        AuthDestination.AdminDashboard, AuthDestination.Profile -> savedDestination
        else -> AuthDestination.AdminDashboard
    }
}

internal fun homeFor(role: UserRole): AuthDestination = when (role) {
    UserRole.Student -> AuthDestination.StudentDashboard
    UserRole.Teacher -> AuthDestination.TeacherDashboard
    UserRole.Coordinator -> AuthDestination.CoordinatorDashboard
    UserRole.Admin -> AuthDestination.AdminDashboard
}
