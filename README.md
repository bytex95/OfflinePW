# 🔐 OfflinePW
Military-Grade Password Manager [Android]
-

OfflinePW is a lightweight, ultra-secure, and privacy-focused password management application for Android. It combines industrial-grade encryption with an intuitive, minimalist user interface to give you complete control over your digital credentials without bloat.

---

## 🧨 Features

* **🪓️ 100% Offline:** The application do not use any permission!
* **📂 Structured Organization:** Manage your credentials similar to **file-and-folder directory system**.
* **⌛️ OTP Generator:** Also have internal **TOTP** (Time-based One-Time Password) code generator.
* **🪚️ Military-Grade Encryption:** Implements **TwoFish-256** encryption algo - offering robust security even stronger than AES.
* **🔧 Zero-Knowledge Architecture:** The application **never** stores your master password or encryption key anywhere.
* **⛏️ Heavy-Duty Key Derivation:** Uses **PBKDF2 & SHA256 & 13,000+ iterations** to derive encryption keys, making brute-force attacks unfeasible.
* **⚡️ Extremely Lite & Fast:** A clean, bloat-free UI resulting in a final production `.apk` size of **just 4 MB**.
* **🔪 Maximum Compatibility:** Fully compatible all the way back to **Android 4.0+ (Min SDK 14)** up to the latest.
* **📸 Screenshot Protection:** Automatically block system screenshots inside the app to prevent shoulder-surfing.

---

## ⬇️ Download
* From [releases page](https://gitlab.com/cyru55/OfflinePW/-/releases)

---

## 🔒 Cryptographic Architecture

OfflinePW is built on a "**Trust No One**" model. Your master password is the sole key to your data, and it stays entirely inside your head.

1.  **Key Derivation:** When you enter your Master Password, OfflinePW passes it through a key derivation function:
    $$\text{Key} = \text{PBKDF2}(\text{MasterPassword}, \text{Salt}, 13000, \text{HMAC-SHA256})$$
2.  **Encryption:** Your credentials database is encrypted locally using **TwoFish-256** in a secure chaining mode, ensuring premium confidentiality.

---

## 📸 Screenshots

|                         Folder Management                         |                         Secure Entry View                         |
|:-----------------------------------------------------------------:|:-----------------------------------------------------------------:|
| ![screenshot_3](README.src/OfflinePW_3.png){width=420 height=788} | ![screenshot_4](README.src/OfflinePW_5.png){width=420 height=788} |

---

## 🛠️ Tech Stack & Development

* **Language:** Java
* **Minimum SDK:** 14 (Android 4.0)
* **Target SDK:** 36 (Android 16)
* **Encryption Core:** TwoFish-256

---

<video src="README.src/OfflinePW.m4v" autoplay muted loop playsinline></video>

