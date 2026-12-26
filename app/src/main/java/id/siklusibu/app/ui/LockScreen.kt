package id.siklusibu.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import id.siklusibu.app.R

@Composable
fun LockScreen(
    hasPin: Boolean,
    message: String? = null,
    onUnlock: () -> Unit,
    onSubmitPin: (String) -> Boolean,
    onSavePin: (String) -> Boolean,
    onPinUnlock: () -> Unit,
    pinFailureMessage: () -> String,
) {
    var pin by rememberSaveable { mutableStateOf("") }
    var confirmation by rememberSaveable { mutableStateOf("") }
    var localMessage by rememberSaveable { mutableStateOf<String?>(null) }
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.welcome_title), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.welcome_body), Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodyLarge)
            val invalidPinText = stringResource(R.string.pin_invalid)
            val mismatchText = stringResource(R.string.pin_mismatch)
            val shownMessage = localMessage ?: message
            if (shownMessage != null) {
                Text(shownMessage, Modifier.padding(top = 20.dp), style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error)
            }
            if (hasPin) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 8 && it.all { digit -> digit in '0'..'9' }) pin = it },
                    label = { Text(stringResource(R.string.pin_label)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.padding(top = 20.dp),
                    singleLine = true,
                )
                Button(onClick = {
                    if (onSubmitPin(pin)) onPinUnlock()
                    else localMessage = pinFailureMessage().ifBlank { invalidPinText }
                }, modifier = Modifier.padding(top = 12.dp).heightIn(min = 56.dp), enabled = pin.length in 4..8) {
                    Text(stringResource(R.string.unlock_pin))
                }
            } else {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 8 && it.all { digit -> digit in '0'..'9' }) pin = it },
                    label = { Text(stringResource(R.string.pin_create_label)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.padding(top = 20.dp),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = confirmation,
                    onValueChange = { if (it.length <= 8 && it.all { digit -> digit in '0'..'9' }) confirmation = it },
                    label = { Text(stringResource(R.string.pin_confirm_label)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.padding(top = 12.dp),
                    singleLine = true,
                )
                Button(onClick = {
                    if (pin == confirmation && onSavePin(pin)) onPinUnlock()
                    else localMessage = mismatchText
                }, modifier = Modifier.padding(top = 12.dp).heightIn(min = 56.dp), enabled = pin.length in 4..8 && confirmation.length in 4..8) {
                    Text(stringResource(R.string.save_pin))
                }
            }
            Button(onClick = onUnlock, modifier = Modifier.padding(top = 16.dp).heightIn(min = 56.dp)) {
                Text(stringResource(R.string.unlock_biometric))
            }
        }
    }
}

@Composable
fun StartupScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.starting_up), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
