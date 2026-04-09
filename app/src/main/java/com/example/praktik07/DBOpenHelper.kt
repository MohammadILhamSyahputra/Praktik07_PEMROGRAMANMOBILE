package com.example.praktik07
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBOpenHelper(context: Context) :
    SQLiteOpenHelper(context, DB_Name, null, DB_Ver) {
        override fun onCreate(db: SQLiteDatabase?) {
            //query pembuatan tabel mahasiswa
            val tMhs = "create table mhs(" +
                    "nim text primary key, " +
                    "nama text not null, " +
                    "id_prodi int not null)"
            //query pembuatan tabel prodi
            val tProdi = "create table prodi(" +
                    "id_prodi integer primary key autoincrement, " +
                    "nama_prodi text not null)"
            // 1. Tambahkan Tabel Mata Kuliah (matkul)
            val tMatkul = "create table matkul (" +
                    "id_mk text primary key, " + // Kode Mata Kuliah
                    "nama_mk text not null, " +
                    "id_prodi int not null)"

            // 2. Tambahkan Tabel Nilai
            val tNilai = "create table nilai (" +
                    "id_nilai integer primary key autoincrement, " +
                    "nim text not null, " +
                    "id_mk text not null, " +
                    "skor text not null)"
            //insert data awal ke tabel prodi
            val insProdi = "insert into prodi(nama_prodi) " +
                    "values('MI'),('AK'),('TE')"
            //eksekusi query
            db?.execSQL(tMhs)
            db?.execSQL(tProdi)
            db?.execSQL(tMatkul)
            db?.execSQL(tNilai)
            db?.execSQL(insProdi)
        }
        //fungsi berjalan saat versi database diubah
        override fun onUpgrade(
            db: SQLiteDatabase?,
            oldVersion: Int,
            newVersion: Int
        ) {
        //digunakan untuk update struktur tabel
        }
        companion object {
            val DB_Name = "mahasiswa"
            val DB_Ver = 1 // versi database
        }
}