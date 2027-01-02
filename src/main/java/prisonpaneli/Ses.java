package prisonpaneli;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screens.Screen;
import java.lang.reflect.Method;

/** Kurulu konuşmacı listesini yönetir. Ses paketlerini okumaz. */
final class Ses {
    private static Method al,sakla;
    private static Class<?> ayarlar;
    static void kur(){
        try{
            var c=Class.forName("com.techwave.svcvisualizer.config.ConfigManager");
            sakla=c.getMethod("save");
            ayarlar=Class.forName("com.techwave.svcvisualizer.gui.VisualizerConfigScreen");
            al=c.getMethod("get");
        }catch(ReflectiveOperationException|LinkageError e){return;}
        ScreenEvents.AFTER_INIT.register((mc,s,w,h)->{
            if(!s.getClass().getName().equals("de.maxhenkel.voicechat.gui.VoiceChatScreen"))return;
            var buttons=Screens.getButtons(s);
            int y=h/2+44;
            for(var b:buttons) if(b.visible && b.getX()<w/2+98 && b.getRight()>w/2-98)
                y=Math.max(y,b.getY()+b.getHeight()+4);
            if(y+19>h) y=h/2-61;
            buttons.add(AesirDugme.basit(w/2-97,y,195,18,AesirDugme.DUZEN,"Prisonum · Konuşanlar",
                ()->mc.setScreen(AyarEkrani.ses(s))).ikon(26));
        });
    }
    static boolean var(){return al!=null;}
    static boolean hata;
    static Object oku(String key,Object varsayilan){
        if(!var()) return varsayilan;
        try{
            Object cfg=al.invoke(null);
            return cfg.getClass().getField(key).get(cfg);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){hata=true;return varsayilan;}
    }
    static boolean acik(String k){return (boolean)oku(k,false);}
    static double sayi(String k){return ((Number)oku(k,1)).doubleValue();}
    static void yaz(Object... kv){
        try{
            Object cfg=al.invoke(null);
            for(int i=0;i<kv.length;i+=2)cfg.getClass().getField((String)kv[i]).set(cfg,kv[i+1]);
            sakla.invoke(null);
            hata=false;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){
            hata=true;
            PrisonPaneli.LOG.warn("Ses görünümü kaydedilemedi",e);
        }
    }
    static void ayrinti(Screen s){
        try{
            net.minecraft.client.Minecraft.getInstance().setScreen((Screen)ayarlar.getConstructor(Screen.class).newInstance(s));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){hata=true;}
    }
}
