package com.example.populationformapplication.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "warga")
data class Warga(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,

    @ColumnInfo(name = "nama")
    val nama: String,

    @ColumnInfo(name = "nik")
    val nik: String,             // numeric, max 16 digit (validasi)

    @ColumnInfo(name = "kabupaten")
    val kabupaten: String,

    @ColumnInfo(name = "kecamatan")
    val kecamatan: String,

    @ColumnInfo(name = "desa")
    val desa: String,

    @ColumnInfo(name = "rt")
    val rt: String,              // numeric, max 16 (validasi)

    @ColumnInfo(name = "rw")
    val rw: String,              // numeric, max 16 (validasi)

    @ColumnInfo(name = "gender")
    val gender: String,          // "Laki-Laki" / "Perempuan"

    @ColumnInfo(name = "status")
    val status: String           // "Belum Menikah" / "Menikah" / "Cerai" .
)