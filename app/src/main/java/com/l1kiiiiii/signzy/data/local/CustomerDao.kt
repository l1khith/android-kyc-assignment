package com.l1kiiiiii.signzy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCustomers(customers: List<CustomerEntity>)

    @Query("SELECT * FROM customers")
    fun getAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id")
    fun getCustomerById(id: Int): Flow<CustomerEntity?>

    @Query("UPDATE customers SET kycStatus = :status, selfiePath = :selfiePath WHERE id = :id")
    fun updateKycStatus(id: Int, status: String, selfiePath: String?)

    @Query("DELETE FROM customers")
    fun clearAll()
}
