package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.SetRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface SetRecordDao {

    @Query("SELECT * FROM set_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<SetRecord>>

    @Query("SELECT * FROM set_records WHERE date = :date ORDER BY timeSession ASC")
    fun getRecordsByDate(date: String): Flow<List<SetRecord>>

    @Query("SELECT * FROM set_records WHERE twodResult = :twod ORDER BY timestamp DESC")
    fun getRecordsBy2D(twod: String): Flow<List<SetRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: SetRecord): Long

    @Update
    suspend fun updateRecord(record: SetRecord)

    @Delete
    suspend fun deleteRecord(record: SetRecord)

    @Query("DELETE FROM set_records WHERE id = :id")
    suspend fun deleteRecordById(id: Long)

    @Query("DELETE FROM set_records")
    suspend fun deleteAll()
}
