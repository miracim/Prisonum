package prisonpaneli;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.function.*;

/** O tuşu: Prisonum ayarları, AesirMC duraklatma menüsü görünümünde. Sekmeler: Panel, Görünüm, Sohbet, Hedefler, Oyuncu. */
final class AyarEkrani extends Screen {
    private static final String[] SEKME = {"Panel", "Sohbet", "Hedefler", "Görünüm", "Oyuncu"};
    private static final String[] BOLUM = {"PANEL İÇERİĞİ", "SOHBETTE GÖSTER", "HEDEFLER", "GÖRÜNÜM", "OYUNCU"};
    private static int sekme;
    private boolean onay,dar;
    private int sol,ustY,nav,toplam;
    private static final int[] SIRA={0,3,1,2,4}, SIMGE={0,1,2,12,13};

    private final Map<AbstractWidget,String> yardim=new LinkedHashMap<>();
    private <T extends AbstractWidget> T ekle(T w) {
        yardim.put(w,w.getMessage().getString());
        return addRenderableWidget(w);
    }
    private final Screen onceki;
    private int sx, sy, sw, sh, rx, rw, ilk, kapasite, sira, adim, ust;
    private record Satir(AbstractWidget widget, int no, String etiket) {}
    private final List<Satir> liste = new ArrayList<>();
    private AesirDugme yukari, asagi;
    private static final String SURUM = FabricLoader.getInstance().getModContainer("prisonum").map(m -> m.getMetadata().getVersion().getFriendlyString().replaceAll("\\+.*", "")).orElse("");

    AyarEkrani() { this(null); }
    AyarEkrani(Screen onceki) { super(Component.literal("Prison Ayarları")); this.onceki=onceki; }

