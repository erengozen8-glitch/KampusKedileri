# Play Store'a yükleme adımları (ekibin hepsi bilmeli)

## 1. İmzalı paket hazırlama (Android Studio)
1. **Build → Generate Signed App Bundle / APK**.
2. Play Store için **Android App Bundle (.aab)** seç; telefonda deneme için **APK** seç.
3. **Create new...** ile bir keystore (`.jks`) oluştur: şifre, alias, geçerlilik (25+ yıl). **Bu dosyayı ve şifreleri kaybetme, GitHub'a yükleme** (`.gitignore` içinde `*.jks` var). Kaybedersen uygulamayı güncelleyemezsin.
4. Build variant: **release** seç, **Finish**. Çıktı: `app/release/app-release.aab` (veya `.apk`).
5. Sürüm için `app/build.gradle.kts` içinde `versionCode` (her yüklemede artar) ve `versionName` kullanılır.

## 2. Play Console
1. Geliştirici hesabı aç (tek seferlik 25 USD kayıt ücreti, kimlik doğrulama).
2. **Create app**: ad, varsayılan dil, uygulama/oyun, ücretsiz/ücretli, bildirimler.
3. **App content** formları: gizlilik politikası URL'si, reklam var mı, hedef yaş grubu, veri güvenliği formu (kamera/fotoğraf ve bildirim izinleri, veriler cihazda tutuluyor), içerik derecelendirme anketi.
4. **Store listing**: kısa ve uzun açıklama, uygulama ikonu (512x512 PNG), öne çıkan görsel (1024x500), en az 2 telefon ekran görüntüsü.
5. **Production** (veya önce Internal/Closed testing) → **Create new release** → `.aab` dosyasını yükle → sürüm notlarını yaz → **Review release → Start rollout**.
6. Yeni kişisel hesaplarda yayına almadan önce kapalı test (en az 12 test kullanıcısı, 14 gün) şartı olabilir.
7. Google incelemesi birkaç gün sürebilir; sonra uygulama mağazada yayınlanır.

## 3. Bizim uygulama için notlar
- Paket adı: `com.ctis487.kampuskedileri` (yayınlandıktan sonra değiştirilemez).
- İzinler: INTERNET (rehber), POST_NOTIFICATIONS (hatırlatma), kamera (ayrı izin gerekmiyor, sistem kamerası kullanılıyor).
- Bakım rehberi JSON'u GitHub reposundan okunur; repo public olmalı.
