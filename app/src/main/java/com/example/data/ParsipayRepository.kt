package com.example.data

import com.example.data.local.ContactDao
import com.example.data.local.SettingDao
import com.example.data.local.TransactionDao
import com.example.data.model.Contact
import com.example.data.model.Setting
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow

class ParsipayRepository(
    private val transactionDao: TransactionDao,
    private val contactDao: ContactDao,
    private val settingDao: SettingDao
) {
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val allContacts: Flow<List<Contact>> = contactDao.getAllContacts()
    val allSettings: Flow<List<Setting>> = settingDao.getAllSettings()

    suspend fun insertTransaction(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun clearTransactions() {
        transactionDao.clearAllTransactions()
    }

    suspend fun insertContact(contact: Contact) {
        contactDao.insertContact(contact)
    }

    suspend fun deleteContact(id: Int) {
        contactDao.deleteContact(id)
    }

    suspend fun getSetting(key: String): String? {
        return settingDao.getSettingByKey(key)?.value
    }

    suspend fun saveSetting(key: String, value: String) {
        settingDao.insertSetting(Setting(key, value))
    }
}
