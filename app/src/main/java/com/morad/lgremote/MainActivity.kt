package com.morad.lgremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.morad.lgremote.infrared.IrResult
import com.morad.lgremote.infrared.IrTransmitter
import com.morad.lgremote.models.LgProfiles
import com.morad.lgremote.models.LgRemoteProfile
import com.morad.lgremote.models.RemoteKey

private val Night = Color(0xFF030405)
private val Panel = Color(0xFF111315)
private val MutedText = Color(0xFFB7BCC1)
private val Silver = Color(0xFFBFC3C7)
private val PowerRed = Color(0xFFE6003D)

enum class KeyShape { PILL, ROUNDED, CIRCLE }

data class RemoteLook(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val accent: Color,
    val keyTop: Color,
    val keyBottom: Color,
    val rim: Color,
    val screen: Color = Night,
    val panel: Color = Panel
)

private val Looks = listOf(
    RemoteLook("black", "مشکی کامل", "Pure black", Color(0xFFE6003D), Color(0xFF25272A), Color(0xFF08090B), Color(0xFF565B63), Color(0xFF000000), Color(0xFF08090B)),
    RemoteLook("silver", "نقره‌ای کلاسیک", "Classic silver", Color(0xFFE6003D), Color(0xFF414447), Color(0xFF111315), Color(0xFFD6D8DA)),
    RemoteLook("blue", "آبی یخی", "Ice blue", Color(0xFF55B9FF), Color(0xFF273A4A), Color(0xFF0C141B), Color(0xFFB8D7EB)),
    RemoteLook("teal", "فیروزه‌ای", "Teal", Color(0xFF37D3C0), Color(0xFF21413F), Color(0xFF0A1717), Color(0xFFB8E6DE)),
    RemoteLook("gold", "طلایی", "Champagne gold", Color(0xFFFFC45C), Color(0xFF473A25), Color(0xFF18130B), Color(0xFFE5C994)),
    RemoteLook("violet", "بنفش", "Violet", Color(0xFFB58BFF), Color(0xFF352A49), Color(0xFF120E19), Color(0xFFD5C2FF))
)

