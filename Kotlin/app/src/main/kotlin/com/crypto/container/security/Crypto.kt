package com.crypto.container.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object Crypto {
    
    fun randomSalt(bytes: Int = 16): ByteArray = 
        SecureRandom().generateSeed(bytes)

    fun b64(bytes: ByteArray): String = 
        Base64.encodeToString(bytes, Base64.NO_WRAP)

    fun fromB64(s: String): ByteArray = 
        Base64.decode(s, Base64.NO_WRAP)

    fun deriveKeyFromPin(
        pin: String, 
        salt: ByteArray, 
        iterations: Int = 150_000, 
        keyLenBits: Int = 256
    ): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, keyLenBits)
        val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return skf.generateSecret(spec).encoded
    }

    fun sha256(bytes: ByteArray): ByteArray = 
        MessageDigest.getInstance("SHA-256").digest(bytes)

    fun pinHash(pin: String, salt: ByteArray): String = 
        b64(sha256(pin.toByteArray() + salt))

    // AES-GCM шифрование для бэкапа
    fun encryptAesGcm(plain: ByteArray, key: ByteArray): ByteArray {
        val iv = SecureRandom().generateSeed(12)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.ENCRYPT_MODE, 
            SecretKeySpec(key, "AES"), 
            GCMParameterSpec(128, iv)
        )
        val ct = cipher.doFinal(plain)
        return iv + ct
    }

    fun decryptAesGcm(ivCt: ByteArray, key: ByteArray): ByteArray {
        val iv = ivCt.copyOfRange(0, 12)
        val ct = ivCt.copyOfRange(12, ivCt.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.DECRYPT_MODE, 
            SecretKeySpec(key, "AES"), 
            GCMParameterSpec(128, iv)
        )
        return cipher.doFinal(ct)
    }
}