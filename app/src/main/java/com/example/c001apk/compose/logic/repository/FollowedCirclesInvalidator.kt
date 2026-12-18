package com.example.c001apk.compose.logic.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Process-scoped invalidation signal for the user's followed topics & digital products.
 * Emits a monotonically increasing version whenever a follow/unfollow mutation succeeds.
 */
@Singleton
class FollowedCirclesInvalidator @Inject constructor() {

    private val _version = MutableStateFlow(0L)
    val version: StateFlow<Long> = _version.asStateFlow()

    fun invalidate() {
        _version.update { it + 1L }
    }
}
