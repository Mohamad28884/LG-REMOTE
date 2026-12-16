package com.morad.lgremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val rim: Color
)

private val Looks = listOf(
    RemoteLook("silver", "نقره‌ای کلاسیک", "Classic silver", Color(0xFFE6003D), Color(0xFF414447), Color(0xFF111315), Color(0xFFD6D8DA)),
    RemoteLook("blue", "آبی یخی", "Ice blue", Color(0xFF55B9FF), Color(0xFF273A4A), Color(0xFF0C141B), Color(0xFFB8D7EB)),
    RemoteLook("teal", "فیروزه‌ای", "Teal", Color(0xFF37D3C0), Color(0xFF21413F), Color(0xFF0A1717), Color(0xFFB8E6DE)),
    RemoteLook("gold", "طلایی", "Champagne gold", Color(0xFFFFC45C), Color(0xFF473A25), Color(0xFF18130B), Color(0xFFE5C994)),
    RemoteLook("violet", "بنفش", "Violet", Color(0xFFB58BFF), Color(0xFF352A49), Color(0xFF120E19), Color(0xFFD5C2FF))
)

private data class Appearance(val look: RemoteLook, val shape: KeyShape)
private val LocalAppearance = compositionLocalOf { Appearance(Looks.first(), KeyShape.PILL) }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transmitter = IrTransmitter(this)
        val prefs = getSharedPreferences("remote-settings", MODE_PRIVATE)
        setContent {
            var profile by remember { mutableStateOf(LgProfiles.available.firstOrNull { it.id == prefs.getString("profile", "") } ?: LgProfiles.classic) }
            var english by remember { mutableStateOf(prefs.getBoolean("english", false)) }
            var look by remember { mutableStateOf(Looks.firstOrNull { it.id == prefs.getString("look", "silver") } ?: Looks.first()) }
            var keyShape by remember { mutableStateOf(runCatching { KeyShape.valueOf(prefs.getString("key-shape", "PILL") ?: "PILL") }.getOrDefault(KeyShape.PILL)) }
            var showSettings by remember { mutableStateOf(false) }
            var message by remember { mutableStateOf<String?>(null) }
            val appearance = Appearance(look, keyShape)
            CompositionLocalProvider(LocalAppearance provides appearance) {
                MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = look.accent)) {
                    Surface(Modifier.fillMaxSize(), color = Night) {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Header(english, profile.displayName) { showSettings = true }
                            Spacer(Modifier.height(18.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                RemoteButton(if (english) "POWER" else "روشن / خاموش", "⏻", PowerRed, Modifier.weight(1.2f), minHeight = 66.dp) { send(transmitter, profile, RemoteKey.POWER, english) { message = it } }
                                RemoteButton(if (english) "MUTE" else "بی‌صدا", "◖", look.keyBottom, Modifier.weight(1f), minHeight = 66.dp) { send(transmitter, profile, RemoteKey.MUTE, english) { message = it } }
                                RemoteButton(if (english) "INPUT" else "ورودی", "⇥", look.keyBottom, Modifier.weight(1f), minHeight = 66.dp) { send(transmitter, profile, RemoteKey.INPUT, english) { message = it } }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                RemoteButton(if (english) "HOME" else "خانه", "⌂", look.keyBottom, Modifier.weight(1f), minHeight = 54.dp) { send(transmitter, profile, RemoteKey.HOME, english) { message = it } }
                                RemoteButton(if (english) "SETTINGS" else "تنظیمات", "⚙", look.keyBottom, Modifier.weight(1f), minHeight = 54.dp) { showSettings = true }
                            }
                            Spacer(Modifier.height(20.dp))
                            SectionTitle(if (english) "NAVIGATION" else "جهت‌نما", english)
                            Spacer(Modifier.height(9.dp))
                            DirectionPad(english, onKey = { key -> send(transmitter, profile, key, english) { message = it } })
                            Spacer(Modifier.height(20.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                ControlGroup(if (english) "VOLUME" else "صدا", listOf("−" to RemoteKey.VOL_DOWN, "+" to RemoteKey.VOL_UP), english, Modifier.weight(1f)) { send(transmitter, profile, it, english) { message = it } }
                                ControlGroup(if (english) "CHANNEL" else "کانال", listOf("−" to RemoteKey.CHANNEL_DOWN, "+" to RemoteKey.CHANNEL_UP), english, Modifier.weight(1f)) { send(transmitter, profile, it, english) { message = it } }
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                listOf(RemoteKey.BACK, RemoteKey.MENU, RemoteKey.EXIT, RemoteKey.GUIDE, RemoteKey.INFO).forEach { key ->
                                    val label = when (key) {
                                        RemoteKey.BACK -> if (english) "BACK" else "بازگشت"
                                        RemoteKey.MENU -> if (english) "MENU" else "منو"
                                        RemoteKey.EXIT -> if (english) "EXIT" else "خروج"
                                        RemoteKey.GUIDE -> if (english) "GUIDE" else "راهنما"
                                        else -> if (english) "INFO" else "اطلاعات"
                                    }
                                    RemoteButton(label, if (key == RemoteKey.BACK) "↶" else null, look.keyBottom, Modifier.weight(1f), minHeight = 48.dp, compact = true) { send(transmitter, profile, key, english) { message = it } }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                listOf(RemoteKey.PREVIOUS, RemoteKey.PLAY, RemoteKey.PAUSE, RemoteKey.STOP, RemoteKey.NEXT).forEach { key ->
                                    val (icon, text) = when (key) {
                                        RemoteKey.PREVIOUS -> "⏮" to if (english) "PREV" else "قبلی"
                                        RemoteKey.PLAY -> "▶" to if (english) "PLAY" else "پخش"
                                        RemoteKey.PAUSE -> "Ⅱ" to if (english) "PAUSE" else "مکث"
                                        RemoteKey.STOP -> "■" to if (english) "STOP" else "توقف"
                                        else -> "⏭" to if (english) "NEXT" else "بعدی"
                                    }
                                    RemoteButton(text, icon, look.keyBottom, Modifier.weight(1f), minHeight = 52.dp, compact = true) { send(transmitter, profile, key, english) { message = it } }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                listOf(Color(0xFFE94B59) to RemoteKey.RED, Color(0xFF25B96F) to RemoteKey.GREEN, Color(0xFFFFC247) to RemoteKey.YELLOW, Color(0xFF4688F5) to RemoteKey.BLUE).forEach { (color, key) ->
                                    val label = when (key) {
                                        RemoteKey.RED -> if (english) "RED" else "قرمز"
                                        RemoteKey.GREEN -> if (english) "GREEN" else "سبز"
                                        RemoteKey.YELLOW -> if (english) "YELLOW" else "زرد"
                                        else -> if (english) "BLUE" else "آبی"
                                    }
                                    Box(Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(50)).background(color).border(1.dp, Silver, RoundedCornerShape(50)).clickable { send(transmitter, profile, key, english) { message = it } }, contentAlignment = Alignment.Center) {
                                        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(if (transmitter.hasEmitter()) (if (english) "IR blaster ready · Offline" else "فرستندهٔ IR آماده · آفلاین") else (if (english) "No IR blaster detected on this phone" else "فرستندهٔ مادون‌قرمز در این گوشی پیدا نشد"), color = if (transmitter.hasEmitter()) look.accent else Color(0xFFFFA66B), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
                        }
                    }
                    if (showSettings) AlertDialog(
                        onDismissRequest = { showSettings = false }, containerColor = Panel,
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
                                Text(if (english) "Key color" else "رنگ کلیدها", color = MutedText)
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
                                Text(if (english) "TV profile" else "پروفایل تلویزیون", color = MutedText)
                                LgProfiles.available.forEach { item ->
                                    Row(Modifier.fillMaxWidth().clickable { profile = item; prefs.edit().putString("profile", item.id).apply() }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = profile.id == item.id, onClick = { profile = item; prefs.edit().putString("profile", item.id).apply() })
                                        Text(item.displayName, color = Color.White)
                                    }
                                }
                                Text(if (english) "IR code compatibility varies by TV model." else "سازگاری کدهای IR به مدل تلویزیون بستگی دارد.", color = MutedText, fontSize = 12.sp)
                            }
                        },
                        confirmButton = { TextButton(onClick = { showSettings = false }) { Text(if (english) "Done" else "تمام", color = look.accent) } }
                    )
                    message?.let { text ->
                        AlertDialog(onDismissRequest = { message = null }, containerColor = Panel,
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
    when (val result = tx.send(profile, key)) {
        IrResult.Sent -> Unit
        IrResult.NoEmitter -> report(if (english) "This phone does not report an IR transmitter. A compatible IR blaster is required." else "این گوشی فرستندهٔ IR ندارد. برای کنترل به گوشی دارای IR Blaster نیاز است.")
        IrResult.UnsupportedFrequency -> report(if (english) "The phone's IR transmitter does not support ${profile.carrierHz / 1000} kHz." else "فرکانس ${profile.carrierHz / 1000} کیلوهرتز توسط فرستنده پشتیبانی نمی‌شود.")
        is IrResult.MissingCode -> report(if (english) "No code is configured for this button in the selected profile." else "برای این کلید در پروفایل انتخاب‌شده کدی تعریف نشده است.")
        is IrResult.Failure -> report(result.reason)
    }
}

@Composable private fun Header(english: Boolean, profile: String, settings: () -> Unit) {
    val look = LocalAppearance.current.look
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).background(PowerRed, CircleShape).border(1.dp, Color(0xFFFF829E), CircleShape), contentAlignment = Alignment.Center) {
                Text("LG", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
            }
            Spacer(Modifier.width(11.dp))
            Column {
                Text("LG", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                Text("Life’s Good", color = MutedText, fontSize = 10.sp)
                Text(if (english) "Infrared Remote" else "کنترل مادون‌قرمز", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(profile, color = MutedText, fontSize = 11.sp)
            }
        }
        Box(Modifier.size(46.dp).background(Panel, CircleShape).border(1.dp, look.rim.copy(alpha = .8f), CircleShape).clickable(onClick = settings), contentAlignment = Alignment.Center) {
            Text("⚙", color = Color.White, fontSize = 21.sp)
        }
    }
}

@Composable private fun SectionTitle(text: String, english: Boolean) {
    Text(text, color = MutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, modifier = Modifier.fillMaxWidth(), textAlign = if (english) TextAlign.Start else TextAlign.End)
}

@Composable private fun DirectionPad(english: Boolean, onKey: (RemoteKey) -> Unit) {
    val look = LocalAppearance.current.look
    Box(Modifier.size(246.dp).background(Brush.verticalGradient(listOf(Color(0xFF282A2C), Color(0xFF090A0B))), CircleShape).border(1.5.dp, look.rim, CircleShape), contentAlignment = Alignment.Center) {
        Box(Modifier.size(178.dp).background(Brush.verticalGradient(listOf(Color(0xFF17191B), Color(0xFF050606))), CircleShape))
        PadKey("▲", Modifier.align(Alignment.TopCenter).padding(top = 10.dp), RemoteKey.UP, onKey)
        PadKey("▼", Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp), RemoteKey.DOWN, onKey)
        PadKey("◀", Modifier.align(Alignment.CenterStart).padding(start = 10.dp), RemoteKey.LEFT, onKey)
        PadKey("▶", Modifier.align(Alignment.CenterEnd).padding(end = 10.dp), RemoteKey.RIGHT, onKey)
        Box(Modifier.size(76.dp).background(look.accent, CircleShape).border(1.dp, look.rim, CircleShape).clickable { onKey(RemoteKey.OK) }, contentAlignment = Alignment.Center) {
            Text(if (english) "OK" else "تأیید", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        }
    }
}

@Composable private fun PadKey(label: String, modifier: Modifier, key: RemoteKey, onKey: (RemoteKey) -> Unit) {
    val appearance = LocalAppearance.current
    val shape = keyShape(appearance.shape)
    Box(modifier.size(60.dp).clip(shape).background(Brush.verticalGradient(listOf(appearance.look.keyTop, appearance.look.keyBottom)), shape).border(1.dp, appearance.look.rim.copy(alpha = .9f), shape).clickable { onKey(key) }, contentAlignment = Alignment.Center) {
        Text(label, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable private fun ControlGroup(title: String, keys: List<Pair<String, RemoteKey>>, english: Boolean, modifier: Modifier, send: (RemoteKey) -> Unit) {
    val look = LocalAppearance.current.look
    Column(modifier.clip(RoundedCornerShape(24.dp)).background(Brush.verticalGradient(listOf(Color(0xFF242628), Color(0xFF090A0B)))).border(1.dp, look.rim.copy(alpha = .85f), RoundedCornerShape(24.dp)).padding(11.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = MutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(9.dp))
        keys.forEach { (label, key) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (key == RemoteKey.VOL_UP || key == RemoteKey.CHANNEL_UP) (if (english) "UP" else "افزایش") else (if (english) "DOWN" else "کاهش"), color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                RemoteButton(label, null, look.keyBottom, Modifier.width(56.dp), minHeight = 40.dp) { send(key) }
            }
        }
    }
}

@Composable private fun RemoteButton(label: String, symbol: String?, color: Color, modifier: Modifier = Modifier, minHeight: Dp = 52.dp, compact: Boolean = false, onClick: () -> Unit) {
    val appearance = LocalAppearance.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) .94f else 1f, label = "button-scale")
    val shape = keyShape(appearance.shape)
    val isPower = symbol == "⏻"
    val fill = if (isPower) Brush.verticalGradient(listOf(Color(0xFFFF415E), Color(0xFFB4002E))) else Brush.verticalGradient(listOf(appearance.look.keyTop, color))
    Box(modifier.heightIn(min = minHeight).scale(scale).clip(shape).background(fill, shape).border(BorderStroke(1.dp, appearance.look.rim.copy(alpha = .95f)), shape).clickable { pressed = true; onClick(); pressed = false }, contentAlignment = Alignment.Center) {
        Column(Modifier.padding(horizontal = 4.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (symbol != null) Text(symbol, color = Color.White, fontSize = if (compact) 17.sp else 22.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Color.White, fontSize = if (compact) 8.sp else 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 11.sp)
        }
    }
}

private fun keyShape(shape: KeyShape) = when (shape) {
    KeyShape.PILL -> RoundedCornerShape(percent = 50)
    KeyShape.ROUNDED -> RoundedCornerShape(18.dp)
    KeyShape.CIRCLE -> CircleShape
}
