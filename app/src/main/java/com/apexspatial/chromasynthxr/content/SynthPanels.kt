package com.apexspatial.chromasynthxr.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apexspatial.chromasynthxr.model.AcousticTelemetry
import com.apexspatial.chromasynthxr.model.MusicalScale
import com.apexspatial.chromasynthxr.model.SynthEngine
import com.apexspatial.chromasynthxr.model.SynthPreset
import com.apexspatial.chromasynthxr.model.TrackKind
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.material.backgroundMaterial
import com.pico.spatial.ui.platform.Material
import java.util.Locale

private val PanelBg = Color(0xDC0A0B14)
private val CardBg = Color(0xCC131625)
private val CardActiveBg = Color(0xE6221B3A)
private val BorderSubtle = Color(0x33FFFFFF)
private val Rose = Color(0xFFF43F5E)
private val Cyan = Color(0xFF38BDF8)
private val Emerald = Color(0xFF2CE59B)
private val Amber = Color(0xFFF59E0B)
private val Violet = Color(0xFFA855F7)
private val TextMain = Color(0xFFF8FAFC)
private val TextMuted = Color(0xFF94A3B8)

@Composable
fun SynthHeaderPanel(
    preset: SynthPreset,
    bpm: Int,
    scale: MusicalScale,
    currentStep: Int,
    isPlaying: Boolean,
    showGuide: Boolean,
    onToggleGuide: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .backgroundMaterial(true, Material.Regular)
            .background(PanelBg)
            .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x2EF43F5E))
                        .border(1.dp, Rose, RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(text = "PICO SPATIAL", color = Rose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "CHROMASYNTH XR · 3D SPATIAL BEAT STUDIO",
                        color = TextMain,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${preset.name} · $bpm BPM · ${scale.label} · Step ${currentStep + 1}/16 · ${if (isPlaying) "LIVE SYNTH" else "PAUSED"}",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (showGuide) Color(0x33A855F7) else CardBg)
                    .border(1.dp, if (showGuide) Violet else BorderSubtle, RoundedCornerShape(10.dp))
                    .clickable { onToggleGuide() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (showGuide) "Hide Guide" else "Studio Guide",
                    color = if (showGuide) Violet else TextMain,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (showGuide) {
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = "1) Pick a genre preset or musical scale on the left  ·  2) Tap beat pads on the right to sculpt the 3D harmonic ring  ·  3) Walk around in 6DoF!",
                color = Cyan,
                fontSize = 11.5.sp
            )
        }
    }
}

