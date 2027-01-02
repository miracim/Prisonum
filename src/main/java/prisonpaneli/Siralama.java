package prisonpaneli;

import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

final class Siralama {
    enum Tur {
        BLOCKS_MINED_MONTHLY("Aylık blok",9,Tema.MAVI), GEMS_EARNED_MONTHLY("Aylık mücevher",17,Tema.TAS),
        SHARDS_EARNED_MONTHLY("Aylık ruh",16,Tema.RUH), TOKENS_EARNED_MONTHLY("Aylık jeton",15,Tema.JETON),
        MONEY_EARNED("Para",14,Tema.PARA), REBIRTH("Prestij",10,Tema.MOR),
        BLOCKS_MINED_DAILY("Günlük blok",9,Tema.YESIL), RANK("Rütbe",6,Tema.ALTIN),
        SKILL_TOTAL("Beceri",7,Tema.SARI), PLAYTIME("Oyun süresi",3,Tema.MAVI),
        AFK_BLOCKS("AFK blok",9,Tema.RUH), CRATES_OPENED("Kasa",8,Tema.SARI),
        BEACONS_FOUND("Fener",8,Tema.RUH), DRAGON_EGGS("Ejder yumurtası",8,Tema.MOR),
        GOD_AREA_WINS("Tanrı alanı",6,Tema.ALTIN), PVP_KILLS("PvP",7,Tema.KIRMIZI),
        DISTINCT_HEADS("Kelle",1,Tema.KIRMIZI), BOSS_POINTS("Boss puanı",6,Tema.TAS),
        DAILY_STREAK("Gün serisi",8,Tema.YESIL), DAILY_CLAIMS("Günlük ödül",8,Tema.SARI),
        CHAT_GAME_WINS("Sohbet oyunu",1,Tema.MAVI), ASCENSION("Yükseliş",7,Tema.MOR),
        FOREST_SOUL_EARNED("Orman ruhu",16,Tema.YESIL), FOREST_LOGS("Odun",9,Tema.YESIL),
        FOREST_FISH("Balık",9,Tema.RUH), FOREST_MOBS("Orman avı",9,Tema.YESIL),
        BLOCKS_MINED("Genel blok",9,Tema.MAVI), GEM("Genel mücevher",17,Tema.TAS),
        SHARD("Genel ruh",16,Tema.RUH), TOKEN("Genel jeton",15,Tema.JETON);
        boolean aylik(){return name().endsWith("_MONTHLY");}
        final String ad;
        final int ikon,renk;
        Tur(String ad,int ikon,int renk){this.ad=ad;this.ikon=ikon;this.renk=renk;}
        int bit(){return 1<<ordinal();}
    }
    record Veri(int sira,int toplam,String deger,String fark,int degisim,long zaman,boolean eski) {
        boolean bayat(){return eski || System.currentTimeMillis()-zaman>360000;}
        String ozet(){
            if(sira==0) return eski?"Hata":"Sırasız";
            return (bayat()?"~":"")+"#"+sira+(degisim==0?"":degisim>0?" +"+degisim:" "+degisim);
        }
    }
    private static final Tur[] TURLER=Tur.values();
    private static final Map<Tur,Veri> son=new ConcurrentHashMap<>();
    private static final Map<Tur,Long> kontrol=new ConcurrentHashMap<>();
    private static volatile boolean mesgul;
    private static volatile long bekle;
    private static String hesap="";
    private static int imlec;
    private static class Baglanti {
        static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build();
    }
    static Veri oku(String json,String ad,Veri once,long t) {
        var obj=JsonParser.parseString(json).getAsJsonObject();
        String hal=obj.get("hal").getAsString();
        if(hal.equals("okunamadi")) throw new IllegalArgumentException();
        if(!hal.equals("var") && !hal.equals("bos") && !hal.equals("yok")) throw new IllegalArgumentException();
        if(!hal.equals("var")) return new Veri(0,0,"","",0,t,false);
        int s=obj.get("sira").getAsInt(),n=obj.get("toplam").getAsInt();
        if(!ad.equalsIgnoreCase(obj.get("ad").getAsString()) || s<1 || n<s) throw new IllegalArgumentException();
        String fark=obj.has("fark")&&!obj.get("fark").isJsonNull()?obj.get("fark").getAsString():"";
        int d=once==null||once.sira==0?0:once.sira-s;
        return new Veri(s,n,obj.get("deger").getAsString(),fark,d,t,false);
    }
    record Kisi(int no,String ad,String miktar){}
    record Komsu(Veri veri,Kisi ust,Kisi alt,String fark){}
    static String altFark(Tur k,Veri v){
        var c=komsular.get(k);
        return c==null || c.veri!=v?"":c.fark;
    }
    static String mesafe(String ben,String alt){
        if(!SAYI.matcher(ben).matches() || !SAYI.matcher(alt).matches()) return "";
        double fark=prisonpaneli.Veri.sayi(ben)-prisonpaneli.Veri.sayi(alt);
        if(!Double.isFinite(fark) || fark<0) return "";
        return "~"+prisonpaneli.Veri.yaz2(fark).replace(".00","").replace('.',',');
    }
    private static final Map<Tur,Komsu> komsular=new ConcurrentHashMap<>();
    static Veri bilgi(Tur k){return son.get(k);}
    static Kisi rakip(Tur k,Veri v,boolean ust){
        Komsu c=komsular.get(k);
        return c==null || c.veri!=v?null:ust?c.ust:c.alt;
    }
    private static final java.util.regex.Pattern AD=java.util.regex.Pattern.compile("href=\"/oyuncu/([a-zA-Z0-9_]{1,16})\"");
    private static final java.util.regex.Pattern SAYI=java.util.regex.Pattern.compile("[0-9][0-9.,]*[a-zA-Z]*");
    private static Kisi satir(String page,int n){
        if(n<1 || n>100) return null;
        int i=page.indexOf("id=\"sira-"+n+"\"");
        if(i<0) return null;
        int j=page.indexOf("</tr>",i);
        if(j<i || j-i>8192) return null;
        String satir=page.substring(i,j);
        var ad=AD.matcher(satir);
        int td=satir.lastIndexOf("<td");
        if(!ad.find() || td<0) return null;
        var miktar=SAYI.matcher(satir.substring(td).replaceAll("<[^>]+>"," ").strip());
        return new Kisi(n,ad.group(1),miktar.lookingAt()?miktar.group():satir.substring(td).replaceAll("<[^>]+>"," ").strip());
    }
    static Komsu esle(String page,Veri v,String ad){
        Kisi ben=satir(page,v.sira);
        if(ben==null || !ben.ad.equalsIgnoreCase(ad)) return null;
        Kisi alt=satir(page,v.sira+1);
        String fark=alt==null || !SAYI.matcher(v.deger).matches()?"":mesafe(v.deger,alt.miktar);
        return new Komsu(v,satir(page,v.sira-1),alt,fark);
    }
    private static Tur hedef;
    private static long beklet,sonIslem;
    static void bak(Tur k,String ad,long t){
        if(k!=hedef){hedef=k;beklet=t+220;}
        if(k!=null && t>=beklet) tik(ad,k.bit(),t);
    }
    static void tik(String ad,int secim,long t){
        if(mesgul || t<sonIslem+650) return;
        if(!hesap.equals(ad)){son.clear();komsular.clear();kontrol.clear();hesap=ad;}
        if(secim==0 || t<bekle || !ad.matches("[a-zA-Z0-9_]{1,16}")) return;
        Tur[] turler=Tur.values();
        for(int i=0;i<turler.length;i++){
            Tur k=turler[imlec];
            imlec=(imlec+1)%turler.length;
            if((secim&k.bit())==0 || t<kontrol.getOrDefault(k,0L)) continue;
            sonIslem=t;mesgul=true;
            Thread.startVirtualThread(()->getir(k,ad));
            break;
        }
    }
    private static void getir(Tur k,String ad){
        Veri v=son.get(k);
        try{
            var url=URI.create("https://prison.aesirmc.com/api/sira?ad="+ad+"&k="+k.name());
            var req=HttpRequest.newBuilder(url).timeout(Duration.ofSeconds(10)).header("User-Agent","Prisonum/1.1").build();
            var r=Baglanti.HTTP.send(req,HttpResponse.BodyHandlers.ofString());
            if(r.statusCode()!=200){
                if(r.statusCode()==429 || r.statusCode()==403) bekle=System.currentTimeMillis()+900000;
                throw new IllegalStateException();
            }
            Veri yeni=oku(r.body(),ad,v,System.currentTimeMillis());
            son.put(k,yeni);
            komsular.remove(k);
            if(yeni.sira<=100){
                try {
                    String period=k.aylik()?"ay":"genel";
                    var adres=URI.create("https://prison.aesirmc.com/siralamalar?p="+period+"&k="+k.name());
                    var tablo=Baglanti.HTTP.send(HttpRequest.newBuilder(adres).timeout(Duration.ofSeconds(10))
                        .header("User-Agent","Prisonum/1.1.1").build(),HttpResponse.BodyHandlers.ofString());
                    if(tablo.statusCode()==200){
                        if(yeni.sira==0){
                            // Ad yalnızca yayımlanmış ilk 100 listesinde varsa sırayı tamamla.
                            for(int i=1;i<=100;i++){
                                Kisi row=satir(tablo.body(),i);
                                if(row!=null && row.ad.equalsIgnoreCase(ad)){
                                    yeni=new Veri(i,0,row.miktar,"",0,System.currentTimeMillis(),false);
                                    son.put(k,yeni);
                                    break;
                                }
                            }
                        }
                        var c=esle(tablo.body(),yeni,ad);
                        if(c!=null) komsular.put(k,c);
                    }else if(tablo.statusCode()==429 || tablo.statusCode()==403) bekle=System.currentTimeMillis()+900000;
                }catch(Exception ignored){ /* Kişisel sonuç geçerli kalır. */ }
            }
        }catch(Exception e){
            son.put(k,v==null?new Veri(0,0,"","",0,0,true):
                new Veri(v.sira,v.toplam,v.deger,v.fark,v.degisim,v.zaman,true));
            bekle=Math.max(bekle,System.currentTimeMillis()+15000);
        }finally{
            Veri sonuc=son.get(k);
            kontrol.put(k,System.currentTimeMillis()+(sonuc==null||sonuc.eski?25000:sonuc.sira==0?120000:300000));
            mesgul=false;
        }
    }
    static Tur kategori(String ad){
        for(var k:TURLER) if(k.ad.equals(ad)) return k;
        return null;
    }
    static String ozet(Tur k){
        Veri v=son.get(k);
        return v==null?"…":v.ozet();
    }
    static String detay(Tur k){
        Veri v=son.get(k);
        if(v==null) return "Prison’da otomatik sorgulanır. İlk sonuç bekleniyor.";
        if(v.sira==0) return v.eski?"Siteye ulaşılamadı. Otomatik tekrar denenecek.":"Bu kategoride yayımlanmış bir sıra yok.";
        long dk=Math.max(0,(System.currentTimeMillis()-v.zaman)/60000);
        String fark=v.sira==1?"Lidersin":v.fark.isEmpty()?"":"Üst sıraya "+v.fark;
        return "#"+v.sira+(v.toplam>0?" / "+v.toplam:"")+"  ·  "+v.deger+"\n"+fark+"\n"+(v.bayat()?"Eski veri":"Kontrol")+" · "+dk+" dk önce";
    }
}
