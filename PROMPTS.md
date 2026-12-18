# AI Prompt Kayıtları

Hoca sunumda **tüm detaylı prompt'ları** görmek istiyor. AI'ya yazdığınız her prompt'u buraya
yapıştırın (kısaltmadan). Her kayıt: kim, ne zaman, hangi araç, prompt, sonuç ne oldu.

## Şablon
### [Tarih saat] [İsim] [Araç: Claude / ChatGPT / Copilot ...]
**Amaç:** ...
**Prompt:**
```
...
```
**Sonuç / ne değiştirdik:** ...

---

### [18.12.2026] [Eren] [Claude]
**Amaç:** Proje iskeleti, Room veri katmanı, SPEC.md
**Prompt:**
```
(Eren: ilk prompt'unu buraya yapıştır)
```
**Sonuç / ne değiştirdik:** Gradle iskeleti, Cat/Sighting entity'leri, DAO'lar, AppDatabase, CatRepository, nav graph ve boş ekranlar.

### [18.12.2026] [Ceren] [Gemini]
**Amaç:** `network/` katmanı için Retrofit + Moshi kurulumunun SPEC.md kurallarına uygun şekilde kontrol edilmesi.
**Prompt:**
Kampüs Kedileri projesinde network/ paketini oluşturuyorum. SPEC.md'de Retrofit + Moshi (KSP codegen) kullanmamız isteniyor. JSON verisi çekecek CareGuideItem, CareGuideApi ve RetrofitClient yapısını nasıl kurmalıyım?

**Sonuç / ne değiştirdik:** Önerilen yapı projeye eklendi. Projede reflection yerine Moshi codegen (`@JsonClass(generateAdapter = true)`) kullanıldığı tespit edilerek `KotlinJsonAdapterFactory` kaldırıldı. Örnek JSON dosyası GitHub'a yüklendi ve private repo token sorunu fark edilerek `BASE_URL` temizlendi.