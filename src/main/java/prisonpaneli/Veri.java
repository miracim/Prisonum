package prisonpaneli;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.util.regex.*;

/** Oyundan bağımsız hesaplar: sayı okuma/yazma, rütbe bedeli, etkinlik saatleri. */
final class Veri {
    static final class Rutbe { String ad; double bedel, blok; }
    static final class Olay { String ad, tur, etki; List<String> saatler, gunler; int dakika; }
    static final class Tablo { List<Rutbe> rutbeler; double[] bedelCarpani, blokCarpani, ucret; List<Olay> olaylar; }
    record Siradaki(Olay olay, boolean acik, long saniye) {}

    static final Tablo T = oku();
    static final ZoneId TR = ZoneId.of("Europe/Istanbul");
    private static final String KUCUK = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡʏᴢꞯ", BUYUK = "ABCDEFGHIJKLMNOPQRSTUVWYZQ";
    private static final String TRK = "ÇĞİÖŞÜçğıöşüÂâÎîÛû", ASC = "CGIOSUCGIOSUAAIIUU";
    private static final String[] EK = {"", "K", "M", "B", "T", "Kt", "Qi", "Sx", "Sp", "Oc", "No", "Dc"};
    private static final Pattern SAYI = Pattern.compile("([0-9]+(?:[.,][0-9]+)*)\\s*([A-Za-z]{0,2})");

