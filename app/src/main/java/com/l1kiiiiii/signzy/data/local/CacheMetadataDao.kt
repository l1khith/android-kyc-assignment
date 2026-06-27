package com.l1kiiiiii.signzy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CacheMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMetadata(metadata: CacheMetadataEntity)

    @Query("SELECT * FROM cache_metadata WHERE cacheKey = :key")
    fun getMetadata(key: String): CacheMetadataEntity?

    @Query("DELETE FROM cache_metadata WHERE cacheKey = :key")
    fun clearMetadata(key: String)
}
