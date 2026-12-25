package com.pinder.app.login

/**
 * What the registration form asks for.
 *
 * @param lookingFor one of the genders in Preferences
 */
data class NewUser(val name: String, val sex: String, val lookingFor: String, val dateOfBirth: String)
