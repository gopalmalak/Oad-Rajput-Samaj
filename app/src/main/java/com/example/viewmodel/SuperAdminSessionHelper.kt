package com.example.viewmodel

import android.content.Context
import com.example.model.AdminRole

/**
 * Immutable payload encapsulating all data required to apply a verified
 * Super Admin / Admin session to [SamajUiState] inside a single-capture lambda.
 * Keeping this as one object keeps ART lambda argument registers minimal (<= 3).
 */
data class SuperAdminSessionPayload(
    val adminIdentifier: String,
    val role: AdminRole = AdminRole.SUPER_ADMIN,
    val stateHindi: String = ALL_INDIA_LABEL,
    val districtHindi: String = ALL_DISTRICTS_LABEL,
    val currentUid: String? = null,
    val message: String = ""
) {
    val effectiveRole: AdminRole
        get() = if (role == AdminRole.NONE) AdminRole.SUPER_ADMIN else role

    val resolvedState: String
        get() = stateHindi.ifBlank { ALL_INDIA_LABEL }

    val resolvedDistrict: String
        get() = districtHindi.ifBlank { ALL_DISTRICTS_LABEL }

    companion object {
        const val ALL_INDIA_LABEL = "संपूर्ण भारत (All India)"
        const val ALL_DISTRICTS_LABEL = "समस्त जिले (All Districts)"
    }
}

/**
 * Immutable payload for switching between SUPER_ADMIN / STATE_ADMIN / DISTRICT_ADMIN views.
 */
data class AdminRoleSwitchPayload(
    val role: AdminRole,
    val stateHindi: String,
    val districtHindi: String
) {
    val effectiveRole: AdminRole
        get() = if (role == AdminRole.NONE) AdminRole.SUPER_ADMIN else role
}

/**
 * Encapsulates Super Admin session validation, preference persistence, and
 * [SamajUiState] transitions to reduce bytecode register pressure inside [SamajViewModel].
 */
object SuperAdminSessionHelper {

    private const val PREFS_NAME = "admin_dashboard_prefs"
    private const val KEY_PREFIX = "super_admin_exited_to_user_app_"

    fun isAuthorizedSuperAdmin(
        isAdminLoggedIn: Boolean,
        adminRole: AdminRole,
        authUid: String?,
        authEmail: String?,
        authorizedUid: String,
        authorizedEmail: String
    ): Boolean {
        return isAdminLoggedIn &&
            adminRole == AdminRole.SUPER_ADMIN &&
            !authUid.isNullOrBlank() &&
            authUid == authorizedUid &&
            authEmail.equals(authorizedEmail, ignoreCase = true)
    }

    fun isAuthorizedForDashboard(
        isAdminLoggedIn: Boolean,
        adminRole: AdminRole,
        authUid: String?,
        authEmail: String?,
        authorizedUid: String,
        authorizedEmail: String
    ): Boolean {
        if (!isAdminLoggedIn || adminRole == AdminRole.NONE || authUid.isNullOrBlank()) {
            return false
        }
        return adminRole != AdminRole.SUPER_ADMIN || (
            authUid == authorizedUid &&
                authEmail.equals(authorizedEmail, ignoreCase = true)
            )
    }

    fun buildPrefKey(uid: String?, fallbackUid: String): String {
        val cleanUid = uid?.takeIf { it.isNotBlank() } ?: fallbackUid
        return "$KEY_PREFIX$cleanUid"
    }

    fun persistExitFlag(
        context: Context?,
        uid: String?,
        fallbackUid: String,
        exited: Boolean
    ) {
        val prefs = context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?: return
        runCatching {
            val editor = prefs.edit()
            if (exited) {
                editor.putBoolean(buildPrefKey(uid, fallbackUid), true)
            } else {
                editor.remove(buildPrefKey(uid, fallbackUid))
                editor.remove(buildPrefKey(fallbackUid, fallbackUid))
            }
            editor.apply()
        }
    }

