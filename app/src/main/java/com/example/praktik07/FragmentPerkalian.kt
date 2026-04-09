package com.example.praktik07

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.praktik07.databinding.ActivityFragmentPerkalianBinding

class FragmentPerkalian : Fragment() {
    // Menyimpan referensi ke MainActivity [cite: 586]
    lateinit var thisParent: MainActivity
    // ViewBinding untuk Fragment [cite: 587]
    private var vb: ActivityFragmentPerkalianBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inisialisasi Parent [cite: 590]
        thisParent = activity as MainActivity
        // Inflate layout menggunakan ViewBinding [cite: 591]
        vb = ActivityFragmentPerkalianBinding.inflate(inflater, container, false)

        // Logika Klik Tombol Hitung
        vb!!.btnHitung.setOnClickListener {
            val input1 = vb!!.etAngka1.text.toString()
            val input2 = vb!!.etAngka2.text.toString()

            if (input1.isNotEmpty() && input2.isNotEmpty()) {
                val hasil = input1.toDouble() * input2.toDouble()
                vb!!.tvHasil.text = "Hasil: $hasil"
            } else {
                Toast.makeText(context, "Harap isi kedua kolom angka!", Toast.LENGTH_SHORT).show()
            }
        }

        return vb!!.root
    }
}