package com.vraj.kaaditiri.ui

import android.content.Context
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

object AdProvider {
    private var adView: AdView? = null
    private var activeAdComposables = 0
    private const val USE_TEST_AD = false
    private val AD_UNIT_ID by lazy {
        if (USE_TEST_AD)
            "ca-app-pub-3940256099942544/9214589741"
        else
            "ca-app-pub-8992410147925175/8158942292"
    }

    fun getAdView(context: Context): AdView = adView ?: synchronized(this) {
        adView ?: AdView(context).apply {
            val displayMetrics = context.resources.displayMetrics
            val screenWidth = (displayMetrics.widthPixels / displayMetrics.density).toInt()
            val adSize =
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, screenWidth)
            adUnitId = AD_UNIT_ID
            setAdSize(adSize)
            loadAd(AdRequest.Builder().build())
            adView = this
        }
    }

    fun onAdComposed() {
        activeAdComposables++
        if (activeAdComposables > 0) {
            adView?.resume()
        }
    }

    fun onAdDisposed() {
        activeAdComposables--
        if (activeAdComposables <= 0) {
            activeAdComposables = 0
            adView?.pause()
        }
    }

    fun destroy() {
        adView?.destroy()
        adView = null
        activeAdComposables = 0
    }
}

@Composable
fun TopBannerAd(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val adView = AdProvider.getAdView(context)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        AdProvider.onAdComposed()

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            AdProvider.onAdDisposed()
        }
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            val view = AdProvider.getAdView(ctx)
            (view.parent as? ViewGroup)?.removeView(view)
            view
        }
    )
}
