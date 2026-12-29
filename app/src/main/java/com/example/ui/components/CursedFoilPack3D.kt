package com.example.ui.components

import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.HexDeckAudioManager
import com.example.model.PackTier
import com.example.ui.PackRipState
import com.example.ui.theme.GlassCanvas
import com.example.ui.theme.TextSecondary
import com.google.android.filament.Engine
import com.google.android.filament.IndirectLight
import com.google.android.filament.View
import io.github.sceneview.Scene
import io.github.sceneview.environment.Environment
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.model.ModelInstance
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot

private const val TAG = "BoosterPack3DViewer"
private const val RIP_SCRUB_START_SEC = 0.55f
private const val RIP_SCRUB_END_SEC = 0.80f
private const val RIP_COMMIT_THRESHOLD = 0.60f

/**
 * Resolves the dedicated `.glb` asset filename in `app/src/main/assets/` for a booster pack ID.
 */
fun packGlbAssetForId(packId: String): String =
    when (packId.trim().lowercase().replace('_', '-')) {
        "blood-moon", "blood-moon-pack" -> "blood_moon_pack.glb"
        "bone-brass-reliquary", "bone-brass-reliquary-pack" -> "bone_brass_reliquary_pack.glb"
        "found-footage", "found-footage-pack" -> "found_footage_pack.glb"
        "old-world-folio", "old-world-folio-pack" -> "old_world_folio_pack.glb"
        "graveyard-shift", "graveyard-shift-pack" -> "graveyard_shift_pack.glb"
        "standard-crypt", "standard", "standard-crypt-pack" -> "standard_crypt_pack.glb"
        "cursed-foil-bundle", "cursed-foil", "cursed-foil-pack" -> "cursed_foil_pack.glb"
        else -> "standard_crypt_pack.glb"
    }

private enum class PackAnimMode {
    IDLE,
    SPIN_ONCE,
    TEARING_SCRUB,
    TEARING_EASE_BACK,
    RIP_COMMITTED,
    RIP_FINISHED
}

private class Pack3DController {
    var mode: PackAnimMode = PackAnimMode.IDLE
    var animTimeSec: Float = 0f
    var scrubTimeSec: Float = RIP_SCRUB_START_SEC
    var lastFrameNanos: Long = 0L

    var yawDegrees: Float = 0f
    var yawVelocityDegPerSec: Float = 0f
    var isDraggingRotation: Boolean = false

    var idleIdx: Int = 0
    var spinIdx: Int = 1
    var ripIdx: Int = 2
    var idleDuration: Float = 4.0f
    var spinDuration: Float = 1.4f
    var ripDuration: Float = 2.2f
    var ripFinishedNotified: Boolean = false
}

/**
 * Reusable Filament/SceneView 3D booster pack viewer that loads ONLY the visible pack's `.glb`
 * based on [packId]:
 *
 * - Always hides the placeholder 3D `Card1`, `Card2`, and `Card3` renderables.
 * - Background is fully transparent (`PixelFormat.TRANSLUCENT` + `View.BlendMode.TRANSLUCENT`).
 * - When [enableTopSwipeRip] is false (preview mode): loops `"Idle"`, sideways drag rotates
 *   with momentum, tap plays `"Spin"` once.
 * - When [enableTopSwipeRip] is true (pack opening mode):
 *   - `SEALED`: loops `"Idle"`. Dragging below the top 25% rotates with momentum; tapping plays `"Spin"` once.
 *   - `TEARING`: horizontal drag starting in the top 25% (either direction) scrubs `"RipOpen"`
 *     between 0.55s and 0.80s (`progress = dragDist / (0.70 * width)`).
 *   - Release < 60%: eases back to `SEALED`.
 *   - Release >= 60% (or [ripState] transitions to `OPENED` via accessibility button): plays `"RipOpen"`
 *     from current time to `2.2s` once (clamped to `duration - 0.001f` so Filament never wraps back to 0s),
 *     then calls [onRipComplete] immediately.
 */
