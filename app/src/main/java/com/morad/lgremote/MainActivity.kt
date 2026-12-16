package com.morad.lgremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morad.lgremote.infrared.IrResult
import com.morad.lgremote.infrared.IrTransmitter
import com.morad.lgremote.models.LgProfiles
import com.morad.lgremote.models.LgRemoteProfile
import com.morad.lgremote.models.RemoteKey

private val Night = Color(0xFF080D18)
private val Panel = Color(0xFF121B2B)
private val KeyColor = Color(0xFF202C40)
private val Accent = Color(0xFF48D7C4)
private val MutedText = Color(0xFF9AA9BF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transmitter = IrTransmitter(this)
        val prefs = getSharedPreferences("remote-settings", MODE_PRIVATE)
        setContent {
            var profile by remember { mutableStateOf(LgProfiles.available.firstOrNull { it.id == prefs.getString("profile", "") } ?: LgProfiles.classic) }
            var english by remember { mutableStateOf(prefs.getBoolean("english", false)) }
            var showSettings by remember { mutableStateOf(false) }
            var message by remember { mutableStateOf<String?>(null) }
            MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Accent)) {
                Surface(Modifier.fillMaxSize(), color = Night) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Header(english, profile.displayName) { showSettings = true }
                        Spacer(Modifier.height(18.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            RemoteButton(if (english) "POWER" else "روشن / خاموش", "⏻", Color(0xFFE94B59), Modifier.weight(1.25f), minHeight = 66.dp) { send(transmitter, profile, RemoteKey.POWER, english) { message = it } }
                            RemoteButton(if (english) "MUTE" else "بی‌صدا", "◖", KeyColor, Modifier.weight(1f), minHeight = 66.dp) { send(transmitter, profile, RemoteKey.MUTE, english) { message = it } }
                            RemoteButton(if (english) "INPUT" else "ورودی", "▣", KeyColor, Modifier.weight(1f), minHeight = 66.dp) { send(transmitter, profile, RemoteKey.INPUT, english) { message = it } }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            RemoteButton(if (english) "HOME" else "خانه", "⌂", KeyColor, Modifier.weight(1f), minHeight = 54.dp) { send(transmitter, profile, RemoteKey.HOME, english) { message = it } }
                            RemoteButton(if (english) "SETTINGS" else "تنظیمات", "⚙", KeyColor, Modifier.weight(1f), minHeight = 54.dp) { showSettings = true }
                        }
                        Spacer(Modifier.height(22.dp))
                        SectionTitle(if (english) "NAVIGATION" else "جهت‌نما", english)
                        Spacer(Modifier.height(10.dp))
                        DirectionPad(english, onKey = { key -> send(transmitter, profile, key, english) { message = it } })
                        Spacer(Modifier.height(22.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            ControlGroup(if (english) "VOLUME" else "صدا", listOf("−" to RemoteKey.VOL_DOWN, "+" to RemoteKey.VOL_UP), english, Modifier.weight(1f), send = { key -> send(transmitter, profile, key, english) { message = it } })
                            ControlGroup(if (english) "CHANNEL" else "کانال", listOf("−" to RemoteKey.CHANNEL_DOWN, "+" to RemoteKey.CHANNEL_UP), english, Modifier.weight(1f), send = { key -> send(transmitter, profile, key, english) { message = it } })
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            listOf("↶" to RemoteKey.BACK, "MENU" to RemoteKey.MENU, "EXIT" to RemoteKey.EXIT, "GUIDE" to RemoteKey.GUIDE, "INFO" to RemoteKey.INFO).forEach { (label, key) ->
                                RemoteButton(label, null, KeyColor, Modifier.weight(1f), minHeight = 48.dp, compact = true) { send(transmitter, profile, key, english) { message = it } }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("⏮" to RemoteKey.PREVIOUS, "▶" to RemoteKey.PLAY, "Ⅱ" to RemoteKey.PAUSE, "■" to RemoteKey.STOP, "⏭" to RemoteKey.NEXT).forEach { (label, key) ->
                                RemoteButton(label, null, KeyColor, Modifier.weight(1f), minHeight = 52.dp, compact = true) { send(transmitter, profile, key, english) { message = it } }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(Color(0xFFE94B59) to RemoteKey.RED, Color(0xFF25B96F) to RemoteKey.GREEN, Color(0xFFFFC247) to RemoteKey.YELLOW, Color(0xFF4688F5) to RemoteKey.BLUE).forEach { (color, key) ->
                                Box(Modifier.weight(1f).height(42.dp).background(color, RoundedCornerShape(14.dp)).clickable { send(transmitter, profile, key, english) { message = it } }, contentAlignment = Alignment.Center) { Text("", color = Color.Transparent) }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(if (transmitter.hasEmitter()) (if (english) "IR blaster ready · Offline" else "فرستندهٔ IR آماده · آفلاین") else (if (english) "No IR blaster detected on this phone" else "فرستندهٔ مادون‌قرمز در این گوشی پیدا نشد"), color = if (transmitter.hasEmitter()) Accent else Color(0xFFFFA66B), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
                    }
                }
                if (showSettings) AlertDialog(onDismissRequest = { showSettings = false }, containerColor = Panel,
                    title = { Text(if (english) "Remote settings" else "تنظیمات کنترل", color = Color.White) },
                    text = { Column {
                        Text(if (english) "Language" else "زبان", color = MutedText)
                        Row(verticalAlignment = Alignment.CenterVertically) { Text("فارسی", color = Color.White); Spacer(Modifier.width(12.dp)); Switch(checked = english, onCheckedChange = { english = it; prefs.edit().putBoolean("english", it).apply() }); Spacer(Modifier.width(12.dp)); Text("English", color = Color.White) }
                        Spacer(Modifier.height(10.dp)); Text(if (english) "TV profile" else "پروفایل تلویزیون", color = MutedText)
                        LgProfiles.available.forEach { item -> Row(Modifier.fillMaxWidth().clickable { profile = item; prefs.edit().putString("profile", item.id).apply() }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) { RadioButton(selected = profile.id == item.id, onClick = { profile = item; prefs.edit().putString("profile", item.id).apply() }); Text(item.displayName, color = Color.White) } }
                        Text(if (english) "Codes are a common LG 20DF set; model compatibility varies." else "کدها مجموعهٔ رایج LG 20DF هستند؛ سازگاری به مدل تلویزیون بستگی دارد.", color = MutedText, fontSize = 12.sp)
                    } }, confirmButton = { TextButton(onClick = { showSettings = false }) { Text(if (english) "Done" else "تمام", color = Accent) } })
                message?.let { text -> AlertDialog(onDismissRequest = { message = null }, containerColor = Panel, title = { Text(if (english) "Infrared status" else "وضعیت مادون‌قرمز", color = Color.White) }, text = { Text(text, color = MutedText) }, confirmButton = { TextButton(onClick = { message = null }) { Text(if (english) "OK" else "باشه", color = Accent) } }) }
            }
        }
    }
}

private fun send(tx: IrTransmitter, profile: LgRemoteProfile, key: RemoteKey, english: Boolean, report: (String) -> Unit) {
    val result = tx.send(profile, key)
    when (result) {
        IrResult.Sent -> Unit
        IrResult.NoEmitter -> report(if (english) "This phone does not report an IR transmitter. A compatible IR blaster is required." else "این گوشی فرستندهٔ IR ندارد. برای کنترل به گوشی دارای IR Blaster نیاز است.")
        IrResult.UnsupportedFrequency -> report(if (english) "The phone's IR transmitter does not support ${profile.carrierHz / 1000} kHz." else "فرکانس ${profile.carrierHz / 1000} کیلوهرتز توسط فرستنده پشتیبانی نمی‌شود.")
        is IrResult.MissingCode -> report(if (english) "No code is configured for this button in the selected profile." else "برای این کلید در پروفایل انتخاب‌شده کدی تعریف نشده است.")
        is IrResult.Failure -> report(result.reason)
    }
}

@Composable private fun Header(english: Boolean, profile: String, settings: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text("LG", color = Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp); Text(if (english) "Infrared Remote" else "کنترل مادون‌قرمز", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold); Text(profile, color = MutedText, fontSize = 12.sp) }
        Box(Modifier.size(46.dp).background(Panel, CircleShape).clickable(onClick = settings), contentAlignment = Alignment.Center) { Text("⚙", color = Color.White, fontSize = 21.sp) }
    }
}

