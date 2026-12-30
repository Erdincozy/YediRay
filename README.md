<p align="center">
  <img src="screenshots/icon.png" alt="YediRay" width="120">
</p>

# YediRay

**İstanbul'da metro, Metrobüs, tramvay, Marmaray, füniküler, teleferik ve vapurla en hızlı A–B rotası — tek dosyada, reklamsız ve ücretsiz.**

YediRay, İstanbul toplu taşımasının raylı sistem ve deniz ulaşımı kısmını tek haritada birleştiren kişisel bir projedir. Nereden nereye gideceğinizi seçersiniz; uygulama en hızlı rotayı, aktarmaları, yürüyüş adımlarını, tahmini süreyi ve İstanbulkart ücretini adım adım gösterir. İstasyona uzak bir noktadaysanız sizi en yakın durağa uzun uzun yürütmek yerine, hedefinize gerçekten giden İETT otobüsünü veya minibüsü rotanın ilk/son adımı yapar.

Hesap gerekmez, reklam yoktur, uygulama içi satın alma yoktur.

**Güncel sürüm: v7.14.36** (30 Aralık 2026)

## Ekran Görüntüleri

| Ana ekran | Rota |
|---|---|
| ![Ana ekran](screenshots/ana-ekran.jpg) | ![Rota](screenshots/rota.jpg) |
| **Ayarlar** | **Açılış** |
| ![Ayarlar](screenshots/ayarlar.jpg) | ![Açılış](screenshots/acilis.jpg) |
| **Sesli yürüyüş navigasyonu** | |
| ![Sesli yürüyüş navigasyonu](screenshots/yuruyus-navigasyonu.jpg) | |

## Kapsam

- **49 hat:** Metro (M1A, M1B, M2, M2S, M3, M4, M5, M6, M7, M8, M9, M11, M12), Metrobüs (44 durak), tramvay (T1–T6), Marmaray ve banliyö (B1, B2), füniküler ve teleferik (F1, F2, F3, F4, TF1, TF2) ve 21 vapur hattı (V1–V21)
- **300'den fazla istasyon ve iskele**, gerçek konumlarıyla haritada
- Hat seçildiğinde haritada yalnızca o hattın işaretleri ve etiketleri görünür; hat çipleriyle hızlı geçiş yapılır
- İstasyona dokununca açılan baloncuktan o istasyonu A (başlangıç) veya B (hedef) yapabilirsiniz

## Rota

- **En hızlı rota + alternatifler:** En hızlı seçeneğin yanında az aktarmalı gibi alternatifler de sunulur
- Adım adım tarif: hangi hatta, hangi yönde, kaç durak, nerede inilecek, aktarma yürüyüşü kaç dakika
- Tahmini kalkış saatleri, toplam süre ve varış saati
- Şimdi kalkış veya saat seçerek planlama; canlı saat göstergesi
- **Dinle:** Rotanın tamamını sesli okur
- Favoriler ve son aramalar; yanlış seçilen A/B durağı yana kaydırarak temizlenir (Geri Al ile geri getirilir)
- İstasyon, iskele, semt ve adres araması; konumunuzdan en yakın istasyonlar önerilir

## Otobüs ve Minibüs Beslemesi

Raylı istasyona uzak bir noktadan başlıyorsanız veya hedefiniz istasyona uzaksa YediRay sizi yürütmek yerine otobüs/minibüsle besler:

- **İETT otobüsleri:** 761 hat, 13.454 durak, 2.782 güzergâh çeşidi uygulama içinde gömülüdür. En yakın durak değil, hedef istasyonunuza gerçekten giden ve doğru yöndeki otobüs seçilir
- **Ana güzergâh önceliği:** Belirli saatlerde işleyen kol/depar seferleri ana güzergâha tercih edilmez; depar seçilmek zorunda kalınırsa ekranda ve sesli tarifte açıkça uyarılır
- Doğrudan otobüs yoksa **bir aktarmalı** otobüs rotası da aranır
- **Canlı otobüs bilgisi:** İETT servisi cevap verdiğinde bir sonraki otobüsün kaç dakika / kaç durak geride olduğu gösterilir, otobüs haritada mavi işaretle izlenir (servise bağlıdır, her zaman cevap gelmeyebilir)
- **Minibüs:** İBB açık verisinden 156 minibüs hattı önerisi
- Otobüs bulunamazsa Google ve Yandex'te otobüs arama butonları sunulur
- Yürüyüş mesafeleri yol üzerinden hesaplanır; çevrimdışı durumda tahmini mesafe kullanılır

