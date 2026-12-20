# Kampüs Kedileri: Proje Şartnamesi (AI'ya verilecek ortak dosya)

CTIS 487 dönem projesi. Kotlin, tek kullanıcılı, çevrimdışı çalışan Android uygulaması.
Kampüste görülen kedileri kaydeder: isim, huy, fotoğraf, günlük mama durumu, gözlem günlüğü.

**Kural: AI'dan kod isterken önce bu dosyayı verin.** Paket yapısına, isimlere ve kurallara uyun.

## Teknik kurallar
- Dil: Kotlin. Paket: `com.ctis487.kampuskedileri`. minSdk 26, targetSdk 34.
- **View Binding zorunlu.** `findViewById` ve `kotlin-android-extensions` kullanılmaz.
- Veritabanı: **Room** (KSP). Ekranlar ve Worker veritabanına sadece `CatRepository` üzerinden erişir.
- JSON: **Retrofit + Moshi**. Fotoğraf yükleme için Glide/Picasso **kullanılmaz** (Bitmap/`ImageView.setImageURI` yeterli).
- Harici kütüphane (ders şartı): **Lottie**.
- Navigasyon: `res/navigation/nav_graph.xml`. Detaya gitmek için:
  `findNavController().navigate(R.id.action_catList_to_catDetail, bundleOf("catId" to cat.id))`
- Fragment'larda `_binding` / `binding` kalıbı kullanılır (`onDestroyView`'da `_binding = null`).
- Repository'ye erişim: `(requireActivity().application as CampusCatsApp).repository`

## Paket yapısı ve sahipler
| Paket | İçerik | Sahip |
| --- | --- | --- |
| `data/` | Cat, Sighting, DAO'lar, AppDatabase, CatRepository | Eren |
| `worker/` | Gece mama sıfırlama + hatırlatma Worker'ı | Eren |
| `ui/` | Fragment'lar, adapter'lar (liste, ekleme, detay, günlük) | Nehir |
| `network/` | Retrofit arayüzü, JSON model sınıfları, rehber ekranı verisi | Ceren |
| `util/` | Yardımcılar: `MeowPlayer.play(context)` (kedi kaydedilince çağrılır) | Eren |

Bir dosyayı başkasının paketinde değiştirmeden önce sahibine haber verin.

## Veri modeli
**Cat** (`cats`): `id`, `name`, `photoPath?`, `temperament`, `color`, `lastSeenLocation`, `isFavorite`, `fedToday`, `createdAt`
**Sighting** (`sightings`): `id`, `catId` (FK → Cat, silinince gözlemler de silinir), `note`, `location`, `timestamp`
**SightingWithCat**: Sighting + Cat (günlükte kedi adı/fotoğrafı göstermek için)

## CatRepository API
- Kediler: `allCats`, `searchCats(q)`, `observeCat(id)`, `getCat(id)`, `catCount()`, `addCat`, `updateCat`, `deleteCat`
- Durum: `setFed(id, fed)`, `setFavorite(id, fav)`, `resetAllFed()` (Worker için)
- Gözlemler: `sightingsForCat(catId)`, `allSightings`, `addSighting`, `deleteSighting`
- `Flow` dönenler UI'da `repeatOnLifecycle` ile collect edilir; `suspend` olanlar `lifecycleScope.launch` içinde çağrılır.

## Ekranlar
1. **Kedi listesi** (başlangıç): RecyclerView (kedi kartı), arama, FAB ile ekleme, kart kaydırma (sağa favori, sola sil), bakım rehberine giden buton
2. **Kedi ekle**: fotoğraf (kamera/galeri), isim, huy, renk, kaydet (kaydedince miyav sesi)
3. **Kedi detayı**: fotoğraf, huy, son görüldüğü yer, "bugün mama verildi" kutucuğu, gözlem günlüğü (ikinci RecyclerView layout'u: tarih başlığı + gözlem satırı), gözlem ekleme
4. **Bakım rehberi**: Retrofit ile internetteki JSON'dan gelir

## Ders gereksinimleri (kontrol listesi)
- [ ] Özel uygulama ikonu, çoklu çözünürlük (5)
- [ ] Profesyonel UI (10) · Material Design en az 2 ekranda (2)
- [ ] En az 1 gesture (3) · View Binding (4)
- [ ] RecyclerView, 2 farklı layout (15)
- [ ] Room (15) · Retrofit + JSON (15)
- [ ] Worker (5) · Ses dosyası (5)
- [ ] Ekstra package (3) · Harici kütüphane (5)
- [ ] Test raporu, birden fazla cihaz (5) · Play Store adımları (5)

## Git kuralları
- `main` her zaman derlenir olmalı. Herkes kendi branch'inde çalışır: `eren/data`, `nehir/ui`, `ceren/network`.
- Küçük ve sık commit. Gün içinde 2-3 kez `main`'e merge edin.
- `build.gradle.kts`, `AndroidManifest.xml`, `nav_graph.xml` ortak dosyalardır: değiştirmeden önce haber verin.
- Bağımlılıklar baştan eklendi. Yeni kütüphane gerekirse Eren'e söyleyin.

## Tarihler
- **20.12.2026 18:00:** Kendi hedefimiz, Moodle'a yükleme. **Resmi teslim 23:00** (geç teslim -20 puan).
- Özellik dondurma: 19.12.2026 20:00.

## Örnek veri
Boş veritabanına ilk açılışta 4 örnek kedi ve 4 gözlem eklenir (`data/SeedData.kt`). Sunumdan önce istemezsek `SeedData.ENABLED = false`.
