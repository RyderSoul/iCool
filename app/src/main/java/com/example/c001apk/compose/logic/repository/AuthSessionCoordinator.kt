package com.example.c001apk.compose.logic.repository

import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Coordinates login/logout session epochs across startup checks, login flows, and logout,
 * preventing slow background checkLoginInfo responses from clobbering a newer login or logout.
 */
@Singleton
class AuthSessionCoordinator @Inject constructor() {

    private val epoch = AtomicLong(0L)

    val currentEpoch: Long
        get() = epoch.get()

    fun nextEpoch(): Long = epoch.incrementAndGet()
}
