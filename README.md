# TemizGaleri

Koyu OLED lüks temalı, 3 aşamalı **SHA-256** birebir kopya fotoğraf tarama ve temizleme Android uygulaması.

## Özellikler

- **Animasyonlu Giriş Sayfası:** Koyu OLED lüks tasarım, özel uygulama simgesi ve hızlı özellik özeti (`WelcomeScreen.kt`).
- **3 Aşamalı Birebir Kopya Tarama (`DuplicateScanner.kt`):**
  1. Dosya boyutuna göre ön eleme
  2. Baş + son 8 KB kısmi SHA-256 eşleştirme
  3. Tam SHA-256 ile %100 birebir doğrulama
- **Akıllı Orijinal Koruma:** En yüksek çözünürlüklü, kamera klasöründeki ve en eski tarihli orijinali otomatik olarak korur.
- **Android Çöp Kutusu Onayı:** Seçilen kopyalar sistem onay penceresiyle güvenli Çöp Kutusu'na taşınır.

## İndir (APK)

- Doğrudan kurulum için derlenmiş debug APK: [`release/TemizGaleri-debug.apk`](release/TemizGaleri-debug.apk)

## Tanıtım Videosu

- Dikey tanıtım videosu (`1080×1920`): [`brag-output/brag.mp4`](brag-output/brag.mp4)
