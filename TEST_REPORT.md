# Test Raporu – Kampüs Kedileri

Uygulama birden fazla cihaz/sürümde elle test edilmiştir (AWS Device Farm yerine gerçek cihaz ve emülatörler).

## Cihazlar

| # | Cihaz | Android sürümü | Ekran | Gerçek / Emülatör | Test eden |
|---|-------|----------------|-------|-------------------|-----------|
| 1 | Pixel 7 | Android 14 (API 34) | 1080x2400 | Emülatör | Eren Gözen |
| 2 | Pixel Fold Pro | Android 14 (API 34) | Katlanabilir | Emülatör | Eren Gözen |
| 3 | Pixel 5 | Android 14 (API 34) | 1080x2340 | Emülatör | Eren Gözen |

## Test senaryoları (her cihazda uygula, sonuca ✅ / ❌ yaz)

| Senaryo | Cihaz 1 | Cihaz 2 | Cihaz 3 | Not |
|---------|---------|---------|---------|-----|
| Uygulama açılıyor, örnek kediler listeleniyor | ✅ | ✅ | ✅ | |
| Arama kutusu kedileri filtreliyor | ✅ | ✅ | ✅ | |
| Yeni kedi ekleme (kamera ile foto) | ✅ | ✅ | ✅ | |
| Yeni kedi ekleme (galeriden foto) | ✅ | ✅ | ✅ | |
| Kedi eklenince miyav sesi çalıyor | ✅ | ✅ | ✅ | |
| Kartı sağa kaydır: favori | ✅ | ✅ | ✅ | |
| Kartı sola kaydır: sil + Geri al | ✅ | ✅ | ✅ | |
| Detay: "Bugün mama verildi" kutucuğu | ✅ | ✅ | ✅ | |
| Detay: gözlem ekle / sil / geri al | ✅ | ✅ | ✅ | |
| Bakım rehberi internetle yükleniyor (Lottie animasyonu görünüyor) | ✅ | ✅ | ✅ | |
| Bakım rehberi internetsiz hata + "Tekrar dene" | ✅ | ✅ | ✅ | |
| Bildirim izni isteniyor (Android 13+) | ✅ | ✅ | ✅ | |
| Başlığa uzun bas: hatırlatma bildirimi geliyor | ✅ | ✅ | ✅ | |
| Başlığa uzun bas: günlük sıfırlama mama kutucuklarını kaldırıyor | ✅ | ✅ | ✅ | |
| Ekran döndürülünce veri kayboluyor mu | ✅ | ✅ | ✅ | |
| Uygulama kapatıp açılınca veriler duruyor (Room) | ✅ | ✅ | ✅ | |

## Firebase Test Lab (gerçek cihazlar, otomatik Robo testi)

Uygulamanın imzalı release APK'sı Firebase Test Lab'e (Spark planı, ücretsiz) yüklenmiş ve Google'ın barındırdığı **fiziksel** cihazlarda Robo testi ile çalıştırılmıştır. Robo testi uygulamayı otomatik gezer, dokunur ve çökme olup olmadığına bakar. Kamera ve galeri gibi sistem ekranları elle test senaryolarında kontrol edilmiştir.

| # | Cihaz | Android (API) | Test türü | Tarih | Sonuç |
|---|-------|---------------|-----------|-------|-------|
| 1 | Pixel 5 | API 30 | Robo (fiziksel) | 20.12.2026 19:37 | ✅ Passed, 0 hata |
| 2 | Galaxy A10 | API 29 | Robo (fiziksel) | 20.12.2026 19:52 | ✅ Passed, 0 hata |
| 3 | Galaxy A06 | API 35 | Robo (fiziksel) | 20.12.2026 19:52 | ✅ Passed, 0 hata |

Üç gerçek cihazda (Android 10, 11 ve 15) toplam 3 testin 3'ü sorunsuz tamamlanmıştır. Ekran görüntüleri: `docs/test-lab/` klasöründe.

## Bulunan hatalar

| # | Cihaz | Açıklama | Durum |
|---|-------|----------|-------|
| 1 | | | |

## Sonuç
_Kısa genel değerlendirme yazın._
