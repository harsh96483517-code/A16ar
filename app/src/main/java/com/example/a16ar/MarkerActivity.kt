package com.example.a16ar

import android.os.Bundle
import android.os.Debug
import android.view.WindowManager
import android.widget.Toast
import org.opencv.android.*
import org.opencv.calib3d.Calib3d
import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.ArucoDetector
import org.opencv.objdetect.Objdetect

/** 6DoF pose relative to a printed ArUco marker (DICT_4X4_50). Units: marker widths. */
class MarkerActivity : CameraActivity(), CameraBridgeViewBase.CvCameraViewListener2 {
    private lateinit var view: JavaCameraView
    private lateinit var detector: ArucoDetector
    @Volatile private var size = 1.0
    private var last = 0L
    private var fps = 0.0

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (!OpenCVLoader.initLocal()) {
            Toast.makeText(this, "OpenCV failed to load", Toast.LENGTH_LONG).show(); finish(); return
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        detector = ArucoDetector(Objdetect.getPredefinedDictionary(Objdetect.DICT_4X4_50))
        view = JavaCameraView(this, CameraBridgeViewBase.CAMERA_ID_BACK)
        view.setMaxFrameSize(1280, 720)
        view.setCvCameraViewListener(this)
        view.setOnClickListener { size = if (size >= 2.0) 0.5 else size + 0.5 }
        setContentView(view)
    }

    override fun getCameraViewList() = if (::view.isInitialized) listOf(view) else emptyList()
    override fun onResume() { super.onResume(); if (::view.isInitialized) view.enableView() }
    override fun onPause() { if (::view.isInitialized) view.disableView(); super.onPause() }
    override fun onCameraViewStarted(width: Int, height: Int) {}
    override fun onCameraViewStopped() {}

    override fun onCameraFrame(frame: CameraBridgeViewBase.CvCameraViewFrame): Mat {
        val img = frame.rgba()
        val corners = ArrayList<Mat>()
        val ids = Mat()
        detector.detectMarkers(frame.gray(), corners, ids)
        // Approximate intrinsics; calibrate the camera for better accuracy.
        val f = img.cols() * 0.8
        val k = Mat.eye(3, 3, CvType.CV_64F)
        k.put(0, 0, f, 0.0, img.cols() / 2.0, 0.0, f, img.rows() / 2.0, 0.0, 0.0, 1.0)
        val dist = MatOfDouble()
        val marker = MatOfPoint3f(Point3(-.5, .5, 0.0), Point3(.5, .5, 0.0),
            Point3(.5, -.5, 0.0), Point3(-.5, -.5, 0.0))
        for (c in corners) {
            val pts = MatOfPoint2f(*Array(4) { Point(c.get(0, it)) })
            val r = Mat(); val t = Mat()
            if (Calib3d.solvePnP(marker, pts, k, dist, r, t, false, Calib3d.SOLVEPNP_IPPE_SQUARE)) {
                val h = size / 2
                val cube = MatOfPoint3f(*Array(8) {
                    Point3(if (it % 4 == 1 || it % 4 == 2) h else -h,
                        if (it % 4 >= 2) h else -h, if (it >= 4) size else 0.0)
                })
                val out = MatOfPoint2f()
                Calib3d.projectPoints(cube, r, t, k, dist, out)
                val p = out.toArray()
                for (i in 0..3) {
                    for ((a, z) in listOf(i to (i + 1) % 4, i + 4 to (i + 1) % 4 + 4, i to i + 4))
                        Imgproc.line(img, p[a], p[z], Scalar(0.0, 255.0, 160.0, 255.0), 4)
                }
                cube.release(); out.release()
            }
            pts.release(); r.release(); t.release(); c.release()
        }
        val now = System.nanoTime()
        if (last != 0L) fps = 0.9 * fps + 0.1 * (1e9 / (now - last))
        last = now
        Imgproc.putText(img, "FPS %.0f  PSS %d MB  markers %d".format(fps, Debug.getPss() / 1024, corners.size),
            Point(20.0, 40.0), Imgproc.FONT_HERSHEY_SIMPLEX, 1.0, Scalar(255.0, 255.0, 0.0, 255.0), 2)
        ids.release(); k.release(); dist.release(); marker.release()
        return img
    }
}
