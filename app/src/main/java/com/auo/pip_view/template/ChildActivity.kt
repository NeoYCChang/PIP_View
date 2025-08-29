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
import com.auo.pip_view.MainActivity

interface ChildInterface {
    /**
     * Retrieves the aspect ratio for Picture-in-Picture (PiP) mode.
     *
     * @return A Pair containing:
     *         - First: numerator of the aspect ratio
     *         - Second: denominator of the aspect ratio
     */
    fun getPiPAspectRatio() : Pair<Int, Int>

    /**
     * Configure the ParentActivity to be associated with the child.
     *
     * @return A Pair containing:
     *         - First: packageName of the ParentActivity
     *         - Second: className of the ParentActivity
     */
    fun attachedParentActivity() : Pair<String, String>
}

open class ChildActivity : ComponentActivity(), ChildInterface {

    private val m_tag: String = "ChildActivity"
    private var m_startParentActivity = false
    private var m_needToCheckIfEnterPIP = false
    /**
     * Called when the activity is starting.
     * Immediately enters Picture-in-Picture (PiP) mode upon creation.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkIfEnterPIPMode()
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

    open override fun getPiPAspectRatio() : Pair<Int, Int> {
        val numerator = 16
        val denominator = 9
        return Pair<Int, Int>(numerator, denominator)
    }

    open override fun attachedParentActivity(): Pair<String, String> {
        val packageName : String = "com.auo.pip_view.template"
        val className: String = "com.auo.pip_view.template.ParentActivity"
        return Pair<String, String>(packageName, className)
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        Log.d(m_tag, "onPictureInPictureModeChanged $isInPictureInPictureMode")

        startParentActivityAndNotifyEnterPIP(isInPictureInPictureMode)
    }


    /**
     * If the child is NOT in Picture-in-Picture (PiP) mode,
     * this method will reopen the parent activity and notify it to enter PiP mode.
     *
     * @param isInPictureInPictureMode Boolean indicating whether the child is currently in PiP mode.
     */
    private fun startParentActivityAndNotifyEnterPIP(isInPictureInPictureMode: Boolean){
        if(!isInPictureInPictureMode){
            m_startParentActivity = true
        }
    }

    private fun startParentActivity(){
        val (packageName, className) = attachedParentActivity()
        val comp = ComponentName(packageName, className)
        val intent: Intent = Intent()
        intent.setComponent(comp)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK )
        val bundle = Bundle().apply {
            putBoolean(IntentInfo.NEEDTOPIP.name, !isInPictureInPictureMode)
        }
        intent.putExtras(bundle)
        startActivity(intent)
    }

    override fun onPause() {
        super.onPause()
        Log.d(m_tag, "onPause - Activity is no longer in the foreground")
    }

    override fun onStop() {
        super.onStop()
        Log.d(m_tag, "onStop - Activity is now hidden or in background")
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        m_needToCheckIfEnterPIP = true
    }

    override fun onResume() {
        super.onResume()
        Log.d(m_tag, "onResume - Activity is now visible and interactive")
        if(m_needToCheckIfEnterPIP) {
            m_needToCheckIfEnterPIP = false
            checkIfEnterPIPMode()
        }
        if(m_startParentActivity) {
            m_startParentActivity = false
            startParentActivity()
        }
    }

}
