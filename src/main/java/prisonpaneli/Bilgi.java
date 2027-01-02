package prisonpaneli;

/** Ayarlarda ve canlı önizlemede gösterilen kısa açıklamalar. */
final class Bilgi {
    static String metni(String ad) {
        return switch(ad) {
            case "Rakipler" -> "Üst ve alt sıradaki oyuncuları ve farklarını gösterir.";
            case "Sol üst","Sağ üst" -> "Sıralama panelini diğer üst köşeye taşır.";
            case "Sıralama" -> "Liste 10 dk, kontrol 5 dk. + yükseliş, - düşüş, ~ eski veri. Ayrıntı için satıra gel.";
            case "Ses","Konuşanları göster" -> "Sesli sohbette konuşanların listesini açar. Mikrofonu etkilemez.";
            case "Beni de göster" -> "Kapalıyken konuştuğunda kendi adın görünmez.";
            case "Oyuncu yüzleri" -> "İsimlerin yanında oyuncu yüzlerini gösterir.";
            case "Ses göstergesi" -> "Konuşma sırasında ses simgesini gösterir.";
            case "İsim arka planı" -> "İsimlerin arkasına koyu bir zemin ekler.";
            case "Gelişmiş" -> "Voice Chat Visualizer ayarlarını açar.";
            case "Görünüm" -> "Panelin konumunu, boyutunu ve arka planını değiştir.";
            case "Arka plan" -> "Panelin opaklığını %30 ile %100 arasında ayarlar.";
            case "Vuruş grafiği" -> "Son 10 vuruşun renkli grafiğini gösterir.";
            case "Panel" -> "Oyun ekranında görmek istediğin bilgileri seç.";
            case "Sohbet" -> "Açık duyurular sohbette görünür. Kapalı olanlar gizlenir.";
            case "Hedefler" -> "Sayıları 100K, 2M veya 1.5B biçiminde de yazabilirsin.";
            case "HUD" -> "Ana paneli oyunda gösterir. Önizleme her zaman açık kalır.";
            case "Vuruş kalitesi" -> "Büyü koşullarını, son vuruşları ve saniyedeki blok sayısını gösterir.";
            case "Hızlı Kazma" -> "Hızlı Kazma etkisi aktifken kalan süreyi gösterir.";
            case "Türkiye saati" -> "Panelin altında İstanbul saatini gösterir.";
            case "Rütbe" -> "Sonraki rütbe için gereken blokları ve para açığını gösterir.";
            case "Prestij" -> "Prestije kalan süreyi, masrafı ve 100. prestij tahminini gösterir.";
            case "Asistan" -> "Prestijden önce ayıracağın ve yan hesaptan alacağın miktarları hesaplar.";
            case "Mücevher" -> "Mevcut mücevher bakiyeni panelde gösterir.";
            case "Kazanç / dk" -> "Para, jeton, ruh ve mücevher kazancını dakika başına gösterir.";
            case "Etkinlikler" -> "Aktif ve yaklaşan etkinliklerin kalan sürelerini gösterir.";
            case "HUD Düzeni" -> "AesirMC düzenleyicisinde Prisonum panelini sürükle ve Bitti’ye bas.";
            case "Köşe","Konum" -> "Her tıklamada dört köşe arasında geçiş yapar.";
            case "Boyut" -> "Paneli %10 adımlarla boyutlandırır. %150 sonrasında %50’ye döner.";
            case "Adımı vurgula" -> "Sohbette kullanıcı adın geçtiğinde mesajı öne çıkarır.";
            case "Adım geçince ses çal" -> "Adımı vurgula açıkken adın geçerse kısa bir ses çalar.";
            case "Çekiç seviyesi" -> "Asistanın ve vuruş kalitesi kontrolünün kullanacağı Çekiç hedefi.";
            case "Tetikleme seviyesi" -> "Tetikleme büyüsü bu seviyenin altındaysa panel seni uyarır.";
            case "İyi vuruş eşiği" -> "Tek vuruşta bu kadar blok kırarsan grafik yeşil görünür.";
            case "Mücevher rezervi" -> "Prestij öncesi aktarım hesabında sende kalacak mücevher miktarı.";
            case "Ruh rezervi" -> "Prestij öncesi aktarım hesabında sende kalacak maden ruhu.";
            case "Ek para payı (%)" -> "Prestij ücretine eklenecek yedek pay. 10 yazarsan %10 fazlası ayrılır.";
            case "Yan hesap adı" -> "Bu oyuncu adıyla oynarken prestij asistanı gösterilmez.";
            case "Sıfırla" -> "Tüm tercihleri varsayılana döndürür. Ölçüm geçmişin korunur.";
            case "Kaydet" -> "Tercihlerini kaydeder ve önceki ekrana döner. ESC de aynı işi yapar.";
            case "Oyuncu" -> "Oyuncu modelini ve kişisel istatistiklerini görüntüle.";
            case "Önizleme" -> "Canlı panele geri dön. Satırların üzerine gelerek ayrıntıları oku.";
            case "↑","↓" -> "Listeyi kaydır. Fare tekerleğini de kullanabilirsin.";
            case "Rütbe duyuruları" -> "Oyuncuların rütbe atlama mesajlarını gösterir.";
            case "Ana damar duyuruları" -> "Ana damar bulunduğunda gelen duyuruları gösterir.";
            case "Savaş ve kolezyum" -> "PvP madeni ve kolezyum bildirimlerini gösterir.";
            case "Eşya temizliği" -> "Yerdeki eşyaların temizlenme uyarılarını gösterir.";
            case "Sandık açılışları" -> "Diğer oyuncuların sandık açma mesajlarını gösterir.";
            default -> ad;
        };
    }
    static String satir(String ad,String bolum,boolean baslik) {
        if(baslik) {
            if(ad.startsWith("PRESTİJ ")) return metni("Prestij");
            if(ad.startsWith("MÜCEVHER")) return metni("Mücevher");
            return metni(switch(ad) {
                case "VURUŞ KALİTESİ" -> "Vuruş kalitesi";
                case "HIZLI KAZMA" -> "Hızlı Kazma";
                case "DAKİKALIK KAZANÇ" -> "Kazanç / dk";
                case "ETKİNLİK" -> "Etkinlikler";
                case "PRESTİJDEN ÖNCE YOLLA","YAN HESAPTAN AL" -> "Asistan";
                default -> "Rütbe";
            });
        }
        if(bolum.equals("DAKİKALIK KAZANÇ")) return ad+" için hesaplanan dakikalık değişim.";
        if(bolum.equals("ETKİNLİK")) return "Etkinliğin başlamasına veya bitmesine kalan süre.";
        if(bolum.contains("YOLLA") || bolum.contains("HESAPTAN")) return metni("Asistan");
        return switch(ad) {
            case "Son 10","Ortalama (10)" -> "Son 10 vuruş. Yeşil hedefe ulaştın, sarı %70 ve üstü, kırmızı %70 altı.";
            case "Son vuruş" -> "Son vuruşta kırdığın blok sayısı ve vuruş hedefin.";
            case "Canlı hız" -> "Son 10 saniyede saniye başına kırdığın blok sayısı.";
            case "En iyi" -> "Bu oturumdaki en yüksek ölçülmüş blok hızı.";
            case "Kırdığın" -> "Bu prestijde kırdığın bloklar ve gereken toplam.";
            case "Tahmini süre" -> "Mevcut kazma hızınla prestij hedefine kalan süre.";
            case "Gidecek para" -> "Kalan rütbelerin ve prestijin toplam bedeli.";
            case "Prestij 100" -> "100. prestije kadar kalan süre veya prestij sayısı.";
            case "Kalan" -> metni("Hızlı Kazma");
            case "Kalan blok","Süre","Para" -> metni("Rütbe");
            default -> metni("Vuruş kalitesi");
        };
    }
}
