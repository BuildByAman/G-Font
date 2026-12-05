package app.gfont.andriod.core.update

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed class UpdateState {
    object Idle : UpdateState()
    object CheckingForUpdate : UpdateState()
    data class UpdateAvailable(val isFlexible: Boolean) : UpdateState()
    object Downloading : UpdateState()
    object ReadyToInstall : UpdateState()
    object Updated : UpdateState()
    data class Error(val message: String) : UpdateState()
}

class InAppUpdateManager(private val context: Context) {

    companion object {
        const val UPDATE_REQUEST_CODE = 500
        // Priority >= 4 triggers immediate update
        private const val IMMEDIATE_PRIORITY_THRESHOLD = 4
    }

    private val appUpdateManager = AppUpdateManagerFactory.create(context)
    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState

    private val installStateListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADING -> _updateState.value = UpdateState.Downloading
            InstallStatus.DOWNLOADED  -> _updateState.value = UpdateState.ReadyToInstall
            InstallStatus.INSTALLED   -> _updateState.value = UpdateState.Updated
            InstallStatus.FAILED      -> _updateState.value = UpdateState.Error("Download failed")
            else -> { /* no-op */ }
        }
    }

    init {
        appUpdateManager.registerListener(installStateListener)
    }

    fun checkForUpdate(activity: Activity) {
        _updateState.value = UpdateState.CheckingForUpdate
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                val priority = info.updatePriority()
                val isImmediate = priority >= IMMEDIATE_PRIORITY_THRESHOLD &&
                        info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                val isFlexible = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)

                _updateState.value = UpdateState.UpdateAvailable(!isImmediate)

                when {
                    isImmediate -> {
                        appUpdateManager.startUpdateFlow(
                            info, activity,
                            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                        )
                    }
                    isFlexible -> {
                        appUpdateManager.startUpdateFlow(
                            info, activity,
                            AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                        )
                    }
                    else -> _updateState.value = UpdateState.Idle
                }
            } else if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                // Resume interrupted immediate update
                appUpdateManager.startUpdateFlow(
                    info, activity,
                    AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                )
            } else {
                _updateState.value = UpdateState.Idle
            }
        }.addOnFailureListener {
            Log.w("InAppUpdate", "Update check failed: ${it.message}")
            _updateState.value = UpdateState.Idle
        }
    }

    /** Call when user accepts the downloaded flexible update */
    fun completeUpdate() {
        appUpdateManager.completeUpdate()
    }

    fun cleanup() {
        appUpdateManager.unregisterListener(installStateListener)
    }
}
