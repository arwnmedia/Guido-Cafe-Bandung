package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GuidoDao {
    @Query("SELECT * FROM menu_items ORDER BY sortIndex ASC, name ASC")
    fun observeMenuItems(): Flow<List<MenuItemEntity>>

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun menuItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItems(items: List<MenuItemEntity>)

    @Query("DELETE FROM menu_items WHERE id = :id")
    suspend fun deleteMenuItemById(id: String)

    @Query("DELETE FROM menu_items")
    suspend fun clearMenuItems()

    @Query("SELECT * FROM day_entries")
    fun observeDayEntries(): Flow<List<DayEntryEntity>>

    @Query("SELECT * FROM day_entries WHERE date = :date LIMIT 1")
    suspend fun getDayEntry(date: String): DayEntryEntity?

    @Query("SELECT * FROM day_entries")
    suspend fun getAllDayEntries(): List<DayEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDayEntry(entry: DayEntryEntity)

    @Query("SELECT * FROM bons")
    fun observeBons(): Flow<List<BonEntity>>

    @Query("SELECT * FROM bons WHERE id = :id LIMIT 1")
    suspend fun getBonById(id: String): BonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBon(bon: BonEntity)

    @Query("DELETE FROM bons WHERE id = :id")
    suspend fun deleteBonById(id: String)
}
