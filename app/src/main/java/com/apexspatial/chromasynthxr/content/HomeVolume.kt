package com.apexspatial.chromasynthxr.content

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import com.apexspatial.chromasynthxr.model.LiveAudioPlayer
import com.apexspatial.chromasynthxr.model.SynthEngine
import com.apexspatial.chromasynthxr.model.TrackKind
import com.pico.spatial.core.ecs.AttachmentPanelComponent
import com.pico.spatial.core.ecs.DirectionalLightComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.PointLightComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.SpatialView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class SynthStageRig(
    val stageRoot: Entity,
    val coreOrb: Entity,
    val innerHalo: Entity,
    val outerHalo: Entity,
    val playheadBeacon: Entity,
    // 16 towers, each with 4 stacked harmonic energy spheres (Kick, Snare, Bass, Synth)
    val towers: List<List<Entity>>,
    val towerAngles: FloatArray
)

private fun hex4(hex: Long, alpha: Float = 1f): Color4 = Color4(
    ((hex shr 16) and 0xFF) / 255f,
    ((hex shr 8) and 0xFF) / 255f,
    (hex and 0xFF) / 255f,
    alpha
)

@Composable
fun HomeVolume() {
    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    val initial = SynthEngine.PRESETS[0]
    var bpm by remember { mutableIntStateOf(initial.bpm) }
    var scale by remember { mutableStateOf(initial.scale) }
    var kick by remember { mutableStateOf(initial.kick.copyOf()) }
    var snare by remember { mutableStateOf(initial.snare.copyOf()) }
    var bass by remember { mutableStateOf(initial.bass.copyOf()) }
    var synth by remember { mutableStateOf(initial.synth.copyOf()) }
    var melodyDegrees by remember { mutableStateOf(initial.melodyDegrees.copyOf()) }

    var isPlaying by remember { mutableStateOf(true) }
    var audioEnabled by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    var currentStep by remember { mutableIntStateOf(0) }
    var stageYaw by remember { mutableFloatStateOf(0.2f) }
    var pulsePhase by remember { mutableFloatStateOf(0f) }
    var rig by remember { mutableStateOf<SynthStageRig?>(null) }

    val audioPlayer = remember { LiveAudioPlayer() }
    DisposableEffect(Unit) {
        onDispose { audioPlayer.release() }
    }

    val activePreset = SynthEngine.PRESETS[selectedPresetIdx]
    val telemetry = SynthEngine.computeTelemetry(
        step = currentStep,
        bpm = bpm,
        scale = scale,
        kick = kick,
        snare = snare,
        bass = bass,
        synth = synth,
        melodyDegrees = melodyDegrees
    )

    // Real-time beat clock + pure-math PCM audio trigger off the main thread
    LaunchedEffect(isPlaying, bpm, scale, audioEnabled, kick, snare, bass, synth) {
        while (isPlaying) {
            val s = currentStep
            if (audioEnabled) {
                val bassHz = SynthEngine.noteHzForStep(scale, melodyDegrees[s], -1)
                val synthHz = SynthEngine.noteHzForStep(scale, melodyDegrees[s], 1)
                val kOn = kick[s]
                val snOn = snare[s]
                val bOn = bass[s]
                val syOn = synth[s]
                withContext(Dispatchers.Default) {
                    val pcm = SynthEngine.synthesizeStepPcm(
                        kickOn = kOn,
                        snareOn = snOn,
                        bassOn = bOn,
                        synthOn = syOn,
                        bassHz = bassHz,
                        synthHz = synthHz
                    )
                    audioPlayer.playPcm(pcm)
                }
            }
            delay(SynthEngine.stepDurationMs(bpm).coerceAtLeast(140L))
            currentStep = (currentStep + 1) % SynthEngine.STEPS
        }
    }

    // Smooth spatial orbital motion & breathing harmonic pulse (gentle cadence for compositor)
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(90L)
            stageYaw = ((stageYaw + 0.032f) % (2.0 * PI).toFloat())
            pulsePhase += 0.24f
        }
    }

    SpatialView(
        Modifier.fillMaxSize(),
        { _, _ ->
            val r = rig ?: return@SpatialView

            // Smooth tilted levitating amphitheater rotation
            r.stageRoot.components.set(
                TransformComponent(
                    position = Vector3(0f, -0.04f, 0.04f),
                    rotation = EulerAngles(0.28f, stageYaw, 0.04f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )

            // Central obsidian-chrome resonant core pulses strongly on Kick / active voices
            val kickBoost = if (kick[currentStep]) 0.24f else 0f
            val voiceBoost = telemetry.activeVoices * 0.055f
            val coreScale = 1.0f + kickBoost + voiceBoost + sin(pulsePhase.toDouble()).toFloat() * 0.04f
            r.coreOrb.components.set(
                TransformComponent(
                    position = Vector3(0f, 0.02f, 0f),
                    rotation = EulerAngles(pulsePhase * 0.35f, pulsePhase * 0.6f, 0f),
                    scale = Vector3(coreScale, coreScale, coreScale)
                )
            )

            // Counter-rotating neon harmonic halos
            r.innerHalo.components.set(
                TransformComponent(
                    position = Vector3(0f, 0.02f, 0f),
                    rotation = EulerAngles(0.45f, -pulsePhase * 0.5f, 0.35f),
                    scale = Vector3(1f + voiceBoost * 0.5f, 1f + voiceBoost * 0.5f, 1f + voiceBoost * 0.5f)
                )
            )
            r.outerHalo.components.set(
                TransformComponent(
                    position = Vector3(0f, 0.02f, 0f),
                    rotation = EulerAngles(-0.55f, pulsePhase * 0.35f, -0.25f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )

            // Orbiting bright white-gold Playhead Beacon over the active 16th-note tower
            val activeAng = r.towerAngles[currentStep]
            val ringRadius = 0.235f
            r.playheadBeacon.components.set(
                TransformComponent(
                    position = Vector3(
                        cos(activeAng.toDouble()).toFloat() * ringRadius,
                        0.165f + kickBoost * 0.12f,
                        sin(activeAng.toDouble()).toFloat() * ringRadius
                    ),
                    rotation = EulerAngles(0f, 0f, 0f),
                    scale = Vector3(1.35f, 1.35f, 1.35f)
                )
            )

            // Animate all 16 volumetric equalizer towers (4 stacked harmonic layers per step)
            for (step in 0 until SynthEngine.STEPS) {
                val ang = r.towerAngles[step]
                val tx = cos(ang.toDouble()).toFloat() * ringRadius
                val tz = sin(ang.toDouble()).toFloat() * ringRadius
                val isNow = step == currentStep
                val dist = minOf(
                    kotlin.math.abs(step - currentStep),
                    SynthEngine.STEPS - kotlin.math.abs(step - currentStep)
                )
                val waveBoost = when (dist) {
                    0 -> 1.55f
                    1 -> 1.22f
                    2 -> 1.08f
                    else -> 0.92f
                }

                val trackStates = booleanArrayOf(kick[step], snare[step], bass[step], synth[step])
                val towerNodes = r.towers[step]
                for (layer in 0 until 4) {
                    val active = trackStates[layer]
                    val baseY = -0.085f + layer * 0.056f
                    val lift = if (active) (0.022f * waveBoost) else 0f
                    val nodeScale = when {
                        active && isNow -> 1.52f
                        active -> 1.05f * waveBoost.coerceAtMost(1.22f)
                        isNow -> 0.58f
                        else -> 0.34f
                    }
                    towerNodes[layer].components.set(
                        TransformComponent(
                            position = Vector3(tx, baseY + lift, tz),
                            rotation = EulerAngles(0f, 0f, 0f),
                            scale = Vector3(nodeScale, nodeScale, nodeScale)
                        )
                    )
                }
            }
        },
        {
            AttachmentPanel(
                id = "header_panel",
                size = IntSize(1340, 210),
                alignment = AttachmentPanelComponent.Alignment.CENTER
            ) {
                SynthHeaderPanel(
                    preset = activePreset,
                    bpm = bpm,
                    scale = scale,
                    currentStep = currentStep,
                    isPlaying = isPlaying,
                    showGuide = showGuide,
                    onToggleGuide = { showGuide = !showGuide }
                )
            }

            AttachmentPanel(
                id = "control_panel",
                size = IntSize(660, 1140),
                alignment = AttachmentPanelComponent.Alignment.CENTER
            ) {
                SynthControlLeftPanel(
                    selectedPresetIdx = selectedPresetIdx,
                    bpm = bpm,
                    scale = scale,
                    isPlaying = isPlaying,
                    audioEnabled = audioEnabled,
                    onSelectPreset = { idx ->
                        selectedPresetIdx = idx
                        val p = SynthEngine.PRESETS[idx]
                        bpm = p.bpm
                        scale = p.scale
                        kick = p.kick.copyOf()
                        snare = p.snare.copyOf()
                        bass = p.bass.copyOf()
                        synth = p.synth.copyOf()
                        melodyDegrees = p.melodyDegrees.copyOf()
                    },
                    onSelectBpm = { target -> bpm = target },
                    onSelectScale = { sc -> scale = sc },
                    onTogglePlay = { isPlaying = !isPlaying },
                    onToggleAudio = { audioEnabled = !audioEnabled },
                    onRandomize = {
                        val rng = Random(System.currentTimeMillis())
                        kick = BooleanArray(SynthEngine.STEPS) { i -> i % 4 == 0 || rng.nextFloat() < 0.18f }
                        snare = BooleanArray(SynthEngine.STEPS) { i -> i == 4 || i == 12 || rng.nextFloat() < 0.12f }
                        bass = BooleanArray(SynthEngine.STEPS) { rng.nextFloat() < 0.42f }
                        synth = BooleanArray(SynthEngine.STEPS) { rng.nextFloat() < 0.46f }
                        melodyDegrees = IntArray(SynthEngine.STEPS) { rng.nextInt(0, 8) }
                    }
                )
            }

            AttachmentPanel(
                id = "matrix_panel",
                size = IntSize(680, 1140),
                alignment = AttachmentPanelComponent.Alignment.CENTER
            ) {
                SynthMatrixRightPanel(
                    currentStep = currentStep,
                    kick = kick,
                    snare = snare,
                    bass = bass,
                    synth = synth,
                    telemetry = telemetry,
                    onToggleCell = { kind, step ->
                        when (kind) {
                            TrackKind.KICK -> kick = kick.copyOf().also { it[step] = !it[step] }
                            TrackKind.SNARE -> snare = snare.copyOf().also { it[step] = !it[step] }
                            TrackKind.BASS -> bass = bass.copyOf().also { it[step] = !it[step] }
                            TrackKind.SYNTH -> synth = synth.copyOf().also { it[step] = !it[step] }
                        }
                    }
                )
            }
        }
    ) { content, attachments ->
        // Dramatic studio rim & neon accent lighting
        val keyLight = Entity().apply {
            components.set(DirectionalLightComponent(Color4(0.95f, 0.97f, 1f, 1f), 2.4f))
            components.set(
                TransformComponent(
                    position = Vector3(1.0f, 1.2f, 1.2f),
                    rotation = EulerAngles(-0.6f, 0.5f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
        }
        content.addEntity(keyLight)

        val magentaRim = Entity().apply {
            components.set(PointLightComponent(Color4(0.96f, 0.25f, 0.45f, 1f), 2.2f, 2.8f))
            components.set(
                TransformComponent(
                    position = Vector3(-0.6f, 0.3f, 0.5f),
                    rotation = EulerAngles(0f, 0f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
        }
        content.addEntity(magentaRim)

        val cyanRim = Entity().apply {
            components.set(PointLightComponent(Color4(0.22f, 0.78f, 0.98f, 1f), 2.2f, 2.8f))
            components.set(
                TransformComponent(
                    position = Vector3(0.6f, 0.2f, 0.6f),
                    rotation = EulerAngles(0f, 0f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
        }
        content.addEntity(cyanRim)

        val stageRoot = Entity().apply {
            setName("synth_stage")
            components.set(
                TransformComponent(
                    position = Vector3(0f, -0.04f, 0.04f),
                    rotation = EulerAngles(0.28f, 0.2f, 0.04f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
        }

        // Central obsidian-chrome resonant core orb
        val coreMat = PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
            setBaseColor(Color4(0.14f, 0.18f, 0.28f, 1f))
            setMetallic(0.92f)
            setRoughness(0.14f)
        }
        val coreOrb = ModelEntity(MeshResource.createSphere(0.088f), coreMat).apply {
            setName("resonant_core")
            components.set(
                TransformComponent(
                    position = Vector3(0f, 0.02f, 0f),
                    rotation = EulerAngles(0f, 0f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
            setParent(stageRoot)
        }

        // Two counter-rotating neon harmonic halos made of crisp glowing spheres
        val haloBead = MeshResource.createSphere(0.0085f)
        val innerHaloMat = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
            setBaseColor(hex4(0xFF38BDF8, 1f))
        }
        val outerHaloMat = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
            setBaseColor(hex4(0xFFA855F7, 1f))
        }

        val innerHalo = Entity().apply {
            setName("inner_halo")
            setParent(stageRoot)
        }
        for (i in 0 until 24) {
            val a = (i.toDouble() / 24.0) * 2.0 * PI
            ModelEntity(haloBead, innerHaloMat).apply {
                components.set(
                    TransformComponent(
                        position = Vector3((cos(a) * 0.135).toFloat(), 0f, (sin(a) * 0.135).toFloat()),
                        rotation = EulerAngles(0f, 0f, 0f),
                        scale = Vector3(1f, 1f, 1f)
                    )
                )
                setParent(innerHalo)
            }
        }

        val outerHalo = Entity().apply {
            setName("outer_halo")
            setParent(stageRoot)
        }
        for (i in 0 until 28) {
            val a = (i.toDouble() / 28.0) * 2.0 * PI
            ModelEntity(haloBead, outerHaloMat).apply {
                components.set(
                    TransformComponent(
                        position = Vector3((cos(a) * 0.165).toFloat(), 0f, (sin(a) * 0.165).toFloat()),
                        rotation = EulerAngles(0f, 0f, 0f),
                        scale = Vector3(1f, 1f, 1f)
                    )
                )
                setParent(outerHalo)
            }
        }

        // Bright white-gold playhead beacon orbiting above the 16-step equalizer ring
        val beaconMat = UnlitMaterial.create(BlendingMode.OPAQUE).apply {
            setBaseColor(Color4(1f, 0.96f, 0.72f, 1f))
        }
        val playheadBeacon = ModelEntity(MeshResource.createSphere(0.017f), beaconMat).apply {
            setName("playhead_beacon")
            setParent(stageRoot)
        }

        // 4 track materials (glossy PBR + neon saturation) for the 16 circular equalizer towers
        val nodeMesh = MeshResource.createSphere(0.020f)
        val trackColors = listOf(
            TrackKind.KICK.colorHex,
            TrackKind.SNARE.colorHex,
            TrackKind.BASS.colorHex,
            TrackKind.SYNTH.colorHex
        )
        val layerMaterials = trackColors.map { hex ->
            PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(hex4(hex, 1f))
                setRoughness(0.18f)
                setMetallic(0.28f)
            }
        }

        val towerAngles = FloatArray(SynthEngine.STEPS) { step ->
            ((step.toDouble() / SynthEngine.STEPS.toDouble()) * 2.0 * PI).toFloat()
        }
        val towers = List(SynthEngine.STEPS) { step ->
            val ang = towerAngles[step]
            val tx = cos(ang.toDouble()).toFloat() * 0.235f
            val tz = sin(ang.toDouble()).toFloat() * 0.235f
            List(4) { layer ->
                ModelEntity(nodeMesh, layerMaterials[layer]).apply {
                    components.set(
                        TransformComponent(
                            position = Vector3(tx, -0.085f + layer * 0.056f, tz),
                            rotation = EulerAngles(0f, 0f, 0f),
                            scale = Vector3(1f, 1f, 1f)
                        )
                    )
                    setParent(stageRoot)
                }
            }
        }
        content.addEntity(stageRoot)

        // Curved 3-panel spatial beat studio cockpit
        attachments.entity("header_panel")?.let { header ->
            header.components.set(
                TransformComponent(
                    position = Vector3(0f, 0.42f, 0.02f),
                    rotation = EulerAngles(0.06f, 0f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
            content.addEntity(header)
        }
        attachments.entity("control_panel")?.let { left ->
            left.components.set(
                TransformComponent(
                    position = Vector3(-0.56f, -0.03f, 0.12f),
                    rotation = EulerAngles(0f, 0.24f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
            content.addEntity(left)
        }
        attachments.entity("matrix_panel")?.let { right ->
            right.components.set(
                TransformComponent(
                    position = Vector3(0.56f, -0.03f, 0.12f),
                    rotation = EulerAngles(0f, -0.24f, 0f),
                    scale = Vector3(1f, 1f, 1f)
                )
            )
            content.addEntity(right)
        }

        rig = SynthStageRig(
            stageRoot = stageRoot,
            coreOrb = coreOrb,
            innerHalo = innerHalo,
            outerHalo = outerHalo,
            playheadBeacon = playheadBeacon,
            towers = towers,
            towerAngles = towerAngles
        )
    }
}
