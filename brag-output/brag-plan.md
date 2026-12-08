# TemizGaleri — Dikey Tanıtım Videosu Planı

## Özet
- **Nedir?** Android için geliştirilmiş, koyu OLED lüks temalı, 3 aşamalı SHA-256 birebir kopya fotoğraf temizleyici.
- **Kime hitap eder?** Galerisinde biriken birebir kopya fotoğrafları kaliteden ödün vermeden temizlemek isteyen Android kullanıcılarına.
- **Ayırt edici özelliği:** Bulanık "benzerlik" tahmini yerine Boyut → Kısmi 8 KB Hash → Tam SHA-256 ile %100 birebir kopya tespiti; en yüksek çözünürlüklü/kamera/en eski orijinali otomatik koruma ve Android Çöp Kutusu onayı.
- **Ton:** `polished` — Şık, net, koyu OLED lüks estetiği (`#050507`, `#E6C27A` Champagne Gold, `#34D399` Emerald Safe, `#FB7185` Coral Delete).
- **Format:** Dikey `1080×1920`, `30 fps`, `18.0 saniye` (540 kare), `120 BPM` (her vuruş 0.5s / 15 kare).
- **Güvenli Alan:** Tüm okunabilir metin ve UI kartları `y = 260..1500` aralığında, alt-sağ 140px arayüz bölgesinden uzak.

## Sahne Akışı (18s @ 120 BPM)

1. **Sahne 1 — Hook & Marka Açılışı (0.0s – 3.0s | Kare 0–90 | 6 vuruş)**
   - **Görsel:** Koyu OLED arka planda nefes alan şampanya altını hale, yeni TemizGaleri uygulama simgesi, *"Galerinizdeki Gizli Kopyalar"* kancası ve *"TemizGaleri"* başlığı.
   - **Vuruşlar:** 0.0s logo/kanca girişi, 1.5s rozet (`OLED LÜKS • SHA-256`).

2. **Sahne 2 — 3 Aşamalı SHA-256 Tarama (3.0s – 7.5s | Kare 90–225 | 9 vuruş)**
   - **Görsel:** Uygulamanın tarama ekranı kartı canlanır: 3 aşama sırayla parlar (`1. Boyut Eşleştirme` → `2. Kısmi 8 KB Hash` → `3. Tam SHA-256`), ilerleme çubuğu %100'e dolar, `"1.420 fotoğraf tarandı • 184 kopya bulundu"` sonucu görünür. *(Örnek gösterim verisi)*

3. **Sahne 3 — Akıllı Orijinal Koruma (7.5s – 12.5s | Kare 225–375 | 10 vuruş)**
   - **Görsel:** Uygulamanın kopya grup kartı: Sol kartta zümrüt yeşili `ORİJİNAL` rozeti (`4000×3000 • Kamera • Korundu`), sağ kartta mercan `KOPYA` rozeti (`WhatsApp • Seçildi`). Orijinalin otomatik korunduğu vurgulanır.

4. **Sahne 4 — Android Çöp Kutusu Güvencesi (12.5s – 15.5s | Kare 375–465 | 6 vuruş)**
   - **Görsel:** Alt yapışkan çöp kutusu çubuğu (`2.4 GB Yer Aç`) ve Android Çöp Kutusu onay kartı: *"Kazara kalıcı silme yok — önce sistem Çöp Kutusu'na taşınır."*

5. **Sahne 5 — Kapanış & Çağrı (15.5s – 18.0s | Kare 465–540 | 5 vuruş)**
   - **Görsel:** Uygulama simgesi, `"TemizGaleri"`, *"Birebir Kopyaları Temizle. Orijinali Koru."* ve altın `"Uygulamaya Giriş"` CTA rozeti.

## Müzik & Ses Tasarımı
- `120 BPM` D minör ambient elektronik altyapı (derin sub-bass nabzı, yumuşak şampanya/kristal arpej akorları, hafif hi-hat/kick nabzı) ve sahne geçişlerine tam vuruşta oturan yumuşak swoosh/chime ses efektleri.
