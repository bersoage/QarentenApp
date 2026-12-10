package app.qarentenapp

import android.app.Application
import app.qarentenapp.core.Repo
import app.qarentenapp.core.UpdateWatcher

class QApp : Application() {
    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig); Lang.reset()
    }

    override fun onCreate() {
        super.onCreate()
        Lang.init(this)
        Repo.init(this)
        UpdateWatcher.schedule(this)
    }
}
