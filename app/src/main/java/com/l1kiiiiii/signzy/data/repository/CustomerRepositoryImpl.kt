package com.l1kiiiiii.signzy.data.repository

import com.l1kiiiiii.signzy.data.local.BankInfoDao
import com.l1kiiiiii.signzy.data.local.BankInfoEntity
import com.l1kiiiiii.signzy.data.local.CacheMetadataDao
import com.l1kiiiiii.signzy.data.local.CacheMetadataEntity
import com.l1kiiiiii.signzy.data.local.CustomerDao
import com.l1kiiiiii.signzy.data.local.CustomerEntity
import com.l1kiiiiii.signzy.data.remote.DummyJsonApi
import com.l1kiiiiii.signzy.data.remote.RazorpayIfscApi
import com.l1kiiiiii.signzy.domain.model.AccountType
import com.l1kiiiiii.signzy.domain.model.BankInfo
import com.l1kiiiiii.signzy.domain.model.Customer
import com.l1kiiiiii.signzy.domain.model.KycStatus
import com.l1kiiiiii.signzy.domain.model.Resource
import com.l1kiiiiii.signzy.domain.repository.CustomerRepository
import com.l1kiiiiii.signzy.utils.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlin.random.Random

class CustomerRepositoryImpl(
    private val customerDao: CustomerDao,
    private val bankInfoDao: BankInfoDao,
    private val cacheMetadataDao: CacheMetadataDao,
    private val dummyJsonApi: DummyJsonApi,
    private val razorpayIfscApi: RazorpayIfscApi
) : CustomerRepository {

    private val cacheExpirationMs = 3600000L // 1 hour for users list
    private val bankCacheExpirationMs = 86400000L // 24 hours for IFSC bank details

    override fun getCustomers(): Flow<Resource<List<Customer>>> = flow {
        emit(Resource.Loading)
        
        // 1. Emit cached customers if available (from IO thread dispatcher)
        val cached = withContext(Dispatchers.IO) {
            customerDao.getAllCustomers().firstOrNull()
        } ?: emptyList()
        
        if (cached.isNotEmpty()) {
            emit(Resource.Success(cached.map { it.toDomain() }))
        }
        
        // 2. Check cache expiration metadata (from IO thread dispatcher)
        val lastSync = withContext(Dispatchers.IO) {
            cacheMetadataDao.getMetadata("customers")?.lastSyncTimestamp
        } ?: 0L
        val isExpired = System.currentTimeMillis() - lastSync > cacheExpirationMs
        
        if (cached.isEmpty() || isExpired) {
            try {
                val response = dummyJsonApi.getUsers(30)
                val existingCustomers = withContext(Dispatchers.IO) {
                    customerDao.getAllCustomers().first().associateBy { it.id }
                }
                
                val entities = response.users.map { user ->
                    // Seeded random based on user ID
                    val random = Random(user.id.toLong())
                    val balance = 1000.0 + random.nextDouble() * 499000.0
                    
                    val ifscList = listOf(
                        "HDFC0CAGSBK", "SBIN0000001", "ICIC0000001",
                        "PUNB0244200", "UTIB0000001", "KKBK0000001", "YESB0000001"
                    )
                    val ifscCode = ifscList[random.nextInt(ifscList.size)]
                    
                    val typeVal = random.nextInt(100)
                    val accountType = when {
                        typeVal < 60 -> "SAVINGS"
                        typeVal < 85 -> "CURRENT"
                        else -> "NRI"
                    }
                    
                    // Maintain existing KYC status and selfie path
                    val existing = existingCustomers[user.id]
                    val kycStatus = existing?.kycStatus ?: "PENDING"
                    val selfiePath = existing?.selfiePath
                    
                    // Resolve country code from country name
                    val country = user.address.country
                    val countryCode = if (
                        country.contains("united states", ignoreCase = true) ||
                        country.contains("usa", ignoreCase = true)
                    ) "US" else "IN"
                    
                    CustomerEntity(
                        id = user.id,
                        name = "${user.firstName} ${user.lastName}",
                        avatarUrl = user.image,
                        email = user.email,
                        phone = user.phone,
                        birthDate = user.birthDate,
                        address = "${user.address.address}, ${user.address.city}, ${user.address.state}, ${user.address.postalCode}",
                        nationality = "$country ($countryCode)",
                        iban = user.bank.iban,
                        currency = user.bank.currency,
                        balance = balance,
                        ifscCode = ifscCode,
                        accountType = accountType,
                        kycStatus = kycStatus,
                        selfiePath = selfiePath,
                        cachedAt = System.currentTimeMillis()
                    )
                }
                
                withContext(Dispatchers.IO) {
                    customerDao.clearAll()
                    customerDao.insertCustomers(entities)
                    cacheMetadataDao.insertMetadata(
                        CacheMetadataEntity("customers", System.currentTimeMillis())
                    )
                }
                
                // Re-emit from database to get fresh updates
                customerDao.getAllCustomers().collect { freshEntities ->
                    emit(Resource.Success(freshEntities.map { it.toDomain() }))
                }
            } catch (e: Exception) {
                if (cached.isNotEmpty()) {
                    // Fallback to cache is already emitted, let it collect updates locally
                    customerDao.getAllCustomers().collect { freshEntities ->
                        emit(Resource.Success(freshEntities.map { it.toDomain() }))
                    }
                } else {
                    emit(Resource.Error("Failed to fetch customers: ${e.localizedMessage}", e))
                }
            }
        } else {
            // Collect updates from database reactively
            customerDao.getAllCustomers().collect { freshEntities ->
                emit(Resource.Success(freshEntities.map { it.toDomain() }))
            }
        }
    }

    override fun getCustomerById(id: Int): Flow<Resource<Customer>> = flow {
        emit(Resource.Loading)
        customerDao.getCustomerById(id).collect { entity ->
            if (entity != null) {
                emit(Resource.Success(entity.toDomain()))
            } else {
                emit(Resource.Error("Customer not found in local cache."))
            }
        }
    }

    override fun searchCustomers(query: String, filter: AccountType?): Flow<Resource<List<Customer>>> = flow {
        emit(Resource.Loading)
        try {
            customerDao.getAllCustomers().collect { entities ->
                val filtered = entities.map { it.toDomain() }.filter { customer ->
                    val matchesQuery = query.isEmpty() ||
                            customer.name.contains(query, ignoreCase = true) ||
                            customer.iban.contains(query, ignoreCase = true)
                    val matchesFilter = filter == null || customer.accountType == filter
                    matchesQuery && matchesFilter
                }
                emit(Resource.Success(filtered))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Search failed: ${e.localizedMessage}", e))
        }
    }

    override fun updateKycStatus(
        customerId: Int,
        status: KycStatus,
        selfiePath: String?
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            withContext(Dispatchers.IO) {
                customerDao.updateKycStatus(customerId, status.name, selfiePath)
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error("Failed to update KYC status: ${e.localizedMessage}", e))
        }
    }

    override fun resolveBankInfo(ifscCode: String): Flow<Resource<BankInfo>> = flow {
        emit(Resource.Loading)
        
        val cached = withContext(Dispatchers.IO) {
            bankInfoDao.getBankInfo(ifscCode)
        }
        val isExpired = cached == null || (System.currentTimeMillis() - cached.cachedAt > bankCacheExpirationMs)
        
        if (cached != null && !isExpired) {
            emit(Resource.Success(cached.toDomain()))
            return@flow
        }
        
        try {
            val response = razorpayIfscApi.resolveIfsc(ifscCode)
            val entity = BankInfoEntity(
                ifscCode = ifscCode,
                bank = response.bank,
                branch = response.branch,
                city = response.city,
                state = response.state,
                address = response.address,
                cachedAt = System.currentTimeMillis()
            )
            withContext(Dispatchers.IO) {
                bankInfoDao.insertBankInfo(entity)
            }
            emit(Resource.Success(entity.toDomain()))
        } catch (e: Exception) {
            if (cached != null) {
                emit(Resource.Success(cached.toDomain()))
            } else {
                emit(Resource.Error("Failed to resolve bank details: ${e.localizedMessage}", e))
            }
        }
    }
}
