package ma.beestor.admin.core

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser

/** Email/password sign-in against the shared Firebase Auth project. */
class AuthRepository {
    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser

    fun addStateListener(listener: FirebaseAuth.AuthStateListener) = auth.addAuthStateListener(listener)

    fun removeStateListener(listener: FirebaseAuth.AuthStateListener) = auth.removeAuthStateListener(listener)

    fun signIn(email: String, password: String): Task<AuthResult> =
        auth.signInWithEmailAndPassword(email.trim(), password)

    fun sendPasswordReset(email: String): Task<Void> = auth.sendPasswordResetEmail(email.trim())

    fun signOut() = auth.signOut()

    fun errorMessage(e: Throwable?): String {
        val code = (e as? FirebaseAuthException)?.errorCode ?: ""
        return when {
            code == "auth/too-many-requests" -> "محاولات كثيرة. حاول لاحقًا."
            code.contains("user-not-found") ||
                code.contains("wrong-password") ||
                code.contains("invalid-email") ||
                code.contains("invalid-credential") ||
                code.contains("bad") -> "البريد الإلكتروني أو كلمة المرور غير صحيحة"
            else -> "تعذّر تسجيل الدخول. تحقّق من الاتصال."
        }
    }
}