@Composable
fun BoosterPack3DViewer(
    packId: String,
    modifier: Modifier = Modifier,
    @DrawableRes fallbackArtResId: Int = R.drawable.pack_standard_crypt,
    enableTopSwipeRip: Boolean = false,
    ripState: PackRipState = PackRipState.SEALED,
    onRipStateChange: ((PackRipState) -> Unit)? = null,
    onRipComplete: (() -> Unit)? = null,
    zOrderOnTop: Boolean = true
) {
    // Graceful fallback under Robolectric JVM unit tests where native Filament .so libs aren't loaded
    if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
        LaunchedEffect(enableTopSwipeRip, ripState) {
            if (enableTopSwipeRip && ripState == PackRipState.OPENED) {
                onRipComplete?.invoke()
            }
        }
        FastDrawableImage(
            resId = fallbackArtResId,
            contentDescription = "3D Booster Pack",
            maxWidthPx = 640,
            preferRgb565 = false,
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
        return
    }

    val assetPath = remember(packId) { packGlbAssetForId(packId) }
    val haptics = LocalHapticFeedback.current
    val latestRipState by rememberUpdatedState(ripState)
    val latestOnRipStateChange by rememberUpdatedState(onRipStateChange)
    val latestOnRipComplete by rememberUpdatedState(onRipComplete)

    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val controller = remember(assetPath) { Pack3DController() }

    // Studio spherical-harmonics IBL so metallic foil gleams evenly from front and back
    val studioIndirectLight = remember(engine) {
        val shBands = floatArrayOf(
            0.92f, 0.88f, 0.96f,
            0.22f, 0.18f, 0.25f,
            0.28f, 0.25f, 0.30f,
            0.30f, 0.28f, 0.34f,
            0.12f, 0.10f, 0.14f,
            0.08f, 0.08f, 0.10f,
            0.10f, 0.09f, 0.12f,
            0.08f, 0.07f, 0.09f,
            0.14f, 0.12f, 0.16f
        )
        runCatching {
            IndirectLight.Builder()
                .irradiance(3, shBands)
                .intensity(34_000f)
                .build(engine)
        }.getOrNull()
    }
    DisposableEffect(engine, studioIndirectLight) {
        onDispose {
            studioIndirectLight?.let { runCatching { engine.destroyIndirectLight(it) } }
        }
    }
    val transparentEnvironment = remember(studioIndirectLight) {
        Environment(indirectLight = studioIndirectLight, skybox = null)
    }

    // Load ONLY the currently visible pack's .glb asset and hide placeholder Card1/Card2/Card3 nodes
    val modelNode = remember(engine, modelLoader, assetPath) {
        val instance = runCatching {
            modelLoader.createModelInstance(assetFileLocation = assetPath)
        }.onFailure { err ->
            Log.e(TAG, "Failed to load $assetPath", err)
        }.getOrNull()

        instance?.let { mi ->
            resolveAnimationMetadata(mi, controller)
            hidePlaceholderCardNodes(engine, mi)
            ModelNode(
                modelInstance = mi,
                autoAnimate = false,
                scaleToUnits = 1.38f,
                centerOrigin = Position(0f, 0f, 0f)
            )
        }
    }

    // Sync ViewModel ripState -> animation controller (handles rotation / accessibility "Open pack" button)
    LaunchedEffect(enableTopSwipeRip, ripState, modelNode) {
        if (!enableTopSwipeRip || modelNode == null) return@LaunchedEffect
        if (ripState == PackRipState.OPENED &&
            controller.mode != PackAnimMode.RIP_COMMITTED &&
            controller.mode != PackAnimMode.RIP_FINISHED
        ) {
            controller.yawDegrees = 0f
            controller.yawVelocityDegPerSec = 0f
            controller.animTimeSec = controller.scrubTimeSec.coerceIn(RIP_SCRUB_START_SEC, RIP_SCRUB_END_SEC)
            controller.ripFinishedNotified = false
            controller.mode = PackAnimMode.RIP_COMMITTED
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            HexDeckAudioManager.playPackRip()
        }
    }

    val cameraNode = rememberCameraNode(engine) {
        position = Position(x = 0f, y = 0.04f, z = if (enableTopSwipeRip) 2.65f else 2.30f)
        lookAt(Position(0f, 0f, 0f))
    }

    val mainLightNode = rememberMainLightNode(engine) {
        intensity = 120_000f
        position = Position(x = 1.4f, y = 2.2f, z = 3.2f)
        lookAt(Position(0f, 0f, 0f))
    }

    val childNodes = rememberNodes {
        modelNode?.let { add(it) }
    }
    LaunchedEffect(modelNode) {
        childNodes.clear()
        modelNode?.let { childNodes.add(it) }
    }

    Box(
        modifier = modifier
            .pointerInput(enableTopSwipeRip, assetPath) {
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    // Once committed to OPENED, ignore further tear/rotate gestures
                    if (enableTopSwipeRip && (
                            latestRipState == PackRipState.OPENED ||
                                controller.mode == PackAnimMode.RIP_COMMITTED ||
                                controller.mode == PackAnimMode.RIP_FINISHED
                            )
                    ) {
                        return@awaitEachGesture
                    }

                    val startedInTopStrip = enableTopSwipeRip && down.position.y <= size.height * 0.25f
                    var totalDx = 0f
                    var totalDy = 0f
                    var draggedHorizontally = false
                    var lastTimeMs = down.uptimeMillis
                    var currentRipProgress = 0f
                    controller.isDraggingRotation = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            controller.isDraggingRotation = false
                            if (startedInTopStrip && draggedHorizontally) {
                                if (currentRipProgress >= RIP_COMMIT_THRESHOLD) {
                                    // Commit rip at >= 60%: play from current time to 2.2s once (cannot be undone)
                                    controller.yawDegrees = 0f
                                    controller.yawVelocityDegPerSec = 0f
                                    controller.animTimeSec = controller.scrubTimeSec
                                    controller.ripFinishedNotified = false
                                    controller.mode = PackAnimMode.RIP_COMMITTED
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    HexDeckAudioManager.playPackRip()
                                    latestOnRipStateChange?.invoke(PackRipState.OPENED)
                                } else {
                                    // Below 60%: ease back to sealed
                                    controller.mode = PackAnimMode.TEARING_EASE_BACK
                                }
                            } else {
                                val totalDist = hypot(totalDx, totalDy)
                                if (!draggedHorizontally && totalDist < touchSlop) {
                                    // Tap while sealed/preview: play "Spin" once
                                    if (controller.mode == PackAnimMode.IDLE) {
                                        controller.mode = PackAnimMode.SPIN_ONCE
                                        controller.animTimeSec = 0f
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            }
                            break
                        }

                        val delta = change.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y

                        if (!draggedHorizontally && abs(totalDx) > touchSlop && abs(totalDx) > abs(totalDy) * 1.15f) {
                            draggedHorizontally = true
                            if (startedInTopStrip) {
                                controller.yawDegrees = 0f
                                controller.yawVelocityDegPerSec = 0f
                                controller.mode = PackAnimMode.TEARING_SCRUB
                                latestOnRipStateChange?.invoke(PackRipState.TEARING)
                            } else {
                                controller.isDraggingRotation = true
                            }
                        }

                        if (draggedHorizontally) {
                            change.consume()
                            if (startedInTopStrip) {
                                // Progress = horizontal drag distance / 70% of pack width (either direction)
                                val effectiveWidth = (size.width * 0.70f).coerceAtLeast(1f)
                                currentRipProgress = (abs(totalDx) / effectiveWidth).coerceIn(0f, 1f)
                                controller.scrubTimeSec =
                                    RIP_SCRUB_START_SEC + currentRipProgress * (RIP_SCRUB_END_SEC - RIP_SCRUB_START_SEC)
                            } else {
                                // Dragging below the top 25% rotates the pack with momentum
                                val nowMs = change.uptimeMillis
                                val dtSec = ((nowMs - lastTimeMs).coerceAtLeast(1L)) / 1000f
                                lastTimeMs = nowMs

                                val deltaDeg = delta.x * 0.42f
                                controller.yawDegrees = (controller.yawDegrees + deltaDeg) % 360f
                                val instantVel = (deltaDeg / dtSec).coerceIn(-720f, 720f)
                                controller.yawVelocityDegPerSec =
                                    controller.yawVelocityDegPerSec * 0.45f + instantVel * 0.55f
                            }
                        }
                    }
                }
            }
    ) {
        Scene(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            modelLoader = modelLoader,
            cameraNode = cameraNode,
            cameraManipulator = null,
            mainLightNode = mainLightNode,
            environment = transparentEnvironment,
            childNodes = childNodes,
            isOpaque = false,
            onViewCreated = {
                holder.setFormat(PixelFormat.TRANSLUCENT)
                if (zOrderOnTop) {
                    setZOrderOnTop(true)
                } else {
                    setZOrderMediaOverlay(true)
                }
                view.blendMode = View.BlendMode.TRANSLUCENT
                renderer.clearOptions = renderer.clearOptions.apply {
                    clear = true
                    clearColor = floatArrayOf(0f, 0f, 0f, 0f)
                }
            },
            onFrame = { frameTimeNanos ->
                val node = modelNode ?: return@Scene
                val dt = if (controller.lastFrameNanos == 0L) {
                    1f / 60f
                } else {
                    ((frameTimeNanos - controller.lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                }
                controller.lastFrameNanos = frameTimeNanos

                // Momentum rotation decay after sideways drag (only while sealed/preview)
                if (!controller.isDraggingRotation &&
                    controller.mode != PackAnimMode.TEARING_SCRUB &&
                    controller.mode != PackAnimMode.RIP_COMMITTED &&
                    controller.mode != PackAnimMode.RIP_FINISHED &&
                    abs(controller.yawVelocityDegPerSec) > 0.5f
                ) {
                    controller.yawDegrees = (controller.yawDegrees + controller.yawVelocityDegPerSec * dt) % 360f
                    controller.yawVelocityDegPerSec *= exp(-4.2f * dt)
                    if (abs(controller.yawVelocityDegPerSec) <= 0.5f) {
                        controller.yawVelocityDegPerSec = 0f
                    }
                }
                node.rotation = Rotation(x = 0f, y = controller.yawDegrees, z = 0f)

                val animator = node.modelInstance.animator
                if (animator.animationCount > 0) {
                    when (controller.mode) {
                        PackAnimMode.IDLE -> {
                            val dur = controller.idleDuration.coerceAtLeast(0.1f)
                            controller.animTimeSec = (controller.animTimeSec + dt) % dur
                            animator.applyAnimation(controller.idleIdx, controller.animTimeSec)
                        }
                        PackAnimMode.SPIN_ONCE -> {
                            val dur = controller.spinDuration.coerceAtLeast(0.1f)
                            controller.animTimeSec += dt
                            if (controller.animTimeSec >= dur) {
                                controller.mode = PackAnimMode.IDLE
                                controller.animTimeSec = 0f
                                animator.applyAnimation(controller.idleIdx, 0f)
                            } else {
                                animator.applyAnimation(controller.spinIdx, controller.animTimeSec)
                            }
                        }
                        PackAnimMode.TEARING_SCRUB -> {
                            // Manually scrub RipOpen between 0.55s and 0.80s
                            animator.applyAnimation(controller.ripIdx, controller.scrubTimeSec)
                        }
                        PackAnimMode.TEARING_EASE_BACK -> {
                            // Smoothly ease back to sealed (0.55s -> 0s) then resume Idle
                            controller.scrubTimeSec = (controller.scrubTimeSec - dt * 1.4f).coerceAtLeast(0f)
                            if (controller.scrubTimeSec <= 0.001f) {
                                controller.scrubTimeSec = RIP_SCRUB_START_SEC
                                controller.animTimeSec = 0f
                                controller.mode = PackAnimMode.IDLE
                                animator.applyAnimation(controller.idleIdx, 0f)
                                latestOnRipStateChange?.invoke(PackRipState.SEALED)
                            } else {
                                animator.applyAnimation(controller.ripIdx, controller.scrubTimeSec)
                            }
                        }
                        PackAnimMode.RIP_COMMITTED -> {
                            // Clamp to (duration - 0.001f) because Filament's Animator wraps fmod(duration, duration) == 0s!
                            val endTime = (controller.ripDuration - 0.001f).coerceAtLeast(0.1f)
                            controller.animTimeSec += dt
                            if (controller.animTimeSec >= endTime) {
                                controller.animTimeSec = endTime
                                controller.mode = PackAnimMode.RIP_FINISHED
                                animator.applyAnimation(controller.ripIdx, endTime)
                                if (!controller.ripFinishedNotified) {
                                    controller.ripFinishedNotified = true
                                    latestOnRipComplete?.invoke()
                                }
                            } else {
                                animator.applyAnimation(controller.ripIdx, controller.animTimeSec)
                            }
                        }
                        PackAnimMode.RIP_FINISHED -> {
                            // Hold final frame forever — never wrap back to sealed pack
                            val endTime = (controller.ripDuration - 0.001f).coerceAtLeast(0.1f)
                            animator.applyAnimation(controller.ripIdx, endTime)
                        }
                    }
                    animator.updateBoneMatrices()
                }
            }
        )
    }
}

/**
 * Full-screen interactive 3D pack opening screen powered by SceneView / Filament.
 *
 * - SEALED: loops "Idle", shows "Swipe across the top to rip open", dragging below top 25% rotates.
 * - TEARING: horizontal drag across the top 25% scrubs "RipOpen" between 0.55s and 0.80s.
 * - OPENED: commits at >= 60% (or via accessibility "Open pack" button), plays "RipOpen" to 2.2s once,
 *   never shows the sealed pack again, and transitions straight to the existing "Tap Cards to Reveal" screen.
 */
@Composable
fun PackRip3DScreen(
    tier: PackTier,
    ripState: PackRipState,
    onRipStateChange: (PackRipState) -> Unit,
    onRipFinished: () -> Unit,
    customTitle: String? = null,
    modifier: Modifier = Modifier
) {
    val latestOnRipFinished by rememberUpdatedState(onRipFinished)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF140914), GlassCanvas, Color(0xFF0A0609))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("pack_rip_3d_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = (customTitle ?: tier.title).uppercase(),
                    color = tier.accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )
                Text(
                    text = when (ripState) {
                        PackRipState.SEALED -> "Swipe across the top to rip open"
                        PackRipState.TEARING -> "Keep swiping to tear open..."
                        PackRipState.OPENED -> "Opening pack..."
                    },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (ripState == PackRipState.SEALED) {
                    Text(
                        text = "Drag below to rotate · Tap to spin",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            BoosterPack3DViewer(
                packId = tier.id,
                fallbackArtResId = tier.artResId ?: R.drawable.pack_standard_crypt,
                enableTopSwipeRip = true,
                ripState = ripState,
                onRipStateChange = onRipStateChange,
                onRipComplete = { latestOnRipFinished() },
                zOrderOnTop = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                contentAlignment = Alignment.Center
            ) {
                if (ripState != PackRipState.OPENED) {
                    GlassCapsuleButton(
                        text = "Open pack",
                        onClick = { onRipStateChange(PackRipState.OPENED) },
                        modifier = Modifier.testTag("pack_rip_accessibility_open")
                    )
                }
            }
        }
    }
}

