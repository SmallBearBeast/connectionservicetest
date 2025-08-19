package com.darkhorse.videocalltest

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Bundle
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.os.bundleOf


class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    private lateinit var phoneAccountHandle: PhoneAccountHandle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        registerPhoneAccount()
        findViewById<Button>(R.id.button1).setOnClickListener {
            enablePhoneAccount()
        }

        findViewById<Button>(R.id.button2).setOnClickListener {
            addNewIncomingCall("123456", "test")
        }

        findViewById<Button>(R.id.button3).setOnClickListener {
            placeCall("123456")
        }
    }

    private fun registerPhoneAccount() {
        val telecomManager: TelecomManager =
            getSystemService(Context.TELECOM_SERVICE) as TelecomManager

        val componentName = ComponentName(this, ConnService::class.java)
        // 定义PhoneAccountHandle
        phoneAccountHandle = PhoneAccountHandle(componentName, "com.darkhorse.videocalltest")
        telecomManager.unregisterPhoneAccount(phoneAccountHandle)
        // 构建 PhoneAccount
        // CAPABILITY_SELF_MANAGED: 告诉系统你的应用会自己管理通话UI (使用自己的Activity)
        // CAPABILITY_CALL_PROVIDER: 告诉系统这是一个标准的通话提供商 (使用系统默认UI)
        // 通常 VoIP 应用使用 CAPABILITY_SELF_MANAGED
        val phoneAccount = PhoneAccount.builder(phoneAccountHandle, "com.darkhorse.videocalltest")
            .setCapabilities(PhoneAccount.CAPABILITY_SELF_MANAGED)
//            .setCapabilities(PhoneAccount.CAPABILITY_CALL_PROVIDER)
            .setIcon(Icon.createWithResource(this, R.drawable.ic_launcher_foreground))
            .build()
        telecomManager.registerPhoneAccount(phoneAccount)
    }

    private fun enablePhoneAccount() {
        // 检查是否已经启用
        val phoneAccount = getTelecomManager()?.getPhoneAccount(phoneAccountHandle)
        if (phoneAccount != null && !phoneAccount.isEnabled) {
            try {
                val intent = Intent()
                intent.component = ComponentName(
                    "com.android.server.telecom",
                    "com.android.server.telecom.settings.EnableAccountPreferenceActivity"
                )
                startActivity(intent)
            } catch (e: Exception) {
                Log.e(TAG, "enablePhoneAccount: error", e)
                val intent = Intent(TelecomManager.ACTION_CHANGE_PHONE_ACCOUNTS)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }
    }

    private fun placeCall(recipient: String) {
        val telecomManager = getTelecomManager() ?: return
        val uri = Uri.fromParts("tel", recipient, null)
        val extras = Bundle()
        // 例如，默认开启免提
        extras.putBoolean(TelecomManager.EXTRA_START_CALL_WITH_SPEAKERPHONE, true)

        // 这里的 phoneAccountHandle 必须是你在上一步注册的那个
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.CALL_PHONE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            telecomManager.placeCall(uri, extras)
        } else {
            Log.w(TAG, "placeCall: no permission")
        }
    }

    private fun addNewIncomingCall(callerNumber: String, callerName: String) {
        val telecomManager = getTelecomManager() ?: return
        val extras = bundleOf(
            "EXTRA_CALLER_NUMBER" to callerNumber,
            "EXTRA_CALLER_NAME" to callerName,
        )
        telecomManager.addNewIncomingCall(phoneAccountHandle, extras)
    }


    private fun getTelecomManager(): TelecomManager? {
        return getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
    }
}