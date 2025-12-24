package com.crypto.container.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.crypto.container.R
import com.crypto.container.files.EncryptedFiles
import com.crypto.container.security.SecureFlags

class FileManagerActivity : AppCompatActivity() {

    private lateinit var files: EncryptedFiles
    private lateinit var rv: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var etFolder: EditText
    private var currentFolder: String = ""
    
    private val adapter = FileListAdapter(
        onClick = { name ->
            val path = if (currentFolder.isNotEmpty()) {
                "$currentFolder/$name"
            } else {
                name
            }
            openFile(path)
        },
        onFolderClick = { folder ->
            currentFolder = if (currentFolder.isNotEmpty()) {
                "$currentFolder/${folder.removeSuffix("/")}"
            } else {
                folder.removeSuffix("/")
            }
            refresh()
        },
        onLongClick = { name ->
            val path = if (currentFolder.isNotEmpty()) {
                "$currentFolder/$name"
            } else {
                name
            }
            deleteFile(path)
        }
    )

    private val picker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) importUri(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_file_manager)

        files = EncryptedFiles(this)

        rv = findViewById(R.id.rvFiles)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        etSearch = findViewById(R.id.etSearch)
        etFolder = findViewById(R.id.etFolder)

        findViewById<Button>(R.id.btnImport).setOnClickListener {
            picker.launch(arrayOf("*/*"))
        }

        findViewById<Button>(R.id.btnCreateFolder).setOnClickListener {
            createFolder()
        }

        findViewById<Button>(R.id.btnBack)?.setOnClickListener {
            if (currentFolder.isNotEmpty()) {
                currentFolder = currentFolder.substringBeforeLast("/", "")
                refresh()
            }
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filter(s?.toString().orEmpty())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        refresh()
    }

    private fun createFolder() {
        val name = etFolder.text?.toString()?.trim().orEmpty()
        
        if (name.isBlank()) {
            Toast.makeText(this, "Введите имя папки", Toast.LENGTH_SHORT).show()
            return
        }

        val full = if (currentFolder.isNotEmpty()) {
            "$currentFolder/$name"
        } else {
            name
        }

        if (files.createFolder(full)) {
            Toast.makeText(this, "Папка создана: $full", Toast.LENGTH_SHORT).show()
            etFolder.setText("")
            refresh()
        } else {
            Toast.makeText(this, "Ошибка создания папки", Toast.LENGTH_SHORT).show()
        }
    }

    private fun importUri(uri: Uri) {
        try {
            val name = getFileName(uri)
            val bytes = contentResolver.openInputStream(uri)?.use { 
                it.readBytes() 
            } ?: ByteArray(0)

            if (bytes.isEmpty()) {
                Toast.makeText(this, "Не удалось прочитать файл", 
                    Toast.LENGTH_SHORT).show()
                return
            }

            val path = if (currentFolder.isNotEmpty()) {
                "$currentFolder/$name"
            } else {
                name
            }

            files.save(path, bytes)
            Toast.makeText(this, "Файл импортирован: $path", 
                Toast.LENGTH_SHORT).show()
            refresh()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка импорта: ${e.message}", 
                Toast.LENGTH_LONG).show()
        }
    }

    private fun openFile(path: String) {
        val intent = Intent(this, ViewerActivity::class.java)
        intent.putExtra("path", path)
        startActivity(intent)
    }

    private fun deleteFile(path: String) {
        if (files.delete(path)) {
            Toast.makeText(this, "Удалено: $path", Toast.LENGTH_SHORT).show()
            refresh()
        } else {
            Toast.makeText(this, "Ошибка удаления", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refresh() {
        val list = files.list(currentFolder)
        adapter.submit(list)
        filter(etSearch.text?.toString().orEmpty())
    }

    private fun filter(query: String) {
        if (query.isBlank()) {
            refresh()
            return
        }

        val filtered = files.list(currentFolder)
            .filter { it.contains(query, ignoreCase = true) }
        adapter.submit(filtered)
    }

    private fun getFileName(uri: Uri): String {
        var name = "file_${System.currentTimeMillis()}.bin"
        
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && idx >= 0) {
                name = cursor.getString(idx)
            }
        }
        
        return name
    }
}