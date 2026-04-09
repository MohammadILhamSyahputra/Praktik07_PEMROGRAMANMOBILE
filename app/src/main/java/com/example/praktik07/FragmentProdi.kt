package com.example.praktik07

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.praktik07.databinding.ActivityFragmentProdiBinding
import android.app.AlertDialog
import android.content.ContentValues
import android.content.DialogInterface
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.widget.*

class FragmentProdi : Fragment(), View.OnClickListener {
    //ViewBnding nullable
    private var vb: ActivityFragmentProdiBinding? = null
    private val binding get() = vb!!
    lateinit var thisParent: MainActivity
    lateinit var lsadapter: ListAdapter
    lateinit var dialog: AlertDialog.Builder
    var idProdi: String = ""

    //objek database SQLite
    lateinit var db: SQLiteDatabase
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        thisParent = activity as MainActivity
        vb = ActivityFragmentProdiBinding.inflate(
            inflater,
            container, false
        )
//ambil objek database dari MainActivity
        db = thisParent.getDbObject()
        dialog = AlertDialog.Builder(thisParent)
//event klik button dan listview
        binding.btnUpdate.setOnClickListener(this)
        binding.btnInsert.setOnClickListener(this)
        binding.btnDelete.setOnClickListener(this)
        binding.lsProdi.setOnItemClickListener(itemClick)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        showDataProdi()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnInsert -> {
//konfirmasi insert
                dialog.setTitle("Konfirmasi")
                    .setMessage("Data yang akan dimasukkan sudah benar?")

                    .setIcon(android.R.drawable.ic_dialog_info)
                    .setPositiveButton("Ya", btnInsertDialog)
                    .setNegativeButton("Tidak", null)
                dialog.show()
            }

            R.id.btnDelete -> {
//konfirmasi delete
                dialog.setTitle("Konfirmasi")
                    .setMessage("Yakin akan menghapus data ini?")
                    .setIcon(android.R.drawable.ic_dialog_info)
                    .setPositiveButton("Ya", btnDeleteDialog)
                    .setNegativeButton("Tidak", null)
                dialog.show()
            }

            R.id.btnUpdate -> {
//konfirmasi update
                dialog.setTitle("Konfirmasi")
                    .setMessage("Data yang akan diubah sudah benar?")
                    .setIcon(android.R.drawable.ic_dialog_info)
                    .setPositiveButton("Ya", btnUpdateDialog)
                    .setNegativeButton("Tidak", null)
                dialog.show()
            }
        }
    }

    //menampilka data prodi ke ListView
    fun showDataProdi() {
        val cursor: Cursor = db.query(
            "prodi", arrayOf("nama_prodi", "id_prodi as _id"),
            null, null, null, null, "nama_prodi asc"
        )
//menghubungkan data ke ListView menggunakan adapter
        lsadapter = SimpleCursorAdapter(
            thisParent, R.layout.item_data_prodi, cursor,
            arrayOf("_id", "nama_prodi"),
            intArrayOf(R.id.txIdProdi, R.id.txNamaProdi),
            CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER
        )
        binding.lsProdi.adapter = lsadapter
    }

    //event saat item ListView dipilih
    val itemClick = AdapterView.OnItemClickListener { parent, _, position, _ ->
        val c: Cursor = parent.adapter.getItem(position) as Cursor
        idProdi = c.getString(c.getColumnIndexOrThrow("_id"))
        binding.edNamaProdi.setText(
            c.getString(c.getColumnIndexOrThrow("nama_prodi"))
        )
    }

    fun insertDataProdi(namaProdi: String) {
        val cv = ContentValues()
        cv.put("nama_prodi", namaProdi)
        db.insert("prodi", null, cv)
        showDataProdi()
    }

    fun updateDataProdi(namaProdi: String, idProdi: String) {
        val cv = ContentValues()
        cv.put("nama_prodi", namaProdi)
        db.update("prodi", cv, "id_prodi = $idProdi", null)
        showDataProdi()
    }

    fun deleteDataProdi(idProdi: String) {
        db.delete("prodi", "id_prodi = $idProdi", null)
        showDataProdi()
    }

    //event saat tombol "ya" di dialog insert ditekan
    val btnInsertDialog = DialogInterface.OnClickListener { _, _ ->
        insertDataProdi(binding.edNamaProdi.text.toString())
        binding.edNamaProdi.setText("")
    }

    //even saat tombol "ya" di dialog update ditekan
    val btnUpdateDialog = DialogInterface.OnClickListener { _, _ ->
        updateDataProdi(binding.edNamaProdi.text.toString(), idProdi)
        binding.edNamaProdi.setText("")
    }

    //even saat tombol "ya" di dialog delete ditekan
    val btnDeleteDialog = DialogInterface.OnClickListener { _, _ ->
        deleteDataProdi(idProdi)
        binding.edNamaProdi.setText("")
    }

    //membersihkan binding saat view dihentikan
    override fun onDestroyView() {
        super.onDestroyView()
        vb = null
    }
}
