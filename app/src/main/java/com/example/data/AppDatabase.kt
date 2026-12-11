package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.KreditorDao
import com.example.data.dao.MotorDao
import com.example.data.dao.PengajuanDao
import com.example.data.dao.PetugasDao
import com.example.data.dao.TransaksiDao
import com.example.data.entity.KreditorEntity
import com.example.data.entity.MotorEntity
import com.example.data.entity.PengajuanKreditEntity
import com.example.data.entity.PetugasEntity
import com.example.data.entity.TransaksiKeuanganEntity

@Database(
  entities = [
    PetugasEntity::class,
    MotorEntity::class,
    KreditorEntity::class,
    PengajuanKreditEntity::class,
    TransaksiKeuanganEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun petugasDao(): PetugasDao
  abstract fun motorDao(): MotorDao
  abstract fun kreditorDao(): KreditorDao
  abstract fun pengajuanDao(): PengajuanDao
  abstract fun transaksiDao(): TransaksiDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "kredit_motor_db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
