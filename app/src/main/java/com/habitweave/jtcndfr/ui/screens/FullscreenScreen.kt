package com.habitweave.jtcndfr.ui.screens

import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

typealias BrowserView = WebView
typealias BrowserClient = WebViewClient
typealias BrowserChromeClient = WebChromeClient

fun BrowserView.loadAddress(address: String) {
    this.loadUrl(address)
}

@Composable
fun FullscreenScreen(
    link: String,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var browserView by remember { mutableStateOf<BrowserView?>(null) }

    BackHandler(enabled = true) {
        browserView?.let { view ->
            if (view.canGoBack()) {
                view.goBack()
            }
        }
    }

    DisposableEffect(Unit) {
        val activity = context as? android.app.Activity
        val window = activity?.window
        
        window?.let {
            WindowCompat.setDecorFitsSystemWindows(it, false)
            
            it.statusBarColor = android.graphics.Color.TRANSPARENT
            it.navigationBarColor = android.graphics.Color.TRANSPARENT
            
            val decorView = it.decorView
            val flags = (View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
            
            decorView.systemUiVisibility = flags
            
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                val layoutParams = it.attributes
                layoutParams.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                it.attributes = layoutParams
            }
            
            val windowInsetsController = WindowCompat.getInsetsController(it, decorView)
            windowInsetsController?.let { controller ->
                controller.hide(WindowInsetsCompat.Type.systemBars())
                controller.hide(WindowInsetsCompat.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
        
        activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR

        onDispose {
            window?.let {
                WindowCompat.setDecorFitsSystemWindows(it, true)
                
                val windowInsetsController = WindowCompat.getInsetsController(it, it.decorView)
                windowInsetsController?.let { controller ->
                    controller.show(WindowInsetsCompat.Type.systemBars())
                    controller.show(WindowInsetsCompat.Type.navigationBars())
                }
                
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    val layoutParams = it.attributes
                    layoutParams.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                    it.attributes = layoutParams
                }
                
                it.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
            }
            activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                BrowserView(ctx).apply {
                    browserView = this
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.builtInZoomControls = false
                    settings.displayZoomControls = false

                    val browserClient = object : BrowserClient() {
                        override fun onPageFinished(view: BrowserView?, address: String?) {
                            super.onPageFinished(view, address)
                            isLoading = false
                        }
                    }
                    webViewClient = browserClient

                    val chromeClient = BrowserChromeClient()
                    webChromeClient = chromeClient

                    loadAddress(link)
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                browserView = view
            }
        )

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }
    }
}

