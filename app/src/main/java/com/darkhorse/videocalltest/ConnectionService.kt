package com.darkhorse.videocalltest

import android.net.Uri
import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log

class ConnService : ConnectionService() {

    companion object {
        private const val TAG = "ConnectionService"
    }

    override fun onCreateIncomingConnection(
        connectionManagerPhoneAccount: PhoneAccountHandle?,
        request: ConnectionRequest?
    ): Connection? {
        Log.i(TAG, "onCreateIncomingConnection: enter")
        connectionManagerPhoneAccount ?: return null
        request ?: return null

        val callerName = request.extras.getString("EXTRA_CALLER_NAME")
        val callerNumber = request.extras.getString("EXTRA_CALLER_NUMBER")
        val connection = VoipConnection(this)
        connection.setCallerDisplayName(callerName, TelecomManager.PRESENTATION_ALLOWED)
        connection.setAddress(Uri.parse("tel:$callerNumber"), TelecomManager.PRESENTATION_ALLOWED)
        connection.setInitializing()
        connection.setRinging()
        return connection
    }

    override fun onCreateOutgoingConnection(
        connectionManagerPhoneAccount: PhoneAccountHandle?,
        request: ConnectionRequest?
    ): Connection? {
        Log.i(TAG, "onCreateOutgoingConnection: enter")
        connectionManagerPhoneAccount ?: return null
        request ?: return null

        val address = request.address
        val connection = VoipConnection(this)

        connection.setAddress(address, TelecomManager.PRESENTATION_ALLOWED)
        connection.setCallerDisplayName("Hugo", TelecomManager.PRESENTATION_ALLOWED)
        connection.setAudioModeIsVoip(true)
        connection.setInitializing()

        // 设置拨号状态
        connection.setDialing()
        connection.setActive()
        return connection
    }
}