    fun readExitFlag(
        context: Context?,
        uid: String?,
        fallbackUid: String
    ): Boolean {
        val prefs = context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?: return false
        return runCatching {
            prefs.getBoolean(buildPrefKey(uid, fallbackUid), false)
        }.getOrDefault(false)
    }

    fun applySessionGrant(state: SamajUiState, payload: SuperAdminSessionPayload): SamajUiState {
        val effectiveRole = payload.effectiveRole
        val resolvedState = payload.resolvedState
        val resolvedDistrict = payload.resolvedDistrict
        val uid = payload.currentUid
        return state.copy(
            onboarding = state.onboarding.copy(
                isAuthenticatingAdminEmail = false,
                adminLoginEmailInput = "",
                adminLoginPasswordInput = "",
                showAdminEmailLoginDialog = false,
                isAdminLoginModeOnOtpScreen = false
            ),
            currentUser = state.currentUser.copy(
                adminRole = effectiveRole,
                adminState = resolvedState,
                adminDistrict = resolvedDistrict
            ),
            adminControl = state.adminControl.copy(
                isAdminLoggedIn = true,
                isShowingAdminDashboard = true,
                adminRole = effectiveRole,
                adminState = resolvedState,
                adminDistrict = resolvedDistrict,
                verifiedSuperAdminUid = if (effectiveRole == AdminRole.SUPER_ADMIN && !uid.isNullOrBlank()) {
                    uid
                } else {
                    state.verifiedSuperAdminUid
                }
            ),
            auth = state.auth.copy(
                firebaseAuthUid = uid ?: state.firebaseAuthUid,
                firebaseAuthPhoneOrEmail = payload.adminIdentifier,
                isShowingLoginScreen = false,
                isOtpStep = false
            ),
            adminEmailAuthError = null,
            loginError = null,
            statusBannerMessage = payload.message
        )
    }

    fun applyRoleSwitch(state: SamajUiState, payload: AdminRoleSwitchPayload): SamajUiState {
        val effectiveRole = payload.effectiveRole
        val scopeLabel = if (effectiveRole == AdminRole.DISTRICT_ADMIN) {
            "${payload.districtHindi}, ${payload.stateHindi}"
        } else {
            payload.stateHindi
        }
        return state.copy(
            adminControl = state.adminControl.copy(
                isAdminLoggedIn = true,
                adminRole = effectiveRole,
                adminState = payload.stateHindi,
                adminDistrict = payload.districtHindi
            ),
            currentUser = state.currentUser.copy(
                adminRole = effectiveRole,
                adminState = payload.stateHindi,
                adminDistrict = payload.districtHindi
            ),
            statusBannerMessage = "👑 एडमिन पदानुक्रम मोड बदला गया: ${effectiveRole.hindiBadge} ($scopeLabel)"
        )
    }

    fun applyDashboardVisibility(
        state: SamajUiState,
        show: Boolean,
        isAuthorized: Boolean
    ): SamajUiState {
        if (!show) {
            return state.copy(
                adminControl = state.adminControl.copy(isShowingAdminDashboard = false)
            )
        }
        return if (!isAuthorized) {
            state.copy(
                adminControl = state.adminControl.copy(isShowingAdminDashboard = false),
                onboarding = state.onboarding.copy(
                    showAdminEmailLoginDialog = true,
                    isAdminLoginModeOnOtpScreen = false,
                    adminLoginEmailInput = "",
                    adminLoginPasswordInput = ""
                ),
                adminEmailAuthError = null
            )
        } else {
            state.copy(
                adminControl = state.adminControl.copy(isShowingAdminDashboard = true)
            )
        }
    }

    fun applyAdminLogout(state: SamajUiState): SamajUiState {
        return state.copy(
            currentUser = state.currentUser.copy(adminRole = AdminRole.NONE),
            adminControl = state.adminControl.copy(
                isAdminLoggedIn = false,
                isShowingAdminDashboard = false,
                adminRole = AdminRole.NONE
            ),
            statusBannerMessage = "एडमिन सत्र सुरक्षित रूप से लॉगआउट कर दिया गया है।"
        )
    }
}
