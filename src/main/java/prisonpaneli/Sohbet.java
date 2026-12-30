package prisonpaneli;

import java.util.regex.Pattern;

/** Oyundan bağımsız sohbet kuralları: hangi mesaj hangi gruba girer, adın geçiyor mu. */
final class Sohbet {
    enum Grup { RUTBE, ANA_DAMAR, SAVAS, TEMIZLIK, SANDIK, YOK }
    private static final Pattern RUTBE = Pattern.compile("^AESIR PRISON \\S+ RUTBE ATLADI:"), DAMAR = Pattern.compile("^AESIR PRISON ANA DAMAR!"),
        TEMIZLIK = Pattern.compile("^(AESIR PRISON )?YERDEKI (ESYALAR \\d+ SANIYE|\\d+ ESYA TEMIZLENDI)"), SANDIK = Pattern.compile("^AESIR PRISON \\S+ BIR .*SANDIK ACTI!"),
        SAVAS = Pattern.compile("^(\\S+ (PVP MADENINDE|KOLEZYUM BOLGESINDE) .*(OLDURME SERISINDE!|SANDIK BULDU!)|PVP MADENI KAYN|(AESIR PRISON )?(LANETLENMIS MADENCI|TANRI ALANI)|SANDIK AVI |\\d+\\. \\S+ \\S* ?\\d+ SANDIK$|HEY! SORRY, BUT YOU CAN'T PVP)");

    /** Oyuncu yazısı mı? "[etiket] ad » yazı" biçimindedir; sunucununkiler "AESIR PRISON »" ile başlar. */
    static boolean oyuncuYazisi(String ham) {
        int i = ham.indexOf('»'); if (i < 0) return false;
        String on = Veri.duz(ham.substring(0, i));
        return !on.equals("AESIR PRISON") && !on.startsWith("AESIRMC PRISON");
    }
    static Grup grup(String ham) {
        if (ham.isBlank() || oyuncuYazisi(ham)) return Grup.YOK;
        String t = ham.strip(), d = Veri.duz(ham.replace("\\n", " "));
        if (RUTBE.matcher(d).find()) return Grup.RUTBE;
        if (DAMAR.matcher(d).find()) return Grup.ANA_DAMAR;
        if (TEMIZLIK.matcher(d).find()) return Grup.TEMIZLIK;
        if (t.startsWith("[☠]") || t.startsWith("🏴") || SAVAS.matcher(d).find()) return Grup.SAVAS;
        if (SANDIK.matcher(d).find()) return Grup.SANDIK;
        return Grup.YOK;
    }

    /** Uzunluğu değiştirmeden katlar: "Miracım" ve "miracim" aynı olur, konumlar korunur. */
    static String katla(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) { String k = Veri.duz(String.valueOf(s.charAt(i))); b.append(k.length() == 1 ? k.charAt(0) : s.charAt(i)); }
        return b.toString();
    }
    private static boolean harf(String s, int i) { return i >= 0 && i < s.length() && (Character.isLetterOrDigit(s.charAt(i)) || s.charAt(i) == '_'); }
    /** Adın yeri; başka bir kelimenin içindeyse sayılmaz ama "miracime", "miracimin" gibi ekler sayılır. */
    static int bul(String katli, String ad, int bas) {
        for (int i = katli.indexOf(ad, bas); i >= 0; i = katli.indexOf(ad, i + 1)) {
            if (harf(katli, i - 1)) continue;
            int son = i + ad.length(), k = son; while (harf(katli, k)) k++;
            if (k - son <= 4 && katli.indexOf('_', son) != son) return i;
        }
        return -1;
    }
    static boolean geciyor(String s, String ad) { return bul(katla(s), katla(ad), 0) >= 0; }
    /** Bir başkası sana mı sesleniyor? (kendi yazdıkların ve sunucu duyuruları hariç) */
    static boolean sesleniyor(String ham, String ad) {
        String d = Veri.duz(ham);
        if (d.contains("ADLI OYUNCUDAN BIR TAKAS ISTEGI ALDINIZ")) return true;
        int i = d.startsWith("[ARKADAS MESAJI]") ? ham.indexOf(':') : oyuncuYazisi(ham) ? ham.indexOf('»') : -1;
        return i >= 0 && !geciyor(ham.substring(0, i), ad) && geciyor(ham.substring(i + 1), ad);
    }
}
