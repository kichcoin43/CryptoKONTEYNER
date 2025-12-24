package com.crypto.container.util

import kotlin.random.Random

object PasswordGenerator {
    
    private val lowercase = "abcdefghijklmnopqrstuvwxyz"
    private val uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val digits = "0123456789"
    private val symbols = "!@#$%^&*()_+-=[]{}|;:,.<>?"
    
    fun generate(
        length: Int = 16,
        includeUppercase: Boolean = true,
        includeLowercase: Boolean = true,
        includeDigits: Boolean = true,
        includeSymbols: Boolean = true
    ): String {
        var charset = ""
        if (includeLowercase) charset += lowercase
        if (includeUppercase) charset += uppercase
        if (includeDigits) charset += digits
        if (includeSymbols) charset += symbols
        
        if (charset.isEmpty()) {
            charset = lowercase + uppercase + digits
        }
        
        return (1..length)
            .map { charset[Random.nextInt(charset.length)] }
            .joinToString("")
    }
    
    fun generatePin(length: Int = 6): String {
        return (1..length)
            .map { digits[Random.nextInt(digits.length)] }
            .joinToString("")
    }
}