    private static Tablo oku() {
        try (var r = new InputStreamReader(Veri.class.getResourceAsStream("/prison_veri.json"), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(r, Tablo.class);
        } catch (Exception e) { throw new IllegalStateException("prison_veri.json okunamadı", e); }
    }

    /** Küçük büyük harfli süslü yazıyı düz ASCII büyük harfe çevirir; simgeleri atar. */
    static String duz(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '§') { i++; continue; }
            int k = KUCUK.indexOf(c); if (k >= 0) { b.append(BUYUK.charAt(k)); continue; }
            k = TRK.indexOf(c); if (k >= 0) { b.append(ASC.charAt(k)); continue; }
            if (c >= 32 && c < 127) b.append(Character.toUpperCase(c)); else if (Character.isWhitespace(c)) b.append(' ');
        }
        return b.toString().replaceAll(" +", " ").trim();
    }

    /** "421.8T", "2,3Kt", "123341" -> sayı; okunamazsa NaN. */
    static double sayi(String s) {
        Matcher m = SAYI.matcher(s);
        if (!m.find()) return Double.NaN;
        String ek = m.group(2).toUpperCase(Locale.ROOT), n = m.group(1);
        int us = switch (ek) {
            case "" -> 0; case "K" -> 1; case "M" -> 2; case "B" -> 3; case "T" -> 4; case "KT", "QA" -> 5;
            case "QI", "KN" -> 6; case "SX" -> 7; case "SP" -> 8; case "OC" -> 9; case "NO" -> 10; case "DC" -> 11; default -> -1; };
        if (us < 0) return Double.NaN;
        n = us == 0 ? n.replaceAll("[.,]", "") : n.replace(',', '.');
        try { return Double.parseDouble(n) * Math.pow(1000, us); } catch (NumberFormatException e) { return Double.NaN; }
    }
    static String yaz(double v) {
        if (Double.isNaN(v)) return "?";
        int i = 0; double a = Math.abs(v);
        while (a >= 999.95 && i < EK.length - 1) { a /= 1000; i++; }
        String s = i == 0 ? String.valueOf(Math.round(a)) : String.format(Locale.ROOT, "%.1f", a).replaceAll("\\.0$", "");
        return (v < 0 ? "-" : "") + s + EK[i];
    }
    /** İki haneli yazım: 11.13M. */
    static String yaz2(double v) {
        if (Double.isNaN(v)) return "?";
        int i = 0; double a = Math.abs(v);
        while (a >= 999.995 && i < EK.length - 1) { a /= 1000; i++; }
        return (v < 0 ? "-" : "") + (i == 0 ? String.valueOf(Math.round(a)) : String.format(Locale.ROOT, i == 1 ? "%.1f" : "%.2f", a)) + EK[i];
    }
    static String sure(double sn) {
        if (Double.isNaN(sn) || Double.isInfinite(sn)) return "?";
        long s = Math.max(0, Math.round(sn));
        if (s < 60) return s + " sn";
        if (s < 3600) return s / 60 + " dk";
        if (s < 172800) return s / 3600 + " sa " + s % 3600 / 60 + " dk";
        return s / 86400 + " gün";
    }

    /** Skor tablosundaki rütbe satırından sıra numarası (0-29), yoksa -1. Uzun ad önce denenir (III, II, I). */
    static int rutbeNo(String satir) {
        String d = duz(satir) + " "; int en = -1, boy = 0;
        for (int i = 0; i < T.rutbeler.size(); i++) {
            String ad = duz(T.rutbeler.get(i).ad);
            if (d.contains(ad + " ") && ad.length() > boy) { en = i; boy = ad.length(); }
        }
        return en;
    }
    private static double al(double[] d, int p) { return d[Math.max(0, Math.min(d.length - 1, p))]; }
    static double bedel(int rutbe, int prestij) { double b = T.rutbeler.get(rutbe).bedel; return Math.max(b, b * al(T.bedelCarpani, prestij)); }
    static double blok(int rutbe, int prestij) { double b = T.rutbeler.get(rutbe).blok; return Math.max(b, Math.round(b * al(T.blokCarpani, prestij))); }
    static double prestijUcreti(int prestij) { return al(T.ucret, prestij); }

    /** Açık olanlar önce, sonra en yakın başlayacaklar. */
    static List<Siradaki> siradakiler(ZonedDateTime simdi, boolean orman) {
        List<Siradaki> l = new ArrayList<>();
        for (Olay o : T.olaylar) {
            if (!orman && !"carpan".equals(o.tur)) continue;
            Siradaki en = null;
            for (int g = -1; g <= 7; g++) for (String s : o.saatler) {
                ZonedDateTime bas = simdi.toLocalDate().plusDays(g).atTime(LocalTime.parse(s)).atZone(TR), son = bas.plusMinutes(o.dakika);
                if (o.gunler != null && !o.gunler.isEmpty() && !o.gunler.contains(bas.getDayOfWeek().name())) continue;
                if (!son.isAfter(simdi)) continue;
                boolean acik = !bas.isAfter(simdi);
                Siradaki x = new Siradaki(o, acik, Duration.between(simdi, acik ? son : bas).toSeconds());
                if (en == null || (x.acik && !en.acik) || (x.acik == en.acik && x.saniye < en.saniye)) en = x;
            }
            if (en != null) l.add(en);
        }
        l.sort(Comparator.comparing((Siradaki x) -> !x.acik).thenComparingLong(Siradaki::saniye));
        return l;
    }

    /** Son 10 dakikadaki artışları toplar; harcama (azalma) sayılmaz. */
    static final class Hiz {
        private final ArrayDeque<double[]> artis = new ArrayDeque<>();
        private double son = Double.NaN; private long ilk = -1;
        void ekle(long ms, double v) {
            if (Double.isNaN(v)) return;
            if (ilk < 0) ilk = ms;
            if (!Double.isNaN(son) && v > son) artis.add(new double[]{ms, v - son});
            son = v;
            while (!artis.isEmpty() && ms - artis.peek()[0] > 600_000) artis.poll();
        }
        /** Dakikadaki kazanç; ilk 1 dakika dolmadan NaN. */
        double dakikada(long ms) {
            if (ilk < 0 || ms - ilk < 60_000) return Double.NaN;
            double t = 0; for (double[] a : artis) t += a[1];
            return t / (Math.min(ms - ilk, 600_000) / 60_000.0);
        }
        double son() { return son; }
        void sifirla() { artis.clear(); son = Double.NaN; ilk = -1; }
    }
}
