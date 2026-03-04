### MediInfoQR – Secure Medical Record Sharing App

MediInfoQR is an Android application designed to securely store and share medical records using dynamic QR codes. The system ensures controlled access to user data with token-based security and QR regeneration.

### Features

 Firebase Authentication (Login / Signup)

 Upload and manage medical records (documents / reports)

 Secure file storage using Cloudinary

 Data storage with Firebase Firestore

 Dynamic QR Code generation

 QR regeneration for enhanced security

 Token-based access control system

### Tech Stack

Language: Java

Platform: Android Studio

Backend: Firebase (Authentication + Firestore)

Cloud Storage: Cloudinary

Version Control: Git & GitHub

### Security Architecture

Each user record is linked to a unique secure token.

QR codes contain a dynamic token instead of direct user ID.

Regenerating a QR automatically invalidates the previous token.

Only the latest QR provides valid access to medical records.

### Project Highlights

Implemented secure cloud-based file storage.

Designed token-based QR validation mechanism.

Integrated Firebase authentication for user-level data isolation.

Built a real-time document retrieval system via web interface.
