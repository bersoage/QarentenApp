package app.qarentenapp.ui

import app.qarentenapp.t

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qarentenapp.R
import app.qarentenapp.core.Repo
import app.qarentenapp.core.Security

private fun checkPassword(p: String): Boolean {
    val s = Repo.config.value.settings
    return Security.check(p, s.passwordSalt, s.passwordHash)
}

/** Pantalla de bloqueo al abrir la app. */
@Composable
fun LockScreen(onUnlock: (String) -> Boolean) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(painterResource(R.drawable.marca_q), null, Modifier.height(140.dp))
        Spacer(Modifier.height(24.dp))
        Text(t(R.string.enter_password), color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = text, onValueChange = { text = it; error = false },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { error = !onUnlock(text) }),
            isError = error,
            supportingText = { if (error) Text(t(R.string.wrong_password)) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = { error = !onUnlock(text) }, modifier = Modifier.fillMaxWidth()) { Text(t(R.string.unlock)) }
    }
}

/** Diálogo de contraseña para accesos directos, widgets y ventanas flotantes. */
@Composable
fun PasswordDialog(onCancel: () -> Unit, onOk: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    if (done) return
    val submit: () -> Unit = {
        if (checkPassword(text)) {
            done = true
            onOk()
        } else {
            error = true
        }
    }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(t(R.string.password)) },
        text = {
            OutlinedTextField(
                value = text, onValueChange = { text = it; error = false },
                singleLine = true, visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                isError = error,
                supportingText = { if (error) Text(t(R.string.wrong_password), color = MaterialTheme.colorScheme.error) },
            )
        },
        confirmButton = { TextButton(onClick = { submit() }) { Text(t(R.string.ok)) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(t(R.string.cancel)) } },
    )
}

/** Diálogo para crear o cambiar la contraseña. */
@Composable
fun SetPasswordDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(R.string.password)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(a, { a = it; err = null }, label = { Text(t(R.string.password)) }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                OutlinedTextField(b, { b = it; err = null }, label = { Text(t(R.string.confirm_password)) }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                err = when {
                    a.length < 4 -> t(R.string.password_short)
                    a != b -> t(R.string.password_mismatch)
                    else -> null
                }
                if (err == null) onSave(a)
            }) { Text(t(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(R.string.cancel)) } },
    )
}

/** Pantalla de bloqueo al abrir la app con huella o con el bloqueo del celular. */
@Composable
fun DeviceLockScreen(onUnlocked: () -> Unit) {
    val state = remember { AuthState() }
    fun ask() = state.ask(t(R.string.unlock_app), onOk = onUnlocked)
    androidx.compose.runtime.LaunchedEffect(Unit) { ask() }
    AuthGate(state)
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(painterResource(R.drawable.marca_q), null, Modifier.height(140.dp))
        Spacer(Modifier.height(24.dp))
        Text(t(R.string.app_locked), color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
        Spacer(Modifier.height(16.dp))
        Button(onClick = { ask() }) { Text(t(R.string.unlock)) }
    }
}
