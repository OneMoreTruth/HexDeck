package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.HexDeckAudioManager
import com.example.model.PackTier
import com.example.model.PulledCard
import com.example.ui.theme.GlassCanvas
import com.example.ui.theme.TextSecondary
import com.google.android.filament.Engine
import com.google.android.filament.IndirectLight
import com.google.android.filament.MaterialInstance
import com.google.android.filament.Texture
import com.google.android.filament.TextureSampler
import com.google.android.filament.android.TextureHelper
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
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot

private const val CURSED_FOIL_ASSET_PATH = "cursed_foil_pack.glb"
private const val TAG = "CursedFoilPack3D"

private enum class PackAnimMode {
    IDLE,
    SPIN_ONCE,
    RIP_OPEN,
    RIP_HELD
}

private class Pack3DController {
    var mode: PackAnimMode = PackAnimMode.IDLE
    var animTimeSec: Float = 0f
    var lastFrameNanos: Long = 0L

    var yawDegrees: Float = 0f
    var yawVelocityDegPerSec: Float = 0f
    var isDragging: Boolean = false

    var idleIdx: Int = 0
    var spinIdx: Int = 1
    var ripIdx: Int = 2
    var idleDuration: Float = 4.0f
    var spinDuration: Float = 1.4f
    var ripDuration: Float = 2.2f
    var ripHeldNotified: Boolean = false
}

private data class BoundFilamentTexture(
    val texture: Texture,
    val materialInstances: List<MaterialInstance>
)

/**
 * Interactive Filament/SceneView 3D renderer for `assets/cursed_foil_pack.glb`.
 *
 * - Loops `"Idle"` by default.
 * - Dragging sideways rotates the pack with smooth momentum.
 * - Tapping plays `"Spin"` once and returns to `"Idle"`.
 * - When [packFrontArtResId] is provided, swaps `FoilFront` on `Body` and `Top` so any pack tier
 *   renders on the 3D foil mesh (null keeps the built-in Cursed Foil Bundle artwork).
 * - When [playRipOpen] is true, binds [pulledCardArtResIds] onto nodes `Card1`, `Card2`, `Card3`,
 *   plays `"RipOpen"` once, holds the last frame, and invokes [onRipAnimationHeld].
 */