    @Override protected void init() {
        liste.clear();
        yardim.clear();
        sira=0;
        HudKoprusu.kose();
        toplam=Math.min(440,width-12);
        dar=toplam<383;
        nav=dar?31:Math.min(83,toplam-309);
        rw=Math.min(160,Math.max(98,toplam-nav-190));
        sw=toplam-nav-rw-8;
        sol=(width-toplam)/2;
        sx=sol+nav+4;
        rx=sx+sw+4;
        sh=Math.min(216,height-44);
        ustY=(height-sh-30)/2;
        sy=ustY+30;
        ust=sy+23;
        adim=sekme==0?Math.max(14,(sh-57)/9):Math.min(21,(sh-57)/7);
        kapasite=Math.max(1,(sy+sh-34-ust)/adim);
        var a=PrisonPaneli.ayar;
        if(onay) {
            int orta=width/2;
            ekle(AesirDugme.basit(orta-99,height/2+10,96,19,0,"Vazgeç",()->{onay=false; rebuildWidgets();}));
            ekle(AesirDugme.basit(orta+3,height/2+10,96,19,AesirDugme.KIRMIZI,"Sıfırla",()->{
                PrisonPaneli.sifirla(); HudKoprusu.kose(); onay=false; ilk=0; rebuildWidgets();
            }));
            return;
        }
        for(int i=0;i<SIRA.length;i++) {
            int n=SIRA[i];
            int aralik=Math.min(23,(sh-63)/6);
            var d=AesirDugme.basit(sol+4,sy+21+i*aralik,nav-8,aralik-2,AesirDugme.MENU,SEKME[n],
                ()->{ sekme=n; ilk=0; rebuildWidgets(); }).ikon(SIMGE[n]).dar(dar);
            d.active=n!=sekme;
            ekle(d);
        }
        ekle(AesirDugme.basit(sol+4,sy+sh-41,nav-8,16,AesirDugme.SILIK,"Sıfırla",()->{
            onay=true; rebuildWidgets();
        }).ikon(25).dar(dar));
        ekle(AesirDugme.basit(sol+4,sy+sh-23,nav-8,18,AesirDugme.ANA,"Kaydet",this::onClose).ikon(24).dar(dar));
        if(sekme==0) {
            ekle(new AesirDugme(sx+sw-65,sy+4,59,15,0,()->"HUD",null,null,
                ()->a.acik=!a.acik).anahtar(()->a.acik));
        }
        if(sekme!=4) {
            if(HudKoprusu.var()) {
                ekle(AesirDugme.basit(rx+6,sy+sh-24,rw-12,18,AesirDugme.DUZEN,"HUD Düzeni",
                    ()->{ if(a.acik) HudKoprusu.ac(this); else { sekme=0; ilk=0; rebuildWidgets(); } }).ikon(18));
            } else {
                ekle(new AesirDugme(rx+5,sy+sh-24,rw-10,18,AesirDugme.NORMAL,()->"Köşe",
                    ()->PrisonPaneli.konumAdi(a.x,a.y),
                    ()->Tema.ALTIN,()->PrisonPaneli.konum(siradaki(a.x,a.y))));
            }
        }
        yukari=ekle(AesirDugme.basit(sx+sw-39,sy+5,15,13,0,"↑",()->kaydir(-1)));
        asagi=ekle(AesirDugme.basit(sx+sw-21,sy+5,15,13,0,"↓",()->kaydir(1)));
        switch (sekme) {
            case 0 -> {
                ac("Vuruş kalitesi",()->a.kalite,v->a.kalite=v);
                ac("Rütbe",()->a.rutbe,v->a.rutbe=v);
                ac("Prestij",()->a.prestij,v->a.prestij=v);
                ac("Asistan",()->a.asistan,v->a.asistan=v);
                ac("Hızlı Kazma",()->a.perk,v->a.perk=v);
                ac("Mücevher",()->a.mucevher,v->a.mucevher=v);
                ac("Kazanç / dk",()->a.kazanc,v->a.kazanc=v);
                ac("Etkinlikler",()->a.etkinlik,v->a.etkinlik=v);
                ac("Türkiye saati",()->a.saat,v->a.saat=v);
            }
            case 3 -> {
                secim("Konum",()->PrisonPaneli.konumAdi(a.x,a.y),()->PrisonPaneli.konum(siradaki(a.x,a.y)));
                secim("Boyut",()->"%"+Math.round(a.boyut*100),()->a.boyut=a.boyut>=1.45?0.5:Math.round((a.boyut+0.1)*10)/10.0);
                secim("Arka plan",()->"%"+a.panelOpaklik,()->a.panelOpaklik=a.panelOpaklik>=100?30:a.panelOpaklik+10);
                ac("Vuruş grafiği",()->a.grafikAcik,v->a.grafikAcik=v);
            }
            case 4 -> {}
            case 1 -> {
                ac("Adımı vurgula", () -> a.adVurgu, v -> a.adVurgu = v); ac("Adım geçince ses çal", () -> a.adSes, v -> a.adSes = v);
                gizle("Rütbe duyuruları", () -> a.gizleRutbe, v -> a.gizleRutbe = v); gizle("Ana damar duyuruları", () -> a.gizleAnaDamar, v -> a.gizleAnaDamar = v);
                gizle("Savaş ve kolezyum", () -> a.gizleSavas, v -> a.gizleSavas = v); gizle("Eşya temizliği", () -> a.gizleTemizlik, v -> a.gizleTemizlik = v);
                gizle("Sandık açılışları", () -> a.gizleSandik, v -> a.gizleSandik = v);
            }
            default -> {
                kutu("Çekiç seviyesi", String.valueOf(a.hedefCekic), s -> { double v = Veri.sayi(s); if (!Double.isNaN(v)) a.hedefCekic = (int) Math.max(0, v); });
                kutu("Tetikleme seviyesi", String.valueOf(a.hedefTetik), s -> { double v = Veri.sayi(s); if (!Double.isNaN(v)) a.hedefTetik = (int) Math.max(0, v); });
                kutu("İyi vuruş eşiği", String.valueOf(Math.round(a.iyiVurus)), s -> { double v = Veri.sayi(s); if (!Double.isNaN(v) && v > 0) a.iyiVurus = v; });
                kutu("Mücevher rezervi", Veri.yaz(a.tutMucevher), s -> { double v = Veri.sayi(s); if (!Double.isNaN(v)) a.tutMucevher = Math.max(0, v); });
                kutu("Ruh rezervi", Veri.yaz(a.tutRuh), s -> { double v = Veri.sayi(s); if (!Double.isNaN(v)) a.tutRuh = Math.max(0, v); });
                kutu("Ek para payı (%)", String.valueOf(Math.round(a.paraPayi * 100)), s -> { double v = Veri.sayi(s); if (!Double.isNaN(v)) a.paraPayi = Math.max(0, v) / 100.0; });
                kutu("Yan hesap adı", a.yanHesap, s -> a.yanHesap = s.trim());
            }
        }
        kaydir(0);
    }
    private static int siradaki(double x, double y) {
        for (int i = 0; i < PrisonPaneli.KONUM.length; i++) if (PrisonPaneli.KONUM[i].equals(PrisonPaneli.konumAdi(x, y))) return (i + 1) % PrisonPaneli.KONUM.length;
        return 0;
    }

