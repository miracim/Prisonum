package prisonpaneli;

import net.minecraft.client.gui.GuiGraphics;

/** AesirMC istemcisinin duraklatma menüsüne uyan renkler ve çizim yardımcıları. */
final class Tema {
    static final int ZEMIN = 0xEE1C1914, KART = 0xFF272019, KART_UST = 0xFF352A20, ICERI = 0xFF15110E;
    static final int KENAR = 0xFF4B3D2A, KENAR_ACIK = 0xFF6A5C48;
    static final int TURUNCU = 0xFFF26B1D, TURUNCU_ACIK = 0xFFFF8A3D, KOYU_YAZI = 0xFF1A120B;
    static final int ALTIN = 0xFFE0A93E, KREM = 0xFFF7F1E6, GRI = 0xFFBEAF9B, SOLUK = 0xFF9B8D79;
    static final int KIRMIZI = 0xFFFF6265, YESIL = 0xFF7EEC79, MAVI = 0xFF43D7FF, MOR = 0xFFDA83FF, SARI = 0xFFFFD45A;
    static final int PARA=0xFF64FF63, JETON=0xFFFFFF57, RUH=0xFF60FFFF, TAS=0xFFFF70F6;
    static final int CUBUK_ZEMIN = 0xFF2B251E;

    /** Dolgu + 1 piksellik kenar. */
    static void kutu(GuiGraphics g, int x, int y, int w, int h, int dolgu, int kenar) {
        g.fill(x, y, x + w, y + h, kenar);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, dolgu);
    }
    static void yuzey(GuiGraphics g,int x,int y,int w,int h,int fon,int cizgi) {
        g.fill(x+1,y,x+w-1,y+h,cizgi);
        g.fill(x,y+1,x+w,y+h-1,cizgi);
        g.fill(x+1,y+1,x+w-1,y+h-1,fon);
    }
    static void pencere(GuiGraphics g,int x,int y,int w,int h) {
        g.fill(x+2,y+3,x+w+2,y+h+3,0x70000000);
        yuzey(g,x,y,w,h,0xFF19140F,0xFF4A3B27);
        g.fillGradient(x+1,y+1,x+w-1,y+33,0x443D2B1B,0x003D2B1B);
    }
    static int ton(String ad) {
        if(ad.contains("Mücevher") || ad.contains("mücevher")) return TAS;
        if(ad.contains("ruh") || ad.startsWith("Ruh")) return RUH;
        if(ad.contains("Prestij")) return MOR;
        if(ad.contains("Jeton")) return JETON;
        if(ad.contains("Para") || ad.contains("para")) return PARA;
        if(ad.contains("Rütbe")) return ALTIN;
        if(ad.contains("Vuruş") || ad.contains("vuruş") || ad.contains("hesap")) return MAVI;
        return switch(ad) {
            case "Hızlı Kazma","Kazanç / dk" -> YESIL;
            case "Etkinlikler","Asistan" -> SARI;
            case "Türkiye saati" -> GRI;
            default -> ALTIN;
        };
    }
    static int simge(String ad) {
        return switch(ad) {
            case "Blok","Günlük blok","AFK blok" -> 9;
            case "Maden ruhu" -> 16;
            case "Para" -> 14;
            case "Jeton" -> 15;
            case "Konuşanları göster","Ses göstergesi" -> 26;
            case "Beni de göster","Oyuncu yüzleri" -> 13;
            case "İsim arka planı" -> 0;
            case "HUD","HUD Düzeni" -> 0;
            case "Vuruş grafiği" -> 7;
            case "Vuruş kalitesi","Çekiç seviyesi" -> 9;
            case "Hızlı Kazma","Tetikleme seviyesi" -> 5;
            case "Rütbe","Rütbe duyuruları" -> 6;
            case "Prestij" -> 10;
            case "Asistan","Havuza git" -> 2;
            case "Mücevher","Ana damar duyuruları" -> 17;
            case "Kazanç / dk" -> 7;
            case "Etkinlikler" -> 8;
            case "Türkiye saati","Kopma sesi","Adım geçince ses çal" -> 3;
            case "Adımı vurgula" -> 1;
            case "Savaş ve kolezyum" -> 20;
            case "Eşya temizliği" -> 22;
            case "Sandık açılışları" -> 21;
            case "Oto zıplama" -> 23;
            case "Otomatik yeniden bağlan" -> 25;
            default -> 12;
        };
    }
    /** Ana kart: hafif gölge + koyu zemin + bronz kenar. */
    static void kart(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x60000000);
        kutu(g, x, y, w, h, 0xF21C1914, KENAR);
    }
    static void cubuk(GuiGraphics g, int x, int y, int w, double oran, int renk) {
        int d = (int)Math.round(w * Math.clamp(oran, 0, 1));
        g.fill(x,y,x+w,y+4,KENAR);
        if (d > 0) {
            g.fill(x,y,x+d,y+4,renk);
            g.fill(x,y,x+d,y+1,0x55FFFFFF);
            g.fill(x+d-1,y,x+d,y+4,KREM);
        }
        for (int i=1; i<10; i++) {
            int a=x+w*i/10;
            g.fill(a,y,a+1,y+4,0x6616130F);
        }
    }

    // Özgün 7x7 piksel simgeler. Her sayı bir satırın bit maskesi.
    private static final int[][] SIMGE = {
        {127,65,127,81,81,81,127}, {127,65,93,65,127,16,32},
        {28,34,73,85,73,34,28}, {8,62,73,77,65,34,28},
        {8,28,62,127,62,28,8}, {6,12,24,63,6,12,24},
        {65,107,127,62,62,0,62}, {1,5,5,21,21,85,85},
        {20,127,65,127,85,65,127}, {56,124,14,23,34,64,0},
        {8,28,42,8,42,28,8}, {62,65,85,85,65,65,62},
        {16,127,16,0,4,127,4}, {28,34,34,28,0,62,65},
        {8,62,72,62,9,62,8}, {28,34,73,73,73,34,28},
        {8,12,30,63,85,34,28}, {28,62,107,127,62,28,8},
        {119,85,119,0,119,85,119}, {14,15,6,8,20,32,64},
        {65,99,54,8,54,99,65}, {62,65,93,85,93,65,62},
        {8,8,42,28,8,0,127}, {8,28,62,8,8,8,8},
        {0,1,3,70,108,56,16}, {31,34,72,64,68,34,28}, {8,40,42,127,42,10,8}
    };
    static void ikon(GuiGraphics g,int x,int y,int id,int renk) {
        for (int j=0;j<7;j++) {
            int row=SIMGE[id][j];
            for(int i=0;i<7;) {
                if ((row & (64>>i))==0) { i++; continue; }
                int a=i++;
                while(i<7 && (row & (64>>i))!=0) i++;
                g.fill(x+a,y+j,x+i,y+j+1,renk);
            }
        }
    }
}