@Composable private fun SectionTitle(text: String, english: Boolean) { Text(text, color = MutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, modifier = Modifier.fillMaxWidth(), textAlign = if (english) TextAlign.Start else TextAlign.End) }

@Composable private fun DirectionPad(english: Boolean, onKey: (RemoteKey) -> Unit) {
    Box(Modifier.size(246.dp).background(Panel, CircleShape), contentAlignment = Alignment.Center) {
        Box(Modifier.size(178.dp).background(Color(0xFF172235), CircleShape))
        PadKey("▲", Modifier.align(Alignment.TopCenter).padding(top = 10.dp), RemoteKey.UP, onKey)
        PadKey("▼", Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp), RemoteKey.DOWN, onKey)
        PadKey("◀", Modifier.align(Alignment.CenterStart).padding(start = 10.dp), RemoteKey.LEFT, onKey)
        PadKey("▶", Modifier.align(Alignment.CenterEnd).padding(end = 10.dp), RemoteKey.RIGHT, onKey)
        Box(Modifier.size(76.dp).background(Accent, CircleShape).clickable { onKey(RemoteKey.OK) }, contentAlignment = Alignment.Center) { Text(if (english) "OK" else "تأیید", color = Night, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
    }
}
@Composable private fun PadKey(label: String, modifier: Modifier, key: RemoteKey, onKey: (RemoteKey) -> Unit) { Box(modifier.size(60.dp).background(KeyColor, CircleShape).clickable { onKey(key) }, contentAlignment = Alignment.Center) { Text(label, color = Color.White, fontSize = 18.sp) } }

@Composable private fun ControlGroup(title: String, keys: List<Pair<String, RemoteKey>>, english: Boolean, modifier: Modifier, send: (RemoteKey) -> Unit) {
    Column(modifier.background(Panel, RoundedCornerShape(20.dp)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = MutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(10.dp))
        keys.forEach { (label, key) -> Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (key == RemoteKey.VOL_UP || key == RemoteKey.CHANNEL_UP) (if (english) "UP" else "افزایش") else (if (english) "DOWN" else "کاهش"), color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
            RemoteButton(label, null, KeyColor, Modifier.width(58.dp), minHeight = 42.dp) { send(key) }
        } }
    }
}

@Composable private fun RemoteButton(label: String, symbol: String?, color: Color, modifier: Modifier = Modifier, minHeight: androidx.compose.ui.unit.Dp = 52.dp, compact: Boolean = false, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) .94f else 1f, label = "button-scale")
    Surface(modifier = modifier.heightIn(min = minHeight).scale(scale).clickable { pressed = true; onClick(); pressed = false }, shape = RoundedCornerShape(if (compact) 13.dp else 18.dp), color = color, shadowElevation = 5.dp) {
        Column(Modifier.padding(horizontal = 5.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (symbol != null) Text(symbol, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Color.White, fontSize = if (compact) 9.sp else 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 12.sp)
        }
    }
}
