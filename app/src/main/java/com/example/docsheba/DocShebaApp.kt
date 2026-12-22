package com.example.docsheba

import android.app.Application
import android.content.Context
import com.example.docsheba.core.locale.LocaleHelper
import com.example.docsheba.core.session.SessionManager

class DocShebaApp : Application() {
    override fun attachBaseContext(base: Context) {
        val lang = SessionManager(base).getLanguage()
        super.attachBaseContext(LocaleHelper.wrap(base, lang))
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: DocShebaApp
            private set
    }
}