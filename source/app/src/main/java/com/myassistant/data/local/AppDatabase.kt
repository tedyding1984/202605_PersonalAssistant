package com.myassistant.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.myassistant.data.local.dao.CompanyDao
import com.myassistant.data.local.dao.ContactDao
import com.myassistant.data.local.dao.ProjectDao
import com.myassistant.data.local.dao.TodoDao
import com.myassistant.data.local.entity.CompanyEntity
import com.myassistant.data.local.entity.ContactEntity
import com.myassistant.data.local.entity.ProjectEntity
import com.myassistant.data.local.entity.TodoEntity

@Database(
    entities = [
        CompanyEntity::class,
        ContactEntity::class,
        TodoEntity::class,
        ProjectEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun companyDao(): CompanyDao
    abstract fun contactDao(): ContactDao
    abstract fun todoDao(): TodoDao
    abstract fun projectDao(): ProjectDao
}
