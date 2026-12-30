package prisonpaneli;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
import java.lang.reflect.Method;
import java.util.Map;

final class Duraklatma {
    static void kur() {
        ScreenEvents.AFTER_INIT.register((mc,s,w,h)->{
            if(!(s instanceof PauseScreen) || mc.player==null) return;
            try {
                Object menu=s.getClass().getMethod("aesir$escMenu").invoke(s);
                if(menu==null) return;
                ekle(s,menu,()->mc.setScreen(new AyarEkrani(s)));
            } catch(NoSuchMethodException ignored) {
                // Vanilla ESC menüsünü değiştirme.
            } catch(ReflectiveOperationException | RuntimeException | LinkageError e) {
                PrisonPaneli.LOG.warn("Prison ayarları O tuşuyla açılabilir",e);
            }
        });
    }
    @SuppressWarnings("unchecked")
    private static void ekle(Screen s,Object menu,Runnable ac) throws ReflectiveOperationException {
        var ids=(Map<AbstractWidget,String>)menu.getClass().getField("ids").get(menu);
        var dugmeler=Screens.getButtons(s);
        AbstractWidget hedef=null;
        for(var w:dugmeler) if("client_ayarlari".equals(ids.get(w))) hedef=w;
        if(hedef==null) return;
        final AbstractWidget sol=hedef;
        Class<?> k=sol.getClass();
        Class<?> ikon=Class.forName("com.aesirmcmod.client.gui.ui.UiIcon");
        Method place=k.getMethod("place",int.class,int.class,int.class,int.class);
        Class<?> stil=Class.forName(k.getName()+"$Style");
        Button.OnPress tik=b->ac.run();
        AbstractWidget sag=(AbstractWidget)k.getConstructor(Component.class,ikon,Button.OnPress.class)
            .newInstance(Component.literal("Prison Ayarları"),ikon.getField("HUD").get(null),tik);
        k.getMethod("style",stil).invoke(sag,stil.getField("PLAIN").get(null));
        Method style=k.getMethod("style",stil);
        Object plain=stil.getField("PLAIN").get(null), tile=stil.getField("TILE").get(null);
        k.getMethod("tile",Component.class).invoke(sag,Component.literal("Prison"));
        ids.put(sag,"prisonum_ayarlari");
        sag.visible=false;
        dugmeler.add(sag);
        Runnable hizala=()->{
            if(!sol.visible || sol.getWidth()<1) { sag.visible=false; return; }
            int x=sol.getX(),y=sol.getY(),w=sol.getWidth(),h=sol.getHeight();
            if(sag.visible && sag.getX()==x+w+4 && sag.getY()==y && sag.getHeight()==h) return;
            try {
                if(w<130 && h>=26) {
                    // Kompakt menüde en alttaki boş kareyi bul.
                    int left=x, bottom=y;
                    for(var b:dugmeler) if(b!=sag && b.visible && b.getWidth()==w && b.getHeight()==h) {
                        left=Math.min(left,b.getX());
                        bottom=Math.max(bottom,b.getY());
                    }
                    for(int i=2;i>=0;i--) {
                        int nx=left+i*(w+4);
                        boolean bos=nx>=0 && nx+w<=s.width && bottom+h<=s.height;
                        for(var b:dugmeler) if(b!=sag && b.visible && b.getX()<nx+w && b.getX()+b.getWidth()>nx
                            && b.getY()<bottom+h && b.getY()+b.getHeight()>bottom) bos=false;
                        if(bos) {
                            style.invoke(sag,tile);
                            place.invoke(sag,nx,bottom,w,h);
                            sag.visible=true;
                            return;
                        }
                    }
                }
                if(w<130 && sag.visible && sag.getY()==y+h+2 && sag.getX()==x) return;
                if(w<130 && h<22) { sag.visible=false; return; }
                style.invoke(sag,plain);
                style.invoke(sol,plain);
                if(w>=130) {
                    int a=(w-4)/2;
                    place.invoke(sag,x+a+4,y,w-a-4,h);
                    place.invoke(sol,x,y,a,h);
                } else {
                    int a=(h-2)/2;
                    place.invoke(sag,x,y+a+2,w,h-a-2);
                    place.invoke(sol,x,y,w,a);
                }
                sag.visible=true;
            } catch(ReflectiveOperationException | RuntimeException e) {
                sag.visible=false;
                PrisonPaneli.LOG.warn("ESC yerleşimi uygulanamadı",e);
            }
        };
        ScreenEvents.beforeRender(s).register((ek,g,x,y,d)->hizala.run());
        ScreenEvents.afterRender(s).register((ek,g,x,y,d)->hizala.run());
    }
}
