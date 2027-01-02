package prisonpaneli;

import com.google.gson.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.scores.*;
import org.slf4j.*;

import java.nio.file.*;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.*;

/** Prisonum: skor tablosu ve gösterge paneli. Yalnızca ekranda bilgi gösterir. */
public final class PrisonPaneli implements ClientModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("Prisonum");
    static final String AD_MOD = "Prisonum", IMZA = "Developed by miracim";
    static final class Ayar {
        String yanHesap = ""; boolean asistan = true, acik = true, rutbe = true, prestij = true, kazanc = false, mucevher = false, etkinlik = false, ormanEtkinlikleri = false;
        boolean adVurgu = true, adSes = true, gizleRutbe = true, gizleAnaDamar = true, gizleSavas = true, gizleTemizlik = true, gizleSandik = false;
        boolean kalite = true, perk = true, saat = true;
        int hedefCekic = 75, hedefTetik = 125;           // yan hesaptan alınacak miktarın hedefi
        double iyiVurus = 1700;                           // bu kadar blok kıran vuruş "iyi"
        double tutMucevher = 100_000, tutRuh = 100_000;   // prestijden önce elde kalsın
        double paraPayi = 0.10;                           // prestij ücretinin üstüne elde kalacak pay
        int panelOpaklik=90;
        boolean grafikAcik=true;
        int surum = 0;
        int siralama = 15;
        boolean siraAcik=true, siraRakip=true, siraSag=false;
        double x = 1, y = 1, boyut = 1.0;
        Map<String, Double> bloklar = new HashMap<>(), hizlar = new HashMap<>(), oranlar = new HashMap<>(); Map<String, int[]> buyuler = new HashMap<>();
    }
    private static final Path DOSYA = FabricLoader.getInstance().getConfigDir().resolve("prison-paneli.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    static Ayar ayar = new Ayar();

    private static final String[] PARA = {"PARA", "JETON", "MADEN RUHU", "MUCEVHER"}, AD = {"Para", "Jeton", "Ruh", "Mücevher"};
    private static final int[] RENK = {Tema.PARA, Tema.JETON, Tema.RUH, Tema.TAS};
    private static final Veri.Hiz[] HIZ = {new Veri.Hiz(), new Veri.Hiz(), new Veri.Hiz(), new Veri.Hiz()};
    private static int rutbe = -1, prestij = -1, tik; private static boolean prison, kayitli;
    private static final Sayac SAYAC = new Sayac(); private static int hedef = -1; private static long kazma, perkBitis;
    static int px, py, pw, ph;
    private static final Pattern BLOK = Pattern.compile("^BLOK: ([0-9.,]+[A-Z]{0,2})/([0-9.,]+[A-Z]{0,2})"), OZET = Pattern.compile("^KIRILAN BLOK: ([0-9.,]+[A-Z]{0,2}) SURE: (?:(\\d+)SA )?(?:(\\d+)DK )?(?:(\\d+)SN)?"),
        KALAN = Pattern.compile("^KALAN: ([0-9.,]+) BLOK"), HEDEF = Pattern.compile("^HEDEF: (.+)"),
        PERK = Pattern.compile("HIZLI KAZMA PERKI AKTIF (?:(\\d+) DAKIKA ?)?(?:(\\d+) SANIYE)?"), PERK_BITTI = Pattern.compile("HIZLI KAZMA PERKI SONA ERDI");

    @Override public void onInitializeClient() {
        try { if (Files.exists(DOSYA)) { Ayar a = GSON.fromJson(Files.readString(DOSYA), Ayar.class); if (a != null) ayar = a; if (ayar.bloklar == null) ayar.bloklar = new HashMap<>(); if (ayar.hizlar == null) ayar.hizlar = new HashMap<>(); if (ayar.oranlar == null) ayar.oranlar = new HashMap<>(); if (ayar.buyuler == null) ayar.buyuler = new HashMap<>(); } if (ayar.surum < 4) { ayar.etkinlik = ayar.kazanc = false; ayar.x = ayar.y = 1; } if (ayar.surum < 5) { ayar.surum = 5; ayar.hizlar.clear(); } if (ayar.surum < 8) { ayar.surum = 8; ayar.boyut = 1.0; } if (ayar.surum < 9) { ayar.surum = 9; ayar.kalite = ayar.perk = true; if (ayar.hedefCekic <= 0) ayar.hedefCekic = 75; if (ayar.hedefTetik <= 0) ayar.hedefTetik = 125; if (ayar.iyiVurus <= 0) ayar.iyiVurus = 1700; } if (ayar.surum < 10) { ayar.surum = 10; ayar.saat = true; }
            if (ayar.surum < 12) ayar.surum = 12;
            if (ayar.surum < 13) { ayar.panelOpaklik=90; ayar.grafikAcik=true; ayar.surum=13; }
        }
        catch (Exception e) { LOG.warn("Ayar okunamadı, varsayılanlar kullanılıyor", e); }
        KeyMapping tus = KeyBindingHelper.registerKeyBinding(new KeyMapping("Prisonum ayarları", InputConstants.Type.KEYSYM, InputConstants.KEY_O,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("prisonum", "genel"))));
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("prisonum", "panel"), (g, d) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || mc.screen instanceof AyarEkrani || HudKoprusu.duzenliyor()) return;
            if (ayar.acik && prison) ciz(g);
            if (prison) SiraHud.ciz(g);
        });
        HudKoprusu.kur();
        Ses.kur();
        Duraklatma.kur();
        ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> prison = false);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (tus.consumeClick()) if (mc.screen == null) mc.setScreen(new AyarEkrani());
            long t = System.currentTimeMillis();
            if (++tik % 20 == 0) { oku(mc); if(prison && mc.player!=null && ayar.siraAcik) Siralama.tik(ben(),ayar.siralama,t); }
            if (prison && mc.screen == null && mc.options.keyAttack.isDown()) { kazma = t; SAYAC.kaziyor(0.05); }
            Kalite.tik(t);
            if (tik % 200 == 0 && prison && t - kazma < 3000) LOG.info("[canli] blok {} hiz {} vurus {} ort {}", Math.round(SAYAC.deger()), Math.round(nan0(Kalite.hiz(t))), Kalite.sonVurus, Math.round(nan0(Kalite.ortalama())));
        });
        ClientReceiveMessageEvents.GAME.register((m, ust) -> { if (!ust) try { mesaj(m.getString()); } catch (RuntimeException e) { LOG.warn("Mesaj okunamadı", e); } });
        SohbetOlay.kur();
        LOG.info("Prisonum hazır");
    }
    private static double nan0(double v) { return Double.isNaN(v) ? 0 : v; }
    static void kaydet() { try { Files.writeString(DOSYA, GSON.toJson(ayar)); } catch (Exception e) { LOG.warn("Ayar kaydedilemedi", e); } }
    static void sifirla() {
        Ayar eski=ayar, yeni=new Ayar();
        yeni.surum=eski.surum;
        yeni.bloklar=eski.bloklar;
        yeni.hizlar=eski.hizlar;
        yeni.oranlar=eski.oranlar;
        yeni.buyuler=eski.buyuler;
        ayar=yeni;
        kaydet();
    }
    static boolean prison() { return prison; }
    static String mevcutRutbe(){
        return prison && rutbe>=0 && rutbe<Veri.T.rutbeler.size()?Veri.T.rutbeler.get(rutbe).ad:"";
    }
    static String ben() { return Minecraft.getInstance().getUser().getName(); }
    static int prestij() { return prestij; }
    static double sayacDeger() { return SAYAC.deger(); }

    /** "Kalan: 736822 blok" tam sayıdır; "Blok: 11.1M/11.9M" yuvarlak olduğu için yalnız yedek. */
    private static void mesaj(String ham) {
        if (!prison) return;
        String s = Veri.duz(ham); Matcher m;
        if (!Sohbet.oyuncuYazisi(ham)) {
            if ((m = PERK.matcher(s)).find() && (m.group(1) != null || m.group(2) != null)) { perkBitis = System.currentTimeMillis() + 1000L * (60L * (m.group(1) == null ? 0 : Integer.parseInt(m.group(1))) + (m.group(2) == null ? 0 : Integer.parseInt(m.group(2)))); return; }
            if (PERK_BITTI.matcher(s).find()) { perkBitis = 0; return; }
        }
        int[] b = Sohbet.oyuncuYazisi(ham) ? null : Asistan.mesaj(s);
        if (b != null) { buyu()[b[0]] = b[1]; kaydet(); return; }
        if ((m = HEDEF.matcher(s)).find()) hedef = Veri.rutbeNo(m.group(1));
        else if ((m = KALAN.matcher(s)).find() && hedef >= 0 && prestij >= 0) { SAYAC.tam(Veri.blok(hedef, prestij) - Veri.sayi(m.group(1))); sakla(); }
        else if ((m = BLOK.matcher(s)).find()) { if (Double.isNaN(SAYAC.kesin)) SAYAC.tam(Veri.sayi(m.group(1))); }
        else if ((m = OZET.matcher(s)).find()) { SAYAC.ozet(Veri.sayi(m.group(1))); sakla(); }
    }
    /** Mixin çağırır: bir blok yok oldu. Yalnız kazarken (ve 3 sn sonrasına kadar) sayılır. */
    public static void blokKirildi() { long t = System.currentTimeMillis(); if (prison && t - kazma < 3000) { SAYAC.kirildi(); Kalite.kirildi(t); } }
    private static void sakla() { LOG.info("[sayac] {}", SAYAC.son); ayar.oranlar.put(ben(), SAYAC.oran); ayar.bloklar.put(ben(), SAYAC.kesin); if (!Double.isNaN(SAYAC.hiz)) ayar.hizlar.put(ben(), SAYAC.hiz); ayar.bloklar.values().removeIf(v -> v.isNaN()); kaydet(); }

    private static void oku(Minecraft mc) {
        if (mc.level == null) { prison = false; return; }
        Scoreboard sb = mc.level.getScoreboard(); Objective o = sb.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (o == null) return;                       // dünya değişirken tablo kısa süre kaybolur
        List<String> l = new ArrayList<>(); l.add(o.getDisplayName().getString());
        for (PlayerScoreEntry e : sb.listPlayerScores(o)) {
            Component c = e.display() != null ? e.display() : PlayerTeam.formatNameForTeam(sb.getPlayersTeam(e.owner()), Component.literal(e.owner()));
            l.add(c.getString());
        }
        boolean p = l.stream().anyMatch(s -> Veri.duz(s).contains("PRISON"));
        if (p && !prison && Double.isNaN(SAYAC.kesin)) { SAYAC.kesin = ayar.bloklar.getOrDefault(ben(), Double.NaN); SAYAC.hiz = ayar.hizlar.getOrDefault(ben(), Double.NaN); SAYAC.oran = ayar.oranlar.getOrDefault(ben(), 1.0); }
        prison = p; if (!p) return;
        long t = System.currentTimeMillis();
        for (String s : l) {
            String d = Veri.duz(s); int k = d.indexOf(':'); if (k < 0) continue;
            String ad = d.substring(0, k).trim(), v = d.substring(k + 1).trim();
            if (ad.endsWith("RUTBE")) { int r = Veri.rutbeNo(v); if (r >= 0) rutbe = r; }
            else if (ad.endsWith("PRESTIJ")) { double x = Veri.sayi(v); if (!Double.isNaN(x)) { if (prestij >= 0 && x > prestij) { SAYAC.tam(0); ayar.buyuler.put(ben(), new int[]{0, 0}); sakla(); for (var h : HIZ) h.sifirla(); Kalite.sifirla(); } prestij = (int) x; } }
            else for (int i = 0; i < 4; i++) if (ad.endsWith(PARA[i])) { double x = Veri.sayi(v); HIZ[i].ekle(t, x); }
        }
        hazirMi();
        if (!kayitli) { kayitli = true; LOG.info("Okundu: rütbe={} prestij={} para={} satırlar={}", rutbe, prestij, HIZ[0].son(), l); }
    }

    /** Büyü seviyeleri; hiç görülmediyse -1 (o zaman asistan susar). */
    static int[] buyu() { return ayar.buyuler.computeIfAbsent(ben(), k -> new int[]{-1, -1}); }
    private static String haber = "";
    /** Şartlar ilk dolduğunda bir kez haber verir. */
    private static void hazirMi() {
        if (!ayar.asistan || ben().equalsIgnoreCase(ayar.yanHesap) || rutbe < 0 || prestij < 0 || Double.isNaN(HIZ[0].son())) return;
        int son = Veri.T.rutbeler.size() - 1; double para = HIZ[0].son(); String k = prestij + "/" + rutbe; if (k.equals(haber)) return;
        if (rutbe < son) {
            if (Double.isNaN(SAYAC.kesin) || SAYAC.deger() < Veri.blok(rutbe + 1, prestij) || para < Veri.bedel(rutbe + 1, prestij)) return;
            SohbetOlay.bildir(Veri.T.rutbeler.get(rutbe + 1).ad + " hazır", "/rankupmax yazabilirsin");
        } else {
            if (para < Veri.prestijUcreti(prestij)) return;
            SohbetOlay.bildir(prestij >= 100 ? "Rebirth hazır" : "Prestij " + (prestij + 1) + " hazır", "Önce paneldeki listeye bak");
        }
        haber = k;
    }
    private static void asistan(List<Satir> l, double blok) {
        int son = Veri.T.rutbeler.size() - 1; int[] b = buyu(); double[] var = {HIZ[2].son(), HIZ[3].son()}; double ucret = Veri.prestijUcreti(prestij), para = HIZ[0].son();
        if (rutbe == son && para >= ucret && prestij < 100) {
            baslik(l, "⇢ Prestijden önce yolla", SARI, Double.NaN);
            gonder(l, "Mücevher", var[1], ayar.tutMucevher); gonder(l, "Maden ruhu", var[0], ayar.tutRuh);
            double tut = ucret * (1 + Math.max(0, ayar.paraPayi));
            satir(l, "Para", para - tut < ucret * 0.05 ? "tamam" : Veri.yaz(para - tut), para - tut < ucret * 0.05 ? YESIL : BEYAZ); satir(l, "Sende kalsın", Veri.yaz(tut), KIRMIZI);
            satir(l, "XP şişeleri", "/depo", ETIKET); satir(l, "Madenini", "boşalt", ETIKET); return;
        }
        if (b[0] >= Asistan.hedef(0) && b[1] >= Asistan.hedef(1) || b[0] < 0 && b[1] < 0) return;
        baslik(l, "⇠ Yan hesaptan al", SARI, Double.NaN);
        for (int i = 1; i >= 0; i--) {
            double g = Asistan.gereken(i, Math.max(0, b[i])), eksik = g - var[i];
            satir(l, (i == 1 ? "Mücevher" : "Maden ruhu") + " → " + Asistan.hedef(i == 1 ? 1 : 0), g == 0 ? "tamam" : eksik <= 0 ? "yeter, bas" : Veri.yaz(eksik), g == 0 || eksik <= 0 ? YESIL : KIRMIZI);
        }
    }
    private static void gonder(List<Satir> l, String ad, double var, double tut) {
        boolean ok = Double.isNaN(var) || var <= tut; satir(l, ad, Double.isNaN(var) ? "?" : ok ? "tamam" : Veri.yaz(var - tut), ok ? YESIL : BEYAZ);
    }

    /** Tür: 0 satır, 1 başlık + çubuk, 2 ayraç, 3 grafik. */
    private record Satir(int tur, String sol, String sag, int renk, double oran) {}
    static final int YESIL = Tema.YESIL, BEYAZ = Tema.KREM, ETIKET = Tema.GRI, KIRMIZI = Tema.KIRMIZI, SARI = Tema.ALTIN, MOR = Tema.MOR, CAMGOBEGI = Tema.MAVI, ALTIN = Tema.TURUNCU;
    private static final DateTimeFormatter SAAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Locale TR = Locale.forLanguageTag("tr");
    /** Hazır konumlar: 0 sağ alt, 1 sağ üst, 2 sol alt, 3 sol üst. */
    static final String[] KONUM = {"Sağ alt", "Sağ üst", "Sol alt", "Sol üst"};
    static void konum(int i) {
        double[][] k = {{1, 1}, {1, 0}, {0, 1}, {0, 0}};
        ayar.x = k[i][0]; ayar.y = k[i][1];
    }
    static String konumAdi(double x, double y) {
        double[][] k = {{1, 1}, {1, 0}, {0, 1}, {0, 0}};
        for (int i = 0; i < k.length; i++) if (Math.abs(k[i][0] - x) < 0.01 && Math.abs(k[i][1] - y) < 0.01) return KONUM[i];
        return "Özel";
    }
    private static void satir(List<Satir> l, String sol, String sag, int renk) { l.add(new Satir(0, sol, sag, renk, 0)); }
    private static void baslik(List<Satir> l, String ad, int renk, double oran) {
        if (!l.isEmpty()) l.add(new Satir(2, "", "", 0, 0));
        l.add(new Satir(1, ad, Double.isNaN(oran) ? "" : "%" + (int) Math.floor(100 * Math.min(1, oran)), renk, oran));
    }
    private static void para(List<Satir> l, String ad, double gereken, double para) {
        boolean ok = para >= gereken; satir(l, ad, Double.isNaN(para) ? "?" : ok ? "tamam" : "-" + Veri.yaz(gereken - para), ok ? YESIL : KIRMIZI);
    }
    private static void blok(List<Satir> l, double b, double blok) {
        double k = b - blok;
        if (Double.isNaN(blok)) { satir(l, "Kalan blok", "/rankup yaz", SARI); return; }
        satir(l, "Kalan blok", k <= 0 ? "tamam" : String.format(Locale.GERMANY, "%,d", Math.round(k)), k <= 0 ? YESIL : BEYAZ);
        if (k > 0 && !Double.isNaN(SAYAC.hiz)) satir(l, "Süre", Veri.sure(k / SAYAC.hiz), BEYAZ);
    }
    private static String binlik(double v) { return Double.isNaN(v) ? "—" : String.format(Locale.GERMANY, "%,d", Math.round(v)); }
    /** Vuruş kalitesi: önce büyü şartı, sonra son vuruş, ortalama ve canlı hız. */
    private static void kalite(List<Satir> l) {
        long t = System.currentTimeMillis(); int[] b = buyu(); double ort = Kalite.ortalama(), iyi = Math.max(1, ayar.iyiVurus);
        boolean eksikC = b[0] >= 0 && b[0] < ayar.hedefCekic, eksikT = b[1] >= 0 && b[1] < ayar.hedefTetik;
        baslik(l, "⛏ Vuruş kalitesi", CAMGOBEGI, eksikC || eksikT || Double.isNaN(ort) ? Double.NaN : ort / iyi);
        if (eksikC || eksikT) {
            if (eksikC) satir(l, "Çekiç gerekli", b[0] + " / " + ayar.hedefCekic, KIRMIZI);
            if (eksikT) satir(l, "Tetikleme gerekli", b[1] + " / " + ayar.hedefTetik, KIRMIZI);
            return;
        }
        if (b[0] < 0 || b[1] < 0) satir(l, "Büyüler", "seviye bekleniyor", ETIKET);
        int renk = Kalite.sonVurus < 0 ? ETIKET : Kalite.sonVurus >= iyi ? YESIL : Kalite.sonVurus >= iyi * 0.7 ? SARI : KIRMIZI;
        l.add(new Satir(5,"Son vuruş",Kalite.sonVurus<0?"—":binlik(Kalite.sonVurus),renk,iyi));
        satir(l, "Ortalama (10)", binlik(ort), Double.isNaN(ort) ? ETIKET : ort >= iyi ? YESIL : ort >= iyi * 0.7 ? SARI : KIRMIZI);
        if (ayar.grafikAcik && !Double.isNaN(ort)) l.add(new Satir(3, "Son 10", "", 0, iyi));
        double h = Kalite.hiz(t);
        satir(l, "Canlı hız", Double.isNaN(h) ? "—" : Veri.yaz(h) + "/sn", BEYAZ);
        if (!Double.isNaN(Kalite.enIyiHiz)) satir(l, "En iyi", Veri.yaz(Kalite.enIyiHiz) + "/sn", MOR);
        if (!Double.isNaN(ort) && ort < iyi * 0.7) satir(l, "İpucu", "ortaya, önüne vur", SARI);
    }
    private static List<Satir> satirlar() {
        List<Satir> l = new ArrayList<>(); double para = HIZ[0].son(), blok = SAYAC.deger(); int son = Veri.T.rutbeler.size() - 1; long t = System.currentTimeMillis();
        if (ayar.perk && perkBitis > t) { long s = (perkBitis - t) / 1000; baslik(l, "⚡ Hızlı Kazma", YESIL, Double.NaN); satir(l, "Kalan", s / 60 + ":" + String.format(Locale.ROOT, "%02d", s % 60), YESIL); }
        if (ayar.kalite) kalite(l);
        if (rutbe >= 0 && prestij >= 0) {
            if (ayar.asistan && !ben().equalsIgnoreCase(ayar.yanHesap)) asistan(l, blok);
            boolean sonraki = ayar.rutbe && rutbe < son;
            if (sonraki) {
                double b = Veri.blok(rutbe + 1, prestij);
                baslik(l, Veri.T.rutbeler.get(rutbe + 1).ad, SARI, blok / b); blok(l, b, blok); if (!(para >= Veri.bedel(rutbe + 1, prestij))) para(l, "Para", Veri.bedel(rutbe + 1, prestij), para);
            }
            if (ayar.prestij) {
                double b = Veri.blok(son, prestij), kalan = Veri.prestijUcreti(prestij);
                for (int i = rutbe + 1; i <= son; i++) kalan += Veri.bedel(i, prestij);
                baslik(l, "✦ Prestij " + (prestij + 1), MOR, blok / b);
                satir(l, "Kırdığın", (Double.isNaN(blok) ? "?" : Veri.yaz(blok)) + " / " + Veri.yaz(b), BEYAZ);
                if (!Double.isNaN(blok) && blok < b && !Double.isNaN(SAYAC.hiz)) satir(l, "Tahmini süre", Veri.sure((b - blok) / SAYAC.hiz), BEYAZ);
                satir(l, "Gidecek para", Veri.yaz(kalan), para >= kalan ? YESIL : KIRMIZI);
                if (prestij < 100) { double y = Asistan.yuzeBlok(prestij, blok); satir(l, "Prestij 100", Double.isNaN(SAYAC.hiz) ? (100 - prestij) + " prestij" : "~" + Math.round(y / SAYAC.hiz / 3600) + " sa", MOR); }
            }
        }
        if (ayar.mucevher) { baslik(l, "Mücevher  " + Veri.yaz2(HIZ[3].son()), Tema.TAS, Double.NaN); }
        if (ayar.kazanc) {
            baslik(l, "Dakikalık kazanç", SARI, Double.NaN);
            for (int i = 0; i < 4; i++) { double v = HIZ[i].dakikada(t); satir(l, AD[i], Double.isNaN(v) ? "ölçülüyor" : Veri.yaz(v), RENK[i]); }
        }
        if (ayar.etkinlik) {
            baslik(l, "Etkinlik", SARI, Double.NaN); int n = 0;
            for (var e : Veri.siradakiler(ZonedDateTime.now(Veri.TR), ayar.ormanEtkinlikleri)) { if (n++ == 3) break; satir(l, "carpan".equals(e.olay().tur) ? e.olay().etki : e.olay().ad, (e.acik() ? "AÇIK " : "") + Veri.sure(e.saniye()), e.acik() ? YESIL : BEYAZ); }
        }
        return l;
    }

    private static int ikon(String ad) {
        return switch(ad.charAt(0)) {
            case '⛏' -> 9;
            case '⚡' -> 5;
            case '✦' -> 10;
            case '⇢', '⇠' -> 2;
            default -> ad.equals("Sıralama")?7:ad.startsWith("Mücevher")?4:ad.equals("Etkinlik")?8:ad.equals("Dakikalık kazanç")?7:6;
        };
    }
    private static String etiket(Satir s) {
        if(s.tur!=1) return s.sol;
        String ad=s.sol;
        if(ad.length()>1 && "⛏⚡✦⇢⇠".indexOf(ad.charAt(0))>=0) ad=ad.substring(1).stripLeading();
        return ad.toUpperCase(TR);
    }
    private static int yukseklik(Satir s) {
        return switch(s.tur) {
            case 1 -> Double.isNaN(s.oran)?13:20;
            case 2 -> 7;
            case 3 -> 17;
            case 5 -> 17;
            default -> 11;
        };
    }
    private static void grafik(GuiGraphics g,int x,int y,int w,double hedef) {
        var son=Kalite.gecmis();
        double tavan=hedef;
        for(int v:son) tavan=Math.max(tavan,v);
        for(int i=0;i<10;i++) {
            int a=x+i*w/10, b=x+(i+1)*w/10-1;
            g.fill(a,y,b,y+12,0xFF342D25);
            int n=i+son.size()-10;
            if(n<0) continue;
            int v=son.get(n);
            int boy=Math.max(1,(int)Math.round(12*v/tavan));
            int renk=v>=hedef?YESIL:v>=0.7*hedef?SARI:KIRMIZI;
            g.fill(a,y+12-boy,b,y+12,(renk&0xFFFFFF)|0x92000000);
            g.fill(a,y+12-boy,b,y+13-boy,renk);
            if(i==9) g.fill(a,y+13,b,y+14,Tema.KREM);
        }
    }
    private static final class Onizleme {
        final int x,y,w,h,mx,my;
        String bilgi="";
        Onizleme(int x,int y,int w,int h,int mx,int my) {
            this.x=x; this.y=y; this.w=w; this.h=h; this.mx=mx; this.my=my;
        }
    }
    private static int[] panel(GuiGraphics g,List<Satir> l,String alt,double konX,double konY,Onizleme on) {
        var f=Minecraft.getInstance().font;
        int w=152;
        int h=11+(alt==null?0:16);
        for(Satir s:l) {
            if(s.tur==5) w=Math.max(w,f.width(s.sol)+f.width(s.sag+" / "+binlik(s.oran))+25);
            w=Math.max(w,f.width(etiket(s))+f.width(s.sag)+(s.tur==1?37:34));
            h+=yukseklik(s);
        }
        float b=(float)Math.min(Math.clamp(ayar.boyut,0.5,1.5),
            Math.min((g.guiWidth()-6.0)/w,(g.guiHeight()-6.0)/h));
        int wb=Math.round(w*b), hb=Math.round(h*b);
        int x0=(int)Math.round(konX*Math.max(0,g.guiWidth()-wb));
        int y0=(int)Math.round(konY*Math.max(0,g.guiHeight()-hb));
        if(on!=null) {
            float fit=Math.min((float)on.w/w,(float)on.h/h);
            b=Math.min(b,fit);
            wb=Math.round(w*b); hb=Math.round(h*b);
            x0=on.x+(on.w-wb)/2;
            y0=on.y+(on.h-hb)/2;
        }
        if(on==null) HudKoprusu.olcu(w,h,b,x0,y0);
        g.pose().pushMatrix();
        g.pose().translate(x0,y0);
        g.pose().scale(b,b);
        int alpha=Math.clamp(ayar.panelOpaklik,30,100)*255/100;
        g.fill(0,0,w,h,(alpha<<24)|0x19140F);
        g.fill(0,0,w,1,Tema.TURUNCU);
        g.fill(0,h-1,w,h,0x8054402F);
        int y=7,x=7,r=w-7;
        double my=on!=null && on.mx>=x0 && on.mx<x0+wb?(on.my-y0)/b:-1;
        String bolum="";
        for(Satir s:l) {
            if(s.tur==1) bolum=etiket(s);
            if(my>=y-1 && my<y+yukseklik(s)-1 && s.tur!=2) {
                g.fill(3,y-1,w-3,y+yukseklik(s)-1,Tema.KART_UST);
                on.bilgi=s.tur==4?Siralama.detay(Siralama.kategori(s.sol)):Bilgi.satir(etiket(s),bolum,s.tur==1);
            }
            switch(s.tur) {
                case 2 -> g.fill(x,y+2,r,y+3,0x885B4937);
                case 5 -> {
                    String hedef=" / "+binlik(s.oran);
                    int degerX=r-f.width(hedef)-f.width(s.sag);
                    g.drawString(f,"Son vuruş",x,y+3,Tema.KREM,false);
                    g.drawString(f,s.sag,degerX,y+3,s.renk,true);
                    g.drawString(f,hedef,degerX+f.width(s.sag),y+3,Tema.GRI,false);
                }
                case 3 -> {
                    g.drawString(f,s.sol,x,y+2,Tema.GRI,false);
                    grafik(g,x+45,y,r-x-45,s.oran);
                }
                case 1 -> {
                    g.fill(x-5,y-3,r+5,y+10,0xE82B241D);
                    g.fill(x-5,y-3,x-3,y+10,s.renk);
                    Tema.ikon(g,x,y,ikon(s.sol),s.renk);
                    g.drawString(f,etiket(s),x+12,y,s.renk,true);
                    g.drawString(f,s.sag,r-f.width(s.sag),y,s.oran>=1?YESIL:Tema.KREM,false);
                    if(!Double.isNaN(s.oran)) Tema.cubuk(g,x,y+11,r-x,s.oran,s.oran>=1?YESIL:s.renk);
                }
                default -> {
                    var kategori=s.tur==4?Siralama.kategori(s.sol):null;
                    int id=kategori!=null?kategori.ikon:switch(s.sol) {
                        case "Blok","Günlük blok" -> 9;
                        case "Para","Gidecek para" -> 14;
                        case "Jeton" -> 15;
                        case "Ruh","Maden ruhu" -> 16;
                        case "Mücevher","Mücevher/saat" -> 17;
                        default -> -1;
                    };
                    int renk=kategori!=null?kategori.renk:id==9?Tema.MAVI:id==14?Tema.PARA:id==15?Tema.JETON:id==16?Tema.RUH:Tema.TAS;
                    if(id>=0) Tema.ikon(g,x,y,id,renk);
                    g.drawString(f,s.sol,x+(id>=0?10:0),y,Tema.GRI,false);
                    g.drawString(f,s.sag,r-f.width(s.sag),y,s.renk,true);
                }
            }
            y+=yukseklik(s);
        }
        if(alt!=null) {
            if(my>=y && my<y+16) on.bilgi=Bilgi.metni("Türkiye saati");
            g.fill(x,y+1,r,y+2,Tema.KENAR);
            Tema.ikon(g,x,y+6,3,Tema.ALTIN);
            g.drawString(f,"Türkiye",x+12,y+6,Tema.GRI,false);
            g.drawString(f,alt,r-f.width(alt),y+6,Tema.KREM,false);
        }
        g.pose().popMatrix();
        return new int[]{x0,y0,wb,hb};
    }
    private static List<Satir> sonPanel;
    private static long panelZamani;
    static void ciz(GuiGraphics g) {
        String alt = ayar.saat ? ZonedDateTime.now(Veri.TR).format(SAAT) : null;
        long simdi=System.nanoTime();
        if(sonPanel==null || simdi-panelZamani>=100_000_000L){
            sonPanel=satirlar();
            panelZamani=simdi;
        }
        var l=sonPanel;
        if(l.isEmpty() && alt==null) {
            if(!HudKoprusu.duzenliyor()) return;
            l=List.of(new Satir(0,"Panel","Beklemede",ETIKET,0));
        }
        int[] k=panel(g,l,alt,ayar.x,ayar.y,null);
        px = k[0]; py = k[1]; pw = k[2]; ph = k[3];
    }
    static String onizle(GuiGraphics g,int x,int y,int w,int h,int mx,int my) {
        var on=new Onizleme(x,y,w,h,mx,my);
        var l=satirlar();
        String saat=ayar.saat?ZonedDateTime.now(Veri.TR).format(SAAT):null;
        if(l.isEmpty() && saat==null) satir(l,"Panel","Veri yok",ETIKET);
        panel(g,l,saat,ayar.x,ayar.y,on);
        return on.bilgi;
    }
}
