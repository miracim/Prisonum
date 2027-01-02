<p align="center"><img src="docs/banner.svg" alt="Prisonum" width="800"></p>

# Prisonum

AesirMC Prison için Fabric istemci modu (Minecraft 1.21.11). Yalnızca ekranda bilgi gösterir.

Developed by miracim.

## Ne yapar

- **Rütbe ve prestij paneli:** Sıradaki rütbe için kalan blok ve para, prestij ilerlemesi, tahmini süre, Prestij 100 tahmini.
- **Vuruş kalitesi:** Son vuruşta kırılan blok sayısı, son 10 vuruşun ortalaması, canlı blok/sn. Çekiç ve Tetikleme büyü seviyesi hedefin altındaysa uyarır.
- **Hızlı Kazma sayacı:** Perk aktifken kalan süre.
- **Prestij asistanı:** Prestijden önce elde tutulacak mücevher, maden ruhu ve para hesabı.
- **Sohbet filtresi:** Seçilen duyuruları gizler, adın geçince mesajı vurgular.
- **Türkiye saati** ve isteğe bağlı etkinlik saatleri.
- **O → Sıralama** ile 30 kategoriden en fazla altısını seç. Sol veya sağ üstteki panelde sıranı, miktarını ve ilk 100 listesindeki rakiplerini gör. Yaklaşık farklar ~ ile işaretlenir.
- **O → Ses** ve **V → Prisonum · Konuşanlar** üzerinden konuşmacı listesini düzenle. Bu bölüm Simple Voice Chat ve Voice Chat Visualizer ile çalışır. Boyut, konum ve görünüm ayarları Voice Chat Visualizer’a kaydedilir.

## Ne yapmaz

- Oyuncu yerine tuşa basmaz, tıklamaz, zıplamaz, yürümez.
- Komut ya da sohbet mesajı göndermez.
- Bağlantı koptuğunda kendi kendine yeniden bağlanmaz.
- Duvar arkasını ya da cevherleri göstermez (X-ray yok), başka oyuncuların konumunu göstermez.

## Hangi verileri okur

- Sağdaki skor tablosu (rütbe, prestij, para, jeton, maden ruhu, mücevher).
- Sunucudan gelen sohbet mesajları (madencilik özeti, perk mesajları, büyü seviyeleri).
- Sunucunun gönderdiği blok değişiklikleri: kırılan blok sayısını saymak için. Bkz. `src/main/java/prisonpaneli/mixin/BlokMixin.java`. Bu mixin hiçbir şeyi değiştirmez, sadece sayar.

Ayarlar `config/prison-paneli.json` dosyasına yazılır. Prison’da sıralama paneli varsayılan olarak açıktır. Mod, takip edilen kategoriler için yaklaşık 5 dakikada bir oyuncu adını ve kategori kodunu `prison.aesirmc.com` adresine gönderir. Sitenin listesi 10 dakikada bir güncellenir. Otomatik sorguları O → Sıralama bölümündeki Sıralama anahtarıyla kapatabilirsin. Bir satırın üzerinde beklemek ayrıca önizleme sorgusu başlatabilir.

## AesirMC istemcisiyle uyum

AesirMC istemcisi yüklüyse mod, panelini istemcinin HUD düzenleyicisine ekler ve ESC menüsüne "Prison Ayarları" düğmesi koyar (`HudKoprusu.java`, `Duraklatma.java`, `PrisonHud.java`). Bu bağlantı Java yansıması (reflection) ile kurulur. İstemcinin kodu bu depoda yok: `src/aesirApi` içindeki üç dosya yalnızca derleme için boş tanımlardır ve JAR'a girmez.

## Derleme

Java 21 gerekir.

```
./gradlew build
```

Çıktı: `build/libs/prisonum-<sürüm>+1.21.11.jar`

## Katkıda bulunanlar

@miracim projeyi geliştiriyor.

## Lisans

[MIT](LICENSE). Kodu kullanabilir, değiştirebilir ve paylaşabilirsin; telif satırı ve lisans metni kalmalı.
