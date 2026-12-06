package org.setu.gamebacklog.models

import android.app.Application
import timber.log.Timber
import androidx.appcompat.app.AppCompatDelegate
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import coil3.request.crossfade
import android.os.Build

// Custom Application class initializing Timber logging, AppData storage, default theme, and Coil SingletonImageLoader
class GameBacklogApp : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()
        // Initialize Timber debug tree for logging
        Timber.plant(Timber.DebugTree())
        // Initialize AppData singleton storage and SharedPreferences settings
        AppData.initialize(this)
        // Set application night mode theme based on stored setting preference
        AppCompatDelegate.setDefaultNightMode(AppData.settings.themeMode.nightMode)
        Timber.i("Game Backlog Tracker started, theme=${AppData.settings.themeMode}")
    }

    // Configures application-wide Coil ImageLoader with crossfade transitions and animated GIF support (AnimatedImageDecoder for API 28+ / GifDecoder for older SDKs)
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(AnimatedImageDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .crossfade(true)
            .build()
}
