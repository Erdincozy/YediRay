# YediRay Android Kabuğu (WebView Shell)

YediRay HTML uygulamasını kendi WebView kabuğumuzla paketler. Appmint izi yoktur.

- Paket: com.istanbul.yediray.maps
- Sürüm: 7.14.35 (versionCode 71435)
- İkon: Y işareti Dinle mavisi (#007AFF); şekil ve harita zemini aynı, açık/koyu açılış ekranları da mavi Y taşır.
- Açılış ekranı: sistem açık/koyu moduna göre iki görsel (drawable + drawable-night).
- İzinler: INTERNET, konum (fine/coarse), bildirim, titreşim, wake lock, güncelleme kurulumu (REQUEST_INSTALL_PACKAGES). Rozet izinleri yok.
- Bildirim köprüsü: HTML Notification API'si native bildirime çevrilir (YediRayNative JS arayüzü).
- Dış bağlantılar (Google/Yandex/tarife/mailto) sistemde açılır.
- Geri tuşu: WebView geçmişi, sonra çıkış.
- Pusula kalibrasyonu: manyetik sensör doğruluğu köprüden HTML’e iletilir (startCompassAccuracy/getCompassAccuracy).
- Güncellemeler: Ayarlar > Güncellemeler; GitHub Releases (Erdincozy/YediRay) denetimi, otomatik denetle (varsayılan açık, 6 saatte bir) ve otomatik indir (varsayılan kapalı) seçenekleri. İndirilen APK paket/sürüm/imza doğrulamasından geçmeden kurulamaz; Android son kurulum onayını yine kullanıcıya sorar.

## Derleme
YR_STORE_PASSWORD ortam değişkeniyle: ./gradlew assembleRelease
Keystore: yediray-shell-release.keystore (alias: yediray). Şifre bu pakette YOKTUR, ayrı saklanır.
İmza Appmint sürümünden farklıdır: eski uygulama kaldırılmadan üstüne kurulamaz, ayarlar sıfırlanır.
Güncellemeler aynı keystore ile imzalanmalıdır; keystore'u özel tutun.
