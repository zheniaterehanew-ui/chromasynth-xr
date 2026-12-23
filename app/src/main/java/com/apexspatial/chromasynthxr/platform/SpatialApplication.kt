package com.apexspatial.chromasynthxr.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.apexspatial.chromasynthxr.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
