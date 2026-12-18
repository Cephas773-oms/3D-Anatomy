package com.example.engine3d

import android.annotation.SuppressLint
import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import kotlin.math.abs
import kotlin.math.hypot

@SuppressLint("ViewConstructor")
class AnatomyGLSurfaceView(
    context: Context,
    val renderer: AnatomyRenderer,
    private val onOrganTapped: (String?) -> Unit
) : GLSurfaceView(context) {

    private var prevX = 0f
    private var prevY = 0f
    private var downX = 0f
    private var downY = 0f
    private var downTimeMs = 0L
    private var movedTooMuch = false

    private var prevPinchDist = 0f
    private var prevTwoFingerMidX = 0f
    private var prevTwoFingerMidY = 0f

    init {
        setEGLContextClientVersion(2)
        setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                prevX = event.x
                prevY = event.y
                downX = event.x
                downY = event.y
                downTimeMs = System.currentTimeMillis()
                movedTooMuch = false
                parent?.requestDisallowInterceptTouchEvent(true)
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                movedTooMuch = true
                if (event.pointerCount >= 2) {
                    prevPinchDist = distanceBetween(event, 0, 1)
                    prevTwoFingerMidX = (event.getX(0) + event.getX(1)) * 0.5f
                    prevTwoFingerMidY = (event.getY(0) + event.getY(1)) * 0.5f
                }
            }

            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount == 1) {
                    val dx = event.x - prevX
                    val dy = event.y - prevY
                    if (hypot(event.x - downX, event.y - downY) > 14f) {
                        movedTooMuch = true
                    }
                    renderer.orbitBy(deltaYaw = -dx * 0.35f, deltaPitch = dy * 0.28f)
                    prevX = event.x
                    prevY = event.y
                } else if (event.pointerCount >= 2) {
                    val dist = distanceBetween(event, 0, 1)
                    val midX = (event.getX(0) + event.getX(1)) * 0.5f
                    val midY = (event.getY(0) + event.getY(1)) * 0.5f

                    if (prevPinchDist > 10f && dist > 10f) {
                        val scale = dist / prevPinchDist
                        if (abs(scale - 1f) > 0.002f) {
                            renderer.zoomBy(scale)
                        }
                    }
                    val panDx = midX - prevTwoFingerMidX
                    val panDy = midY - prevTwoFingerMidY
                    renderer.panBy(panDx, panDy)

                    prevPinchDist = dist
                    prevTwoFingerMidX = midX
                    prevTwoFingerMidY = midY
                }
            }

            MotionEvent.ACTION_UP -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                val dt = System.currentTimeMillis() - downTimeMs
                if (!movedTooMuch && dt < 320L && event.pointerCount == 1) {
                    val tapX = event.x
                    val tapY = event.y
                    queueEvent {
                        val hitOrganId = renderer.pickOrganAt(tapX, tapY)
                        post { onOrganTapped(hitOrganId) }
                    }
                }
            }

            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        return true
    }

    private fun distanceBetween(e: MotionEvent, idx0: Int, idx1: Int): Float {
        return hypot(e.getX(idx0) - e.getX(idx1), e.getY(idx0) - e.getY(idx1))
    }
}
