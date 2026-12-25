# Bugün Neredeyim? (Android Widget)

SBÜ Sincan Eğitim ve Araştırma Hastanesi Çocuk Sağlığı ve Hastalıkları çalışma listesi sayfasından (`https://sincaneah.saglik.gov.tr/TR-216563/cocuk-sagligi-ve--hastaliklari.html`) **Dr. Çağrı Taşpınar** için o günkü görev yerini çekip ana ekranda kısaca **`Bugün '...' buradasın`** şeklinde gösteren minimal Android uygulamasıdır.

## Özellikler

- **Minimal ana ekran widget'ı:** Sadece `Bugün '...' buradasın` metnini gösterir (açık ve koyu tema uyumlu).
- **Dokunarak yenileme:** Widget'ın üzerine dokunduğunuzda güncel listeyi hemen tekrar çeker.
- **Otomatik arka plan güncellemesi:** `WorkManager` ile 3 saatte bir (internet bağlıyken) otomatik güncellenir.
- **Birleştirilmiş hücre (`rowspan`/`colspan`) desteği:** Hastane tablosundaki `ÜCRETSİZ İZİN` / `DOĞUM İZNİ` gibi birden fazla günü kapsayan hücreler nedeniyle sütun kayması yaşanmasını önler.

## Telefona Kurulum (Android Studio)

1. Bu klasörü Android Studio'da **File → Open** ile açın ve Gradle senkronizasyonunun bitmesini bekleyin.
2. Telefonunuzu USB ile bağlayın (Geliştirici Seçenekleri → USB Hata Ayıklama açık) ve üstteki **Run (▶)** düğmesine basın — veya **Build → Build Bundle(s) / APK(s) → Build APK(s)** ile APK üretip telefonunuza göndererek kurun.
3. Uygulamayı açıp **Widget'ı Ana Ekrana Ekle** düğmesine basın (veya ana ekrana uzun basıp **Widget'lar → Bugün Neredeyim?** seçeneğini ekleyin).
