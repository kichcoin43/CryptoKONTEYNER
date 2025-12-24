package com.crypto.container.util

import android.content.Context
import android.webkit.MimeTypeMap
import java.io.File

fun getMimeType(nameOrPath: String): String {
    val name = nameOrPath.substringAfterLast('/')
    val ext = name.substringAfterLast('.', "").lowercase()
    
    val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
    return mimeType ?: "application/octet-stream"
}

fun createTempFile(
    ctx: Context, 
    base: String, 
    ext: String, 
    bytes: ByteArray
): File {
    val file = File(ctx.cacheDir, "$base${System.currentTimeMillis()}$ext")
    file.writeBytes(bytes)
    return file
}