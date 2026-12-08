# Liter Mehedi Pro

এটি Android Studio-এর জন্য একটি native Kotlin Android project।

## ফিচার
- LED Flashlight ON/OFF
- SOS flash pattern
- Strobe mode
- Screen brightness slider (ফোনের স্ক্রিনের আলো নিয়ন্ত্রণ করে; LED flash intensity নয়)
- Premium dark + cyan interface

## APK তৈরি
1. কম্পিউটারে Android Studio ইনস্টল করুন।
2. এই ZIP extract করে Android Studio-তে `LiterMehediPro` folder খুলুন।
3. Gradle sync শেষ হতে দিন।
4. Build > Build Bundle(s) / APK(s) > Build APK(s) নির্বাচন করুন।
5. APK পাওয়া যাবে `app/build/outputs/apk/debug/app-debug.apk`-এ।

## গুরুত্বপূর্ণ
- প্রথমবার চালুর সময় Camera permission দিতে হবে; Android-এ torch নিয়ন্ত্রণের জন্য এটি প্রয়োজন।
- LED flash না থাকা ডিভাইসে LED flashlight কাজ করবে না।
- Brightness slider শুধু স্ক্রিনের brightness বদলায়। LED brightness control সব ফোনে সমর্থিত নয়।
- SOS/Strobe চালানোর সময় ফোনের আলো অন্যদের চোখে বিরক্তি সৃষ্টি করতে পারে; সতর্কভাবে ব্যবহার করুন।
