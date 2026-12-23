package com.softm.sangsokhannun

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlertDialog
import softm.hannun.ads.HannunAdConfig
import softm.hannun.ads.HannunAds

/** Exercise the published library, not a copy of its dialog or ad SDK code. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AdExitIntegrationTest {
    private lateinit var controller: ActivityController<Activity>
    private lateinit var activity: Activity
    private lateinit var host: LinearLayout
    private lateinit var ads: HannunAds

    @Before fun setUp() {
        controller = Robolectric.buildActivity(Activity::class.java).setup()
        activity = controller.get()
        host = LinearLayout(activity)
        activity.setContentView(host)
        // No SDK initialization or ad request: exercise the actual AAR's offline exit.
        ads = HannunAds(activity, host, HannunAdConfig(null, null, null, null))
    }

    @After fun tearDown() {
        ads.destroy()
        controller.pause().stop().destroy()
    }

    private fun dialog(): AlertDialog {
        val dialog = ShadowAlertDialog.getLatestAlertDialog()
        assertNotNull(dialog)
        assertTrue(dialog.isShowing)
        assertTrue(dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled)
        return dialog
    }

    private fun click(dialog: AlertDialog, button: Int) {
        dialog.getButton(button).performClick()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test fun suppressedSensitivePageCanExitImmediately() {
        ads.setSuppressed(WebPolicy.shouldSuppressAds(true, true, false))
        assertEquals(View.GONE, host.visibility)
        ads.showExitConfirmation()
        click(dialog(), AlertDialog.BUTTON_POSITIVE)
        assertTrue(activity.isFinishing)
    }

    @Test fun unavailableAdsCanExitImmediatelyFromNormalPage() {
        ads.setSuppressed(WebPolicy.shouldSuppressAds(true, false, false))
        ads.showExitConfirmation()
        click(dialog(), AlertDialog.BUTTON_POSITIVE)
        assertTrue(activity.isFinishing)
    }

    @Test fun suppressedLoadingPageCanOpenDeveloperAppsWithoutFinishing() {
        ads.setSuppressed(WebPolicy.shouldSuppressAds(false, false, false))
        ads.showExitConfirmation()
        val dialog = dialog()
        assertEquals("개발자 다른 앱보기", dialog.getButton(AlertDialog.BUTTON_NEUTRAL).text.toString())
        click(dialog, AlertDialog.BUTTON_NEUTRAL)
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull(intent)
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("https://play.google.com/store/apps/developer?id=softmnet", intent.dataString)
        assertFalse(activity.isFinishing)
    }

    @Test fun repeatedBackAndCancelDoNotFinishOrStack() {
        ads.setSuppressed(true)
        ads.showExitConfirmation()
        val first = dialog()
        ads.showExitConfirmation()
        assertSame(first, dialog())
        click(first, AlertDialog.BUTTON_NEGATIVE)
        assertFalse(activity.isFinishing)
        assertFalse(first.isShowing)
        ads.showExitConfirmation()
        assertNotSame(first, dialog())
    }
}
