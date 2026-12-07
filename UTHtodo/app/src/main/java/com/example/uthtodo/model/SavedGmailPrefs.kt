package com.example.uthtodo.model

import android.content.Context

class SavedGmailPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("uth_saved_gmails", Context.MODE_PRIVATE)

    fun getSavedEmails(): List<String> {
        return prefs.getStringSet("emails", emptySet())
            ?.toList()
            ?.sorted()
            ?: emptyList()
    }

    fun saveEmail(email: String) {
        val clean = email.trim().lowercase()
        if (clean.isEmpty()) return
        val updated = prefs.getStringSet("emails", emptySet())?.toMutableSet() ?: mutableSetOf()
        updated.add(clean)
        prefs.edit().putStringSet("emails", updated).apply()
    }
}