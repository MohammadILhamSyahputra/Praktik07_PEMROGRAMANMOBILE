package com.example.praktik07
import android.app.AlertDialog
import android.content.DialogInterface
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.example.praktik07.databinding.ActivityFragmentMahasiswaBinding

class FragmentMahasiswa : Fragment(), View.OnClickListener,
    AdapterView.OnItemSelectedListener {
    private var vb: ActivityFragmentMahasiswaBinding? = null
    private val binding get() = vb!!
    lateinit var thisParent: MainActivity
    lateinit var lsAdapter: ListAdapter
    lateinit var spAdapter: SimpleCursorAdapter
    lateinit var dialog: AlertDialog.Builder
    var namaMhs: String = ""
    var namaProdi: String = ""
    var selectedNim: String = ""
    //objek database SQLite
    lateinit var db: SQLiteDatabase
    override fun onCreateView(inflater: LayoutInflater,container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        thisParent = activity as MainActivity
        vb = ActivityFragmentMahasiswaBinding.inflate(inflater,
            container, false)
//ambil objek database dari MainActivity
        db = thisParent.getDbObject()
        dialog = AlertDialog.Builder(thisParent)
//event klik button dan spinner
        binding.btnDeleteMhs.setOnClickListener(this)
        binding.btnInsertMhs.setOnClickListener(this)
        binding.btnUpdateMhs.setOnClickListener(this)
        binding.btnCari.setOnClickListener(this)
        binding.spinner.onItemSelectedListener = this
        binding.lsMhs.setOnItemClickListener { parent, _, position, _ ->
            val cursor = parent.adapter.getItem(position) as Cursor
            selectedNim = cursor.getString(cursor.getColumnIndexOrThrow("_id"))
            val nama = cursor.getString(cursor.getColumnIndexOrThrow("nama"))
            val prodi = cursor.getString(cursor.getColumnIndexOrThrow("nama_prodi"))

            binding.edNimMhs.setText(selectedNim)
            binding.edNamaMhs.setText(nama)

            // Set Spinner otomatis sesuai nama prodi
            setSpinnerToProdi(binding.spinner, prodi)
        }
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        showDataMhs("")
        showDataProdi()
    }
    private fun setSpinnerToProdi(spinner: Spinner, prodiName: String) {
        val adapter = spinner.adapter as SimpleCursorAdapter
        for (i in 0 until adapter.count) {
            val cursor = adapter.getItem(i) as Cursor
            if (cursor.getString(cursor.getColumnIndexOrThrow("_id")) == prodiName) {
                spinner.setSelection(i)
                break
            }
        }
    }
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnDeleteMhs -> {
                if (selectedNim != "") {
                    dialog.setTitle("Konfirmasi")
                        .setMessage("Yakin ingin menghapus mahasiswa ini?")
                        .setPositiveButton("Ya") { _, _ -> deleteDataMhs(selectedNim) }
                        .setNegativeButton("Tidak", null)
                        .show()
                }
            }
            R.id.btnUpdateMhs -> {
                if (selectedNim != "") {
                    dialog.setTitle("Konfirmasi")
                        .setMessage("Apakah data sudah benar?")
                        .setPositiveButton("Ya") { _, _ ->
                            // Ambil id_prodi terbaru dari spinner
                            val sql = "select id_prodi from prodi where nama_prodi='$namaProdi'"
                            val c = db.rawQuery(sql, null)
                            if (c.moveToFirst()) {
                                updateDataMhs(
                                    selectedNim,
                                    binding.edNamaMhs.text.toString(),
                                    c.getInt(c.getColumnIndexOrThrow("id_prodi"))
                                )
                            }
                        }
                        .setNegativeButton("Tidak", null)
                        .show()
                }
            }
            R.id.btnInsertMhs -> {
//konfirmasi insert

                dialog.setTitle("Konfirmasi")

                    .setIcon(android.R.drawable.ic_dialog_info)
                    .setMessage("Apakah data yang akan dimasukkan " +

                            "sudah benar?")
                    .setPositiveButton("Ya", btnInsertDialog)
                    .setNegativeButton("Tidak", null)
                dialog.show()
            }
            R.id.btnCari -> {
//menampilkan data sesuai keyword pencarian
                showDataMhs(binding.edNamaMhs.text.toString())
            }
        }
    }
    override fun onNothingSelected(parent: AdapterView<*>?) {
        binding.spinner.setSelection(0, true)
    }
    override fun onItemSelected(parent: AdapterView<*>?, view: View?,
                                position: Int,id: Long) {
        val c = spAdapter.getItem(position) as Cursor
//ambil nama prodi
        namaProdi = c.getString(c.getColumnIndexOrThrow("_id"))
    }
    //menampilkan data mahasiswa ke ListView
    fun showDataMhs(namaMhs: String) {
//query dengan filter jika ada pencarian
        val sql = if (namaMhs.trim() != "") {
            "select m.nim as _id, m.nama, p.nama_prodi " +
                    "from mhs m, prodi p " +

                    "where m.id_prodi=p.id_prodi and m.nama like '%$namaMhs%'"

        } else {
//query semua data
            "select m.nim as _id, m.nama, p.nama_prodi " +
                    "from mhs m, prodi p " +

                    "where m.id_prodi=p.id_prodi order by m.nama asc"

        }
        val c: Cursor = db.rawQuery(sql, null)
//menghubungkan data ke ListView menggunakan adapter
        lsAdapter = SimpleCursorAdapter(
            thisParent, R.layout.item_data_mhs, c,
            arrayOf("_id", "nama", "nama_prodi"),
            intArrayOf(R.id.txNimMhs, R.id.txNamaMhs, R.id.txNamaPS),
            CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER
        )
        binding.lsMhs.adapter = lsAdapter
    }
    //menampilkan prodi ke Spinner
    fun showDataProdi() {
        val c: Cursor = db.rawQuery(
            "select nama_prodi as _id from prodi order by nama_prodi asc",
            null
        )
        spAdapter = SimpleCursorAdapter(
            thisParent, android.R.layout.simple_spinner_item, c,
            arrayOf("_id"),
            intArrayOf(android.R.id.text1),
            CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER
        )
//menampilkan dropdown spinner
        spAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        binding.spinner.adapter = spAdapter
        binding.spinner.setSelection(0)
    }
    fun insertDataMhs(nim: String, namaMhs: String, id_prodi: Int) {
        val sql = "insert into mhs(nim, nama, id_prodi) values (?,?,?)"
//menjalankan query dengan parameter
        db.execSQL(sql, arrayOf(nim, namaMhs, id_prodi))
        showDataMhs("")
    }
    fun updateDataMhs(nim: String, nama: String, idProdi: Int) {
        val sql = "update mhs set nama=?, id_prodi=? where nim=?"
        db.execSQL(sql, arrayOf(nama, idProdi, nim))
        Toast.makeText(thisParent, "Data berhasil diupdate", Toast.LENGTH_SHORT).show()
        clearFields()
        showDataMhs("")
    }

    fun deleteDataMhs(nim: String) {
        val sql = "delete from mhs where nim=?"
        db.execSQL(sql, arrayOf(nim))
        Toast.makeText(thisParent, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
        clearFields()
        showDataMhs("")
    }
    private fun clearFields() {
        binding.edNimMhs.setText("")
        binding.edNamaMhs.setText("")
        selectedNim = ""
    }
    //event saat tombol "ya" di dialog insert ditekan
    val btnInsertDialog = DialogInterface.OnClickListener { _, _ ->
        val sql = "select id_prodi from prodi where nama_prodi='$namaProdi'"
        val c: Cursor = db.rawQuery(sql, null)
        if (c.count > 0) {
            c.moveToFirst()
            insertDataMhs(
                binding.edNimMhs.text.toString(),
                binding.edNamaMhs.text.toString(),
                c.getInt(c.getColumnIndexOrThrow("id_prodi"))
            )
            binding.edNimMhs.setText("")
            binding.edNamaMhs.setText("")
        }
    }
    //membersihkan binding saat view dihentikan
    override fun onDestroyView() {
        super.onDestroyView()
        vb = null
    }
}