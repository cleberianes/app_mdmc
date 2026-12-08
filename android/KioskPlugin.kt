// android/app/src/main/java/br/com/mdmc/KioskPlugin.kt
package br.com.mdmc

import android.app.ActivityManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

/**
 * Modo bloqueado via Lock Task Mode (fixação de tela).
 *
 * App comum (não Device Owner): startLockTask() entra em "screen pinning".
 * O Android mostra uma confirmação e, se "Pedir PIN antes de liberar" estiver
 * ativo no aparelho, sair da fixação exige a credencial de bloqueio do celular.
 * Não usa Device Admin: nenhuma permissão especial nem declaração no Play Console.
 */
@CapacitorPlugin(name = "Kiosk")
class KioskPlugin : Plugin() {

    @PluginMethod
    fun enter(call: PluginCall) {
        activity.runOnUiThread {
            immersive(true)
            try {
                activity.startLockTask()
                call.resolve(state())
            } catch (e: Exception) {
                call.reject("startLockTask falhou: ${e.message}")
            }
        }
    }

    @PluginMethod
    fun exit(call: PluginCall) {
        activity.runOnUiThread {
            try { activity.stopLockTask() } catch (_: Exception) { /* já fora do modo */ }
            immersive(false)
            call.resolve(state())
        }
    }

    @PluginMethod
    fun status(call: PluginCall) = call.resolve(state())

    // 0 = NONE, 1 = LOCKED (Device Owner), 2 = PINNED (fixação de tela)
    private fun state(): JSObject {
        val am = activity.getSystemService(ActivityManager::class.java)
        return JSObject().put("mode", am.lockTaskModeState)
    }

    private fun immersive(on: Boolean) {
        val w = activity.window
        WindowCompat.setDecorFitsSystemWindows(w, !on)
        val c = WindowInsetsControllerCompat(w, w.decorView)
        if (on) {
            c.hide(WindowInsetsCompat.Type.systemBars())
            c.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            c.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
