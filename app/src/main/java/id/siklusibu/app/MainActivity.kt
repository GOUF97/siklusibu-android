package id.siklusibu.app

import android.os.Bundle
import android.content.Intent
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.room.Room
import id.siklusibu.app.data.AppDatabase
import id.siklusibu.app.data.CycleEntry
import java.time.LocalDate
import id.siklusibu.app.security.DatabaseKeyStore
import id.siklusibu.app.security.LocalPinStore
import id.siklusibu.app.ui.LockScreen
import id.siklusibu.app.ui.SiklusIbuHome
import id.siklusibu.app.ui.StartupScreen
import id.siklusibu.app.ui.SiklusIbuTheme
import id.siklusibu.app.widget.CycleCoverWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.sqlcipher.database.SupportFactory
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

class MainActivity : FragmentActivity() {
    companion object { const val EXTRA_COVER_ACTION = "cover_action" }
    private val flexMode = MutableStateFlow(false)
    private val hingeHeightPx = MutableStateFlow(0)
    private var database: AppDatabase? = null
    private var coverActionPending = false
    private var screenUnlocked = false
    private val localPinStore by lazy { LocalPinStore(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        coverActionPending = intent.getBooleanExtra(EXTRA_COVER_ACTION, false)
        showLockedScreen()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                WindowInfoTracker.getOrCreate(this@MainActivity)
                    .windowLayoutInfo(this@MainActivity)
                    .collect { info ->
                        val fold = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull { feature ->
                            feature.state == FoldingFeature.State.HALF_OPENED &&
                                feature.orientation == FoldingFeature.Orientation.HORIZONTAL && feature.isSeparating
                        }
                        flexMode.value = fold != null
                        hingeHeightPx.value = fold?.bounds?.height() ?: 0
                    }
            }
        }
    }

    private fun showLockedScreen(message: String? = null) {
        screenUnlocked = false
        setContent {
            SiklusIbuTheme {
                LockScreen(
                    hasPin = localPinStore.hasPin(),
                    message = message,
                    onUnlock = { showUnlockPrompt(::openEncryptedDatabase) },
                    onSubmitPin = localPinStore::verify,
                    onSavePin = localPinStore::save,
                    onPinUnlock = { openEncryptedDatabase(true) },
                    pinFailureMessage = { if (localPinStore.isTemporarilyLocked()) getString(R.string.pin_locked) else "" },
                )
            }
        }
    }

    private fun showUnlockPrompt(onResult: (Boolean) -> Unit) {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (BiometricManager.from(this).canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            showLockedScreen(getString(R.string.auth_unavailable))
            return
        }
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onResult(true)
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) = onResult(false)
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.auth_title))
            .setSubtitle(getString(R.string.auth_subtitle))
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }

    private fun openEncryptedDatabase(unlocked: Boolean) {
        if (!unlocked) return
        screenUnlocked = true
        setContent { SiklusIbuTheme { StartupScreen() } }
        lifecycleScope.launch {
            try {
                val opened = withContext(Dispatchers.IO) {
                    val db = database ?: Room.databaseBuilder(applicationContext, AppDatabase::class.java, "siklusibu.db")
                        .openHelperFactory(SupportFactory(DatabaseKeyStore(this@MainActivity).passphrase()))
                        .addMigrations(AppDatabase.MIGRATION_1_2)
                        .build()
                        .also { database = it }
                    db.openHelper.writableDatabase
                    if (coverActionPending) {
                        val active = db.cycleDao().getAll().firstOrNull { it.endDate == null }
                        if (active == null) db.cycleDao().save(CycleEntry(startDate = LocalDate.now().toString()))
                        else db.cycleDao().finishPeriod(active.id, LocalDate.now().toString())
                        coverActionPending = false
                    }
                    db
                }
                CycleCoverWidgetProvider.refresh(this@MainActivity)
                setContent {
                    val isFlexMode by flexMode.collectAsState()
                    val hingeHeight by hingeHeightPx.collectAsState()
                    SiklusIbuTheme {
                        SiklusIbuHome(
                            database = opened,
                            isFlexMode = isFlexMode,
                            hingeHeightPx = hingeHeight,
                            onAllDataDeleted = {
                                localPinStore.clear()
                                cacheDir.deleteRecursively()
                                showLockedScreen()
                            },
                        )
                    }
                }
            } catch (_: Exception) {
                database?.close()
                database = null
                showLockedScreen(getString(R.string.database_open_error))
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_COVER_ACTION, false)) {
            coverActionPending = true
            if (screenUnlocked && database != null) {
                lifecycleScope.launch {
                    val db = database ?: return@launch
                    withContext(Dispatchers.IO) {
                        val active = db.cycleDao().getAll().firstOrNull { it.endDate == null }
                        if (active == null) db.cycleDao().save(CycleEntry(startDate = LocalDate.now().toString()))
                        else db.cycleDao().finishPeriod(active.id, LocalDate.now().toString())
                    }
                    coverActionPending = false
                    CycleCoverWidgetProvider.refresh(this@MainActivity)
                }
            } else showLockedScreen()
        }
    }

    override fun onDestroy() {
        database?.close()
        database = null
        super.onDestroy()
    }
}
