package com.example.paddycareapp

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase
import java.security.MessageDigest
import android.util.Log
import android.content.pm.PackageManager
import android.os.Build
import android.util.Base64

class RegMachOwnerActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etPhone: EditText
    private lateinit var btnSignUp: Button
    private lateinit var btnGoogle: Button
    private lateinit var btnFB: Button
    private lateinit var tvLoginLink: TextView

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var callbackManager: CallbackManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reg_mach_owner)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance("https://paddycare-app-default-rtdb.firebaseio.com")

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etPhone = findViewById(R.id.etPhone)
        btnSignUp = findViewById(R.id.btnSignUp)
        btnGoogle = findViewById(R.id.btnGoogle)
        btnFB = findViewById(R.id.btnFB)
        tvLoginLink = findViewById(R.id.tvLoginLink)

        // Google Sign In Setup
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        /* Facebook Login Setup
        callbackManager = CallbackManager.Factory.create()
        LoginManager.getInstance().registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
            override fun onSuccess(result: LoginResult) {
                handleFacebookAccessToken(result.accessToken.token)
            }
            override fun onCancel() {}
            override fun onError(error: FacebookException) {
                Toast.makeText(this@RegMachOwnerActivity, "Facebook Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
        */

        btnSignUp.setOnClickListener {
            registerUser()
        }

        btnGoogle.setOnClickListener {
            googleSignInLauncher.launch(googleSignInClient.signInIntent)
        }

        btnFB.setOnClickListener {
            Toast.makeText(this, "Facebook Login temporarily disabled", Toast.LENGTH_SHORT).show()
            // LoginManager.getInstance().logInWithReadPermissions(this, listOf("email", "public_profile"))
        }

        tvLoginLink.setOnClickListener {
            startActivity(Intent(this, LogMachOwnActivity::class.java))
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                info.signingInfo?.apkContentsSigners?.forEach { signature ->
                    val md = MessageDigest.getInstance("SHA")
                    md.update(signature.toByteArray())
                    val keyHash = Base64.encodeToString(md.digest(), Base64.DEFAULT)
                    Log.d("KeyHash:", keyHash)
                }
            } else {
                @Suppress("DEPRECATION")
                val info = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
                info.signatures?.forEach { signature ->
                    val md = MessageDigest.getInstance("SHA")
                    md.update(signature.toByteArray())
                    val keyHash = Base64.encodeToString(md.digest(), Base64.DEFAULT)
                    Log.d("KeyHash:", keyHash)
                }
            }
        } catch (e: Exception) {
            Log.e("KeyHash:", e.toString())
        }
    }

    private val googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                Toast.makeText(this, "Google Sign In Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    saveSocialUserToDatabase()
                } else {
                    Toast.makeText(this, "Auth Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun handleFacebookAccessToken(token: String) {
        val credential = FacebookAuthProvider.getCredential(token)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    saveSocialUserToDatabase()
                } else {
                    Toast.makeText(this, "Auth Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun registerUser() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val phone = etPhone.text.toString().trim()

        if (name.isEmpty()) { etName.error = "Name is required"; etName.requestFocus(); return }
        if (email.isEmpty()) { etEmail.error = "Email is required"; etEmail.requestFocus(); return }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { etEmail.error = "Valid email required"; etEmail.requestFocus(); return }
        if (password.isEmpty()) { etPassword.error = "Password is required"; etPassword.requestFocus(); return }
        if (password.length < 8) { etPassword.error = "Min length 8"; etPassword.requestFocus(); return }
        if (phone.isEmpty()) { etPhone.error = "Phone is required"; etPhone.requestFocus(); return }
        if (!phone.matches(Regex("^[0-9]{10}$"))) { etPhone.error = "Valid 10-digit phone number required"; etPhone.requestFocus(); return }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    val hashedPassword = hashPassword(password)
                    val user = User(name, email, hashedPassword, phone)

                    if (userId != null) {
                        database.getReference("MachineOwners").child(userId).setValue(user)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Registration Successful", Toast.LENGTH_LONG).show()
                                startActivity(Intent(this, MachineDashboardActivity::class.java))
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(this, "Database Error: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    }
                } else {
                    Toast.makeText(this, "Auth Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveSocialUserToDatabase() {
        val userId = auth.currentUser?.uid
        val name = auth.currentUser?.displayName ?: ""
        val email = auth.currentUser?.email ?: ""
        val user = User(name, email, "", "") // Social logins don't have local password/phone initially

        if (userId != null) {
            database.getReference("MachineOwners").child(userId).setValue(user)
                .addOnSuccessListener {
                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MachineDashboardActivity::class.java))
                    finish()
                }
                .addOnFailureListener {
                    Log.e("FirebaseData", "Failed to save social user: ${it.message}")
                    Toast.makeText(this, "Database Error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (::callbackManager.isInitialized) {
            callbackManager.onActivityResult(requestCode, resultCode, data)
        }
    }

    data class User(
        val name: String = "",
        val email: String = "",
        val passwordHash: String = "",
        val phone: String = ""
    )
}
