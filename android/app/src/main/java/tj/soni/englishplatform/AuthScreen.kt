package tj.soni.englishplatform

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(onSuccess: () -> Unit) {
    var isRegister by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val repository = remember { AuthRepository() }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "ENGLISH PLATFORM",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(12.dp))

        Text(
            if (isRegister) "Сабти номи нав" else "Хуш омадед!",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Парол") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.length < 6) {
                    message = "Email-ро ворид кун. Парол бояд камаш 6 аломат бошад."
                    return@Button
                }

                scope.launch {
                    loading = true
                    message = "Лутфан интизор шав..."

                    val result = if (isRegister) {
                        repository.signUp(email, password)
                    } else {
                        repository.signIn(email, password)
                    }

                    loading = false

                    result.fold(
                        onSuccess = { successMessage ->
                            val sessionExists =
                                SupabaseClient.client.auth.currentSessionOrNull() != null

                            if (sessionExists) {
                                message = "Муваффақ шуд! Ба барнома ворид мешавӣ..."
                                onSuccess()
                            } else {
                                message = if (isRegister) {
                                    "Сабти ном шуд. Акнун бо Email ва парол ворид шав."
                                } else {
                                    "Сессияи воридшавӣ сохта нашуд. Бори дигар кӯшиш кун."
                                }
                            }
                        },
                        onFailure = {
                            message = it.message ?: "Хатогӣ ҳангоми пайвастшавӣ"
                        }
                    )
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(if (isRegister) "САБТИ НОМ" else "ВОРОИД ШУДАН")
            }
        }

        TextButton(
            onClick = {
                isRegister = !isRegister
                message = ""
            }
        ) {
            Text(
                if (isRegister) "Аллакай ҳисоб дорӣ? Ворид шав"
                else "Ҳисоб надорӣ? Сабти ном кун"
            )
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(message, color = MaterialTheme.colorScheme.primary)
        }
    }
}
