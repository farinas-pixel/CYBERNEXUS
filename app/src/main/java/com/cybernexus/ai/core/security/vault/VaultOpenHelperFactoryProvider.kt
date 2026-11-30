package com.cybernexus.ai.core.security.vault

import androidx.sqlite.db.SupportSQLiteOpenHelper

/**
 * Provides the appropriate SQLCipher [SupportSQLiteOpenHelper.Factory] instance,
 * supporting both modern 16KB page-aligned `net.zetetic.database.sqlcipher.SupportOpenHelperFactory`
 * and `net.sqlcipher.database.SupportFactory`.
 */
object VaultOpenHelperFactoryProvider {

    fun createFactory(passphrase: ByteArray): SupportSQLiteOpenHelper.Factory {
        // 1. Try modern 16KB page-size compatible SQLCipher (net.zetetic:sqlcipher-android)
        try {
            val clazz = Class.forName("net.zetetic.database.sqlcipher.SupportOpenHelperFactory")
            val ctor = clazz.getConstructor(ByteArray::class.java)
            return ctor.newInstance(passphrase) as SupportSQLiteOpenHelper.Factory
        } catch (_: Exception) {
            // Fall through to legacy check
        }

        // 2. Try legacy SupportFactory
        try {
            val clazz = Class.forName("net.sqlcipher.database.SupportFactory")
            // Try constructor with (ByteArray, SQLiteDatabaseHook, Boolean)
            val hookClass = try { Class.forName("net.sqlcipher.database.SQLiteDatabaseHook") } catch (_: Exception) { null }
            if (hookClass != null) {
                val ctor = clazz.getConstructor(ByteArray::class.java, hookClass, Boolean::class.javaPrimitiveType)
                return ctor.newInstance(passphrase, null, false) as SupportSQLiteOpenHelper.Factory
            } else {
                val ctor = clazz.getConstructor(ByteArray::class.java)
                return ctor.newInstance(passphrase) as SupportSQLiteOpenHelper.Factory
            }
        } catch (_: Exception) {
            // Fall through
        }

        throw IllegalStateException(
            "SQLCipher native SupportOpenHelperFactory not found on classpath. " +
            "Ensure net.zetetic:sqlcipher-android is declared in dependencies."
        )
    }
}