@Composable
fun SynthControlLeftPanel(
    selectedPresetIdx: Int,
    bpm: Int,
    scale: MusicalScale,
    isPlaying: Boolean,
    audioEnabled: Boolean,
    onSelectPreset: (Int) -> Unit,
    onSelectBpm: (Int) -> Unit,
    onSelectScale: (MusicalScale) -> Unit,
    onTogglePlay: () -> Unit,
    onToggleAudio: () -> Unit,
    onRandomize: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .backgroundMaterial(true, Material.Regular)
            .background(PanelBg)
            .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = "01 · SOUNDPACK PRESETS", color = Rose, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "Spatial Groove Scenes", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(7.dp))

            SynthEngine.PRESETS.forEachIndexed { idx, preset ->
                val selected = idx == selectedPresetIdx
                val accent = Color(preset.accentHex)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) CardActiveBg else CardBg)
                        .border(1.dp, if (selected) accent else BorderSubtle, RoundedCornerShape(10.dp))
                        .clickable { onSelectPreset(idx) }
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = preset.name, color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(text = "${preset.vibe} · ${preset.scale.label}", color = TextMuted, fontSize = 10.sp)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(accent.copy(alpha = 0.22f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(text = "${preset.bpm} BPM", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Column {
            Text(text = "02 · HARMONIC SCALE", color = Cyan, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(5.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MusicalScale.entries.forEach { sc ->
                    val active = sc == scale
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) Cyan.copy(alpha = 0.24f) else CardBg)
                            .border(1.dp, if (active) Cyan else BorderSubtle, RoundedCornerShape(9.dp))
                            .clickable { onSelectScale(sc) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = sc.label, color = if (active) Cyan else TextMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "03 · TEMPO & TRANSPORT", color = Emerald, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(5.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(88, 96, 122, 134).forEach { targetBpm ->
                    val active = bpm == targetBpm
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) Amber.copy(alpha = 0.24f) else CardBg)
                            .border(1.dp, if (active) Amber else BorderSubtle, RoundedCornerShape(9.dp))
                            .clickable { onSelectBpm(targetBpm) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "$targetBpm", color = if (active) Amber else TextMuted, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(7.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PillBtn(
                    text = if (isPlaying) "Pause Beat" else "Play Beat",
                    active = isPlaying,
                    accent = Emerald,
                    modifier = Modifier.weight(1.1f),
                    onClick = onTogglePlay
                )
                PillBtn(
                    text = "Mutate Groove",
                    active = false,
                    accent = Violet,
                    modifier = Modifier.weight(1.1f),
                    onClick = onRandomize
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            PillBtn(
                text = if (audioEnabled) "PCM Synth Audio: ON" else "PCM Synth Audio: MUTED",
                active = audioEnabled,
                accent = Cyan,
                modifier = Modifier.fillMaxWidth(),
                onClick = onToggleAudio
            )
        }
    }
}

@Composable
fun SynthMatrixRightPanel(
    currentStep: Int,
    kick: BooleanArray,
    snare: BooleanArray,
    bass: BooleanArray,
    synth: BooleanArray,
    telemetry: AcousticTelemetry,
    onToggleCell: (TrackKind, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .backgroundMaterial(true, Material.Regular)
            .background(PanelBg)
            .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = "04 · LIVE 16-STEP MATRIX", color = Emerald, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "4-Track Polyphonic Grid", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(text = "Tap any pad to toggle beat energy in real-time 3D", color = TextMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(10.dp))

            val rows = listOf(
                TrackKind.SYNTH to synth,
                TrackKind.BASS to bass,
                TrackKind.SNARE to snare,
                TrackKind.KICK to kick
            )
            rows.forEach { (kind, arr) ->
                val trackColor = Color(kind.colorHex)
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = kind.label, color = trackColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${arr.count { it }}/16 steps", color = TextMuted, fontSize = 10.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    // Two compact rows of 8 pads for crisp touch/gaze hit targets
                    listOf(0..7, 8..15).forEach { range ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.5.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (step in range) {
                                val on = arr[step]
                                val isNow = step == currentStep
                                val bg = when {
                                    on && isNow -> Color.White
                                    on -> trackColor
                                    isNow -> trackColor.copy(alpha = 0.25f)
                                    else -> CardBg
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(21.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(bg)
                                        .border(
                                            1.dp,
                                            if (isNow) Color.White else if (on) trackColor else BorderSubtle,
                                            RoundedCornerShape(5.dp)
                                        )
                                        .clickable { onToggleCell(kind, step) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${step + 1}",
                                        color = if (on) Color(0xFF090B12) else TextMuted,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Column {
            Text(text = "05 · REAL-TIME ACOUSTIC TELEMETRY", color = Cyan, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                MetricBox("ACTIVE VOICES", "${telemetry.activeVoices} / 4", Emerald, Modifier.weight(1f))
                MetricBox("STEP ENERGY", "${telemetry.stepEnergyPct}%", Rose, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                MetricBox(
                    "LEAD PITCH",
                    String.format(Locale.US, "%.1f Hz", telemetry.fundamentalHz),
                    Cyan,
                    Modifier.weight(1f)
                )
                MetricBox("GROOVE DENSITY", "${telemetry.grooveDensityPct}%", Amber, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PillBtn(
    text: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) accent else CardBg)
            .border(1.dp, accent, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (active) Color(0xFF060910) else TextMain,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun MetricBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CardBg)
            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            .padding(9.dp)
    ) {
        Text(text = label, color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = accent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
    }
}