> ⚠️ **Ücret notu:** Ücret kutusu yalnızca YediRay hatlarını (metro, Metrobüs, tramvay, Marmaray, füniküler, teleferik, vapur) kapsar. Otobüs/minibüs binişleri ve aktarmaları dahil değildir; rota otobüs/minibüs adımı içeriyorsa uygulama bunu ücret kutusunun üstünde kırmızı uyarıyla belirtir.

## Ücret

- İstanbulkart tarifesine göre **tahmini ücret**, aktarma indirimleriyle birlikte adım adım dökümüyle
- Tam, öğrenci ve indirimli kart türleri
- Ücretler Metro İstanbul'un resmi servisinden otomatik kontrol edilir; zam gelirse aktarma/mesafe/vapur ücretleri oranla güncellenip tahmini olarak işaretlenir, kimse dosya güncellemek zorunda değildir
- Kendi tarife ekranı vardır; harici bağlantı İETT resmi ücret tarifesi sayfasına gider, PDF açılmaz
- Ücretler tahminidir; resmi bilgi için İETT tarifesi esastır

## Sesli Yürüyüş Navigasyonu

Durağa yürürken, aktarma yürüyüşlerinde ve varışta son adımda:

- **Navigasyonu başlat** butonuyla adım adım sesli yönlendirme (Türkçe), dönüş okları ve kalan mesafe/süre
- Harita baktığınız yöne döner; dururken pusula, yürürken GPS yönü kullanılır
- Rotadan saparsanız yeniden rota çizilir; varışta bilgi kartı çıkar
- Yanlış yerden başlatma koruması: Adımın başlangıcından uzaktaysanız uygulama uyarır ve sesli başlatma yerine önizleme sunar
- **Pusula kalibrasyonu:** İlk kullanımda ve doğruluk düştüğünde şekil-8 hareketiyle kalibrasyon ekranı açılır; Ayarlar'dan da elle çalıştırılabilir

## Duyurular ve İşletme Saatleri

- **Canlı Metro İstanbul duyuruları:** Uygulamaya gömülü değildir, her seferinde güncel çekilir ve son kontrol saati gösterilir; okunmamış duyurular rozetle işaretlenir, bildirim gönderilir
- **İşletme saatleri:** Hatların çalışma düzenini (normal/gece) gösterir; çalışan istasyon saati simgesiyle açılır
- Çalışma saati filtresi kullanıcı seçimidir, varsayılanı kapalıdır; kapalı hatlar rotada uyarıyla gösterilir

## Harita ve Arayüz

- Gerçek harita üzerinde hatlar, istasyonlar ve rota; konum noktası ve takip modu, pusula ile yöne çevirme, 3B görünüm
- **Çevrimdışı şematik harita:** İnternet kesildiğinde gerçek ilçe sınırlarıyla şematik harita devreye girer; arama, rota hesabı ve ayarlar çalışmaya devam eder
- Açık ve koyu tema; telefon dik/yatay ve tablet düzenlerine uyum
- **Liquid Glass tasarım:** Ayarlar'daki anahtarlar ve Navigasyonu başlat butonları mavi camdır; anahtara basıp sürükleyince topuz berrak cama döner. Chromium tabanlı tarayıcı ve WebView'da gerçek kenar kırılması, Safari/Firefox'ta buzlu cam görünümü çalışır. Anahtarlar hem dokunarak hem sürükleyerek açılıp kapanır
- YediRay'in Y işareti uzun süre İstanbul çinilerinin turkuazını taşıdı; bugün Dinle/Küçült düğmelerinin mavisiyle, çininin öbür rengiyle devam ediyor

## Ayarlar

Ana ekranda YediRay logosuna dokunmak Ayarlar'ı açar:

- Taşıma türü anahtarları: Deniz Ulaşımı, Metrobüs, Metro, Tramvay, Marmaray & Banliyö, Füniküler & Teleferik
- Sesli Yönlendirme ve Otobüs/Minibüs Önerisi anahtarları
- Hazır seçimler: Tümü, Sadece Raylı, Sadece Metro, Sadece Metrobüs, Vapursuz, Metrobüssüz
- Bildirimler, Pusula Kalibrasyonu, İşletme Saatleri, Duyurular, Ücretlendirme, Destek
- **Güncellemeler (APK):** Otomatik Denetle varsayılan açık, Otomatik İndir varsayılan kapalıdır. İndirilen APK paket, sürüm ve imza doğrulamasından geçmeden kurulamaz; son kurulum onayını Android yine size sorar

