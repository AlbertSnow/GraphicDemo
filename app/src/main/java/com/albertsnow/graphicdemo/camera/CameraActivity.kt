package com.albertsnow.graphicdemo.camera

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.SurfaceTexture
import android.hardware.Camera
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.ImageView
import android.widget.Toast
import com.albertsnow.graphicdemo.R
import com.albertsnow.graphicdemo.Utils.LogUtil
import com.albertsnow.graphicdemo.Utils.SystemUtils
import com.albertsnow.graphicdemo.opengl.EglCore
import com.albertsnow.graphicdemo.opengl.WindowSurface
import com.albertsnow.graphicdemo.opengl.render.CameraOpenGLRender
import com.albertsnow.graphicdemo.opengl.render.CameraTextureGLProgram
import com.albertsnow.graphicdemo.opengl.render.cameraRotation
import com.albertsnow.graphicdemo.opengl.render.saveCameraFrame
import com.albertsnow.graphicdemo.opengl.utils.CameraUtils
import com.albertsnow.graphicdemo.opengl.utils.PermissionHelper
import java.io.IOException

class CameraActivity : Activity(), SurfaceHolder.Callback, SurfaceTexture.OnFrameAvailableListener,
        CameraTextureGLProgram.CameraGlCallBack {

    private val TAG : String = "CameraActivity"
    private var VIDEO_WIDTH = 0
    private var VIDEO_HEIGHT = 0
    private val DESIRED_PREVIEW_FPS = 15

    private var mCamera: Camera? = null
    private lateinit var mCameraTexture: SurfaceTexture

    private val mTmpMatrix = FloatArray(16)

    private lateinit var render: CameraOpenGLRender

    private var frameImageView: ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.camera_activity)
        render = CameraOpenGLRender(this, CameraTextureGLProgram())
        render.program.callback = this

        val dimension = SystemUtils.getDisplay(this)
        VIDEO_WIDTH = dimension[0]
        VIDEO_HEIGHT = dimension[1]

        val surfaceView = findViewById<SurfaceView>(R.id.camera_surface_view)
        surfaceView.holder.addCallback(this)

        findViewById<View>(R.id.camera_save_bitmap_view).setOnClickListener {
            saveCameraFrame = true
        }
        frameImageView = findViewById<ImageView>(R.id.camera_frame_image_view)
    }

    override fun onResume() {
        super.onResume()

        if (!PermissionHelper.hasCameraPermission(this)) {
            PermissionHelper.requestCameraPermission(this, false)
        } else {
            if (mCamera == null) {
                openCamera(VIDEO_WIDTH, VIDEO_HEIGHT, DESIRED_PREVIEW_FPS)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        releaseCamera()
    }

    private fun startPreview() {
        if (mCamera != null) {
            Log.d(TAG, "starting camera preview")
            try {
                mCamera!!.setPreviewTexture(mCameraTexture)
            } catch (ioe: IOException) {
                throw RuntimeException(ioe)
            }

            mCamera!!.startPreview()
        }
    }

    private fun openCamera(desiredWidth: Int, desiredHeight: Int, desiredFps: Int) {
        if (mCamera != null) {
            throw RuntimeException("camera already initialized")
        }

        val info = Camera.CameraInfo()

        val numCameras = Camera.getNumberOfCameras()
        for (i in 0 until numCameras) {
            Camera.getCameraInfo(i, info)
            if (info.facing == Camera.CameraInfo.CAMERA_FACING_BACK) {
                mCamera = Camera.open(i)
                break
            }
        }
        if (mCamera == null) {
            mCamera = Camera.open()
        }
        if (mCamera == null) {
            throw RuntimeException("Unable to open camera")
        }

        val parms = mCamera!!.parameters

        CameraUtils.choosePreviewSize(parms, desiredWidth, desiredHeight)
        LogUtil.i(TAG, "desire size width: $desiredWidth height： $desiredHeight")
        LogUtil.i(TAG, "preview size width: ${parms.previewSize.width} height： ${parms.previewSize.height}")

        parms.setRecordingHint(true)

        mCamera!!.setParameters(parms)

        cameraRotation = getCameraOrientation(this).toFloat()
    }

    private fun releaseCamera() {
        if (mCamera != null) {
            mCamera!!.stopPreview()
            mCamera!!.release()
            mCamera = null
            Log.d(TAG, "releaseCamera -- done")
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        Log.d(TAG, "surfaceChanged fmt=" + format + " size=" + width + "x" + height +
                " holder=" + holder)
        render.onSurfaceChanged(width, height)
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        Log.d(TAG, "surfaceDestroyed holder=$holder")
    }

    private lateinit var mEglCore: EglCore

    private lateinit var mDisplaySurface: WindowSurface

    override fun surfaceCreated(holder: SurfaceHolder) {
        mEglCore = EglCore(null, EglCore.FLAG_RECORDABLE)
        mDisplaySurface = WindowSurface(mEglCore, holder.surface, false)
        mDisplaySurface.makeCurrent()

        render.onSurfaceCreated()
        mCameraTexture = SurfaceTexture(render.program.externalTextureId)
        mCameraTexture.setOnFrameAvailableListener(this)
        startPreview()

        LogUtil.debug("Thread surfaceCreated: ${Thread.currentThread().name}")
    }

    override fun onFrameAvailable(surfaceTexture: SurfaceTexture) {
        drawFrame()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (!PermissionHelper.hasCameraPermission(this)) {
            Toast.makeText(this,
                    "Camera permission is needed to run this application", Toast.LENGTH_LONG).show()
            PermissionHelper.launchPermissionSettings(this)
            finish()
        } else {
            openCamera(VIDEO_WIDTH, VIDEO_HEIGHT, DESIRED_PREVIEW_FPS)
        }
    }

    private fun drawFrame() {
        if (mEglCore == null) {
            return
        }

        mDisplaySurface.makeCurrent()
        mCameraTexture.updateTexImage()
        mCameraTexture.getTransformMatrix(mTmpMatrix)

        render.onDrawFrame()

        mDisplaySurface.swapBuffers()

        LogUtil.debug("Thread drawFrame: ${Thread.currentThread().name}")
    }

    override fun onCapture(frame: Bitmap) {
        runOnUiThread {
            frameImageView?.setImageBitmap(frame)
        }
    }
}
