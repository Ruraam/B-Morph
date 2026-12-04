package com.ruraam.bmorph.home

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent

/**
 * Wraps the public HOME role APIs. The role is never assumed: the UI always reads the
 * current state and Android remains the authority for granting or removing it.
 */
class HomeRoleController(context: Context) {
    private val roleManager = context.applicationContext.getSystemService(RoleManager::class.java)

    val isAvailable: Boolean
        get() = roleManager?.isRoleAvailable(RoleManager.ROLE_HOME) == true

    val isHeld: Boolean
        get() = roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true

    fun createRequestIntent(): Intent? = if (isAvailable) {
        roleManager?.createRequestRoleIntent(RoleManager.ROLE_HOME)
    } else {
        null
    }
}