private data class Appearance(val look: RemoteLook, val shape: KeyShape)
private val LocalAppearance = compositionLocalOf { Appearance(Looks.first(), KeyShape.ROUNDED) }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        window.decorView.systemUiVisibility = 0
        val transmitter = IrTransmitter(this)
        val prefs = getSharedPreferences("remote-settings", MODE_PRIVATE)
        setContent {
            var profile by remember { mutableStateOf(LgProfiles.available.firstOrNull { it.id == prefs.getString("profile", "") } ?: LgProfiles.classic) }
            var english by remember { mutableStateOf(prefs.getBoolean("english", false)) }
            val mockupMigrationDone = prefs.getBoolean("digital-mockup-v1", false)
            var look by remember { mutableStateOf(if (mockupMigrationDone) Looks.firstOrNull { it.id == prefs.getString("look", "black") } ?: Looks.first() else Looks.first()) }
            var keyShape by remember { mutableStateOf(if (mockupMigrationDone) runCatching { KeyShape.valueOf(prefs.getString("key-shape", "ROUNDED") ?: "ROUNDED") }.getOrDefault(KeyShape.ROUNDED) else KeyShape.ROUNDED) }
            var showSettings by remember { mutableStateOf(false) }
            var showChannelPad by remember { mutableStateOf(false) }
            var message by remember { mutableStateOf<String?>(null) }
            val scope = rememberCoroutineScope()
            LaunchedEffect(Unit) {
                if (!mockupMigrationDone) prefs.edit().putString("look", "black").putString("key-shape", "ROUNDED").putBoolean("digital-mockup-v1", true).apply()
            }
            val appearance = Appearance(look, keyShape)
            CompositionLocalProvider(LocalAppearance provides appearance) {
                MaterialTheme(colorScheme = darkColorScheme(background = look.screen, surface = look.panel, primary = look.accent)) {
                    Surface(Modifier.fillMaxSize(), color = look.screen) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally) {
                                Header(english, profile) { showSettings = true }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RemoteButton(if (english) "POWER" else "پاور", "⏻", PowerRed, Modifier.weight(1f), minHeight = 62.dp) { send(transmitter, profile, RemoteKey.POWER, english) { message = it } }
                                    RemoteButton(if (english) "MUTE" else "بی‌صدا", "mute", look.keyBottom, Modifier.weight(1f), minHeight = 62.dp) { send(transmitter, profile, RemoteKey.MUTE, english) { message = it } }
                                    RemoteButton(if (english) "INPUT" else "ورودی", "input", look.keyBottom, Modifier.weight(1f), minHeight = 62.dp) { send(transmitter, profile, RemoteKey.INPUT, english) { message = it } }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                    RemoteButton(if (english) "HOME" else "خانه", "⌂", look.keyBottom, Modifier.weight(1f), minHeight = 66.dp) { send(transmitter, profile, RemoteKey.HOME, english) { message = it } }
                                    RemoteButton("NUMPAD", "numpad", look.keyBottom, Modifier.weight(1f), minHeight = 66.dp) { showChannelPad = true }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ControlGroup(if (english) "VOL" else "صدا", RemoteKey.VOL_UP, RemoteKey.VOL_DOWN, Modifier.weight(.27f)) { send(transmitter, profile, it, english) { message = it } }
                                    DirectionPad(english, Modifier.weight(.46f).widthIn(max = 176.dp), onKey = { key -> send(transmitter, profile, key, english) { message = it } })
                                    ControlGroup(if (english) "CH" else "کانال", RemoteKey.CHANNEL_UP, RemoteKey.CHANNEL_DOWN, Modifier.weight(.27f)) { send(transmitter, profile, it, english) { message = it } }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    val keys = listOf(RemoteKey.BACK, RemoteKey.MENU, RemoteKey.EXIT, RemoteKey.GUIDE, RemoteKey.INFO)
                                    val labels = if (english) listOf("BACK", "MENU", "EXIT", "GUIDE", "INFO") else listOf("بازگشت", "منو", "خروج", "راهنما", "اطلاعات")
                                    val icons = listOf("↶", "☰", "exit", "?", "i")
                                    keys.forEachIndexed { index, key ->
                                        RemoteButton(labels[index], icons[index], look.keyBottom, Modifier.weight(1f), minHeight = 62.dp, compact = true) { send(transmitter, profile, key, english) { message = it } }
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    listOf(RemoteKey.PREVIOUS to "⏮", RemoteKey.PLAY to "▶", RemoteKey.PAUSE to "Ⅱ", RemoteKey.STOP to "■", RemoteKey.NEXT to "⏭").forEach { (key, icon) ->
                                        RemoteButton("", icon, look.keyBottom, Modifier.weight(1f), minHeight = 48.dp, compact = true) { send(transmitter, profile, key, english) { message = it } }
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(Color(0xFFE94B59) to RemoteKey.RED, Color(0xFF25B96F) to RemoteKey.GREEN, Color(0xFFFFC247) to RemoteKey.YELLOW, Color(0xFF4688F5) to RemoteKey.BLUE).forEach { (color, key) ->
                                        Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(12.dp)).background(color).border(1.dp, color.copy(alpha = .75f), RoundedCornerShape(12.dp)).clickable { send(transmitter, profile, key, english) { message = it } }) {}
                                    }
                                }
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(look.panel).border(1.dp, Color(0xFF282A2D), RoundedCornerShape(18.dp)).padding(vertical = 10.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                    Text("◉", color = if (transmitter.hasEmitter()) look.accent else Color(0xFFFFA66B), fontSize = 16.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(if (transmitter.hasEmitter()) (if (english) "IR blaster ready · Offline" else "فرستندهٔ IR آماده · آفلاین") else (if (english) "No IR blaster detected" else "فرستندهٔ IR پیدا نشد"), color = MutedText, fontSize = 11.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                    if (showSettings) AlertDialog(
                        onDismissRequest = { showSettings = false }, containerColor = look.panel,
                        title = { Text(if (english) "Remote settings" else "تنظیمات کنترل", color = Color.White) },
                        text = {
                            Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
                                Text(if (english) "Button language" else "زبان نوشتهٔ دکمه‌ها", color = MutedText)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("فارسی", color = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Switch(checked = english, onCheckedChange = { english = it; prefs.edit().putBoolean("english", it).apply() })
                                    Spacer(Modifier.width(8.dp))
                                    Text("English", color = Color.White)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(if (english) "Color and background" else "رنگ کلیدها و پس‌زمینه", color = MutedText)
                                Looks.forEach { option ->
                                    Row(Modifier.fillMaxWidth().clickable { look = option; prefs.edit().putString("look", option.id).apply() }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = look.id == option.id, onClick = { look = option; prefs.edit().putString("look", option.id).apply() })
                                        Box(Modifier.size(25.dp).background(option.accent, CircleShape).border(1.dp, Silver, CircleShape))
                                        Spacer(Modifier.width(10.dp))
                                        Text(if (english) option.nameEn else option.nameFa, color = Color.White)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(if (english) "Button shape" else "شکل دکمه‌ها", color = MutedText)
                                KeyShape.values().forEach { option ->
                                    val name = when (option) {
                                        KeyShape.PILL -> if (english) "Oval / pill" else "بیضی"
                                        KeyShape.ROUNDED -> if (english) "Rounded" else "گوشه‌گرد"
                                        KeyShape.CIRCLE -> if (english) "Circular" else "دایره‌ای"
                                    }
                                    Row(Modifier.fillMaxWidth().clickable { keyShape = option; prefs.edit().putString("key-shape", option.name).apply() }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = keyShape == option, onClick = { keyShape = option; prefs.edit().putString("key-shape", option.name).apply() })
                                        Text(name, color = Color.White)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(if (english) "TV brand" else "برند تلویزیون", color = MutedText)
                                LgProfiles.available.forEach { item ->
                                    Row(Modifier.fillMaxWidth().clickable { profile = item; prefs.edit().putString("profile", item.id).apply() }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = profile.id == item.id, onClick = { profile = item; prefs.edit().putString("profile", item.id).apply() })
                                        Text(if (english) item.displayNameEn else item.displayName, color = Color.White, fontSize = 14.sp)
                                    }
                                }
                                Text(
                                    if (profile.codes.isNotEmpty()) {
                                        profile.compatibilityNote ?: if (english) "IR profile loaded. Compatibility can still vary by TV generation." else "پروفایل IR بارگذاری شد؛ سازگاری ممکن است با نسل تلویزیون فرق کند."
                                    } else {
                                        if (english) "Brand selected, but verified IR codes are not available yet. Buttons will not transmit." else "برند انتخاب شد؛ اما کد IR تأییدشده هنوز موجود نیست و دکمه‌ها فرمان نمی‌فرستند."
                                    },
                                    color = if (profile.codes.isNotEmpty()) MutedText else Color(0xFFFFB36B), fontSize = 12.sp
                                )
                            }
                        },
                        confirmButton = { TextButton(onClick = { showSettings = false }) { Text(if (english) "Done" else "تمام", color = look.accent) } }
                    )
                    if (showChannelPad) ChannelNumberPad(
                        english = english,
                        onSubmit = { digits ->
                            showChannelPad = false
                            scope.launch {
                                digits.forEach { char ->
                                    val key = RemoteKey.valueOf("DIGIT_$char")
                                    send(transmitter, profile, key, english) { message = it }
                                    delay(140)
                                }
                            }
                        },
                        onClose = { showChannelPad = false }
                    )
                    message?.let { text ->
                        AlertDialog(onDismissRequest = { message = null }, containerColor = look.panel,
                            title = { Text(if (english) "Infrared status" else "وضعیت مادون‌قرمز", color = Color.White) },
                            text = { Text(text, color = MutedText) },
                            confirmButton = { TextButton(onClick = { message = null }) { Text(if (english) "OK" else "باشه", color = look.accent) } })
                    }
                }
            }
        }
    }
}

private fun send(tx: IrTransmitter, profile: LgRemoteProfile, key: RemoteKey, english: Boolean, report: (String) -> Unit) {
    if (profile.codes.isEmpty()) {
        report(if (english) "${profile.displayName}: verified IR codes are not configured yet. No command was sent." else "برای ${profile.displayName} هنوز کد IR تأییدشده ثبت نشده است؛ فرمانی ارسال نشد.")
        return
    }
    when (val result = tx.send(profile, key)) {
        IrResult.Sent -> Unit
        IrResult.NoEmitter -> report(if (english) "This phone does not report an IR transmitter. A compatible IR blaster is required." else "این گوشی فرستندهٔ IR ندارد. برای کنترل به گوشی دارای IR Blaster نیاز است.")
        IrResult.UnsupportedFrequency -> report(if (english) "The phone's IR transmitter does not support ${profile.carrierHz / 1000} kHz." else "فرکانس ${profile.carrierHz / 1000} کیلوهرتز توسط فرستنده پشتیبانی نمی‌شود.")
        is IrResult.MissingCode -> report(if (english) "No code is configured for this button in the selected profile." else "برای این کلید در پروفایل انتخاب‌شده کدی تعریف نشده است.")
        is IrResult.Failure -> report(result.reason)
    }
}

@Composable private fun ChannelNumberPad(english: Boolean, onSubmit: (String) -> Unit, onClose: () -> Unit) {
    val look = LocalAppearance.current.look
    var entered by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = look.panel,
        title = { Text(if (english) "Enter channel" else "شمارهٔ کانال", color = Color.White) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(entered.ifEmpty { "—" }, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                val phoneLetters = mapOf(2 to "ABC", 3 to "DEF", 4 to "GHI", 5 to "JKL", 6 to "MNO", 7 to "PQRS", 8 to "TUV", 9 to "WXYZ", 0 to "+")
                (1..3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        (1..3).forEach { column ->
                            val digit = (row - 1) * 3 + column
                            KeypadDigit(digit.toString(), look, phoneLetters[digit]) {
                                if (entered.length < 4) entered += digit.toString()
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KeypadDigit("⌫", look) { entered = entered.dropLast(1) }
                    KeypadDigit("0", look, phoneLetters[0]) {
                        if (entered.length < 4) entered += "0"
                    }
                    KeypadDigit("C", look) { entered = "" }
                }
                Text(if (english) "Enter a number, then tap Tune." else "شماره را وارد کنید و سپس «تغییر کانال» را بزنید.", color = MutedText, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        },
        confirmButton = { TextButton(onClick = { if (entered.isNotEmpty()) onSubmit(entered) }, enabled = entered.isNotEmpty()) { Text(if (english) "Tune" else "تغییر کانال", color = look.accent) } },
        dismissButton = { TextButton(onClick = onClose) { Text(if (english) "Cancel" else "لغو", color = MutedText) } }
    )
}

@Composable private fun KeypadDigit(label: String, look: RemoteLook, sublabel: String? = null, onClick: () -> Unit) {
    Box(Modifier.size(68.dp).shadow(7.dp, CircleShape, clip = false).clip(CircleShape).background(Brush.verticalGradient(listOf(Color(0xFF666970), look.keyTop, look.keyBottom, Color(0xFF050608))), CircleShape).border(1.5.dp, Color(0xFF8A8E96), CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(label, color = Color.White, fontSize = if (label.length == 1 && label[0].isDigit()) 25.sp else 20.sp, fontWeight = FontWeight.Medium, lineHeight = 27.sp)
            if (!sublabel.isNullOrBlank()) Text(sublabel, color = Color(0xFFD2D4D8), fontSize = 7.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp, lineHeight = 9.sp)
        }
    }
}

@Composable private fun Header(english: Boolean, profile: LgRemoteProfile, settings: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(PowerRed, CircleShape), contentAlignment = Alignment.Center) {
                Box(Modifier.size(37.dp).border(2.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                    Text(
                        profile.badge,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 1.dp),
                        color = Color.White,
                        fontSize = when {
                            profile.badge.length == 1 -> 20.sp
                            profile.badge.length == 2 -> 17.sp
                            else -> 13.sp
                        },
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-.6).sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        lineHeight = 20.sp
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(if (english) "${profile.displayNameEn} Remote" else "کنترل ${profile.displayName}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(if (profile.codes.isNotEmpty()) (if (english) "IR · Offline" else "مادون‌قرمز · آفلاین") else (if (english) "IR codes pending" else "کد IR در انتظار تأیید"), color = if (profile.codes.isNotEmpty()) MutedText else Color(0xFFFFB36B), fontSize = 11.sp)
            }
        }
        Box(Modifier.size(40.dp).clip(CircleShape).clickable(onClick = settings), contentAlignment = Alignment.Center) {
            Text("⋮", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable private fun SectionTitle(text: String, english: Boolean) {
    Text(text, color = MutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, modifier = Modifier.fillMaxWidth(), textAlign = if (english) TextAlign.Start else TextAlign.End)
}

@Composable private fun DirectionPad(english: Boolean, modifier: Modifier = Modifier, onKey: (RemoteKey) -> Unit) {
    val look = LocalAppearance.current.look
    Box(modifier.aspectRatio(1f).shadow(12.dp, CircleShape, clip = false).background(Brush.verticalGradient(listOf(Color(0xFF5D6067), Color(0xFF24262B), Color(0xFF08090B))), CircleShape).border(2.dp, Color(0xFFB9193C), CircleShape), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize(.72f).background(Brush.verticalGradient(listOf(Color(0xFF292B30), Color(0xFF08090B))), CircleShape).border(1.dp, Color(0xFF383B41), CircleShape))
        PadKey("▲", Modifier.align(Alignment.TopCenter).padding(top = 4.dp), RemoteKey.UP, onKey)
        PadKey("▼", Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp), RemoteKey.DOWN, onKey)
        PadKey("◀", Modifier.align(Alignment.CenterStart).padding(start = 4.dp), RemoteKey.LEFT, onKey)
        PadKey("▶", Modifier.align(Alignment.CenterEnd).padding(end = 4.dp), RemoteKey.RIGHT, onKey)
        Box(Modifier.size(58.dp).shadow(8.dp, CircleShape, clip = false).background(Brush.verticalGradient(listOf(Color(0xFFFF637A), Color(0xFFE6003D), Color(0xFF990028))), CircleShape).border(2.dp, Color(0xFFFF506E), CircleShape).clickable { onKey(RemoteKey.OK) }, contentAlignment = Alignment.Center) {
            Text(if (english) "OK" else "تأیید", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
    }
}

@Composable private fun PadKey(label: String, modifier: Modifier, key: RemoteKey, onKey: (RemoteKey) -> Unit) {
    Box(modifier.size(52.dp).clickable { onKey(key) }, contentAlignment = Alignment.Center) {
        Text(label, color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable private fun ControlGroup(title: String, upKey: RemoteKey, downKey: RemoteKey, modifier: Modifier, send: (RemoteKey) -> Unit) {
    val look = LocalAppearance.current.look
    Column(modifier.shadow(7.dp, RoundedCornerShape(18.dp), clip = false).clip(RoundedCornerShape(18.dp)).background(Brush.verticalGradient(listOf(Color(0xFF4A4D54), Color(0xFF202227), Color(0xFF060709)))).border(1.5.dp, Color(0xFF747983), RoundedCornerShape(18.dp)).padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        ArrowControlButton("▲", "+", look) { send(upKey) }
        Text(title, color = MutedText, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1, lineHeight = 12.sp)
        ArrowControlButton("▼", "−", look) { send(downKey) }
    }
}

@Composable private fun ArrowControlButton(arrow: String, sign: String, look: RemoteLook, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().height(64.dp).shadow(6.dp, RoundedCornerShape(14.dp), clip = false).clip(RoundedCornerShape(14.dp)).background(Brush.verticalGradient(listOf(Color(0xFF5D6067), look.keyTop, look.keyBottom, Color(0xFF050608)))).border(1.5.dp, Color(0xFF8A8E96), RoundedCornerShape(14.dp)).clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(arrow, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
        Text(sign, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 17.sp)
    }
}

@Composable private fun RemoteButton(label: String, symbol: String?, color: Color, modifier: Modifier = Modifier, minHeight: Dp = 52.dp, compact: Boolean = false, onClick: () -> Unit) {
    val appearance = LocalAppearance.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) .94f else 1f, label = "button-scale")
    val shape = keyShape(appearance.shape)
    val isPower = symbol == "⏻"
    val fill = if (isPower) Brush.verticalGradient(listOf(Color(0xFFFF788A), Color(0xFFFF1747), Color(0xFFB0002C), Color(0xFF71001D))) else Brush.verticalGradient(listOf(Color(0xFF575A61), appearance.look.keyTop, color, appearance.look.keyBottom, Color(0xFF050608)))
    Box(modifier.height(minHeight).scale(scale).shadow(if (isPower) 12.dp else 9.dp, shape, clip = false, ambientColor = if (isPower) Color(0xFF9C002A) else Color.Black, spotColor = if (isPower) Color(0xFFFF1747) else Color.Black).clip(shape).background(fill, shape).border(BorderStroke(if (isPower) 2.dp else 1.4.dp, if (isPower) Color(0xFFFF637B) else Color(0xFF858992)), shape).clickable { pressed = true; onClick(); pressed = false }, contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().padding(2.dp).border(BorderStroke(.7.dp, Color.White.copy(alpha = if (isPower) .26f else .14f)), shape))
        Box(Modifier.fillMaxWidth().height(1.5.dp).align(Alignment.TopCenter).background(Color.White.copy(alpha = if (isPower) .42f else .30f)))
        Column(Modifier.padding(horizontal = 4.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (isPower) PowerGlyph()
            else if (symbol == "mute") MuteGlyph()
            else if (symbol == "input") InputGlyph(exit = false)
            else if (symbol == "exit") InputGlyph(exit = true)
            else if (symbol == "?" || symbol == "i") CircleGlyph(symbol.orEmpty())
            else if (symbol == "numpad") NumpadGlyph()
            else if (symbol != null) Text(symbol, color = Color.White, fontSize = if (compact) 19.sp else 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            if (label.isNotBlank()) Text(label, color = Color.White, fontSize = if (compact) 9.sp else 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 11.sp)
        }
    }
}

@Composable private fun NumpadGlyph() {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { Box(Modifier.size(7.dp).background(Color.White, CircleShape)) }
            }
        }
    }
}

@Composable private fun PowerGlyph() {
    Canvas(Modifier.size(28.dp)) {
        val stroke = 3.2.dp.toPx()
        drawArc(Color.White, 135f, 270f, false, Offset(stroke, stroke), Size(size.width - 2 * stroke, size.height - 2 * stroke), style = Stroke(stroke, cap = StrokeCap.Round))
        drawLine(Color.White, Offset(size.width / 2f, stroke / 2f), Offset(size.width / 2f, size.height * .53f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable private fun MuteGlyph() {
    Canvas(Modifier.size(23.dp)) {
        val stroke = 2.dp.toPx()
        val speaker = Path().apply {
            moveTo(size.width * .08f, size.height * .38f)
            lineTo(size.width * .34f, size.height * .38f)
            lineTo(size.width * .62f, size.height * .16f)
            lineTo(size.width * .62f, size.height * .84f)
            lineTo(size.width * .34f, size.height * .62f)
            lineTo(size.width * .08f, size.height * .62f)
            close()
        }
        drawPath(speaker, Color.White, style = Stroke(stroke, cap = StrokeCap.Round))
        drawLine(Color.White, Offset(size.width * .73f, size.height * .35f), Offset(size.width * .96f, size.height * .65f), stroke, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(size.width * .96f, size.height * .35f), Offset(size.width * .73f, size.height * .65f), stroke, cap = StrokeCap.Round)
    }
}

@Composable private fun InputGlyph(exit: Boolean) {
    Canvas(Modifier.size(24.dp)) {
        val stroke = 2.dp.toPx()
        val left = size.width * .42f
        val right = size.width * .94f
        val top = size.height * .16f
        val bottom = size.height * .84f
        drawLine(Color.White, Offset(left, top), Offset(right, top), stroke, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(right, top), Offset(right, bottom), stroke, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(right, bottom), Offset(left, bottom), stroke, cap = StrokeCap.Round)
        val startX = if (exit) size.width * .70f else size.width * .12f
        val endX = if (exit) size.width * .12f else size.width * .70f
        drawLine(Color.White, Offset(startX, size.height * .5f), Offset(endX, size.height * .5f), stroke, cap = StrokeCap.Round)
        val direction = if (exit) -1f else 1f
        drawLine(Color.White, Offset(endX, size.height * .5f), Offset(endX - direction * size.width * .18f, size.height * .32f), stroke, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(endX, size.height * .5f), Offset(endX - direction * size.width * .18f, size.height * .68f), stroke, cap = StrokeCap.Round)
    }
}

@Composable private fun CircleGlyph(mark: String) {
    Box(Modifier.size(22.dp).border(1.7.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
        Text(mark, color = Color.White, fontSize = if (mark == "i") 14.sp else 13.sp, fontWeight = FontWeight.Bold)
    }
}

private fun keyShape(shape: KeyShape) = when (shape) {
    KeyShape.PILL -> RoundedCornerShape(percent = 50)
    KeyShape.ROUNDED -> RoundedCornerShape(18.dp)
    KeyShape.CIRCLE -> CircleShape
}
