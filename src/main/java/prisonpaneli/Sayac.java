package prisonpaneli;

/**
 * Bu prestijde kırılan blok. Özet ve rankup mesajları kesindir; arada ekranda yok olan bloklar sayılır.
 * Sayılan ile özet tutmazsa oran öğrenilir; blok bildirimi hiç gelmiyorsa kazma süresi x hız kullanılır.
 */
final class Sayac {
    double kesin = Double.NaN, hiz = Double.NaN, oran = 1; // hiz: basılı tutulan saniye başına blok
    private double say, sure, saySonra, sureSonra;         // özetten beri / son kesin sayıdan beri
    private boolean zamanla;                               // blok bildirimi güvenilmez çıktıysa
    String son = "";

    void kirildi() { say++; saySonra++; }
    void kaziyor(double sn) { sure += sn; sureSonra += sn; }
    private double ek(double s, double t) { return zamanla ? (Double.isNaN(hiz) ? 0 : t * hiz) : s * oran; }
    double deger() { return kesin + ek(saySonra, sureSonra); }

    /** Rankup mesajındaki tam sayı. */
    void tam(double v) { son = "tam " + Math.round(v) + " panel " + Math.round(deger()); kesin = v; saySonra = sureSonra = 0; }
    /** Madencilik özeti: son özetten beri kırılan n blok. Araya giren tam sayıdan önceki pay düşülür. */
    void ozet(double n) {
        double yuvarlama = n < 1000 ? 0 : Math.pow(1000, Math.floor(Math.log10(n) / 3)) / 20;   // "1.5K" = 1450-1550
        if (Math.abs(say - n) <= yuvarlama) n = say;                                            // ekranda sayılan daha kesin
        double tahmin = deger(), pay = zamanla ? (sure > 0 ? sureSonra / sure : 1) : say > 0 ? saySonra / say : sure > 0 ? sureSonra / sure : 1;
        if (!Double.isNaN(kesin)) kesin += n * pay;
        son = "ozet " + Math.round(n) + " sayilan " + Math.round(say) + " sure " + sure + " pay " + pay + " kesin " + Math.round(kesin) + " panel " + Math.round(tahmin);
        if (sure >= 3 && n >= 5000) { double h = n / sure; hiz = Double.isNaN(hiz) ? h : hiz * 0.4 + h * 0.6; }
        if (n >= 20000) { zamanla = say < n * 0.2; if (!zamanla) oran = Math.max(0.2, Math.min(5, oran * 0.3 + n / say * 0.7)); }
        say = sure = saySonra = sureSonra = 0;
    }
}
