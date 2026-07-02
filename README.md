# 🔐 OfflinePW
 Ultra-Secure Password Manager [Android]
-

OfflinePW is a lightweight, ultra-secure, and privacy-focused password management application for Android. It combines industrial-grade encryption with an intuitive, minimalist user interface to give you complete control over your digital credentials without bloat.

---

## 🧨 Features

* **🪓️ 100% Offline:** The application do not use any permission!
* **🪚️ Military-Grade Encryption:** Implements **TwoFish-256** encryption algo - offering robust security that are even stronger than AES.
* **🔧 Zero-Knowledge Architecture:** The application **never** stores your master password or encryption key anywhere.
* **⛏️ Heavy-Duty Key Derivation:** Uses **PBKDF2 with HMAC-SHA256 and 13,000+ iterations** to derive encryption keys, making brute-force attacks computationally unfeasible.
* **🪶 Extremely Lite & Fast:** A clean, bloat-free UI resulting in a final production `.apk` size of **just ~4 MB**.
* **🔪 Maximum Backward Compatibility:** Fully compatible all the way back to **Android 4.0+ (Min SDK 14)** up to the latest Android versions.
* **📂 Structured Organization:** Manage your credentials effortlessly with a familiar, intuitive **file-and-folder directory system**.
* **📸 Screenshot Protection:** Built-in security layers automatically block system screenshots and video recordings inside the app to prevent shoulder-surfing.

---

## 🔒 Cryptographic Architecture

OfflinePW is built on a "**Trust No One**" model. Your master password is the sole key to your data, and it stays entirely inside your head.

1.  **Key Derivation:** When you enter your Master Password, OfflinePW passes it through a key derivation function:
    $$\text{Key} = \text{PBKDF2}(\text{MasterPassword}, \text{Salt}, 13000, \text{HMAC-SHA256})$$
2.  **Encryption:** Your credentials database is encrypted locally using **TwoFish-256** in a secure chaining mode, ensuring premium confidentiality.

---

## 📸 Screenshots

| Folder Management | Secure Entry View |
| :-: | :-: |
| ![OfflinePW_3](/uploads/a6d0cb4be05f572f7b707081fd0a4f87/OfflinePW_3.png){width=320 height=600} | ![OfflinePW_4](/uploads/c93be4033437c6e42275c0363c652525/OfflinePW_4.png){width=320 height=600} |

---

## 🛠️ Tech Stack & Development

* **Language:** Java
* **Minimum SDK:** 14 (Android 4.0)
* **Target SDK:** 36 (Android 16)
* **Encryption Core:** TwoFish-256

