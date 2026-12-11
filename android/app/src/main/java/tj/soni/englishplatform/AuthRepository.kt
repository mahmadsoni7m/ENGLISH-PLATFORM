package tj.soni.englishplatform

import io.github.jan.supabase.auth.auth

import io.github.jan.supabase.auth.providers.builtin.Email

class AuthRepository {

    private val auth = SupabaseClient.client.auth

    suspend fun signUp(email: String, password: String): Result<String> {
        return runCatching {
            auth.signUpWith(Email) {
                this.email = email.trim()
                this.password = password
            }
            "Сабти ном иҷро шуд. Агар тасдиқи email фаъол бошад, почтаи худро санҷ."
        }
    }

    suspend fun signIn(email: String, password: String): Result<String> {
        return runCatching {
            auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
            "Воридшавӣ муваффақ шуд!"
        }
    }

    suspend fun signOut() {
        auth.signOut()
    }
}
