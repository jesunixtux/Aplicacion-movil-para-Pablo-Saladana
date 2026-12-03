package cl.duoc.coegio_pablo_saladana.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import cl.duoc.coegio_pablo_saladana.data.remote.ResetConfirmInput
import cl.duoc.coegio_pablo_saladana.data.remote.ResetRequestInput
import cl.duoc.coegio_pablo_saladana.data.remote.SchoolBackend
import cl.duoc.coegio_pablo_saladana.data.remote.backendMessage
import kotlinx.coroutines.launch

@Composable
internal fun PasswordRecoveryScreen(onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Recuperar contraseña", style = MaterialTheme.typography.headlineMedium)
        Text("Solicita un código para tu cuenta. En desarrollo se entrega en el buzón local del backend.")
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Correo electrónico") }, singleLine = true,
            isError = email.isNotBlank() && !email.contains("@"),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                scope.launch {
                    busy = true
                    message = runCatching {
                        SchoolBackend.api.requestReset(ResetRequestInput(email.trim()))
                        "Si la cuenta está activa, el código se envió al buzón local de desarrollo."
                    }.getOrElse { backendMessage("recuperación", it) }
                    busy = false
                }
            },
            enabled = !busy && email.contains("@"),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Solicitar código") }
        OutlinedTextField(
            value = code, onValueChange = { code = it },
            label = { Text("Código de recuperación") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Nueva contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            isError = password.isNotEmpty() && password.length < 8,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                scope.launch {
                    busy = true
                    message = runCatching {
                        SchoolBackend.api.confirmReset(ResetConfirmInput(code.trim(), password))
                        "Contraseña actualizada. Ya puedes iniciar sesión."
                    }.getOrElse { backendMessage("recuperación", it) }
                    busy = false
                }
            },
            enabled = !busy && code.isNotBlank() && password.length >= 8,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cambiar contraseña") }
        message?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        TextButton(onClick = onBack) { Text("Volver al inicio de sesión") }
    }
}
