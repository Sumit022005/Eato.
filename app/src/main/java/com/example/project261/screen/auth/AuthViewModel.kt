package com.example.project261.screen.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseDatabase.getInstance().reference

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            _authState.value = AuthState.Loading
            fetchUserRole(currentUser.uid)
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }

    private fun fetchUserRole(uid: String) {
        db.child("users").child(uid).child("role").get()
            .addOnSuccessListener { snapshot ->
                val role = snapshot.getValue(String::class.java) ?: "user"
                _authState.value = AuthState.Authenticated(role)
            }
            .addOnFailureListener {
                _authState.value = AuthState.Unauthenticated
            }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Email and password cannot be empty")
            return
        }
        _authState.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    fetchUserRole(auth.currentUser!!.uid)
                } else {
                    _authState.value = AuthState.Error(
                        task.exception?.message ?: "Login failed"
                    )
                }
            }
    }

    // ✅ Added name and phone parameters
    fun register(email: String, password: String, role: String, name: String, phone: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Email and password cannot be empty")
            return
        }
        _authState.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser!!.uid

                    // ✅ Set display name in Firebase Auth so TopBar gets it immediately
                    val profileUpdate = UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build()
                    auth.currentUser!!.updateProfile(profileUpdate)

                    // ✅ Save all fields to Realtime DB — ProfileScreen and TopBar read from here
                    val userMap = hashMapOf<String, Any>(
                        "email"    to email,
                        "role"     to role,
                        "name"     to name,
                        "phone"    to phone,
                        "photoUrl" to ""    // empty until user uploads a photo
                    )
                    db.child("users").child(uid).setValue(userMap)
                        .addOnSuccessListener {
                            _authState.value = AuthState.Authenticated(role)
                        }
                        .addOnFailureListener { e ->
                            _authState.value = AuthState.Error(e.message ?: "Failed to save user")
                        }
                } else {
                    _authState.value = AuthState.Error(
                        task.exception?.message ?: "Registration failed"
                    )
                }
            }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }
}

sealed class AuthState {
    data class Authenticated(val role: String) : AuthState()
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Error(val message: String) : AuthState()
}