package tf.fog.autoangler

import android.media.projection.MediaProjectionConfig
import android.os.Build
import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import tf.fog.autoangler.overlay.OverlayService

class MediaProjectionActivity : Activity() {

    private val REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mgr = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(
            // Android 14+ offers "single app" capture; the bot needs full-screen coordinates
            if (Build.VERSION.SDK_INT >= 34) mgr.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
            else mgr.createScreenCaptureIntent(), REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE) {
            // Direct call ke service — activity masih alive di sini,
            // menghindari masalah Android 14 timing dengan BroadcastReceiver
            OverlayService.instance?.onProjectionGranted(resultCode, data)
        }
        finish()
    }
}
