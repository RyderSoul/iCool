package com.example.c001apk.compose.logic.datastore

import androidx.datastore.core.DataStore
import com.example.c001apk.compose.logic.repository.AuthSessionCoordinator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthSessionDataSourceTest {

    @Test
    fun slowStartupRefresh_doesNotOverwriteLogoutOrSwitchedAccount() = runBlocking {
        val store = FakePreferencesDataStore(
            UserPreferencesCompat.default().copy(
                isLogin = true,
                uid = "userA",
                username = "UserA",
                token = "tokenA",
            )
        )
        val dataSource = UserPreferencesDataSource(store)
        val coordinator = AuthSessionCoordinator()

        val startupEpoch = coordinator.currentEpoch

        // User logs out before slow checkLoginInfo finishes
        coordinator.nextEpoch()
        dataSource.clearLoginSession()

        val appliedAfterLogout = dataSource.updateLoginSessionIfMatches(
            expectedUid = "userA",
            expectedToken = "tokenA",
            uid = "userA",
            username = "UserA",
            token = "refreshedTokenA",
            userAvatar = "https://avatar/a.png",
            epochCheck = { coordinator.currentEpoch == startupEpoch },
        )
        assertFalse(appliedAfterLogout)
        assertFalse(store.state.value.isLogin)
        assertEquals("", store.state.value.uid)

        // User logs into account B, then stale startup check returns "登录信息有误"
        coordinator.nextEpoch()
        dataSource.updateLoginSession(uid = "userB", username = "UserB", token = "tokenB")

        val clearedAccountB = dataSource.clearLoginSessionIfMatches(
            expectedUid = "userA",
            expectedToken = "tokenA",
            epochCheck = { coordinator.currentEpoch == startupEpoch },
        )
        assertFalse(clearedAccountB)
        assertTrue(store.state.value.isLogin)
        assertEquals("userB", store.state.value.uid)
        assertEquals("tokenB", store.state.value.token)

        // Matching epoch & session DOES apply refresh cleanly
        val currentEpoch = coordinator.currentEpoch
        val appliedForB = dataSource.updateLoginSessionIfMatches(
            expectedUid = "userB",
            expectedToken = "tokenB",
            uid = "userB",
            username = "UserBUpdated",
            token = "tokenB2",
            userAvatar = "https://avatar/b.png",
            epochCheck = { coordinator.currentEpoch == currentEpoch },
        )
        assertTrue(appliedForB)
        assertEquals("tokenB2", store.state.value.token)
        assertEquals("https://avatar/b.png", store.state.value.userAvatar)
    }

    @Test
    fun concurrentLogout_doesNotClearNewerLoginSession() = runBlocking {
        val store = FakePreferencesDataStore(
            UserPreferencesCompat.default().copy(
                isLogin = true,
                uid = "oldUser",
                username = "OldUser",
                token = "oldToken",
            )
        )
        val dataSource = UserPreferencesDataSource(store)
        val coordinator = AuthSessionCoordinator()

        // Logout captures old credentials & bumps epoch before async DataStore write
        val expectedUid = store.state.value.uid
        val expectedToken = store.state.value.token
        val logoutEpoch = coordinator.nextEpoch()

        // Before logout's coroutine reaches DataStore, a concurrent new login completes
        coordinator.nextEpoch()
        dataSource.updateLoginSession(uid = "newUser", username = "NewUser", token = "newToken")

        // Delayed logout write must NOT wipe the new session
        val cleared = dataSource.clearLoginSessionIfMatches(
            expectedUid = expectedUid,
            expectedToken = expectedToken,
            epochCheck = { coordinator.currentEpoch == logoutEpoch },
        )
        assertFalse(cleared)
        assertTrue(store.state.value.isLogin)
        assertEquals("newUser", store.state.value.uid)
        assertEquals("newToken", store.state.value.token)

        // Normal non-raced logout of newUser succeeds cleanly
        val cleanLogoutEpoch = coordinator.nextEpoch()
        val cleanCleared = dataSource.clearLoginSessionIfMatches(
            expectedUid = "newUser",
            expectedToken = "newToken",
            epochCheck = { coordinator.currentEpoch == cleanLogoutEpoch },
        )
        assertTrue(cleanCleared)
        assertFalse(store.state.value.isLogin)
        assertEquals("", store.state.value.uid)
    }

    private class FakePreferencesDataStore(
        initial: UserPreferencesCompat
    ) : DataStore<UserPreferencesCompat> {
        val state = MutableStateFlow(initial)
        override val data: Flow<UserPreferencesCompat> = state
        override suspend fun updateData(
            transform: suspend (t: UserPreferencesCompat) -> UserPreferencesCompat
        ): UserPreferencesCompat {
            val next = transform(state.value)
            state.value = next
            return next
        }
    }
}
