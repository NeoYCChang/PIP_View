package com.auo.pip_view.template

import android.app.PictureInPictureParams
import android.content.ComponentName
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.util.Log
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner

interface ParentInterface {
    /**
     * Retrieves the aspect ratio for Picture-in-Picture (PiP) mode.
     *
     * @return A Pair containing:
     *         - First: numerator of the aspect ratio
     *         - Second: denominator of the aspect ratio
     */
    fun getPiPAspectRatio() : Pair<Int, Int>

    /**
     * Configure the ChildActivity to be associated with the parent.
     *
     * @return A Pair containing:
     *         - First: packageName of the ChildActivity
     *         - Second: className of the ChildActivity
     */
    fun attachedChildActivity() : Pair<String, String>
}

enum class IntentInfo(val label: String) {
    NEEDTOPIP("needToPIP"),
}

open class ParentActivity : ComponentActivity(), ParentInterface {

    private val m_tag: String = "ParentActivity"
    private var m_needToCheckIfEnterPIP = false
    private var m_startChildActivity = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(m_tag, "Activity - onCreate")
        startChildActivity()
    }

    open override fun getPiPAspectRatio() : Pair<Int, Int> {
        val numerator = 16
        val denominator = 9
        return Pair<Int, Int>(numerator, denominator)
    }

    open override fun attachedChildActivity(): Pair<String, String> {
        val packageName : String = "com.auo.pip_view.template"
        val className: String = "com.auo.pip_view.template.ChildActivity"
        return Pair<String, String>(packageName, className)
    }

    private fun startChildActivity(){
        val (packageName, className) = attachedChildActivity()
        val comp = ComponentName(packageName, className)
        val intent: Intent = Intent()
        intent.setComponent(comp)
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val bundle = Bundle().apply {
            putBoolean(IntentInfo.NEEDTOPIP.name, !isInPictureInPictureMode)
        }
        intent.putExtras(bundle)
        startActivity(intent)
    }


    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)

        startChildActivityAndNotifyEnterPIP(isInPictureInPictureMode)
    }

    private fun enterPIPMode() {
        val (numerator, denominator) = getPiPAspectRatio()
        val aspectRatio = Rational(numerator, denominator)
        val pipBuilder = PictureInPictureParams.Builder()
            .setAspectRatio(aspectRatio)
        enterPictureInPictureMode(pipBuilder.build())
    }

    private fun checkIfEnterPIPMode(){
        val needToPIP = intent.extras?.getBoolean(IntentInfo.NEEDTOPIP.name)
        if(needToPIP == true) {
            enterPIPMode()
        }
    }

    /**
     * If the parent is NOT in Picture-in-Picture (PiP) mode,
     * this method will reopen the child activity and notify it to enter PiP mode.
     *
     * @param isInPictureInPictureMode Boolean indicating whether the child is currently in PiP mode.
     */
    private fun startChildActivityAndNotifyEnterPIP(isInPictureInPictureMode: Boolean){
        if(!isInPictureInPictureMode){
            m_startChildActivity = true
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d("MainActivity", "onPause - Activity is no longer in the foreground")
    }

    override fun onStop() {
        super.onStop()
        Log.d("MainActivity", "onStop - Activity is now hidden or in background")
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        m_needToCheckIfEnterPIP = true
    }


    override fun onResume() {
        super.onResume()
        if(m_needToCheckIfEnterPIP) {
            m_needToCheckIfEnterPIP = false
            checkIfEnterPIPMode()
        }
        if(m_startChildActivity) {
            m_startChildActivity = false
            startChildActivity()
        }

        Log.d("MainActivity", "onResume - Activity is now visible and interactive")
    }

}

