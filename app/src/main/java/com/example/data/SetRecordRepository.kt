package com.example.data

import com.example.model.SetRecord
import kotlinx.coroutines.flow.Flow

class SetRecordRepository(private val dao: SetRecordDao) {

    val allRecords: Flow<List<SetRecord>> = dao.getAllRecords()

    fun getRecordsByDate(date: String): Flow<List<SetRecord>> = dao.getRecordsByDate(date)

    suspend fun insertRecord(record: SetRecord): Long = dao.insertRecord(record)

    suspend fun updateRecord(record: SetRecord) = dao.updateRecord(record)

    suspend fun deleteRecord(record: SetRecord) = dao.deleteRecord(record)

    suspend fun deleteById(id: Long) = dao.deleteRecordById(id)

    suspend fun deleteAll() = dao.deleteAll()
}