@Composable
fun CursedFoilPack3DView(
    modifier: Modifier = Modifier,
    @DrawableRes packFrontArtResId: Int? = null,
    pulledCardArtResIds: List<Int?> = emptyList(),
    playRipOpen: Boolean = false,
    zOrderOnTop: Boolean = false,
    onRipAnimationHeld: (() -> Unit)? = null
) {
    // Graceful fallback under Robolectric JVM unit tests where native Filament .so libs aren't loaded
    if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
        LaunchedEffect(playRipOpen) {
            if (playRipOpen) {
                delay(50L)
                onRipAnimationHeld?.invoke()
            }
        }
        FastDrawableImage(
            resId = packFrontArtResId ?: R.drawable.pack_cursed_foil_bundle,
            contentDescription = "3D Booster Pack",
            maxWidthPx = 640,
            preferRgb565 = false,
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val latestOnRipHeld by rememberUpdatedState(onRipAnimationHeld)

    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val controller = remember { Pack3DController() }

    // Studio spherical-harmonics IBL so metallic foil gleams evenly from front and back
    val studioIndirectLight = remember(engine) {
        val shBands = floatArrayOf(
            // Band 0 (ambient fill)
            0.92f, 0.88f, 0.96f,
            // Band 1 (soft directional tint)
            0.22f, 0.18f, 0.25f,
            0.28f, 0.25f, 0.30f,
            0.30f, 0.28f, 0.34f,
            // Band 2 (subtle specular contrast)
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

    val modelNode = remember(engine, modelLoader) {
        val instance = runCatching {
            modelLoader.createModelInstance(assetFileLocation = CURSED_FOIL_ASSET_PATH)
        }.onFailure { err ->
            Log.e(TAG, "Failed to load $CURSED_FOIL_ASSET_PATH", err)
        }.getOrNull()

        instance?.let { mi ->
            resolveAnimationMetadata(mi, controller)
            ModelNode(
                modelInstance = mi,
                autoAnimate = false,
                scaleToUnits = 1.45f,
                centerOrigin = Position(0f, 0f, 0f)
            )
        }
    }

    // Optional pack front art override (null keeps the built-in Cursed Foil Bundle artwork)
    DisposableEffect(modelNode, packFrontArtResId) {
        val boundFront = if (modelNode != null && packFrontArtResId != null) {
            applyPackFrontTexture(
                context = context,
                engine = engine,
                modelInstance = modelNode.modelInstance,
                packArtResId = packFrontArtResId
            )
        } else {
            null
        }
        onDispose {
            boundFront?.let { res ->
                res.materialInstances.forEach { mi ->
                    runCatching { engine.destroyMaterialInstance(mi) }
                }
                runCatching { engine.destroyTexture(res.texture) }
            }
        }
    }

    // Bind real pulled card textures onto nodes Card1, Card2, Card3 when provided
    DisposableEffect(modelNode, pulledCardArtResIds) {
        val boundCards = if (modelNode != null && pulledCardArtResIds.isNotEmpty()) {
            applyPulledCardTextures(
                context = context,
                engine = engine,
                modelInstance = modelNode.modelInstance,
                cardArtResIds = pulledCardArtResIds
            )
        } else {
            emptyList()
        }

        onDispose {
            boundCards.forEach { res ->
                res.materialInstances.forEach { mi ->
                    runCatching { engine.destroyMaterialInstance(mi) }
                }
                runCatching { engine.destroyTexture(res.texture) }
            }
        }
    }

    // Switch animation mode when playRipOpen triggers
    LaunchedEffect(playRipOpen, modelNode) {
        if (playRipOpen && modelNode != null) {
            controller.yawDegrees = 0f
            controller.yawVelocityDegPerSec = 0f
            controller.animTimeSec = 0f
            controller.ripHeldNotified = false
            controller.mode = PackAnimMode.RIP_OPEN
        } else if (!playRipOpen) {
            controller.mode = PackAnimMode.IDLE
            controller.animTimeSec = 0f
            controller.ripHeldNotified = false
        }
    }

    val cameraNode = rememberCameraNode(engine) {
        position = Position(x = 0f, y = 0.04f, z = if (playRipOpen) 2.75f else 2.25f)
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

    Box(
        modifier = modifier
            .pointerInput(playRipOpen) {
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalDx = 0f
                    var totalDy = 0f
                    var draggedHorizontally = false
                    var lastTimeMs = down.uptimeMillis
                    controller.isDragging = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            controller.isDragging = false
                            val totalDist = hypot(totalDx, totalDy)
                            if (!draggedHorizontally && totalDist < touchSlop) {
                                // Tap: play "Spin" once when idling
                                if (!playRipOpen && controller.mode == PackAnimMode.IDLE) {
                                    controller.mode = PackAnimMode.SPIN_ONCE
                                    controller.animTimeSec = 0f
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                            break
                        }

                        val delta = change.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y

                        if (!draggedHorizontally && abs(totalDx) > touchSlop && abs(totalDx) > abs(totalDy) * 1.15f) {
                            draggedHorizontally = true
                            controller.isDragging = true
                        }

                        if (draggedHorizontally) {
                            change.consume()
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
            },
            onFrame = { frameTimeNanos ->
                val node = modelNode ?: return@Scene
                val dt = if (controller.lastFrameNanos == 0L) {
                    1f / 60f
                } else {
                    ((frameTimeNanos - controller.lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                }
                controller.lastFrameNanos = frameTimeNanos

                // Momentum rotation decay after sideways drag
                if (!controller.isDragging && abs(controller.yawVelocityDegPerSec) > 0.5f) {
                    controller.yawDegrees = (controller.yawDegrees + controller.yawVelocityDegPerSec * dt) % 360f
                    controller.yawVelocityDegPerSec *= exp(-4.2f * dt)
                    if (abs(controller.yawVelocityDegPerSec) <= 0.5f) {
                        controller.yawVelocityDegPerSec = 0f
                    }
                }
                node.rotation = Rotation(x = 0f, y = controller.yawDegrees, z = 0f)

                // Drive glTF animations explicitly: Idle loop, Spin once, or RipOpen once + hold last frame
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
                        PackAnimMode.RIP_OPEN -> {
                            val dur = controller.ripDuration.coerceAtLeast(0.1f)
                            controller.animTimeSec += dt
                            if (controller.animTimeSec >= dur) {
                                controller.animTimeSec = dur
                                controller.mode = PackAnimMode.RIP_HELD
                                animator.applyAnimation(controller.ripIdx, dur)
                                if (!controller.ripHeldNotified) {
                                    controller.ripHeldNotified = true
                                    latestOnRipHeld?.invoke()
                                }
                            } else {
                                animator.applyAnimation(controller.ripIdx, controller.animTimeSec)
                            }
                        }
                        PackAnimMode.RIP_HELD -> {
                            animator.applyAnimation(controller.ripIdx, controller.ripDuration)
                        }
                    }
                    animator.updateBoneMatrices()
                }
            }
        )
    }
}

/**
 * Full-screen 3D pack opening experience powered by SceneView / Filament.
 * Plays "RipOpen" once with the real pulled cards mapped onto nodes Card1, Card2, Card3,
 * holds the final frame briefly, then transitions to the real pulled-cards reveal grid.
 */
@Composable
fun PackRip3DScreen(
    tier: PackTier,
    pulls: List<PulledCard>,
    onRipFinished: () -> Unit,
    customTitle: String? = null,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var ripHeld by remember(pulls) { mutableStateOf(false) }
    var finished by remember(pulls) { mutableStateOf(false) }

    // Map the top 3 pulled cards (or all 3 for 3-card bundles) onto Card1, Card2, Card3
    val cardArtResIds = remember(pulls) {
        val ordered = if (pulls.size <= 3) {
            pulls
        } else {
            pulls.sortedByDescending { it.card.rarity.rank }.take(3)
        }
        ordered.map { it.card.artResId }
    }
    val packFrontOverride = remember(tier) {
        if (tier == PackTier.CURSED_FOIL_BUNDLE) null else (tier.artResId ?: R.drawable.pack_standard_crypt)
    }

    LaunchedEffect(pulls) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        HexDeckAudioManager.playPackRip()
    }

    // Hold the final frame briefly so the player sees the cards emerge from the pack,
    // then transition automatically to the full pulled-cards reveal view.
    LaunchedEffect(ripHeld) {
        if (ripHeld && !finished) {
            delay(1300L)
            if (!finished) {
                finished = true
                onRipFinished()
            }
        }
    }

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
            .testTag("cursed_foil_rip_3d_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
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
                    text = if (ripHeld) "${pulls.size} Cards Unsealed" else "Unsealing Foil Pack...",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (ripHeld) "Drag sideways to inspect or tap below" else "Watch the cards emerge",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            CursedFoilPack3DView(
                packFrontArtResId = packFrontOverride,
                pulledCardArtResIds = cardArtResIds,
                playRipOpen = true,
                zOrderOnTop = false,
                onRipAnimationHeld = { ripHeld = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.animation.AnimatedVisibility(visible = ripHeld, enter = fadeIn()) {
                    GlassPrimaryButton(
                        text = "Reveal pulled cards",
                        onClick = {
                            if (!finished) {
                                finished = true
                                onRipFinished()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cursed_foil_reveal_continue")
                    )
                }
            }
        }
    }
}

@Composable
fun CursedFoilPackRip3DScreen(
    pulls: List<PulledCard>,
    onRipFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    PackRip3DScreen(
        tier = PackTier.CURSED_FOIL_BUNDLE,
        pulls = pulls,
        onRipFinished = onRipFinished,
        modifier = modifier
    )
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

private fun applyPackFrontTexture(
    context: Context,
    engine: Engine,
    modelInstance: ModelInstance,
    @DrawableRes packArtResId: Int
): BoundFilamentTexture? {
    val asset = modelInstance.asset
    val renderableManager = engine.renderableManager
    val bitmap = decodeTextureBitmap(context, packArtResId, maxWidthPx = 768) ?: return null
    val sampler = TextureSampler(
        TextureSampler.MinFilter.LINEAR,
        TextureSampler.MagFilter.LINEAR,
        TextureSampler.WrapMode.CLAMP_TO_EDGE
    )
    return try {
        val texture = Texture.Builder()
            .width(bitmap.width)
            .height(bitmap.height)
            .levels(1)
            .sampler(Texture.Sampler.SAMPLER_2D)
            .format(Texture.InternalFormat.SRGB8_A8)
            .build(engine)
        TextureHelper.setBitmap(engine, texture, 0, bitmap)

        val createdMaterials = mutableListOf<MaterialInstance>()
        for (nodeName in listOf("Body", "Top")) {
            val entity = asset.getFirstEntityByName(nodeName)
            if (entity == 0) continue
            val ri = renderableManager.getInstance(entity)
            if (ri == 0) continue
            val existing = renderableManager.getMaterialInstanceAt(ri, 0)
            val duplicated = MaterialInstance.duplicate(existing, "${nodeName}_front_override")
            duplicated.setParameter("baseColorMap", texture, sampler)
            renderableManager.setMaterialInstanceAt(ri, 0, duplicated)
            createdMaterials.add(duplicated)
        }
        BoundFilamentTexture(texture = texture, materialInstances = createdMaterials)
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to bind pack front texture", t)
        null
    } finally {
        if (!bitmap.isRecycled) {
            bitmap.recycle()
        }
    }
}

private fun applyPulledCardTextures(
    context: Context,
    engine: Engine,
    modelInstance: ModelInstance,
    cardArtResIds: List<Int?>
): List<BoundFilamentTexture> {
    val bound = mutableListOf<BoundFilamentTexture>()
    val asset = modelInstance.asset
    val renderableManager = engine.renderableManager
    val sampler = TextureSampler(
        TextureSampler.MinFilter.LINEAR,
        TextureSampler.MagFilter.LINEAR,
        TextureSampler.WrapMode.CLAMP_TO_EDGE
    )

    val nodeNames = listOf("Card1", "Card2", "Card3")
    nodeNames.forEachIndexed { index, nodeName ->
        val resId = cardArtResIds.getOrNull(index) ?: return@forEachIndexed
        val entity = asset.getFirstEntityByName(nodeName)
        if (entity == 0) {
            Log.w(TAG, "GLB node '$nodeName' not found")
            return@forEachIndexed
        }
        val renderableInstance = renderableManager.getInstance(entity)
        if (renderableInstance == 0) {
            Log.w(TAG, "GLB node '$nodeName' has no renderable component")
            return@forEachIndexed
        }

        val bitmap = decodeTextureBitmap(context, resId, maxWidthPx = 512) ?: return@forEachIndexed
        try {
            val texture = Texture.Builder()
                .width(bitmap.width)
                .height(bitmap.height)
                .levels(1)
                .sampler(Texture.Sampler.SAMPLER_2D)
                .format(Texture.InternalFormat.SRGB8_A8)
                .build(engine)
            TextureHelper.setBitmap(engine, texture, 0, bitmap)

            val existingMaterial = renderableManager.getMaterialInstanceAt(renderableInstance, 0)
            val distinctMaterial = MaterialInstance.duplicate(existingMaterial, "${nodeName}_card_mat")
            distinctMaterial.setParameter("baseColorMap", texture, sampler)
            renderableManager.setMaterialInstanceAt(renderableInstance, 0, distinctMaterial)

            bound.add(BoundFilamentTexture(texture = texture, materialInstances = listOf(distinctMaterial)))
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to bind card texture to $nodeName", t)
        } finally {
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }
    return bound
}

private fun decodeTextureBitmap(
    context: Context,
    @DrawableRes resId: Int,
    maxWidthPx: Int
): Bitmap? {
    val resources = context.resources
    val boundsOpts = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
        inScaled = false
    }
    BitmapFactory.decodeResource(resources, resId, boundsOpts)
    if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

    var sampleSize = 1
    while (boundsOpts.outWidth / (sampleSize * 2) >= maxWidthPx) {
        sampleSize *= 2
    }

    val decodeOpts = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inScaled = false
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    val raw = runCatching {
        BitmapFactory.decodeResource(resources, resId, decodeOpts)
    }.getOrNull() ?: return null

    return if (raw.width > maxWidthPx) {
        val targetHeight = (raw.height.toFloat() * maxWidthPx / raw.width.toFloat())
            .toInt()
            .coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(raw, maxWidthPx, targetHeight, true)
        if (scaled != raw) raw.recycle()
        scaled
    } else {
        raw
    }
}
