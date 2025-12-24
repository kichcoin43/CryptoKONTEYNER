# CryptoContainer Android Project

## Overview

CryptoContainer is a security-focused Android application that provides cryptographic data protection with an encrypted database, biometric authentication, and a built-in browser. The app functions as a secure container for sensitive data, implementing app virtualization concepts similar to Parallel Space for isolated application environments.

The project is a native Android application written in Kotlin, designed to be built in Android Studio (not directly in Replit due to Android SDK requirements).

## User Preferences

Preferred communication style: Simple, everyday language.

## System Architecture

### Application Structure
- **UI Layer**: 7 Activity classes with corresponding XML layouts, plus 2 Adapter classes for RecyclerView components
- **Database Layer**: Room persistence library with SQLCipher for encrypted database storage
- **Security Layer**: Custom cryptography utilities, PIN vault management, and secure flags implementation
- **File Management**: Encrypted file handling with backup capabilities
- **Utilities**: Kotlin extension functions for common operations

### Core Components

**Authentication & Security**
- Biometric authentication integration using Android BiometricPrompt API
- PIN-based vault system for secondary authentication
- SQLCipher for database encryption at rest
- Secure flags to prevent screenshots and screen recording

**Data Storage**
- Room database with encrypted storage via SQLCipher
- Separate encrypted file storage system
- Backup and restore functionality for user data

**Virtualization Concepts**
- The project explores app containerization similar to Parallel Space
- Aims to create isolated environments for running applications with separate data stores
- Considers VirtualApp/DroidPlugin approaches for sandboxing

### Build Configuration
- Kotlin-based Gradle build scripts (build.gradle.kts)
- ProGuard rules configured for SQLCipher, Room, and Kotlin
- Targets Java 21 compatibility
- Network security configuration for API communications

## External Dependencies

### Android Libraries
- **Room**: Local database persistence with DAO pattern
- **SQLCipher**: Database encryption library for secure storage
- **AndroidX Biometric**: Fingerprint and face authentication APIs

### Build Requirements
- Android SDK (must be installed separately - not available in Replit)
- Gradle wrapper configured for project builds
- Android Studio recommended for development and APK generation

### Security Infrastructure
- SQLCipher AAR for native encryption (loaded via Android AAR, not System.loadLibrary)
- Keystore integration for cryptographic key management