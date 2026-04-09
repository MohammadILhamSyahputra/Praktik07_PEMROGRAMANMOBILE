package com.example.praktik07

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CursorAdapter
import android.widget.SimpleCursorAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.praktik07.databinding.ActivityFragmentNilaiBinding

class FragmentNilai : Fragment(), View.OnClickListener {
    private var vb: ActivityFragmentNilaiBinding? = null
    private val binding get() = vb!!
    lateinit var thisParent: MainActivity
    lateinit var db: SQLiteDatabase
    var idNilai: String = "" // Untuk menyimpan ID saat item list dipilih

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        thisParent = activity as MainActivity
        db = thisParent.getDbObject()
        vb = ActivityFragmentNilaiBinding.inflate(inflater, container, false)

        // Daftarkan click listener untuk tombol CRUD
        binding.btnInsertNilai.setOnClickListener(this)
        binding.btnUpdateNilai.setOnClickListener(this)
        binding.btnDeleteNilai.setOnClickListener(this)

        // Listener klik pada ListView untuk memilih data yang akan di-update/delete
        binding.lsNilai.setOnItemClickListener { parent, _, position, _ ->
            try {
                val cursor = parent.adapter.getItem(position) as Cursor
                idNilai = cursor.getString(cursor.getColumnIndexOrThrow("_id"))

                val nim = cursor.getString(cursor.getColumnIndexOrThrow("nim"))
                val mkId = cursor.getString(cursor.getColumnIndexOrThrow("id_mk"))
                val skor = cursor.getString(cursor.getColumnIndexOrThrow("skor"))

                binding.edSkor.setText(skor)

                // Set Spinner secara otomatis
                setSpinnerToStringId(binding.spMhsNilai, nim)
                setSpinnerToStringId(binding.spMatkulNilai, mkId)
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal mengambil data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        showSpinnerMhs()
        showSpinnerMatkul()
        showDataNilai()

        return binding.root
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnInsertNilai -> insertData()
            R.id.btnUpdateNilai -> updateData()
            R.id.btnDeleteNilai -> deleteData()
        }
    }

    private fun setSpinnerToStringId(spinner: Spinner, idToFind: String) {
        val adapter = spinner.adapter as SimpleCursorAdapter
        for (i in 0 until adapter.count) {
            val cursor = adapter.getItem(i) as Cursor
            if (cursor.getString(cursor.getColumnIndexOrThrow("_id")) == idToFind) {
                spinner.setSelection(i)
                break
            }
        }
    }

    // Menampilkan daftar Mahasiswa ke Spinner
    private fun showSpinnerMhs() {
        val sql = "SELECT nim as _id, nama FROM mhs ORDER BY nama ASC"
        val c: Cursor = db.rawQuery(sql, null)
        val adapter = SimpleCursorAdapter(
            thisParent, android.R.layout.simple_spinner_item, c,
            arrayOf("nama"), intArrayOf(android.R.id.text1), 0
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spMhsNilai.adapter = adapter
    }

    // Menampilkan daftar Mata Kuliah ke Spinner
    private fun showSpinnerMatkul() {
        val sql = "SELECT id_mk as _id, nama_mk FROM matkul ORDER BY nama_mk ASC"
        val c: Cursor = db.rawQuery(sql, null)
        val adapter = SimpleCursorAdapter(
            thisParent, android.R.layout.simple_spinner_item, c,
            arrayOf("nama_mk"), intArrayOf(android.R.id.text1), 0
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spMatkulNilai.adapter = adapter
    }

    private fun showDataNilai() {
        // Tambahkan n.nim dan n.id_mk di dalam SELECT
        val sql = "SELECT n.id_nilai as _id, n.nim, n.id_mk, m.nama, mk.nama_mk, n.skor " +
                "FROM nilai n JOIN mhs m ON n.nim = m.nim " +
                "JOIN matkul mk ON n.id_mk = mk.id_mk ORDER BY n.id_nilai DESC"
        val c = db.rawQuery(sql, null)

        val adapter = SimpleCursorAdapter(
            thisParent, R.layout.item_data_nilai, c,
            arrayOf("nama", "nama_mk", "skor"),
            intArrayOf(R.id.txNamaMhsNilai, R.id.txMatkulNilai, R.id.txSkor),
            CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER
        )
        binding.lsNilai.adapter = adapter
    }

    private fun insertData() {
        // 1. Ambil data dari Spinner
        val curMhs = binding.spMhsNilai.selectedItem as Cursor
        val nim = curMhs.getString(curMhs.getColumnIndexOrThrow("_id"))

        val curMk = binding.spMatkulNilai.selectedItem as Cursor
        val mkId = curMk.getString(curMk.getColumnIndexOrThrow("_id"))

        // 2. Cek apakah data sudah ada di database
        val checkSql = "SELECT * FROM nilai WHERE nim = ? AND id_mk = ?"
        val cursor = db.rawQuery(checkSql, arrayOf(nim, mkId))

        if (cursor.count > 0) {
            // Jika ditemukan, tampilkan pesan dan hentikan proses insert
            Toast.makeText(context, "Data nilai mahasiswa untuk matkul ini sudah ada! Gunakan Update.", Toast.LENGTH_LONG).show()
            cursor.close()
            return
        }
        cursor.close()

        // 3. Jika belum ada, baru lakukan insert
        val cv = ContentValues()
        cv.put("nim", nim)
        cv.put("id_mk", mkId)
        cv.put("skor", binding.edSkor.text.toString())

        val res = db.insert("nilai", null, cv)
        if (res != -1L) {
            Toast.makeText(context, "Nilai berhasil disimpan", Toast.LENGTH_SHORT).show()
            clearFields()
        }
    }

    private fun updateData() {
        if (idNilai.isEmpty()) {
            Toast.makeText(context, "Pilih data di list terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }
        val cv = ContentValues()
        val curMhs = binding.spMhsNilai.selectedItem as Cursor
        cv.put("nim", curMhs.getString(curMhs.getColumnIndexOrThrow("_id")))

        val curMk = binding.spMatkulNilai.selectedItem as Cursor
        cv.put("id_mk", curMk.getString(curMk.getColumnIndexOrThrow("_id")))

        cv.put("skor", binding.edSkor.text.toString())

        db.update("nilai", cv, "id_nilai = ?", arrayOf(idNilai))
        Toast.makeText(context, "Nilai berhasil diperbarui", Toast.LENGTH_SHORT).show()
        clearFields()
    }

    private fun deleteData() {
        if (idNilai.isEmpty()) {
            Toast.makeText(context, "Pilih data di list terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }
        db.delete("nilai", "id_nilai = ?", arrayOf(idNilai))
        Toast.makeText(context, "Nilai berhasil dihapus", Toast.LENGTH_SHORT).show()
        clearFields()
    }

    private fun clearFields() {
        binding.edSkor.setText("")
        idNilai = ""
        showDataNilai()
        // Contoh pengaturan tombol
        binding.btnInsertNilai.isEnabled = true
        binding.btnUpdateNilai.isEnabled = false
        binding.btnDeleteNilai.isEnabled = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        vb = null
    }
}