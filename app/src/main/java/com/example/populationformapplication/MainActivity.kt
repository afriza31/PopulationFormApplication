package com.example.populationformapplication

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.example.populationformapplication.core.AppExecutor
import com.example.populationformapplication.data.AppDatabase
import com.example.populationformapplication.data.Warga
import com.example.populationformapplication.data.WargaDao
import com.example.populationformapplication.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private lateinit var dao: WargaDao
    private val executors = AppExecutor()

    private val statusItems = arrayOf("Belum Menikah", "Menikah", "Cerai")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ViewBinding
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        dao = AppDatabase.get(this).wargaDao()

        // Spinner
        b.spStatus.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_dropdown_item, statusItems)

        // Observasi data -> tampil di bawah tombol
        dao.getAll().observe(this, Observer { list ->
            if (list.isNullOrEmpty()) {
                b.tvList.text = "Belum ada data warga yang tersimpan."
            } else {
                val s = buildString {
                    list.forEachIndexed { idx, w ->
                        append("${idx + 1}. ${w.nama} (${w.gender}) - ${w.status}\n")
                        append("NIK: ${w.nik}\n")
                        append("Alamat: RT ${w.rt}/RW ${w.rw}, ${w.desa}, ${w.kecamatan}, ${w.kabupaten}\n\n")
                    }
                }
                b.tvList.text = s.trim()
            }
        })

        // Simpan
        b.btnSimpan.setOnClickListener { onSimpan() }

        // Reset
// di onCreate()
        b.btnReset.setOnClickListener {
            executors.diskIO.execute {
                val total = dao.getCount()
                if (total == 0) {
                    // Tidak ada data → tampilkan toast info
                    executors.mainThread.execute {
                        Toast.makeText(
                            this@MainActivity,
                            "Belum ada data yang tersimpan.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    // Ada data → hapus + reset autoincrement
                    dao.deleteAll()
                    dao.resetSequence()
                    executors.mainThread.execute {
                        Toast.makeText(
                            this@MainActivity,
                            "Semua data berhasil dihapus!",
                            Toast.LENGTH_SHORT
                        ).show()
                        clearFields()
                    }
                }
            }
        }
    }

    private fun onSimpan() = with(b) {
        val nama = etNama.text.toString().trim() // trim untuk menghapus spasi di awal dan akhir inputan
        val nik  = etNik.text.toString().trim()
        val kab  = etKabupaten.text.toString().trim()
        val kec  = etKecamatan.text.toString().trim()
        val desa = etDesa.text.toString().trim()
        val rt   = etRt.text.toString().trim()
        val rw   = etRw.text.toString().trim()

        // Gender
        var gender = ""
        if (rbLaki.isChecked) {
            gender = "Laki-Laki"
        } else if (rbPerempuan.isChecked) {
            gender = "Perempuan"
        }

        // Status, default "Belum Menikah"
        val status = spStatus.selectedItem?.toString() ?: "Belum Menikah"

        // === 1) SEMUA KOSONG? ===
        if (nama.isEmpty()
            && nik.isEmpty()
            && kab.isEmpty()
            && kec.isEmpty()
            && desa.isEmpty()
            && rt.isEmpty()
            && rw.isEmpty()
            && !rbLaki.isChecked && !rbPerempuan.isChecked
        ) {
            Toast.makeText(this@MainActivity, "Lengkapi semua data terlebih dahulu.", Toast.LENGTH_SHORT).show()
            return@with
        }

        // === 2) SATU-PER-SATU (toast spesifik untuk kolom yang kosong) ===
        else if (nama.isEmpty()) {
            Toast.makeText(this@MainActivity, "Nama tidak boleh kosong.", Toast.LENGTH_SHORT).show()
            etNama.requestFocus(); return@with
        } else if (nik.isEmpty()) {
            Toast.makeText(this@MainActivity, "NIK tidak boleh kosong.", Toast.LENGTH_SHORT).show()
            etNik.requestFocus(); return@with
        } else if (kab.isEmpty()) {
            Toast.makeText(this@MainActivity, "Kabupaten tidak boleh kosong.", Toast.LENGTH_SHORT).show()
            etKabupaten.requestFocus(); return@with
        } else if (kec.isEmpty()) {
            Toast.makeText(this@MainActivity, "Kecamatan tidak boleh kosong.", Toast.LENGTH_SHORT).show()
            etKecamatan.requestFocus(); return@with
        } else if (desa.isEmpty()) {
            Toast.makeText(this@MainActivity, "Desa tidak boleh kosong.", Toast.LENGTH_SHORT).show()
            etDesa.requestFocus(); return@with
        } else if (rt.isEmpty()) {
            Toast.makeText(this@MainActivity, "RT tidak boleh kosong.", Toast.LENGTH_SHORT).show()
            etRt.requestFocus(); return@with
        } else if (rw.isEmpty()) {
            Toast.makeText(this@MainActivity, "RW tidak boleh kosong.", Toast.LENGTH_SHORT).show()
            etRw.requestFocus(); return@with
        } else if (!rbLaki.isChecked && !rbPerempuan.isChecked) {
            Toast.makeText(this@MainActivity, "Pilih jenis kelamin terlebih dahulu.", Toast.LENGTH_SHORT).show()
            return@with
        }

        // === 3) VALIDASI NUMERIK (jalan hanya jika semua terisi dan sesuai) ===
        // NIK harus angka dan tidak lebih dari 16 digit
        if (!nik.all { it.isDigit() } || nik.length > 16) {
            Toast.makeText(this@MainActivity, "NIK harus angka (maks 16 digit).", Toast.LENGTH_SHORT).show()
            etNik.requestFocus(); return@with
        }
        // NIK harus 16 digit
        if (nik.length < 16) {
            Toast.makeText(this@MainActivity, "NIK harus 16 digit (masih kurang).", Toast.LENGTH_SHORT).show()
            etNik.requestFocus(); return@with
        }
        // RT harus angka dan tidak lebih dari 16 digit (disamain aja hehe)
        if (!rt.all { it.isDigit() } || rt.length > 16) {
            Toast.makeText(this@MainActivity, "RT harus angka (maks 16 digit).", Toast.LENGTH_SHORT).show()
            etRt.requestFocus(); return@with
        }
        // RW harus angka dan tidak lebih dari 16 digit (disamain aja hehe)
        if (!rw.all { it.isDigit() } || rw.length > 16) {
            Toast.makeText(this@MainActivity, "RW harus angka (maks 16 digit).", Toast.LENGTH_SHORT).show()
            etRw.requestFocus(); return@with
        }

        // === 4) INSERT KE ROOM (off main thread) ===
        val warga = Warga(
            nama = nama,
            nik = nik,
            kabupaten = kab,
            kecamatan = kec,
            desa = desa,
            rt = rt,
            rw = rw,
            gender = gender,
            status = status
        )

        executors.diskIO.execute {
            dao.insert(warga)
            executors.mainThread.execute {
                Toast.makeText(this@MainActivity, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                clearFields()
            }
        }
    }


   // mengosongkan field
    private fun clearFields() = with(b) {
        etNama.text?.clear()
        etNik.text?.clear()
        etKabupaten.text?.clear()
        etKecamatan.text?.clear()
        etDesa.text?.clear()
        etRt.text?.clear()
        etRw.text?.clear()
        rgGender.clearCheck()
        spStatus.setSelection(0)
        etNama.requestFocus()
    }
}
