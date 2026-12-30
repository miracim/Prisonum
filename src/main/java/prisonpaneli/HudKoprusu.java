package prisonpaneli;

import java.lang.reflect.*;
import java.util.*;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Aesir'in kendi hizalama, ölçek ve sürükleme işlemlerini kullanır. */
final class HudKoprusu {
    static final String HUD="com.aesirmcmod.client.gui.hud.HudManagerGui";
    static final String BUTON="com.aesirmcmod.client.gui.hud.ext.HudButtons";
    static final String MOD="com.aesirmcmod.client.module.";
    private static boolean uygun;
    private static HudKoprusu acik;
    private final Screen ekran;
    private final List<Object> butonlar;
    private final Map<Object,Object[]> anlik;
    private final Object mod,oge,buton;
    private final Field x,y,boyut,en,boy,goster;
    private boolean hazir;
    private float sonOlcek;

    static boolean var() { return uygun; }
    static boolean duzenliyor() { return acik!=null && Minecraft.getInstance().screen==acik.ekran; }
    private static Field alan(Class<?> k,String ad) throws ReflectiveOperationException {
        Field f=k.getDeclaredField(ad);
        f.setAccessible(true);
        return f;
    }
    static void kur() {
        if(FabricLoader.getInstance().isModLoaded("aesirmc-client")) {
            try {
                Class<?> k=Class.forName(HUD,false,HudKoprusu.class.getClassLoader());
                alan(k,"hudButtons"); alan(k,"snapshot");
                k.getConstructor(Component.class,Screen.class);
                Class.forName(BUTON,false,k.getClassLoader()).getConstructor(Class.forName(MOD+"E",false,k.getClassLoader()),k);
                uygun=true;
            } catch(ReflectiveOperationException | RuntimeException | LinkageError e) { sorun(e); }
        }
        if(!uygun) kose();
        ScreenEvents.AFTER_INIT.register((mc,s,w,h)->{
            if(!uygun || !s.getClass().getName().equals(HUD)) return;
            try {
                if(acik!=null) acik.kapat();
                HudKoprusu k=new HudKoprusu(s);
                acik=k;
                ScreenEvents.beforeRender(s).register((ek,g,mx,my,d)->{
                    if(acik!=k) return;
                    k.oku(); // Yerleşim araç çubuğu ve tekerlek iki çizim arasında ölçeği değiştirebilir.
                    if(acik==k && PrisonPaneli.ayar.acik) PrisonPaneli.ciz(g);
                });
                ScreenEvents.afterRender(s).register((ek,g,mx,my,d)->{
                    if(acik==k) k.oku();
                });
                ScreenEvents.remove(s).register(ek->{ if(acik==k) k.kapat(); });
            } catch(ReflectiveOperationException | RuntimeException | LinkageError e) { sorun(e); }
        });
    }
    static void ac(Screen onceki) {
        try {
            PrisonPaneli.kaydet();
            Screen s=(Screen)Class.forName(HUD).getConstructor(Component.class,Screen.class)
                .newInstance(Component.literal("HUD Düzeni"),onceki);
            Minecraft.getInstance().setScreen(s);
        } catch(ReflectiveOperationException | RuntimeException | LinkageError e) {
            sorun(e);
            Minecraft.getInstance().setScreen(new AyarEkrani());
        }
    }
    static void kose() {
        var a=PrisonPaneli.ayar;
        if(!uygun) { a.x=a.x<0.5?0:1; a.y=a.y<0.5?0:1; }
    }
    private static void sorun(Throwable t) {
        uygun=false;
        kose();
        PrisonPaneli.LOG.warn("HUD düzenleyicisi uyumsuz, köşe seçimi kullanılacak",t);
    }
    @SuppressWarnings("unchecked")
    private HudKoprusu(Screen ekran) throws ReflectiveOperationException {
        this.ekran=ekran;
        Class<?> k=ekran.getClass(), g=Class.forName(MOD+"G");
        butonlar=(List<Object>)alan(k,"hudButtons").get(ekran);
        anlik=(Map<Object,Object[]>)alan(k,"snapshot").get(ekran);
        mod=Class.forName("prisonpaneli.PrisonHud").getConstructor().newInstance();
        oge=g.getField("mainElement").get(mod);
        x=g.getField("X"); y=g.getField("Y"); en=g.getField("width"); boy=g.getField("height");
        boyut=g.getField("size"); goster=g.getField("toggled");
        goster.setBoolean(mod,PrisonPaneli.ayar.acik);
        buton=Class.forName(BUTON).getConstructor(Class.forName(MOD+"E"),k).newInstance(oge,ekran);
        if(PrisonPaneli.ayar.acik) butonlar.add(buton);
    }
    static void olcu(int w,int h,float b,int sol,int ust) {
        if(!duzenliyor()) return;
        var a=acik;
        try {
            a.en.setInt(a.mod,w); a.boy.setInt(a.mod,h);
            if(!a.hazir) {
                float x=(float)sol/a.ekran.width, y=(float)ust/a.ekran.height;
                a.x.setFloat(a.mod,x); a.y.setFloat(a.mod,y);
                a.sonOlcek=b;
                Class<?> k=a.mod.getClass();
                a.anlik.put(a.oge,new Object[]{x,y,b,k.getField("xA").get(a.mod),k.getField("yA").get(a.mod)});
                a.hazir=true;
            }
            a.boyut.setFloat(a.mod,b);
            a.sonOlcek=b;
        } catch(ReflectiveOperationException | RuntimeException e) { a.ayir(); sorun(e); }
    }
    private void oku() {
        if(!hazir) return;
        try {
            var a=PrisonPaneli.ayar;
            float b=boyut.getFloat(mod);
            if(Math.abs(b-sonOlcek)>0.0001) {
                a.boyut=Math.round(Math.clamp((double)b,0.5,1.5)*100)/100.0;
                sonOlcek=b;
            }
            int dx=Math.max(1,ekran.width-Math.round(en.getInt(mod)*b));
            int dy=Math.max(1,ekran.height-Math.round(boy.getInt(mod)*b));
            a.x=Math.clamp(Math.round(x.getFloat(mod)*ekran.width)/(double)dx,0,1);
            a.y=Math.clamp(Math.round(y.getFloat(mod)*ekran.height)/(double)dy,0,1);
            a.acik=goster.getBoolean(mod);
        } catch(ReflectiveOperationException | RuntimeException e) { ayir(); sorun(e); }
    }
    private void ayir() { acik=null; butonlar.remove(buton); anlik.remove(oge); }
    private void kapat() { oku(); ayir(); PrisonPaneli.kaydet(); }
}
