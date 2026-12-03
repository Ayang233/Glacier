package com.ayang.glacier.ui

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.ayang.glacier.R
import com.ayang.glacier.ui.icons.MiuixSymbols
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 启动校验。
 *
 * 不是"每次进入页面都验证"，而是**回到后台就重新上锁**：
 * 这与系统应用锁的语义一致，也避免用户从最近任务切回来时绕过。
 */
@Composable
fun SessionLock(
    requireUnlock: Boolean,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    // 资源文案在组合期取好：`BiometricPrompt` 的构建发生在 LaunchedEffect 里，
    // 那里再读 `context.getString` 会绕过 Compose 的 configuration 感知
    // （Compose 1.13 的 lint 规则 LocalContextGetResourceValueCall）。
    val appName = stringResource(R.string.app_name)
    val promptSubtitle = stringResource(R.string.biometric_login)
    var unlocked by rememberSaveable { mutableStateOf(!requireUnlock) }
    var failure by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(requireUnlock) {
        if (requireUnlock) {
            unlocked = false
            attempt++
        } else {
            unlocked = true
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (requireUnlock) unlocked = false
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        if (requireUnlock && !unlocked) attempt++
    }

    if (!requireUnlock || unlocked) {
        content()
        return
    }

    LaunchedEffect(attempt, activity) {
        if (activity == null) return@LaunchedEffect
        val manager = BiometricManager.from(context)
        val allowed = BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (manager.canAuthenticate(allowed) != BiometricManager.BIOMETRIC_SUCCESS) {
            // 设备没有任何可用凭据时不能把用户永久挡在门外。
            unlocked = true
            return@LaunchedEffect
        }
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(context),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    failure = null
                    unlocked = true
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    failure = errString.toString()
                }
            },
        )
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle(appName)
                .setSubtitle(promptSubtitle)
                .setAllowedAuthenticators(allowed)
                .build(),
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp),
        ) {
            Icon(
                imageVector = MiuixSymbols.Lock,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MiuixTheme.colorScheme.onBackground,
            )
            Text(
                text = failure ?: promptSubtitle,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
            Button(onClick = { attempt++ }) {
                Text(
                    text = stringResource(R.string.unlock),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}
