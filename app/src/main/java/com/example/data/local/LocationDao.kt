package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Query("SELECT * FROM saved_locations ORDER BY isCurrentGps DESC, id ASC")
    fun getAllLocations(): Flow<List<LocationEntity>>

    @Query("SELECT * FROM saved_locations WHERE isSelected = 1 LIMIT 1")
    fun getSelectedLocationFlow(): Flow<LocationEntity?>

    @Query("SELECT * FROM saved_locations WHERE isSelected = 1 LIMIT 1")
    suspend fun getSelectedLocation(): LocationEntity?

    @Query("SELECT * FROM saved_locations WHERE id = :id LIMIT 1")
    suspend fun getLocationById(id: Long): LocationEntity?

    @Query("SELECT * FROM saved_locations WHERE latitude = :lat AND longitude = :lon LIMIT 1")
    suspend fun findByCoordinates(lat: Double, lon: Double): LocationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: LocationEntity): Long

    @Update
    suspend fun updateLocation(location: LocationEntity)

    @Query("UPDATE saved_locations SET isSelected = 0")
    suspend fun clearSelection()

    @Query("UPDATE saved_locations SET isSelected = 1 WHERE id = :id")
    suspend fun setSelected(id: Long)

    @Delete
    suspend fun deleteLocation(location: LocationEntity)

    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM saved_locations")
    suspend fun getCount(): Int
}
