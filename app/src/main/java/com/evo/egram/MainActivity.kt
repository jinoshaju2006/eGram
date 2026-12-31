package com.evo.egram

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import org.drinkless.tdlib.TdApi

private val Blue = Color(0xFF2F7BFF)
private val Black = Color(0xFF05060A)
private val Red = Color(0xFFFF2D46)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TdAuth.start(this)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Blue, error = Red)) { SignIn() }
        }
    }
}

@Composable
private fun SignIn() {
    val glass = RoundedCornerShape(28.dp)
    Box(
        Modifier.fillMaxSize().background(Black)
            .background(Brush.linearGradient(listOf(Blue.copy(.35f), Color.Transparent, Red.copy(.25f))))
            .safeDrawingPadding().imePadding().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.widthIn(max = 420.dp).fillMaxWidth()
                .background(Color.White.copy(.07f), glass)
                .border(1.dp, Color.White.copy(.16f), glass)
                .verticalScroll(rememberScrollState()).animateContentSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(painterResource(R.drawable.ic_fg), "eGram", Modifier.size(96.dp))
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                when (val s = TdAuth.state) {
                    is TdApi.AuthorizationStateWaitPhoneNumber -> {
                        GlassButton("Sign in with QR code") {
                            TdAuth.send(TdApi.RequestQrCodeAuthentication(LongArray(0)))
                        }
                        Input("Phone number with +91", "Send code", KeyboardType.Phone) {
                            TdAuth.send(TdApi.SetAuthenticationPhoneNumber(it, null))
                        }
                    }
                    is TdApi.AuthorizationStateWaitOtherDeviceConfirmation -> {
                        Text("On your phone, open Telegram, then Settings, Devices, Link Desktop Device and scan.")
                        Qr(s.link)
                    }
                    is TdApi.AuthorizationStateWaitCode -> Input("Login code", "Verify", KeyboardType.Number) {
                        TdAuth.send(TdApi.CheckAuthenticationCode(it))
                    }
                    is TdApi.AuthorizationStateWaitPassword -> Input("Two-step password", "Unlock", KeyboardType.Password) {
                        TdAuth.send(TdApi.CheckAuthenticationPassword(it))
                    }
                    is TdApi.AuthorizationStateWaitEmailAddress -> Input("Email address", "Send code", KeyboardType.Email) {
                        TdAuth.send(TdApi.SetAuthenticationEmailAddress(it))
                    }
                    is TdApi.AuthorizationStateWaitEmailCode -> Input("Email code", "Verify", KeyboardType.Text) {
                        TdAuth.send(TdApi.CheckAuthenticationEmailCode(TdApi.EmailAddressAuthenticationCode(it)))
                    }
                    is TdApi.AuthorizationStateReady -> {
                        Text("Signed in. Step 1 works!")
                        GlassButton("Log out") { TdAuth.send(TdApi.LogOut()) }
                    }
                    is TdApi.AuthorizationStateWaitRegistration ->
                        Text("This number has no Telegram account. Create one in Telegram first.")
                    else -> if (TdAuth.error.isEmpty()) CircularProgressIndicator()
                }
            }
            if (TdAuth.error.isNotEmpty()) Text(TdAuth.error, color = Red)
        }
    }
}

@Composable
private fun GlassButton(text: String, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    Button(
        onClick, Modifier.fillMaxWidth(), interactionSource = source,
        border = if (focused) BorderStroke(3.dp, Color.White) else null
    ) { Text(text) }
}

@Composable
private fun Input(label: String, action: String, type: KeyboardType, onSubmit: (String) -> Unit) {
    var value by remember(label) { mutableStateOf("") }
    OutlinedTextField(
        value, { value = it }, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        visualTransformation = if (type == KeyboardType.Password) PasswordVisualTransformation() else VisualTransformation.None
    )
    GlassButton(action) { if (value.isNotBlank()) onSubmit(value.trim()) }
}

@Composable
private fun Qr(link: String) {
    val image = remember(link) {
        val bits = QRCodeWriter().encode(link, BarcodeFormat.QR_CODE, 512, 512)
        val pixels = IntArray(512 * 512) {
            if (bits[it % 512, it / 512]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        }
        Bitmap.createBitmap(pixels, 512, 512, Bitmap.Config.ARGB_8888).asImageBitmap()
    }
    Image(image, "Telegram sign-in QR code", Modifier.size(220.dp))
}
