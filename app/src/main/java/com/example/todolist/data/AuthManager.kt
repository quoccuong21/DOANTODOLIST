package com.example.todolist.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

data class User(
    val uid: String,
    val username: String?,
    val email: String?
)

object AuthManager {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    var currentUser: User? = null
        private set

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val firebaseUser: FirebaseUser? = firebaseAuth.currentUser
            currentUser = firebaseUser?.let { User(it.uid, it.displayName, it.email) }
        }
    }

    fun register(username: String, email: String, password: String, callback: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    val profileUpdates = com.google.firebase.auth.userProfileChangeRequest {
                        displayName = username
                    }
                    firebaseUser?.updateProfile(profileUpdates)?.addOnCompleteListener { profileUpdateTask ->
                        if (profileUpdateTask.isSuccessful) {
                            currentUser = User(firebaseUser.uid, username, email)
                            callback(true, null)
                        } else {
                            callback(false, profileUpdateTask.exception?.message)
                        }
                    }
                } else {
                    callback(false, task.exception?.message)
                }
            }
    }

    fun login(email: String, password: String, callback: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser!!
                    currentUser = User(firebaseUser.uid, firebaseUser.displayName, firebaseUser.email)
                    callback(true, null)
                } else {
                    callback(false, task.exception?.message)
                }
            }
    }

    fun logout() {
        auth.signOut()
        currentUser = null
    }

    fun resetPassword(email: String, callback: (Boolean, String?) -> Unit) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, null)
                } else {
                    callback(false, task.exception?.message)
                }
            }
    }

    fun changePassword(newPassword: String, callback: (Boolean, String?) -> Unit) {
        val user = auth.currentUser ?: return callback(false, "No user is logged in.")
        user.updatePassword(newPassword)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, null)
                } else {
                    callback(false, task.exception?.message)
                }
            }
    }

    fun updateUser(newUsername: String, newEmail: String, callback: (Boolean, String?) -> Unit) {
        val user = auth.currentUser ?: return callback(false, "No user is logged in.")

        val profileUpdates = com.google.firebase.auth.userProfileChangeRequest {
            displayName = newUsername
        }

        user.updateProfile(profileUpdates).addOnCompleteListener { profileUpdateTask ->
            if (profileUpdateTask.isSuccessful) {
                user.updateEmail(newEmail).addOnCompleteListener { emailUpdateTask ->
                    if (emailUpdateTask.isSuccessful) {
                        currentUser = User(user.uid, newUsername, newEmail)
                        callback(true, null)
                    } else {
                        callback(false, emailUpdateTask.exception?.message)
                    }
                }
            } else {
                callback(false, profileUpdateTask.exception?.message)
            }
        }
    }

    fun deleteUser(callback: (Boolean, String?) -> Unit) {
        val user = auth.currentUser ?: return callback(false, "No user is logged in.")
        user.delete()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    currentUser = null
                    callback(true, null)
                } else {
                    callback(false, task.exception?.message)
                }
            }
    }
}