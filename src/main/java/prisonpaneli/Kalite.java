package prisonpaneli;

import java.util.ArrayDeque;

/**
 * Vuruş kalitesi ve canlı hız. Ekranda yok olan blokları zamana göre gruplar:
 * aynı anda (150 ms içinde) kırılanlar tek vuruş sayılır. Yalnızca sayar, oyuna dokunmaz.
 */
final class Kalite {
    private static final long ARA = 150;          // bu kadar sessizlik vuruşu bitirir (ms)
    private static final int EN_AZ = 40;          // daha küçük kümeler el vuruşudur, sayılmaz
    private static final long PENCERE = 10_000;   // canlı hız penceresi (ms)
    private static final ArrayDeque<Integer> SON = new ArrayDeque<>();
    private static final ArrayDeque<long[]> AKIS = new ArrayDeque<>();   // {ms, adet}
    private static long sonMs, ilkMs = -1;
    private static int dalga;
    static int sonVurus = -1;
    static double enIyiHiz = Double.NaN;

    static void kirildi(long t) {
        if (dalga > 0 && t - sonMs > ARA) bitir();
        dalga++; sonMs = t;
        if (ilkMs < 0 || t - ilkMs > PENCERE * 3) ilkMs = t;
        long[] a = AKIS.peekLast();
        if (a != null && t - a[0] < 250) a[1]++; else AKIS.addLast(new long[]{t, 1});
    }

    /** Her tikte: biten vuruşu kapat, eski akışı at, en iyi hızı güncelle. */
    static void tik(long t) {
        if (dalga > 0 && t - sonMs > ARA) bitir();
        while (!AKIS.isEmpty() && t - AKIS.peekFirst()[0] > PENCERE) AKIS.pollFirst();
        if (AKIS.isEmpty()) ilkMs = -1;
        double h = hiz(t);
        if (!Double.isNaN(h) && t - ilkMs >= PENCERE && (Double.isNaN(enIyiHiz) || h > enIyiHiz)) enIyiHiz = h;
    }

    private static void bitir() {
        if (dalga >= EN_AZ) { sonVurus = dalga; SON.addLast(dalga); while (SON.size() > 10) SON.pollFirst(); grafik=java.util.List.copyOf(SON); }
        dalga = 0;
    }

    private static java.util.List<Integer> grafik=java.util.List.of();
    static java.util.List<Integer> gecmis() { return grafik; }

    static double ortalama() {
        if (SON.isEmpty()) return Double.NaN;
        double s = 0; for (int v : SON) s += v;
        return s / SON.size();
    }

    /** Son 10 saniyede saniye başına blok; 3 saniyeden az veri varsa NaN. */
    static double hiz(long t) {
        if (AKIS.isEmpty() || ilkMs < 0) return Double.NaN;
        double sure = Math.min(PENCERE, t - Math.max(ilkMs, t - PENCERE)) / 1000.0;
        if (sure < 3) return Double.NaN;
        long n = 0; for (long[] a : AKIS) n += a[1];
        return n / sure;
    }

    static void sifirla() { SON.clear(); grafik=java.util.List.of(); AKIS.clear(); dalga = 0; sonVurus = -1; ilkMs = -1; enIyiHiz = Double.NaN; }
}