    private void tam(AbstractWidget w) {
        int no=(sira+1)/2;
        liste.add(new Satir(ekle(w),no,null));
        sira=2*(no+1);
    }
    private void ac(String ad,BooleanSupplier al,Consumer<Boolean> ver) {
        int w=sw-14,x=sx+7;
        var d=new AesirDugme(x,0,w,adim-1,0,()->ad,null,null,
            ()->ver.accept(!al.getAsBoolean())).anahtar(al);
        liste.add(new Satir(ekle(d),sira/2,null));
        sira+=2;
    }
    private void gizle(String ad,BooleanSupplier al,Consumer<Boolean> ver) {
        ac(ad,()->!al.getAsBoolean(),v->ver.accept(!v));
    }
    private void secim(String ad,Supplier<String> deger,Runnable is) {
        tam(new AesirDugme(sx+7,0,sw-14,adim-1,AesirDugme.NORMAL,()->ad,deger,()->Tema.ALTIN,is));
    }
    private void kutu(String ad,String deger,Consumer<String> ver) {
        int w=ad.equals("Yan hesap adı")?sw-98:Math.max(44,sw-122);
        EditBox k=new EditBox(font,sx+sw-13-w,0,w,10,Component.literal(ad));
        k.setBordered(false);
        k.setTextColor(Tema.KREM);
        k.setMaxLength(24);
        k.setValue(deger); k.moveCursorToStart(false);
        k.setResponder(ver);
        liste.add(new Satir(ekle(k),sira/2,ad));
        sira+=2;
    }
    private void sayi(String ad,int deger,int min,int max,IntConsumer ver) {
        kutu(ad,Integer.toString(deger),v->{});
        EditBox k=(EditBox)liste.getLast().widget;
        k.setFilter(v->v.matches("[0-9]{0,4}"));
        k.setResponder(v->{
            int n=v.isEmpty()?-1:Integer.parseInt(v);
            boolean uygun=n>=min && n<=max;
            k.setTextColor(uygun?Tema.KREM:Tema.KIRMIZI);
            if(uygun) ver.accept(n);
        });
    }
    private int satirSayisi() { return (sira+1)/2; }
    private void kaydir(int fark) {
        int son=Math.max(0,satirSayisi()-kapasite);
        ilk=Math.clamp(ilk+fark,0,son);
        yukari.visible=asagi.visible=son>0;
        yukari.active=ilk>0;
        asagi.active=ilk<son;
        for(var r:liste) {
            int i=r.no-ilk;
            r.widget.visible=i>=0 && i<kapasite;
            if (!r.widget.visible && r.widget==getFocused()) setFocused(null);
            r.widget.setY(ust+i*adim+(r.etiket==null?0:(adim-10)/2));
        }
    }
    @Override public boolean mouseScrolled(double x,double y,double h,double v) {
        if(onay || x<sx || x>sx+sw || y<sy || y>sy+sh || v==0) return false;
        kaydir(v>0?-1:1);
        return true;
    }
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float d) {
        g.fillGradient(0,0,width,height,0xA30B0805,0xC7090705);
        if(onay) {
            Tema.pencere(g,width/2-111,height/2-42,222,82);
            return;
        }
        Tema.pencere(g,sol,ustY,toplam,26);
        Tema.pencere(g,sol,sy,nav,sh);
        Tema.pencere(g,sx,sy,sw,sh);
        Tema.pencere(g,rx,sy,rw,sh);
        for(var r:liste) if(r.etiket!=null && r.widget.visible) {
            var k=r.widget;
            int y=k.getY()-(adim-10)/2;
            boolean ustunde=mx>=sx+7 && mx<sx+sw-7 && my>=y && my<y+adim;
            g.fill(sx+7,y,sx+sw-7,y+adim-2,ustunde?Tema.KART_UST:Tema.KART);
            Tema.yuzey(g,k.getX()-5,y,k.getWidth()+11,adim-2,Tema.ICERI,
                k.isFocused()?Tema.TURUNCU:ustunde?Tema.ALTIN:Tema.KENAR);
            int renk=Tema.ton(r.etiket);
            g.drawString(font,r.etiket,sx+11,k.getY()+1,renk==Tema.ALTIN?Tema.KREM:renk,false);
        }
        int x=rx+5,y=sy+22,w=rw-10,h=sh-(sekme==4?97:66);
        Tema.yuzey(g,x,y,w,h,Tema.ICERI,Tema.KENAR);
        for(int i=x+8;i<x+w-1;i+=10) for(int j=y+8;j<y+h-1;j+=10)
            g.fill(i,j,i+1,j+1,0xFF362E23);
        for(int i:new int[]{x,x+w-6}) for(int j:new int[]{y,y+h-1})
            g.fill(i,j,i+6,j+1,Tema.KENAR_ACIK);
    }
    private void baslik(GuiGraphics g) {
        var p=Minecraft.getInstance().player;
        if(p!=null) PlayerFaceRenderer.draw(g,p.getSkin(),sol+7,ustY+5,16);
        else Tema.ikon(g,sol+11,ustY+9,9,Tema.ALTIN);
        var bas=Component.literal("PRISON").withStyle(net.minecraft.ChatFormatting.BOLD);
        var son=Component.literal("UM").withStyle(net.minecraft.ChatFormatting.BOLD);
        g.drawString(font,bas,sol+30,ustY+9,Tema.SARI,true);
        g.drawString(font,son,sol+30+font.width(bas),ustY+9,Tema.MAVI,true);
        int x=sol+30+font.width(bas)+font.width(son)+8;
        g.drawString(font,"v"+SURUM,x,ustY+9,Tema.GRI,false);
        int r=sol+toplam-9;
        if(PrisonPaneli.prestij()>=0) {
            String prestij="Prestij "+PrisonPaneli.prestij();
            r-=font.width(prestij);
            Tema.ikon(g,r-12,ustY+9,10,Tema.MOR);
            g.drawString(font,prestij,r,ustY+9,Tema.MOR,false);
            r-=21;
            g.fill(r,ustY+7,r+1,ustY+19,Tema.KENAR);
            r-=9;
        }
        String isim=font.plainSubstrByWidth(PrisonPaneli.ben(),Math.max(0,r-x-43));
        g.drawString(font,isim,r-font.width(isim),ustY+9,Tema.MAVI,false);
        if(toplam>=407 && font.width(isim)+font.width(PrisonPaneli.IMZA)+28<r-x-35)
            g.drawString(font,PrisonPaneli.IMZA,x+43,ustY+9,Tema.SOLUK,false);
    }
    private void aciklama(GuiGraphics g,String detay) {
        int y=sy+sh-32;
        g.fill(sx+7,y,sx+sw-7,y+1,Tema.KENAR);
        var lines=font.split(Component.literal(detay),sw-16);
        int ty=y+Math.max(3,(33-9*lines.size())/2);
        for(var line:lines) {
            if(ty+8>sy+sh-1) break;
            g.drawString(font,line,sx+8,ty,Tema.GRI,false);
            ty+=9;
        }
    }
    @Override public void render(GuiGraphics g,int mx,int my,float d) {
        super.render(g,mx,my,d);
        if(onay) {
            g.drawCenteredString(font,"Ayarlar sıfırlansın mı?",width/2,height/2-31,Tema.ALTIN);
            g.drawCenteredString(font,"Tüm sekmeler varsayılana döner.",width/2,height/2-14,Tema.KREM);
            g.drawCenteredString(font,"Ölçüm geçmişin korunur.",width/2,height/2-2,Tema.GRI);
            return;
        }
        baslik(g);
        if(!dar) g.drawString(font,"AYARLAR",sol+9,sy+7,Tema.ALTIN,false);
        else Tema.ikon(g,sol+12,sy+7,12,Tema.ALTIN);
        g.drawString(font,BOLUM[sekme],sx+8,sy+8,Tema.ALTIN,false);
        if(yukari.visible) {
            String k=(ilk+1)+"–"+(ilk+kapasite)+"/"+satirSayisi();
            g.drawString(font,k,sx+sw-43-font.width(k),sy+8,Tema.GRI,false);
        }
        var a=PrisonPaneli.ayar;
        String detay="";
        if(sekme==1) {
            int t=ust+2*adim;
            g.fill(sx+7,t-1,sx+sw-7,t,Tema.KENAR_ACIK);
        }
        if(sekme==4) oyuncu(g,mx,my);
        else {
            boolean acik=a.acik;
            String ad=rw<120?"HUD":"ÖNİZLEME";
            g.drawString(font,ad,rx+8,sy+8,Tema.ALTIN,false);
            String durum=acik?"Açık":"Gizli";
            int renk=acik?Tema.YESIL:Tema.GRI;
            int sag=rx+rw-8-font.width(durum);
            g.fill(sag-7,sy+10,sag-3,sy+14,renk);
            g.drawString(font,durum,sag,sy+8,renk,false);
            detay=PrisonPaneli.onizle(g,rx+8,sy+25,rw-16,sh-72,mx,my);
            String konum=PrisonPaneli.konumAdi(a.x,a.y);
            g.drawString(font,konum,rx+8,sy+sh-38,Tema.GRI,false);
            String oran="%"+Math.round(a.boyut*100);
            g.drawString(font,oran,rx+rw-8-font.width(oran),sy+sh-38,Tema.KREM,false);
        }
        if(sekme==3) {
            int y=ust+adim*4+7;
            if(y+47<sy+sh-30) {
                g.drawString(font,"SKOR TABLOSU",sx+8,y,Tema.ALTIN,false);
                String[] etiket={"Para","Jeton","Maden ruhu","Mücevher","Prestij","Rütbe"};
                int[] ikon={14,15,16,17,10,6};
                for(int i=0;i<6;i++) {
                    int x=sx+9+(i%2)*(sw-14)/2,by=y+14+12*(i/2);
                    int renk=Tema.ton(etiket[i]);
                    Tema.ikon(g,x,by,ikon[i],renk);
                    g.drawString(font,etiket[i],x+11,by,renk,false);
                }
            }
        }
        for(var e:yardim.entrySet()) {
            var k=e.getKey();
            if(k.visible && k.isMouseOver(mx,my)) detay=Bilgi.metni(e.getValue());
        }
        for(var r:liste) if(r.etiket!=null && r.widget.visible && mx>=sx+5 && mx<sx+sw-5
            && my>=r.widget.getY()-3 && my<r.widget.getY()+13) detay=Bilgi.metni(r.etiket);
        if(!a.acik && detay.equals(Bilgi.metni("HUD Düzeni"))) detay="Düzenlemek için Panel bölümünden HUD anahtarını aç.";
        if(detay.isEmpty()) detay=Bilgi.metni(SEKME[sekme]);
        aciklama(g,detay);
    }
    private void oyuncu(GuiGraphics g,int mx,int my) {
        var p=Minecraft.getInstance().player;
        g.drawString(font,"KARAKTER",rx+8,sy+8,Tema.ALTIN,false);
        if(p!=null) InventoryScreen.renderEntityInInventoryFollowsMouse(g,rx+7,sy+24,rx+rw-7,
            sy+sh-77,(int)((sh-102)*0.43),0.0625f,mx,my,p);
        g.drawCenteredString(font,PrisonPaneli.ben(),rx+rw/2,sy+sh-65,Tema.MAVI);
        g.drawCenteredString(font,"Prisonum",rx+rw/2,sy+sh-41,Tema.SARI);
        g.drawCenteredString(font,PrisonPaneli.IMZA,rx+rw/2,sy+sh-24,Tema.GRI);
        satir(g,"Prestij",PrisonPaneli.prestij()<0?"—":String.valueOf(PrisonPaneli.prestij()),Tema.MOR,0);
        satir(g,"Son vuruş",Kalite.sonVurus<0?"—":Veri.yaz(Kalite.sonVurus),Tema.MAVI,1);
        satir(g,"Ortalama",Double.isNaN(Kalite.ortalama())?"—":Veri.yaz(Kalite.ortalama()),Tema.YESIL,2);
        satir(g,"En iyi hız",Double.isNaN(Kalite.enIyiHiz)?"—":Veri.yaz(Kalite.enIyiHiz)+"/sn",Tema.KREM,3);
    }
    private void satir(GuiGraphics g,String ad,String deger,int renk,int i) {
        int y=ust+i*22;
        g.fill(sx+7,y,sx+sw-7,y+20,Tema.KART);
        g.drawString(font,ad,sx+13,y+6,Tema.GRI,false);
        g.drawString(font,deger,sx+sw-13-font.width(deger),y+6,renk,false);
    }
    @Override public void onClose() {
        if(onay) { onay=false; rebuildWidgets(); return; }
        PrisonPaneli.kaydet();
        Minecraft.getInstance().setScreen(onceki);
    }
    @Override public boolean isPauseScreen() { return false; }
}
