package com.xiuxin.app.data.backup

import org.bouncycastle.crypto.generators.Argon2BytesGenerator
import org.bouncycastle.crypto.params.Argon2Parameters
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object BackupCrypto {
    private val MAGIC = byteArrayOf('X'.code.toByte(), 'X'.code.toByte(), 'B'.code.toByte(), 'K'.code.toByte())
    private const val VERSION: Byte = 1
    const val KDF_ARGON2ID: Byte = 1
    const val KDF_PBKDF2: Byte = 2

    private const val SALT_LEN = 16
    private const val IV_LEN = 12
    private const val KEY_LEN_BYTES = 32
    private const val HEADER_LEN = 4 + 1 + 1 + SALT_LEN + IV_LEN

    fun encrypt(plainBytes: ByteArray, password: String, useArgon2: Boolean = true): ByteArray {
        require(password.isNotEmpty()) { "备份密码不能为空" }
        val rng = SecureRandom()
        val salt = ByteArray(SALT_LEN).also { rng.nextBytes(it) }
        val iv = ByteArray(IV_LEN).also { rng.nextBytes(it) }
        val kdfType = if (useArgon2) KDF_ARGON2ID else KDF_PBKDF2

        val keyBytes = deriveKey(password, salt, kdfType)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
        val cipherText = cipher.doFinal(plainBytes)

        val out = ByteArray(HEADER_LEN + cipherText.size)
        System.arraycopy(MAGIC, 0, out, 0, 4)
        out[4] = VERSION
        out[5] = kdfType
        System.arraycopy(salt, 0, out, 6, SALT_LEN)
        System.arraycopy(iv, 0, out, 6 + SALT_LEN, IV_LEN)
        System.arraycopy(cipherText, 0, out, HEADER_LEN, cipherText.size)
        return out
    }

    fun decrypt(encryptedBytes: ByteArray, password: String): ByteArray {
        require(password.isNotEmpty()) { "备份密码不能为空" }
        require(encryptedBytes.size > HEADER_LEN + 16) { "备份文件格式无效或已损坏" }
        for (i in 0 until 4) {
            require(encryptedBytes[i] == MAGIC[i]) { "不是有效的修心备份文件" }
        }
        val version = encryptedBytes[4]
        require(version == VERSION) { "不支持的备份版本: $version" }
        val kdfType = encryptedBytes[5]
        val salt = encryptedBytes.copyOfRange(6, 6 + SALT_LEN)
        val iv = encryptedBytes.copyOfRange(6 + SALT_LEN, HEADER_LEN)
        val cipherText = encryptedBytes.copyOfRange(HEADER_LEN, encryptedBytes.size)

        val keyBytes = deriveKey(password, salt, kdfType)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
        return cipher.doFinal(cipherText)
    }

    internal fun deriveKey(password: String, salt: ByteArray, kdfType: Byte): ByteArray {
        return when (kdfType) {
            KDF_ARGON2ID -> {
                val params = Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
                    .withVersion(Argon2Parameters.ARGON2_VERSION_13)
                    .withMemoryAsKB(32768)
                    .withIterations(2)
                    .withParallelism(1)
                    .withSalt(salt)
                    .build()
                val gen = Argon2BytesGenerator()
                gen.init(params)
                ByteArray(KEY_LEN_BYTES).also { gen.generateBytes(password.toCharArray(), it) }
            }
            KDF_PBKDF2 -> {
                val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                val spec = PBEKeySpec(password.toCharArray(), salt, 200_000, KEY_LEN_BYTES * 8)
                factory.generateSecret(spec).encoded
            }
            else -> error("未知密钥派生算法: $kdfType")
        }
    }
}
