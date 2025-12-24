package com.crypto.container.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.MediaController
import android.widget.TextView
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.crypto.container.R
import com.crypto.container.files.EncryptedFiles
import com.crypto.container.security.SecureFlags
import com.crypto.container.util.getMimeType
import com.crypto.container.util.createTempFile
import java.io.File

class ViewerActivity : AppCompatActivity() {

    private lateinit var files: EncryptedFiles
    private var pdfRenderer: PdfRenderer? = null
    private var pdfPageIndex = 0
    private var tempFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_viewer)

        files = EncryptedFiles(this)

        val path = intent.getStringExtra("path") ?: run {
            finish()
            return
        }

        try {
            val bytes = files.read(path)
            if (bytes.isEmpty()) {
                finish()
                return
            }

            val mime = getMimeType(path)
            
            when {
                mime.startsWith("image/") -> showImage(bytes)
                mime.startsWith("video/") -> showVideo(bytes, mime)
                mime == "application/pdf" -> showPdf(bytes)
                else -> showImage(bytes) // Попытка показать как изображение
            }
        } catch (e: Exception) {
            e.printStackTrace()
            finish()
        }
    }

    private fun showImage(bytes: ByteArray) {
        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        viewPager.visibility = View.VISIBLE

        val adapter = ImagePagerAdapter(listOf(bytes))
        viewPager.adapter = adapter
    }

    private fun showVideo(bytes: ByteArray, mime: String) {
        val videoView = findViewById<VideoView>(R.id.videoView)
        videoView.visibility = View.VISIBLE

        val ext = when {
            mime.contains("mp4") -> ".mp4"
            mime.contains("3gp") -> ".3gp"
            mime.contains("webm") -> ".webm"
            else -> ".mp4"
        }

        tempFile = createTempFile(this, "video_temp", ext, bytes)

        videoView.setVideoURI(Uri.fromFile(tempFile))
        
        val mediaController = MediaController(this)
        mediaController.setAnchorView(videoView)
        videoView.setMediaController(mediaController)

        videoView.setOnPreparedListener { mp ->
            mp.isLooping = false
            videoView.start()
        }

        videoView.setOnCompletionListener {
            videoView.seekTo(0)
        }
    }

    private fun showPdf(bytes: ByteArray) {
        val pdfContainer = findViewById<LinearLayout>(R.id.pdfContainer)
        val pdfControls = findViewById<LinearLayout>(R.id.pdfControls)
        val tvPage = findViewById<TextView>(R.id.tvPage)
        val btnPrev = findViewById<Button>(R.id.btnPrev)
        val btnNext = findViewById<Button>(R.id.btnNext)

        pdfContainer.visibility = View.VISIBLE
        pdfControls.visibility = View.VISIBLE

        tempFile = createTempFile(this, "pdf_temp", ".pdf", bytes)

        val pfd = ParcelFileDescriptor.open(
            tempFile,
            ParcelFileDescriptor.MODE_READ_ONLY
        )
        
        pdfRenderer = PdfRenderer(pfd)

        renderPdfPage(pdfContainer, tvPage)

        btnPrev.setOnClickListener {
            if (pdfPageIndex > 0) {
                pdfPageIndex--
                renderPdfPage(pdfContainer, tvPage)
            }
        }

        btnNext.setOnClickListener {
            val count = pdfRenderer?.pageCount ?: 0
            if (pdfPageIndex < count - 1) {
                pdfPageIndex++
                renderPdfPage(pdfContainer, tvPage)
            }
        }
    }

    private fun renderPdfPage(container: LinearLayout, tvPage: TextView) {
        val renderer = pdfRenderer ?: return
        val count = renderer.pageCount

        val page = renderer.openPage(pdfPageIndex)
        
        val bitmap = Bitmap.createBitmap(
            page.width * 2,
            page.height * 2,
            Bitmap.Config.ARGB_8888
        )

        page.render(
            bitmap,
            null,
            null,
            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
        )
        
        page.close()

        container.removeAllViews()
        
        val imageView = ImageView(this)
        imageView.setImageBitmap(bitmap)
        imageView.adjustViewBounds = true
        imageView.scaleType = ImageView.ScaleType.FIT_CENTER
        
        container.addView(imageView)
        
        tvPage.text = "${pdfPageIndex + 1} / $count"
    }

    override fun onDestroy() {
        super.onDestroy()
        
        pdfRenderer?.close()
        pdfRenderer = null
        
        tempFile?.delete()
        tempFile = null
    }
}