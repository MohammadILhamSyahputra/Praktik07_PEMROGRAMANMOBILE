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
import com.example.praktik07.databinding.ActivityFragmentMataKuliahBinding

class FragmentMataKuliah : Fragment(), View.OnClickListener {
    private var vb: ActivityFragmentMataKuliahBinding? = null
    private val binding get() = vb!!

    lateinit var thisParent: MainActivity
    lateinit var db: SQLiteDatabase
    var idMk: String = "" // Variabel untuk menyimpan ID saat item ListView dipilih

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        thisParent = activity as MainActivity
        db = thisParent.getDbObject()
        vb = ActivityFragmentMataKuliahBinding.inflate(inflater, container, false)

        // Daftarkan Event Click untuk tombol CRUD
        binding.btnInsertMk.setOnClickListener(this)
        binding.btnUpdateMk.setOnClickListener(this)
        binding.btnDeleteMk.setOnClickListener(this)

        // Event saat item di ListView diklik
        binding.lsMatkul.setOnItemClickListener { parent, _, position, _ ->
            val cursor = parent.adapter.getItem(position) as Cursor
            idMk = cursor.getString(cursor.getColumnIndexOrThrow("_id"))

            // Tampilkan data ke EditText agar bisa di-edit
            binding.edIdMk.setText(idMk)
            binding.edNamaMk.setText(cursor.getString(cursor.getColumnIndexOrThrow("nama_mk")))

            val idProdi = cursor.getInt(cursor.getColumnIndexOrThrow("id_prodi"))
            // Panggil fungsi untuk mengubah posisi Spinner
            setSpinnerToId(binding.spProdiMk, idProdi)
        }

        showDataMatkul()
        showDataProdi()
        return binding.root
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnInsertMk -> insertData()
            R.id.btnUpdateMk -> updateData()
            R.id.btnDeleteMk -> deleteData()
        }
    }

    private fun setSpinnerToId(spinner: Spinner, idToFind: Int) {
        val adapter = spinner.adapter as SimpleCursorAdapter
        // Gunakan 'until' tanpa simbol < atau <=
        for (i in 0 until adapter.count) {
            val cursor = adapter.getItem(i) as Cursor
            // Pastikan kurung tutup lengkap dan tambahkan pembanding ==
            if (cursor.getInt(cursor.getColumnIndexOrThrow("_id")) == idToFind) {
                spinner.setSelection(i)
                break
            }
        }
    }

    private fun insertData() {
        val cv = ContentValues()
        cv.put("id_mk", binding.edIdMk.text.toString())
        cv.put("nama_mk", binding.edNamaMk.text.toString())

        // Ambil ID Prodi dari Spinner
        val cursor = binding.spProdiMk.selectedItem as Cursor
        cv.put("id_prodi", cursor.getInt(cursor.getColumnIndexOrThrow("_id")))

        val res = db.insert("matkul", null, cv)
        if (res != -1L) {
            Toast.makeText(context, "Data Berhasil Disimpan", Toast.LENGTH_SHORT).show()
            refreshUI()
        }
    }

    private fun updateData() {
        if (idMk.isEmpty()) return

        val cv = ContentValues()
        cv.put("nama_mk", binding.edNamaMk.text.toString())

        val cursor = binding.spProdiMk.selectedItem as Cursor
        cv.put("id_prodi", cursor.getInt(cursor.getColumnIndexOrThrow("_id")))

        db.update("matkul", cv, "id_mk = ?", arrayOf(idMk))
        Toast.makeText(context, "Data Berhasil Diperbarui", Toast.LENGTH_SHORT).show()
        refreshUI()
    }

    private fun deleteData() {
        if (idMk.isEmpty()) return

        db.delete("matkul", "id_mk = ?", arrayOf(idMk))
        Toast.makeText(context, "Data Berhasil Dihapus", Toast.LENGTH_SHORT).show()
        refreshUI()
    }

    private fun refreshUI() {
        showDataMatkul()
        binding.edIdMk.setText("")
        binding.edNamaMk.setText("")
        idMk = ""
    }

    private fun showDataMatkul() {
        val sql = "SELECT m.id_mk as _id, m.nama_mk, m.id_prodi, p.nama_prodi " +
                "FROM matkul m, prodi p WHERE m.id_prodi = p.id_prodi"
        val c: Cursor = db.rawQuery(sql, null)

        val adapter = SimpleCursorAdapter(
            thisParent,
            R.layout.item_data_matkul,
            c,
            arrayOf("_id", "nama_mk", "nama_prodi"),
            intArrayOf(R.id.txIdMk, R.id.txNamaMk, R.id.txNamaProdiMk),
            CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER
        )
        binding.lsMatkul.adapter = adapter
    }

    private fun showDataProdi() {
        val sql = "SELECT id_prodi as _id, nama_prodi FROM prodi ORDER BY nama_prodi ASC"
        val c: Cursor = db.rawQuery(sql, null)

        val spAdapter = SimpleCursorAdapter(
            thisParent,
            android.R.layout.simple_spinner_item,
            c,
            arrayOf("nama_prodi"),
            intArrayOf(android.R.id.text1),
            CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER
        )
        spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spProdiMk.adapter = spAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        vb = null
    }
}