private fun resolveAnimationMetadata(
    modelInstance: ModelInstance,
    controller: Pack3DController
) {
    val animator = modelInstance.animator
    val count = animator.animationCount
    for (i in 0 until count) {
        val name = animator.getAnimationName(i)
        val duration = animator.getAnimationDuration(i)
        when {
            name.equals("Idle", ignoreCase = true) -> {
                controller.idleIdx = i
                controller.idleDuration = duration
            }
            name.equals("Spin", ignoreCase = true) -> {
                controller.spinIdx = i
                controller.spinDuration = duration
            }
            name.equals("RipOpen", ignoreCase = true) -> {
                controller.ripIdx = i
                controller.ripDuration = duration
            }
        }
    }
}

/**
 * Hides the 3D placeholder Card1, Card2, and Card3 renderables completely via layer mask 0
 * (which persists even as Animator.updateBoneMatrices() updates node transforms).
 */
private fun hidePlaceholderCardNodes(
    engine: Engine,
    modelInstance: ModelInstance
) {
    val asset = modelInstance.asset
    val renderableManager = engine.renderableManager
    for (nodeName in listOf("Card1", "Card2", "Card3")) {
        val entity = asset.getFirstEntityByName(nodeName)
        if (entity == 0) continue
        val ri = renderableManager.getInstance(entity)
        if (ri != 0) {
            renderableManager.setLayerMask(ri, 0xFF, 0x00)
        }
    }
}
