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

### [Tarih: sohbet geçmişinden doğrula (öneri aşaması)] [Eren] [Claude]
**Amaç:** Ders PDF'sinin özeti ve proje fikri bulma
**Prompt:**
```
bu pdfi özetler misin neler yapmalıyız (PDF ekli)
```
```
12 Ekime kadar ne yapmalıyız
```
```
evet lütfen fikir bulma aşamasında yardıma ihtiyacım var
```
```
kampüsteki kedileri etiketleme uygulaması hakkında ne düşünüyorsun öğrenciler kampüste gördükleri kedilere isim verir davranislarini söyler diger kullanıcılar bunu onaylar eger bu fikri begenirsen daha detaylı anlatabilirim ama bu proje odevi fasla karmasıksa baska fikir dusunelim
```
```
kampüste yürürken bir kedi gördün uygulamayı açtın yeni kedi ekle dedi fotoğrafını çektin ona bir isim verdin genel davranışlarını yazdın oyuncu uykucu sevilmeyi seviyor gibi, bunlar değişmeyen özellikler gibi olabilir tek kullanıcılı yapacaksak eğer çok kullanıcılı olacaksa genel davranışlarını çoğunluk kullanıcının geri bildirimine göre güncelleyebiliriz. Günlük mama verildi kutucuğu olsun o tiklenince kedinin karnının tok olduğunu kullanıcılar bilsin. Kedilerin görüldüğü yerlerin konumunu da yazı olarak yazabiliriz. Şunu önceden belirteyim bu projeyi sadece dersin projesi olarak yapacağız bu yüzden sınırları bu pdf'e göre çizelim projeyi karmaşıklaştırmadan ödevden yüksek puan almaya yeterli olacak kadar geliştirelim beni anladın mı?
```
```
harika şimdi bunu takım arkadaşlarıma anlatmam için projeyi basit şekilde anlatır mısın ben de bunu onlara ileteyim
```
**Sonuç / ne değiştirdik:** PDF gereksinimleri özetlendi, fikir 'Kampüs Kedileri' olarak netleşti (tek kullanıcılı, çevrimdışı çalışan, kedi kaydı + günlük mama kutucuğu + gözlem günlüğü) ve takıma anlatım metni çıkarıldı.

### [Tarih: sohbet geçmişinden doğrula (öneri aşaması)] [Eren] [Claude]
**Amaç:** Proje öneri belgesi (Türkçe ve İngilizce)
**Prompt:**
```
pdf'te böyle yazıyor nasıl bir belge hazırlamalıyız Grup üyeleri: Nehir Duranoğlu, Ceren Okudan,Eren Gözen (PDF'teki öneri paragrafının ekran görüntüsü ekli)
```
```
Takım Üyeleri ve İş Bölümü kısmını direkt çıkartabilirsin pdfte işleri paylaştırın dememiş sadece grup üyelerini başlığın altına yazman yeterli olur
```
```
bunu ingilizce olarak tekrar yazar mısın?
```
**Sonuç / ne değiştirdik:** Türkçe ve İngilizce öneri belgeleri hazırlandı; iş bölümü bölümü çıkarıldı, sadece grup üyeleri yazıldı.

### [Tarih: sohbet geçmişinden doğrula (planlama)] [Eren] [Claude]
**Amaç:** Zaman tahmini ve proje planı
**Prompt:**
```
bu proje için ne kadar vakit ayırmalıyız
```
```
en geç ne zaman başlamalıyıx
```
```
bu arada projede ai kullanabiliyoruz o yüzden süreyi ona göre hesapla
```
```
tamamdır başlayalım önce bir plan çıkar
```
```
projeye bugün başlıyoruz 3 kişi + ai'dan yardım alarak yapacağız önce yapılması gerekenleri planla
```
**Sonuç / ne değiştirdik:** AI kullanımı dikkate alınarak süre tahmini yapıldı; ödev maddeleri üç kişi arasında paylaştırıldı (Eren: veri katmanı/detay/Worker/ses; Nehir: liste/ekleme/gesture/arayüz; Ceren: Retrofit/rehber ekranı/Lottie/test).

### [17-18.12.2026] [Eren] [Claude]
**Amaç:** Proje iskeleti, Room veri katmanı, SPEC.md, GitHub kurulumu
**Prompt:**
```
tamamdır benim yapmam gereken işlerle başlayalım sonra gite yükleyelim
```
```
bunlar tamam (Android Studio'da aç ve derle adımı için) + bu aşama için neler yapacağım sıfırdan anlat (Git adımı için)
```
```
kullanıcı adı ve emaili de komutlara yazar mısın (GitHub e-posta ayarları ekran görüntüsüyle)
```
```
oluşturduğum repoyu privateden nasıl public yapabilirim
```
**Sonuç / ne değiştirdik:** Gradle iskeleti, Cat/Sighting entity'leri, DAO'lar, AppDatabase, CatRepository, nav graph, boş ekranlar, SPEC.md ve PROMPTS.md oluşturuldu. Android Studio'da Gradle JVM 21 seçildi (JVM 25 uyumsuzluğu). Repo GitHub'a yüklendi ve Ceren'in raw JSON'u okuyabilmesi için public yapıldı.

