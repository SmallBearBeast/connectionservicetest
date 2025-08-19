package com.darkhorse.videocalltest

import android.content.Context
import android.content.Intent
import android.os.Build
import android.telecom.CallAudioState
import android.telecom.Connection
import android.telecom.DisconnectCause
import android.util.Log

class VoipConnection(ctx: Context) : Connection(){

    companion object {
        private const val TAG = "VoipConnection"
    }
    val context: Context

    init {
        context = ctx
        // 设置通话能力，例如是否支持静音、保持等
        var capabilities = connectionCapabilities
        capabilities = capabilities or CAPABILITY_MUTE
        capabilities = capabilities or CAPABILITY_HOLD
        capabilities = capabilities or CAPABILITY_SUPPORT_HOLD
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            capabilities = capabilities or PROPERTY_SELF_MANAGED
        }
        connectionCapabilities = capabilities
    }


    override fun onShowIncomingCallUi() {
        super.onShowIncomingCallUi()
        Log.d(TAG, "onShowIncomingCallUi: enter")
    }

    // 当用户在通话界面点击 "接听" 时调用
    override fun onAnswer() {
        super.onAnswer()
        Log.d(TAG, "onAnswer: enter")
        // 这里实现你的接听逻辑，例如：连接到你的信令服务器，开始传输音频流
        // ...

        // 接听后，将状态设置为 Active
        val myIntent = Intent(context, MainActivity::class.java)
        myIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(myIntent)
        setActive()
    }

    override fun onAbort() {
        super.onAbort()
        Log.d(TAG, "onAbort: enter")
    }

    override fun onHold() {
        super.onHold()
        Log.d(TAG, "onHold: enter")
        setOnHold() // 更新状态为保持
    }

    override fun onUnhold() {
        super.onUnhold()
        Log.d(TAG, "onUnhold: enter")
        setActive() // 更新状态为激活
    }

    override fun onSilence() {
        super.onSilence()
        Log.d(TAG, "onSilence: enter")
    }

    override fun onReject() {
        super.onReject()
        Log.d(TAG, "onReject: enter")
        setDisconnected(DisconnectCause(DisconnectCause.REJECTED))
        destroy()
    }

    override fun onReject(replyMessage: String?) {
        super.onReject(replyMessage)
        Log.d(TAG, "onReject: replyMessage = $replyMessage")
        setDisconnected(DisconnectCause(DisconnectCause.REJECTED))
        destroy()
    }

    override fun onReject(rejectReason: Int) {
        super.onReject(rejectReason)
        Log.d(TAG, "onReject: rejectReason = $rejectReason")
        setDisconnected(DisconnectCause(DisconnectCause.REJECTED))
        destroy()
    }

    // 当用户在通话界面点击 "挂断" 时调用
    override fun onDisconnect() {
        super.onDisconnect()
        Log.d(TAG, "onDisconnect: enter")
        // 这里实现你的挂断逻辑
        // ...

        // 挂断后，设置状态为 Disconnected 并销毁
        setDisconnected(DisconnectCause(DisconnectCause.LOCAL))
        destroy()
    }

    override fun onCallAudioStateChanged(state: CallAudioState?) {
        super.onCallAudioStateChanged(state)
        Log.d(TAG, "onCallAudioStateChanged: state = $state")
    }
}