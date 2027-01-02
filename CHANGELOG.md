# Değişiklikler

## 3.0.0

Minecraft 1.21.11 · Fabric · Java 21. Fabric API gerekir.

### Kurulum
Oyunu kapat, eski Prisonum JAR dosyasını kaldır ve `prisonum-3.0.0+1.21.11.jar` dosyasını `mods` klasörüne koy. Mevcut ayarlarını ve ölçüm geçmişini korumak için `config/prison-paneli.json` dosyasını bırak.

### v1.0.0’dan bu yana
- **Sıralama paneli** aylık blok, mücevher, maden ruhu ve jeton değerlerini gösterir. O → Sıralama menüsünden 30 kategori arasından altı tanesini takip edebilirsin. Takibe almadan önizlemek için satırın üzerinde bekle.
- **Rakipler** seçeneği üst sıraya kalan miktarı ve arkandaki oyuncuyla yaklaşık farkı gösterir. Rakip adları ilk 100 listesiyle sınırlıdır. Site bir sıra yayımlamazsa panel bunu belirtir.
- **Sesli sohbet** için O → Ses veya V → Prisonum · Konuşanlar yolunu kullan. Kendi adını gizleyebilir, boyutu ve konumu değiştirebilirsin. Bu özellik Simple Voice Chat ve Voice Chat Visualizer gerektirir. Diğer özellikler bu iki mod olmadan da çalışır.
- **Vuruş paneli** son vuruşu hedefle yan yana gösterir. Renkli başlıklar ve son vuruş işareti eklendi. Panel metinleri saniyede en fazla 10 kez hesaplanır.

### Veri kullanımı
Prison’da sıralama paneli varsayılan olarak açıktır. Mod, takip edilen kategoriler için yaklaşık 5 dakikada bir oyuncu adını ve kategori kodunu `prison.aesirmc.com` adresine gönderir. Sitenin listesi 10 dakikada bir güncellenir. Otomatik sorguları O → Sıralama bölümündeki Sıralama anahtarıyla kapatabilirsin. Bir satırın üzerinde beklemek ayrıca önizleme sorgusu başlatabilir.

### Katkıda bulunanlar
- @miracim — proje, tasarım ve oyun içi geri bildirim

## 1.0.0 (30 Aralık 2026)

İlk kararlı sürüm. Minecraft 1.21.11, Fabric.

- Rütbe ve prestij paneli: kalan blok, para, tahmini süre, Prestij 100 tahmini
- Vuruş kalitesi: son vuruş, son 10 vuruş ortalaması ve grafiği, canlı blok/sn, Çekiç ve Tetikleme seviye uyarısı
- Hızlı Kazma geri sayımı
- Prestij asistanı: prestijden önce elde tutulacak mücevher, maden ruhu ve para
- Sohbet filtresi ve adın geçince vurgu
- Türkiye saati, etkinlik saatleri
- O tuşuyla açılan ayar ekranı: Panel, Görünüm, Sohbet, Hedefler, Oyuncu
- AesirMC istemcisinin HUD düzenleyicisi ve ESC menüsüyle uyum

Mod yalnızca ekranda bilgi gösterir. Tuşa basmaz, komut göndermez, kendi kendine bağlanmaz.
