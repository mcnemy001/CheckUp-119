package com.azysmn.checkup119.ui.hasil

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.azysmn.checkup119.data.model.Booking
import com.azysmn.checkup119.databinding.ActivityHasilBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

@AndroidEntryPoint
class HasilActivity : AppCompatActivity(), OnHasilActionListener {

    private lateinit var binding: ActivityHasilBinding
    private val viewModel: HasilViewModel by viewModels()
    private lateinit var hasilAdapter: HasilAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHasilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeViewModel()

        window.statusBarColor = Color.parseColor("#FFFFFF")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        binding.btnBack.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        hasilAdapter = HasilAdapter(this)
        binding.rvHasilList.apply {
            adapter = hasilAdapter
            layoutManager = LinearLayoutManager(this@HasilActivity)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.hasilList.collect { list ->
                if (list.isEmpty()) {
                    binding.rvHasilList.visibility = View.GONE
                    binding.layoutEmptyState.visibility = View.VISIBLE
                } else {
                    binding.rvHasilList.visibility = View.VISIBLE
                    binding.layoutEmptyState.visibility = View.GONE
                    hasilAdapter.submitList(list)
                }
            }
        }
    }

    override fun onLihatHasilClicked(booking: Booking) {
        // Logika untuk membuka file PDF dari folder res/raw
        val pdfName = booking.hasilUrl?.removeSuffix(".pdf") ?: return
        val resourceId = resources.getIdentifier(pdfName, "raw", packageName)

        if(resourceId == 0) {
            Toast.makeText(this, "File PDF tidak ditemukan.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // Salin file dari raw ke cache agar bisa di-share
            val inputStream = resources.openRawResource(resourceId)
            val file = File(cacheDir, "${booking.hasilUrl}")
            val outputStream = FileOutputStream(file)
            inputStream.copyTo(outputStream)
            outputStream.close()
            inputStream.close()

            val uri = FileProvider.getUriForFile(this, "$packageName.provider", file)

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Tidak ada aplikasi PDF viewer terpasang.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal membuka file: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}