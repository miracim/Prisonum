package prisonpaneli;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;

/** Prestij hesapları: büyüye ne kadar daha gerekir, Prestij 100'e ne kaldı. Oyundan bağımsız. */
final class Asistan {
    static final int CEKIC = 0, TETIK = 1;
    static final String[] AD = {"Çekiç", "Tetikleme"}, BIRIM = {"ruh", "mücevher"};
    private static final double[][][] T = oku();   // [büyü][satır]{seviye, toplam bedel}
    private static final Pattern BUYU = Pattern.compile("(?:^| )(CEKIC|TETIKLEME) BUYUSU \\+\\d+ SEVIYE SEVIYE (\\d+)");

    private static final class Dosya { @com.google.gson.annotations.SerializedName("Çekiç") double[][] c; @com.google.gson.annotations.SerializedName("Tetikleme") double[][] t; }
    private static double[][][] oku() {
        try (var r = new InputStreamReader(Asistan.class.getResourceAsStream("/buyu_bedel.json"), StandardCharsets.UTF_8)) { Dosya d = new Gson().fromJson(r, Dosya.class); return new double[][][]{d.c, d.t}; }
        catch (Exception e) { throw new IllegalStateException("buyu_bedel.json okunamadı", e); }
    }
    /** Ayar ekranından değiştirilebilen hedef seviye. */
    static int hedef(int b) { return Math.max(0, b == CEKIC ? PrisonPaneli.ayar.hedefCekic : PrisonPaneli.ayar.hedefTetik); }
    private static double toplam(int b, double sv) {
        double[][] t = T[b];
        for (int i = 1; i < t.length; i++) if (sv <= t[i][0]) return t[i - 1][1] + (t[i][1] - t[i - 1][1]) * (sv - t[i - 1][0]) / (t[i][0] - t[i - 1][0]);
        return t[t.length - 1][1];
    }
    /** Şu anki seviyeden hedefe kadar gereken miktar. */
    static double gereken(int b, int sv) { return sv >= hedef(b) ? 0 : toplam(b, hedef(b)) - toplam(b, sv); }
    /** Büyü mesajıysa {büyü, yeni seviye}, değilse null. */
    static int[] mesaj(String duz) { Matcher m = BUYU.matcher(duz); return m.find() ? new int[]{m.group(1).equals("CEKIC") ? CEKIC : TETIK, Integer.parseInt(m.group(2))} : null; }
    /** Prestij 100'e kadar kırılacak blok: bu prestijin kalanı + sonrakiler. */
    static double yuzeBlok(int prestij, double blok) {
        int son = Veri.T.rutbeler.size() - 1; double b = 0;
        for (int p = prestij; p < 100; p++) b += Veri.blok(son, p);
        return Math.max(0, b - (Double.isNaN(blok) ? 0 : Math.min(blok, Veri.blok(son, prestij))));
    }
}
