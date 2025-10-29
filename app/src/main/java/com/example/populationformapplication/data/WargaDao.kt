package com.example.populationformapplication.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.populationformapplication.data.Warga

@Dao
interface WargaDao {
    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
    fun insert(warga: Warga)

    @Query("SELECT * FROM warga ORDER BY id ASC")
    fun getAll(): LiveData<List<Warga>>

    // untuk mengecek jumlah data warga, apakah data kosong atau tidak
    @Query("SELECT COUNT(*) FROM warga")
    fun getCount(): Int

    @Query("DELETE FROM warga")
    fun deleteAll()

    // reset autoincrement agar id mulai lagi dari 1 setelah reset
    // dengan menghapus baris sequence milik tabel warga dari sqlite_sequence, dan mengulang id dari 1
    @Query("DELETE FROM sqlite_sequence WHERE name='warga'")
    fun resetSequence()
}