package com.evo.egram

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi

object TdAuth {
    var state by mutableStateOf<TdApi.AuthorizationState?>(null)
        private set
    var error by mutableStateOf("")
        private set
    private val main = Handler(Looper.getMainLooper())
    private var client: Client? = null
    private lateinit var app: Context

    fun start(context: Context) {
        app = context.applicationContext
        if (client != null) return
        if (BuildConfig.API_ID == 0 || BuildConfig.API_HASH.isEmpty()) {
            error = "Add api_id and api_hash to local.properties, then rebuild."
            return
        }
        System.loadLibrary("tdjni")
        create()
    }

    private fun create() {
        client = Client.create({ update ->
            if (update is TdApi.UpdateAuthorizationState) main.post { onState(update.authorizationState) }
        }, { e -> main.post { error = e.message ?: "TDLib error" } },
            { e -> main.post { error = e.message ?: "TDLib error" } })
    }

    private fun onState(new: TdApi.AuthorizationState) {
        state = new
        error = ""
        when (new) {
            is TdApi.AuthorizationStateWaitTdlibParameters -> send(TdApi.SetTdlibParameters().apply {
                databaseDirectory = app.filesDir.resolve("tdlib").absolutePath
                filesDirectory = app.filesDir.resolve("tdlib_files").absolutePath
                useFileDatabase = true
                useChatInfoDatabase = true
                useMessageDatabase = true
                apiId = BuildConfig.API_ID
                apiHash = BuildConfig.API_HASH
                systemLanguageCode = "en"
                deviceModel = Build.MODEL
                systemVersion = Build.VERSION.RELEASE
                applicationVersion = BuildConfig.VERSION_NAME
            })
            is TdApi.AuthorizationStateClosed -> create()
            else -> Unit
        }
    }

    fun send(query: TdApi.Function<*>) {
        error = ""
        client?.send(query) { result ->
            if (result is TdApi.Error) main.post { error = result.message }
        }
    }
}
