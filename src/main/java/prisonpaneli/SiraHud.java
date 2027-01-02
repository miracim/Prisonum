package prisonpaneli;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Ana istatistiklerden bağımsız sıralama kartı. */
final class SiraHud {
    private static final Siralama.Tur[] TUR=Siralama.Tur.values();
    private static final int W=178;
    private static final int SOL=8, SAG=W-8;

    static void ciz(GuiGraphics g){
        var a=PrisonPaneli.ayar;
        if(!a.siraAcik || a.siralama==0) return;
        int adet=Integer.bitCount(a.siralama);
        int adim=a.siraRakip?41:18;
        int h=21+adim*adet;
        float b=Math.min(.9f,Math.min((g.guiWidth()*.46f)/W,(g.guiHeight()-44f)/h));
        if(b<=0) return;
        var f=Minecraft.getInstance().font;
        g.pose().pushMatrix();
        g.pose().translate(a.siraSag?g.guiWidth()-6-Math.round(W*b):6,6);
        g.pose().scale(b,b);
        int alpha=Math.clamp(a.panelOpaklik,40,100)*255/100;
        g.fill(0,0,W,h,(alpha<<24)|0x17130F);
        g.fill(0,0,W,1,Tema.TURUNCU);
        g.fill(0,1,W,18,0xAB322719);
        Tema.ikon(g,SOL,6,7,Tema.SARI);
        boolean aylik=(a.siralama&~15)==0;
        g.drawString(f,aylik?"AYLIK SIRALAMA":"SIRALAMA",SOL+12,6,Tema.SARI,false);
        sag(g,f,a.siraRakip?"FARK":"DEĞER",6,Tema.GRI);
        int y=20;
        for(var k:TUR) if((a.siralama&k.bit())!=0){
            var v=Siralama.bilgi(k);
            if(y!=20) g.fill(SOL,y-1,SAG,y,Tema.KENAR);
            g.fill(3,y+3,5,y+13,k.renk);
            String no=v==null?"…":v.sira()==0?v.ozet():"#"+v.sira();
            int nw=Math.max(22,f.width(no)+6);
            Tema.yuzey(g,SOL,y+2,nw,12,0xFF342A20,Tema.KENAR_ACIK);
            g.drawString(f,no,SOL+(nw-f.width(no))/2,y+4,k.renk,false);
            String ad=aylik?k.ad.replace("Aylık ",""):k.ad;
            if(ad.equals("ruh")) ad="Maden ruhu";
            if(aylik) ad=Character.toUpperCase(ad.charAt(0))+ad.substring(1);
            String deger=v!=null && v.sira()==0 && k==Siralama.Tur.RANK?PrisonPaneli.mevcutRutbe():v==null||v.sira()==0?"":(v.bayat()?"~":"")+v.deger();
            int x=SOL+nw+5;
            deger=kisalt(f,deger,SAG-x-30);
            g.drawString(f,kisalt(f,ad,SAG-x-f.width(deger)-4),x,y+4,k.renk,false);
            sag(g,f,deger,y+4,Tema.KREM);
            if(a.siraRakip) {
                if(v==null || v.sira()==0){
                    g.drawString(f,v==null?"Sıra sorgulanıyor…":v.eski()?"Bağlantı bekleniyor":"Site sıra yayımlamadı",SOL,y+20,Tema.GRI,false);
                } else {
                    rakip(g,f,k,v,true,y+17);
                    rakip(g,f,k,v,false,y+28);
                }
            }
            y+=adim;
        }
        g.pose().popMatrix();
    }
    private static void rakip(GuiGraphics g,Font f,Siralama.Tur k,Siralama.Veri v,boolean ust,int y){
        int renk=ust?Tema.TURUNCU_ACIK:Tema.YESIL;
        if(ust && v.sira()==1){
            Tema.ikon(g,SOL,y,6,Tema.SARI);
            g.drawString(f,"Lidersin",SOL+12,y,Tema.SARI,false);
            return;
        }
        if(!ust && v.sira()==v.toplam()){
            g.drawString(f,"Arkanda oyuncu yok",SOL,y,Tema.GRI,false);
            return;
        }
        var kisi=Siralama.rakip(k,v,ust);
        String isim=kisi==null?(ust?"Üst sıra":"Alt sıra"):kisi.ad();
        String fark=ust?v.fark():Siralama.altFark(k,v);
        String durum=fark.isBlank()?"—":fark+(ust?" kaldı":" öndesin");
        if(f.width(durum)>83) durum=ust?"-"+fark:"+"+fark;
        int px=SOL+4;
        for(int i=0;i<4;i++){
            int py=y+(ust?2+i:5-i);
            g.fill(px-i,py,px+i+1,py+1,renk);
        }
        g.drawString(f,kisalt(f,isim,SAG-SOL-16-f.width(durum)),SOL+12,y,Tema.GRI,false);
        sag(g,f,durum,y,fark.isBlank()?Tema.SOLUK:renk);
    }
    private static String kisalt(Font f,String s,int w){
        return f.width(s)<=w?s:f.plainSubstrByWidth(s,Math.max(0,w-7))+"..";
    }
    private static void sag(GuiGraphics g,Font f,String s,int y,int renk){
        g.drawString(f,s,SAG-f.width(s),y,renk,false);
    }
}
