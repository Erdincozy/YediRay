# YediRay

İstanbul raylı sistem ve deniz ulaşımı için tek dosyalık, hızlı A–B rota uygulaması.
Metro, Metrobüs, tramvay, Marmaray, füniküler, teleferik ve vapur hatlarını tek haritada birleştirir; en hızlı rotayı, aktarmaları, yürüyüş adımlarını ve tahmini ücreti gösterir.

## Özellikler

- **49 hat:** Metro (M1–M12), Metrobüs, tramvay, Marmaray, füniküler, teleferik ve 21 vapur hattı (V1–V21)
- **Canlı duyurular:** Metro İstanbul duyuruları çalışma anında çekilir, son kontrol saati gösterilir; okunmamış duyurular rozetle işaretlenir
- **Sesli yürüyüş navigasyonu:** Durağa yürürken adım adım sesli yönlendirme, pusula + GPS yön birleşimi (dururken pusula, yürürken GPS), harita baktığınız yöne döner
- **Çevrimdışı şematik harita:** İnternet kesildiğinde gerçek ilçe sınırlarıyla şematik harita devreye girer
- **Minibüs önerisi:** Uzak konumlar için İBB açık verisinden minibüs hattı ve en yakın durak önerisi
- **Ücret tahmini:** İstanbulkart tarifesine göre tahmini ücret; resmi tarife bağlantısı ve elle ücret düzenleme
- Favoriler, son aramalar, açık/koyu tema, hat seçince yalnızca o hattın işaretlerini gösterme
- Çalışma saatleri filtresi (kullanıcı seçimine bağlı, varsayılan kapalı)

## Ekran Görüntüleri

| Ana ekran | Rota |
|---|---|
| ![Ana ekran](screenshots/ana-ekran.jpg) | ![Rota](screenshots/rota.jpg) |
| **Sesli yürüyüş navigasyonu** | **Açılış** |
| ![Sesli yürüyüş navigasyonu](screenshots/yuruyus-navigasyonu.jpg) | ![Açılış](screenshots/acilis.jpg) |

## Kurulum

### APK (Android)

Sürümler sayfasından APK dosyasını indirip kurun. Uygulama konum ve bildirim izni ister:
konum, durağa yürüyüş navigasyonu ve en yakın durak için; bildirim, yeni duyurular için kullanılır.

### HTML (tek dosya)

`YediRay.html` dosyasını herhangi bir modern tarayıcıda açmak yeterlidir; kurulum gerekmez.
Uygulamanın tamamı bu tek dosyanın içindedir.

## Geliştirme

- `YediRay.html` — uygulamanın kendisi (arayüz, rota hesabı, hat/istasyon verisi)
- `android-shell/` — HTML'i saran ince Android WebView kabuğu (açılış ekranı, konum/bildirim/ses köprüleri)

Kabuk derleme:

```bash
cd android-shell
./gradlew assembleRelease
```

İmzalama için kendi keystore'unuzu oluşturup `YR_STORE_PASSWORD` ortam değişkenini ayarlayın.
Bu repoda imza anahtarı bulunmaz.

## Veri Kaynakları

- Hat geometrileri ve istasyon konumları: [OpenStreetMap](https://www.openstreetmap.org/)
- Duyurular ve istasyon bilgileri: İBB / Metro İstanbul servisleri (çalışma anında çekilir)
- Vapur seferleri: Şehir Hatları kış tarifesi
- Minibüs hat ve durakları: İBB Açık Veri
- Ücretler: TUHİM İstanbulkart tarifesi (uygulamadaki değerler tahminidir)

Veri kaynakları kendi lisanslarına tabidir. Sefer saatleri ve ücretler bilgilendirme amaçlıdır;
resmi duyurular için ilgili kurumların kanallarını takip edin.

## Lisans

Bu kişisel bir projedir; ayrıca belirtilmedikçe tüm hakları saklıdır.


## Telif ve Kullanım Şartları

Geliştiricilere ve firmalara duyuru: YediRay'in yazılımı, tasarımı, adı ve görselleri sahibine aittir. Program, kişisel ücretsiz kullanım için sunulmuştur. Sahibinin yazılı izni olmaksızın programın tamamı veya bir bölümü kopyalanamaz, değiştirilemez, başka adla dağıtılamaz, satılamaz ve ticari bir ürünün parçası olarak kullanılamaz. Bu hükümlere aykırı kullanım halinde yasal haklar saklıdır. © 2026 Erdinç Özyıldırım. Tüm hakları saklıdır.
