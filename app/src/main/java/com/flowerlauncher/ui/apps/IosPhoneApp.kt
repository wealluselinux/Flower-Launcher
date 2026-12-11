package com.flowerlauncher.ui.apps

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.flowerlauncher.theme.iosPressable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class SimpleContact(val name: String, val number: String)

@Composable
fun IosPhoneApp(onClose: () -> Unit) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(2) } // 0 = Recents, 1 = Contacts, 2 = Keypad
    var dialedNumber by remember { mutableStateOf("") }
    val recents = remember { mutableStateListOf<String>() }
    var contacts by remember { mutableStateOf<List<SimpleContact>>(emptyList()) }
    var hasContactsPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasContactsPerm = granted
    }

    LaunchedEffect(hasContactsPerm) {
        if (hasContactsPerm) {
            contacts = loadDeviceContacts(context)
        }
    }

    fun placeCall(number: String) {
        val clean = number.trim()
        if (clean.isEmpty()) return
        recents.add(0, clean)
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (activeTab) {
                    0 -> "Recents"
                    1 -> "Contacts"
                    else -> "Keypad"
                },
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1C1C1E))
                    .iosPressable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, "Close Phone", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        // Body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                0 -> {
                    if (recents.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No Recent Calls", color = Color(0xFF8E8E93), fontSize = 16.sp)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                            items(recents) { num ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .iosPressable { placeCall(num) }
                                        .padding(vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(num, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                                    Icon(Icons.Rounded.Phone, null, tint = Color(0xFF34C759), modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (!hasContactsPerm) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "Allow Contacts Access",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "View and call your Android contacts directly from Flower Phone.",
                                color = Color(0xFF8E8E93),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(18.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF0A84FF))
                                    .iosPressable { permLauncher.launch(Manifest.permission.READ_CONTACTS) }
                                    .padding(horizontal = 22.dp, vertical = 12.dp)
                            ) {
                                Text("Allow Contacts", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                            items(contacts) { c ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .iosPressable { placeCall(c.number) }
                                        .padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(c.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                        Text(c.number, color = Color(0xFF8E8E93), fontSize = 13.sp)
                                    }
                                    Icon(Icons.Rounded.Phone, null, tint = Color(0xFF34C759), modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Authentic iOS Keypad
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text(
                            text = dialedNumber.ifEmpty { " " },
                            maxLines = 1,
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Normal,
                                fontFeatureSettings = "tnum"
                            )
                        )

                        val rows = listOf(
                            listOf("1" to "", "2" to "ABC", "3" to "DEF"),
                            listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
                            listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
                            listOf("*" to "", "0" to "+", "#" to "")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            rows.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    row.forEach { (digit, letters) ->
                                        Box(
                                            modifier = Modifier
                                                .size(76.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF333333))
                                                .iosPressable(pressedScale = 0.92f) {
                                                    if (dialedNumber.length < 18) dialedNumber += digit
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = digit,
                                                    color = Color.White,
                                                    fontSize = 30.sp,
                                                    fontWeight = FontWeight.Normal
                                                )
                                                if (letters.isNotEmpty()) {
                                                    Text(
                                                        text = letters,
                                                        color = Color.White.copy(alpha = 0.72f),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 1.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Call + Backspace row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.size(76.dp))
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF34C759))
                                    .iosPressable { placeCall(dialedNumber) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Phone, "Call", tint = Color.White, modifier = Modifier.size(34.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .iosPressable {
                                        if (dialedNumber.isNotEmpty()) {
                                            dialedNumber = dialedNumber.dropLast(1)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (dialedNumber.isNotEmpty()) {
                                    Icon(
                                        Icons.Rounded.Backspace,
                                        "Delete",
                                        tint = Color(0xFF8E8E93),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // iOS Bottom Tab Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141416))
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            PhoneTabButton("Recents", Icons.Rounded.History, activeTab == 0) { activeTab = 0 }
            PhoneTabButton("Contacts", Icons.Rounded.Person, activeTab == 1) { activeTab = 1 }
            PhoneTabButton("Keypad", Icons.Rounded.Dialpad, activeTab == 2) { activeTab = 2 }
        }
    }
}

@Composable
private fun PhoneTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (selected) Color(0xFF0A84FF) else Color(0xFF8E8E93)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .iosPressable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

private suspend fun loadDeviceContacts(context: Context): List<SimpleContact> =
    withContext(Dispatchers.IO) {
        val list = mutableListOf<SimpleContact>()
        runCatching {
            val cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )
            cursor?.use {
                val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (it.moveToNext() && list.size < 100) {
                    val name = it.getString(nameIdx) ?: continue
                    val num = it.getString(numIdx) ?: continue
                    list.add(SimpleContact(name, num))
                }
            }
        }
        list.distinctBy { "${it.name}|${it.number}" }
    }
