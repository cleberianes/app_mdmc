// android/app/src/main/java/br/com/mdmc/MainActivity.kt
package br.com.mdmc

import android.os.Bundle
import com.getcapacitor.BridgeActivity

class MainActivity : BridgeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        registerPlugin(KioskPlugin::class.java) // antes do super.onCreate
        super.onCreate(savedInstanceState)
    }
}
