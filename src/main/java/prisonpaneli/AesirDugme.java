package prisonpaneli;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import java.util.function.Supplier;

/** Aesir menüsündeki gibi düğme: koyu kutu, bronz kenar; ana düğme turuncu, vurgulu düğme altın çerçeve. */
final class AesirDugme extends AbstractButton {
    static final int NORMAL = 0, ANA = 1, ALTIN = 2, KIRMIZI = 3;
    private final Supplier<String> yazi, sag; private final Supplier<Integer> sagRenk; private final Runnable is; private final int tur;

    AesirDugme(int x, int y, int w, int h, int tur, Supplier<String> yazi, Supplier<String> sag, Supplier<Integer> sagRenk, Runnable is) {
        super(x, y, w, h, Component.literal(yazi.get()));
        this.tur = tur; this.yazi = yazi; this.sag = sag; this.sagRenk = sagRenk; this.is = is;
    }
    static AesirDugme basit(int x, int y, int w, int h, int tur, String yazi, Runnable is) { return new AesirDugme(x, y, w, h, tur, () -> yazi, null, null, is); }

    static final int MENU=4, SEKME=5, DUZEN=6, SILIK=7;
    private int simge=-1;
    private float vurgu;
    private long zaman;
    private boolean kisa;
    AesirDugme dar(boolean dar) { kisa=dar; return this; }
    private java.util.function.BooleanSupplier durum;
    AesirDugme ikon(int id) { simge = id; return this; }
    AesirDugme anahtar(java.util.function.BooleanSupplier al) { durum = al; return this; }

    @Override public void onPress(InputWithModifiers girdi) { is.run(); setMessage(Component.literal(yazi.get())); }

    @Override protected void renderContents(GuiGraphics g, int mx, int my, float d) {
        var f=Minecraft.getInstance().font;
        int x=getX(),y=getY(),w=getWidth(),h=getHeight(),ty=y+(h-8)/2;
        boolean ust=isHoveredOrFocused() && active;
        long t=System.nanoTime();
        float fark=Math.min(1,(t-zaman)/100000000f);
        zaman=t;
        vurgu=Math.clamp(vurgu+(ust?fark:-fark),0f,1f);
        String ad=yazi.get();
        if(tur==MENU) {
            int c=active?(ust?Tema.KREM:Tema.GRI):Tema.TURUNCU_ACIK;
            if(!active) {
                Tema.yuzey(g,x,y,w,h,0xFF412613,0xFF8B4B22);
                g.fill(x,y+2,x+2,y+h-2,Tema.TURUNCU);
            } else if(ust) g.fill(x,y,x+w,y+h,Tema.KART_UST);
            Tema.ikon(g,kisa?x+(w-7)/2:x+7,ty,simge,c);
            if(!kisa) g.drawString(f,ad,x+20,ty,active?Tema.KREM:Tema.TURUNCU_ACIK,false);
            return;
        }
        if(tur==SEKME) {
            g.fill(x,y,x+w,y+h,!active?0xFF43301C:ust?Tema.KART_UST:Tema.KART);
            if(!active) g.fill(x,y+h-1,x+w,y+h,Tema.ALTIN);
            g.drawString(f,ad,x+(w-f.width(ad))/2,ty,active?Tema.GRI:Tema.SARI,false);
            return;
        }
        if(durum!=null || (sag!=null && tur==NORMAL)) {
            boolean acik=durum!=null && durum.getAsBoolean();
            g.fill(x,y,x+w,y+h,acik?0xFF29231B:0xFF231E18);
            if(vurgu>0) {
                g.fill(x,y,x+w,y+h,((int)(vurgu*32)<<24)|0xFFB868);
                g.fill(x,y+1,x+1,y+h-1,Tema.ALTIN);
            }
            int sol=x+6,son=x+w-6;
            if(durum!=null) {
                int a=son-19;
                int k=a+(acik?10:2);
                Tema.yuzey(g,a,ty-1,19,10,acik?0xFF216945:Tema.ICERI,acik?0xFF4EAF77:Tema.KENAR_ACIK);
                g.fill(k,ty+1,k+7,ty+7,acik?0xFFABFFBE:Tema.GRI);
                son=a-4;
                if(sag!=null){
                    String bilgi=sag.get();
                    son-=f.width(bilgi);
                    g.drawString(f,bilgi,son,ty,sagRenk.get(),false);
                    son-=4;
                }
                if(f.width(ad)+13<=son-sol) {
                    Tema.ikon(g,sol,ty,Tema.simge(ad),Tema.ton(ad));
                    sol+=13;
                }
            } else {
                String r=sag.get();
                int rx=son-f.width(r)-8;
                g.drawString(f,r,rx,ty,sagRenk==null?Tema.KREM:sagRenk.get(),false);
                g.drawString(f,">",son-5,ty,ust?Tema.KREM:Tema.SOLUK,false);
                son=rx-4;
            }
            if(f.width(ad)>son-sol) ad=f.plainSubstrByWidth(ad,Math.max(0,son-sol-7))+"..";
            g.drawString(f,ad,sol,ty,acik || ust || durum==null?Tema.KREM:Tema.GRI,false);
            return;
        }
        int fon=ust?Tema.KART_UST:Tema.KART,kenar=ust?Tema.KENAR_ACIK:Tema.KENAR,renk=active?Tema.KREM:Tema.SOLUK;
        if(tur==ANA) { fon=ust?Tema.TURUNCU_ACIK:Tema.TURUNCU; kenar=fon; renk=Tema.KOYU_YAZI; }
        if(tur==KIRMIZI) { fon=ust?0xFF48211E:0xFF2C1916; kenar=0xFF89403A; renk=Tema.KIRMIZI; }
        if(tur==ALTIN || tur==DUZEN) { kenar=ust?Tema.SARI:0xFF926B30; fon=ust?0xFF46341D:0xFF312514; renk=Tema.SARI; }
        if(tur!=SILIK || ust) Tema.yuzey(g,x,y,w,h,fon,kenar);
        else renk=Tema.GRI;
        if(kisa) { Tema.ikon(g,x+(w-7)/2,ty,simge,renk);return; }
        boolean ikon=simge>=0 && f.width(ad)+22<=w;
        int sol=x+(w-f.width(ad)-(ikon?13:0))/2;
        if(sag!=null) {
            sol=x+7;
            String r=sag.get();
            int a=x+w-f.width(r)-10;
            Tema.yuzey(g,a-4,ty-2,f.width(r)+8,12,Tema.ICERI,Tema.KENAR);
            g.drawString(f,r,a,ty,Tema.KREM,false);
        }
        if(ikon) {Tema.ikon(g,sol,ty,simge,renk);sol+=13;}
        g.drawString(f,ad,sol,ty,renk,false);
    }
    @Override protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
}
