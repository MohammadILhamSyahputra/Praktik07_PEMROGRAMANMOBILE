package com.example.praktik07

import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.graphics.Color
import android.view.MenuItem
import android.view.View
import androidx.fragment.app.FragmentTransaction
import com.example.praktik07.databinding.ActivityMainBinding
import com.google.android.material.navigation.NavigationBarView

class MainActivity : AppCompatActivity(), NavigationBarView.OnItemSelectedListener {
    //ViewBinding untuk menghubungkan layout dengan kode Kotlin
    lateinit var binding: ActivityMainBinding
    lateinit var db: SQLiteDatabase
    //deklarasi object fragment
    lateinit var fragProdi: FragmentProdi
    lateinit var fragMhs: FragmentMahasiswa
    lateinit var fragMatKul: FragmentMataKuliah
    lateinit var fragNilai: FragmentNilai
    //untuk melakukan operasi pada fragment
    lateinit var ft: FragmentTransaction

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.bottomNavigationView.setOnItemSelectedListener(this)
        binding.bottomNavigationView.itemIconTintList = null
//inisialisasi masing-masing fragment
        fragProdi = FragmentProdi()
        fragMhs = FragmentMahasiswa()
        fragMatKul = FragmentMataKuliah()
        fragNilai = FragmentNilai()

        //membuka database dengan mode writetable
        db = DBOpenHelper(this).writableDatabase

//        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun getDbObject() : SQLiteDatabase{
        return db
    }

    override fun onNavigationItemSelected(p0: MenuItem): Boolean {
    //supportFragmentManager digunakan untuk melakukan
    //'transaksi' pada fragment
    //yang meliputi menghapus, menambah dan mengganti fragment
    //sedangkan frameLayout digunakan untuk menampilkan fragment
        when (p0.itemId) {
            R.id.itemProdi -> {
                ft = supportFragmentManager.beginTransaction()
                ft.replace(R.id.frameLayout, fragProdi).commit()
                binding.frameLayout.setBackgroundColor(
                    Color.argb(245, 255, 255, 225)
                )
                binding.frameLayout.visibility = View.VISIBLE
            }
            R.id.itemMhs -> {
                ft = supportFragmentManager.beginTransaction()
                ft.replace(R.id.frameLayout, fragMhs).commit()
                binding.frameLayout.setBackgroundColor(
                    Color.argb(245, 225, 255, 255)
                )

                binding.frameLayout.visibility = View.VISIBLE

            }
            R.id.itemMatkul -> {
                ft = supportFragmentManager.beginTransaction()
                ft.replace(R.id.frameLayout, fragMatKul).commit()
                binding.frameLayout.setBackgroundColor(Color.argb(245, 225, 255, 225)) // Warna hijau muda
                binding.frameLayout.visibility = View.VISIBLE
            }
            R.id.itemNilai -> {
                ft = supportFragmentManager.beginTransaction()
                ft.replace(R.id.frameLayout, fragNilai).commit()
                binding.frameLayout.setBackgroundColor(Color.argb(245, 255, 225, 255)) // Warna pink muda
                binding.frameLayout.visibility = View.VISIBLE
            }
//            R.id.itemTes -> {
//                ft = supportFragmentManager.beginTransaction()
//                ft.replace(R.id.frameLayout, fragTes).commit()
//                binding.frameLayout.setBackgroundColor(
//                    Color.argb(255, 245, 245, 215)
//                )
//                binding.frameLayout.visibility = View.VISIBLE
//            }

//            R.id.itemTes -> {
//                ft = supportFragmentManager.beginTransaction()
//                ft.replace(R.id.frameLayout, fragTes).commit()
//                binding.frameLayout.setBackgroundColor(
//                    Color.argb(255, 245, 245, 215)
//                )
//
//                binding.frameLayout.visibility = View.VISIBLE
//
//            }
            R.id.itemAbout -> {
                binding.frameLayout.visibility = View.GONE
            }
        }
        return true
    }
}