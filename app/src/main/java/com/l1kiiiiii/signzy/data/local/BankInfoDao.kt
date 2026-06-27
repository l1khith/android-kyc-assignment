package com.l1kiiiiii.signzy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BankInfoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBankInfo(bankInfo: BankInfoEntity)

    @Query("SELECT * FROM bank_info WHERE ifscCode = :ifscCode")
    fun getBankInfo(ifscCode: String): BankInfoEntity?

    @Query("DELETE FROM bank_info")
    fun clearAll()
}
