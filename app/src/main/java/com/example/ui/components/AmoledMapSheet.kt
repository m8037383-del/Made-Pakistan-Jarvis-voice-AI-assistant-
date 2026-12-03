package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt
import com.example.ui.AssistantStatus
import com.example.ui.theme.JarvisCardBg
import com.example.ui.theme.JarvisCardBorder
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisDarkNavy
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisPurple
import com.example.ui.theme.JarvisStatusReady
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.JarvisTextPrimary
import com.example.ui.theme.JarvisTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmoledMapSheet(
    onTriggerVoiceWeather: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedCity by remember { mutableStateOf("New Delhi, IN") }
    var temperature by remember { mutableStateOf("78°F / 25°C") }
    var condition by remember { mutableStateOf("Clear Sky • Radar Normal") }
    var customCityQuery by remember { mutableStateOf("") }

    val cities = listOf(
        Triple("New Delhi, IN", "78°F / 25°C", "Sunny & Clear • Radar Normal"),
        Triple("Cupertino, CA", "72°F / 22°C", "Partly Cloudy • Radar Active"),
        Triple("Lahore, PK", "80°F / 26°C", "Haze & Warm • Radar Normal"),
        Triple("London, UK", "59°F / 15°C", "Overcast • Rain Radar Active"),
        Triple("Tokyo, JP", "65°F / 18°C", "Mild Breeze • Radar Clear")
    )

    LaunchedEffect(selectedCity) {
        val live = fetchCityWeatherLive(selectedCity)
        if (live != null) {
            temperature = live.first
            condition = live.second
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "radar_sweep")
    val sweepRadius by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_radius"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JarvisObsidian,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .testTag("amoled_map_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(JarvisCyan.copy(alpha = 0.2f))
                            .border(1.dp, JarvisCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = "AMOLED Map",
                            tint = JarvisCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AMOLED VECTOR MAP",
                            color = JarvisTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Tactical Global Guide & Weather Radar",
                            color = JarvisTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("amoled_map_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = JarvisTextDim
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Weather HUD Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(JarvisDarkNavy)
                    .border(1.dp, JarvisCardBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            tint = JarvisCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = selectedCity,
                            color = JarvisTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = condition,
                        color = JarvisTextSecondary,
                        fontSize = 11.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = "Weather",
                        tint = JarvisGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = temperature,
                        color = JarvisGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Custom City Radar Search Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customCityQuery,
                    onValueChange = { customCityQuery = it },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("amoled_map_city_input"),
                    placeholder = {
                        Text(
                            text = "Search any city (e.g. Karachi, Dubai)…",
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = JarvisTextDim
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = JarvisCardBg,
                        unfocusedContainerColor = JarvisCardBg,
                        focusedBorderColor = JarvisCyan,
                        unfocusedBorderColor = JarvisCardBorder,
                        focusedTextColor = JarvisTextPrimary,
                        unfocusedTextColor = JarvisTextPrimary
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (customCityQuery.isNotBlank()) {
                                val target = customCityQuery.trim()
                                selectedCity = target
                                condition = "Scanning Open-Meteo Radar…"
                                customCityQuery = ""
                            }
                        }
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (customCityQuery.isNotBlank()) {
                            val target = customCityQuery.trim()
                            selectedCity = target
                            condition = "Scanning Open-Meteo Radar…"
                            customCityQuery = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(JarvisCyan.copy(alpha = 0.18f))
                        .border(1.dp, JarvisCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .testTag("amoled_map_city_search_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search City Weather",
                        tint = JarvisCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // City Selection Filter Pills
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cities.forEach { (cityName, temp, cond) ->
                    val isSel = selectedCity == cityName
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) JarvisCyan.copy(alpha = 0.2f) else JarvisCardBg)
                            .border(1.dp, if (isSel) JarvisCyan else JarvisCardBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                selectedCity = cityName
                                temperature = temp
                                condition = cond
                                onTriggerVoiceWeather(cityName)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = cityName.substringBefore(","),
                            color = if (isSel) JarvisCyan else JarvisTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tactical Vector Radar Canvas with Map Grid (matching 01:14-01:20 of video)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF070B12))
                    .border(1.dp, JarvisCyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension * 0.45f

                    // Grid Lines
                    for (i in 1..4) {
                        val y = size.height * (i / 5f)
                        drawLine(
                            color = JarvisCyan.copy(alpha = 0.12f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                        val x = size.width * (i / 5f)
                        drawLine(
                            color = JarvisCyan.copy(alpha = 0.12f),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Concentric Radar Rings
                    for (step in 1..3) {
                        drawCircle(
                            color = JarvisCyan.copy(alpha = 0.22f),
                            radius = maxR * (step / 3f),
                            center = center,
                            style = Stroke(
                                width = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                            )
                        )
                    }

                    // Animated Radar Ping Wave
                    drawCircle(
                        color = JarvisCyan.copy(alpha = (1f - sweepRadius) * 0.45f),
                        radius = maxR * sweepRadius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Continent Markers (tactical nodes)
                    val continentNodes = listOf(
                        Offset(size.width * 0.25f, size.height * 0.35f) to "NORTH AMERICA",
                        Offset(size.width * 0.32f, size.height * 0.68f) to "SOUTH AMERICA",
                        Offset(size.width * 0.52f, size.height * 0.38f) to "EUROPE",
                        Offset(size.width * 0.54f, size.height * 0.58f) to "AFRICA",
                        Offset(size.width * 0.72f, size.height * 0.36f) to "ASIA",
                        Offset(size.width * 0.82f, size.height * 0.72f) to "AUSTRALIA"
                    )

                    continentNodes.forEach { (pos, label) ->
                        drawCircle(
                            color = JarvisCyan,
                            radius = 3.dp.toPx(),
                            center = pos
                        )
                        drawCircle(
                            color = JarvisCyan.copy(alpha = 0.3f),
                            radius = 6.dp.toPx(),
                            center = pos,
                            style = Stroke(1.dp.toPx())
                        )
                    }
                }

                // Interactive Floating Mini-Orb on Map
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        onTriggerVoiceWeather(selectedCity)
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(JarvisCyan, JarvisPurple.copy(alpha = 0.6f))
                                )
                            )
                            .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Target",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.7f))
                            .border(1.dp, JarvisCyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Tap JARVIS",
                            color = JarvisCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private suspend fun fetchCityWeatherLive(cityQuery: String): Pair<String, String>? = withContext(Dispatchers.IO) {
    try {
        val searchCity = cityQuery.substringBefore(",").trim().ifBlank { return@withContext null }
        val encoded = URLEncoder.encode(searchCity, "UTF-8")
        val geoConn = (URL("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&format=json").openConnection() as HttpURLConnection).apply {
            connectTimeout = 3500
            readTimeout = 3500
        }
        if (geoConn.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
        val geoBody = BufferedReader(InputStreamReader(geoConn.inputStream)).use { it.readText() }
        val results = JSONObject(geoBody).optJSONArray("results") ?: return@withContext null
        if (results.length() == 0) return@withContext null
        val first = results.getJSONObject(0)
        val lat = first.getDouble("latitude")
        val lon = first.getDouble("longitude")

        val weatherConn = (URL("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true").openConnection() as HttpURLConnection).apply {
            connectTimeout = 3500
            readTimeout = 3500
        }
        if (weatherConn.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
        val weatherBody = BufferedReader(InputStreamReader(weatherConn.inputStream)).use { it.readText() }
        val current = JSONObject(weatherBody).getJSONObject("current_weather")
        val tempC = current.getDouble("temperature").roundToInt()
        val tempF = ((tempC * 9.0 / 5.0) + 32.0).roundToInt()
        val wind = current.optDouble("windspeed", 0.0).roundToInt()
        val code = current.optInt("weathercode", 0)
        val sky = when {
            code == 0 -> "Clear Sky"
            code in 1..3 -> "Partly Cloudy"
            code in 45..48 -> "Fog / Haze"
            code in 51..67 || code in 80..82 -> "Rain Radar Active"
            code >= 95 -> "Storm Alert"
            else -> "Live Telemetry"
        }
        "${tempF}°F / ${tempC}°C" to "$sky • Wind ${wind} km/h"
    } catch (_: Exception) {
        null
    }
}