## Kurulum

### Android (APK)

1. [Releases](https://github.com/Erdincozy/YediRay/releases) sayfasından güncel `YediRay-v7.14.36.apk` dosyasını indirin
2. Dosyayı açıp kurun; eski sürümün üstüne kurulursa ayarlarınız ve verileriniz korunur
3. Uygulama konum ve bildirim izni ister: konum en yakın istasyon ve yürüyüş navigasyonu için, bildirim yeni duyurular için kullanılır

### Tek dosya HTML

`YediRay.html` dosyasını modern bir tarayıcıda açmak yeterlidir; uygulamanın tamamı bu tek dosyanın içindedir, kurulum gerekmez. iPhone'da Safari ile açıp Paylaş → Ana Ekrana Ekle diyerek uygulama gibi kullanabilirsiniz (Chrome'dan ana ekrana uygulama olarak eklenemez).

## Gizlilik

- Hesap yok, reklam yok, analitik/izleme yok
- Konumunuz cihazda kullanılır; en yakın istasyon ve navigasyon hesabı telefonda yapılır
- İnternet, canlı duyurular, canlı otobüs bilgisi, harita karoları ve yürüyüş rotası gibi canlı servisler için kullanılır; bu servisler çalışmazsa uygulama gömülü veriyle devam eder

## Veri Kaynakları

- Hat geometrileri ve istasyon konumları: [OpenStreetMap](https://www.openstreetmap.org/)
- İETT durak/güzergâh ve minibüs verileri: İBB Açık Veri (GTFS)
- Duyurular: Metro İstanbul servisleri (çalışma anında çekilir)
- Vapur seferleri: Şehir Hatları tarifesi
- Ücretler: Metro İstanbul resmi ücret servisi ve İETT ücret tarifesi
- Yürüyüş rotaları: OSRM (OpenStreetMap tabanlı)

Veri kaynakları kendi lisanslarına tabidir. Sefer saatleri ve ücretler bilgilendirme amaçlıdır; resmi duyurular için ilgili kurumların kanallarını takip edin.

## Bilinen Sınırlar

- Süre, kalkış ve ücret bilgileri tahmindir; sefer iptalleri ve yoğunluk hesaba katılmaz
- Canlı otobüs bilgisi İETT servisinin cevabına bağlıdır; cevap gelmezse yalnızca planlanan bilgi gösterilir
- 🚧 rozetli istasyonlar (Atakent, SBÜ Hastanesi) henüz hizmete açılmamıştır; rota hesabında işaretlenerek gösterilir
- B2 banliyö hattına ara verilmiştir, rotaya dahil edilmez

## v7.14.36 Yenilikleri (30 Aralık 2026)

- Ücret tarifesi PDF tuşu kaldırıldı; PDF açarken oluşan boş ekran/çökme sorunu giderildi
- Yerine uygulamanın kendi tarife ekranı geldi: ilk biniş ve aktarma ücretleri tablo hâlinde, son kontrol zamanı ile
- Ücretler Metro İstanbul'un resmi servisinden otomatik kontrol edilir; zam gelirse diğer ücretler oranla güncellenir
- Harici tarife bağlantısı İETT resmi ücret tarifesi sayfasına gider

## Geliştirme

- `YediRay.html` — uygulamanın kendisi (arayüz, rota hesabı, hat/istasyon/otobüs verisi)
- `android-shell/` — HTML'i saran ince Android WebView kabuğu (açılış ekranı, konum/bildirim/ses/pusula köprüleri, güncelleme sistemi)

Kabuk derleme:

```bash
cd android-shell
./gradlew assembleRelease
```

İmzalama için kendi keystore'unuzu oluşturup `YR_STORE_PASSWORD` ortam değişkenini ayarlayın. Bu repoda imza anahtarı bulunmaz.

## Destek

Uygulama içindeki Ayarlar → Destek ekranından geliştiriciye e-posta gönderebilirsiniz.

## Telif ve Kullanım Şartları

© 2026 Erdinç Özyıldırım. YediRay'in yazılımı, tasarımı, adı ve görselleri sahibine aittir. Kişisel ve ücretsiz kullanım için sunulmaktadır. Sahibinin yazılı izni olmadan kopyalanamaz, değiştirilemez, başka bir adla dağıtılamaz, satılamaz veya ticari bir ürünün parçası olarak kullanılamaz. Tüm hakları saklıdır.
