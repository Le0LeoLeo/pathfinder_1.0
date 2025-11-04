package com.example.unidb.debug

import android.content.Context
import android.util.Log
import com.example.unidb.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DatabaseTest {
    fun testDatabase(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = AppDatabase.getInstance(context)
                val count = database.universityDao().count()
                Log.d("DatabaseTest", "數據庫中的大學數量: $count")
                
                if (count > 0) {
                    val universities = database.universityDao().getAll()
                    universities.collect { list ->
                        Log.d("DatabaseTest", "前5所大學: ${list.take(5).map { it.name }}")
                    }
                } else {
                    Log.w("DatabaseTest", "數據庫為空！")
                }
            } catch (e: Exception) {
                Log.e("DatabaseTest", "數據庫測試失敗", e)
            }
        }
    }
}
