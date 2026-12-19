# YediRay Android Kabuğu (WebView Shell)

YediRay HTML uygulamasını kendi WebView kabuğumuzla paketler. Appmint izi yoktur.

- Paket: com.istanbul.yediray.maps
- Sürüm: 7.14.17 (versionCode 71417)
- İkon: Appmint APK'sından birebir alındı (piksel aynı), değiştirilmedi.
- Açılış ekranı: sistem açık/koyu moduna göre iki görsel (drawable + drawable-night).
- İzinler: INTERNET, konum (fine/coarse), bildirim, titreşim, wake lock. Rozet izinleri yok.
- Bildirim köprüsü: HTML Notification API'si native bildirime çevrilir (YediRayNative JS arayüzü).
- Dış bağlantılar (Google/Yandex/tarife/mailto) sistemde açılır.
- Geri tuşu: WebView geçmişi, sonra çıkış.

## Derleme
YR_STORE_PASSWORD ortam değişkeniyle: ./gradlew assembleRelease
Keystore: yediray-shell-release.keystore (alias: yediray). Şifre bu pakette YOKTUR, ayrı saklanır.
İmza Appmint sürümünden farklıdır: eski uygulama kaldırılmadan üstüne kurulamaz, ayarlar sıfırlanır.
Güncellemeler aynı keystore ile imzalanmalıdır; keystore'u özel tutun.