### [20.12.2026] [Eren] [Claude]
**Amaç:** Takım koordinasyonu: Ceren'in işleri, görev sırası
**Prompt:**
```
ceren kend görevlerinş yapmış mergelemiş şu an projede ne aşamadayız neler eksik (merge diff ekran görüntüleriyle)
```
```
o zama önce cerenin kalan işlerini söyle ben de ona ileteyim
```
```
bu alanları bilerek ingilizce yaptık / genel olarak bu görevlerin sıraları nasıl olmalı projenin mevcut haliyle kimler neyi sırayla yapmalı
```
```
Nehirin durumu belirsiz değil iletişimdeyiz sorun yok
```
**Sonuç / ne değiştirdik:** Mevcut durum ve eksikler çıkarıldı, görev sırası güncellendi. care_guide.json'un İngilizce içeriği bilerek bırakıldı.

### [20.12.2026] [Eren] [Claude]
**Amaç:** Örnek veri, miyav sesi, Nehir'in görevlerinin devralınması
**Prompt:**
```
evet başlayalım
```
```
nehirin görevlerini de şimdi biz yapacağız onun bilgisayarında problem var çözülmesi uzun sürecek
```
**Sonuç / ne değiştirdik:** SeedData (4 örnek kedi, 4 gözlem), MeowPlayer (kedi eklenince miyav sesi). Liste ekranı (RecyclerView, arama, kaydırma gesture'ı), kedi ekleme ekranı (kamera/galeri, FileProvider) yazıldı.

### [20.12.2026] [Eren] [Claude]
**Amaç:** Uygulama dili kararı ve detay ekranı
**Prompt:**
```
bunlar oldu uygulama dilini bilerek mi türkçe yaptın ders dili ingilizce olduğu için inglizce olması gerekmiyor mu ödev pdf'inde bu konuyla ilgili bir şey var mı
```
```
tamam dediğin gibi yapalım önce detay ekranı
```
**Sonuç / ne değiştirdik:** PDF'te dil şartı olmadığı görüldü; önce Türkçe devam edilip sonunda İngilizce (varsayılan) + Türkçe (values-tr) yapılmasına karar verildi. Kedi detay ekranı ve gözlem günlüğü (iki görünüm tipli RecyclerView) yazıldı.

### [20.12.2026] [Eren] [Claude]
**Amaç:** Worker, bakım rehberi ekranı, Lottie, ikon, dil desteği, test raporu
**Prompt:**
```
Olur worker'ı da yaz
```
```
Cerenin işini de yapalım şimdi
```
```
hayır çakışma çıkmadı devam edelim Android studioda nasıl derleyeceğim
```
```
emülatörde sorunsuz çalışıyor android telefonum olmadığı için onu deneyemedim
```
```
ben bu 3 emülatörde çalıştırsam ama sonuçları sen tabloya yazsan olur mu
```
```
testler geçti
```
```
sıralayla devam edeliim
```
**Sonuç / ne değiştirdik:** WorkManager ile günlük mama sıfırlama ve 17:00 hatırlatma bildirimi (elle tetikleme diyaloğuyla), Retrofit ile bakım rehberi ekranı (yükleniyor/hata durumları), Lottie yükleme animasyonu, yeni uygulama ikonu, İngilizce/Türkçe dil dosyaları ve TEST_REPORT.md hazırlandı. Emülatörlerde testler Eren tarafından yapıldı.

> Not: Yukarıdaki kayıtlar Eren'in Claude ile yaptığı konuşmadan derlenmiştir. Sunumdan önce Claude sohbet geçmişinden eksik veya tarihi belirsiz kayıt kalmadığını kontrol edin.

### [18.12.2026] [Ceren] [Gemini]
**Amaç:** `network/` katmanı için Retrofit + Moshi kurulumunun SPEC.md kurallarına uygun şekilde kontrol edilmesi.
**Prompt:**
Kampüs Kedileri projesinde network/ paketini oluşturuyorum. SPEC.md'de Retrofit + Moshi (KSP codegen) kullanmamız isteniyor. JSON verisi çekecek CareGuideItem, CareGuideApi ve RetrofitClient yapısını nasıl kurmalıyım?

**Sonuç / ne değiştirdik:** Önerilen yapı projeye eklendi. Projede reflection yerine Moshi codegen (`@JsonClass(generateAdapter = true)`) kullanıldığı tespit edilerek `KotlinJsonAdapterFactory` kaldırıldı. Örnek JSON dosyası GitHub'a yüklendi ve private repo token sorunu fark edilerek `BASE_URL` temizlendi.