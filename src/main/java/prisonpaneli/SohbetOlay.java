package prisonpaneli;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.*;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;
import java.util.Optional;

/** Gelen mesajı gizler ya da vurgular. Gizlenenler oyunun günlüğüne yine yazılır, kayıt kaybolmaz. */
final class SohbetOlay {
    private static long sonHaber;
    static void kur() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((m, ust) -> {
            if (ust || !PrisonPaneli.prison()) return true;
            try {
                String s = m.getString();
                if (Sohbet.geciyor(s, PrisonPaneli.ben())) return true;
                var a = PrisonPaneli.ayar;
                boolean gizle = switch (Sohbet.grup(s)) { case RUTBE -> a.gizleRutbe; case ANA_DAMAR -> a.gizleAnaDamar; case SAVAS -> a.gizleSavas; case TEMIZLIK -> a.gizleTemizlik; case SANDIK -> a.gizleSandik; case YOK -> false; };
                if (gizle) PrisonPaneli.LOG.info("[gizlenen sohbet] {}", s.replace("\n", "\\n"));
                return !gizle;
            } catch (RuntimeException e) { PrisonPaneli.LOG.warn("Sohbet filtresi atlandı", e); return true; }
        });
        ClientReceiveMessageEvents.MODIFY_GAME.register((m, ust) -> {
            if (ust || !PrisonPaneli.prison() || !PrisonPaneli.ayar.adVurgu) return m;
            try {
                String s = m.getString(), ad = PrisonPaneli.ben(); boolean cagri = Sohbet.sesleniyor(s, ad);
                if (cagri) haber(s);
                return cagri ? Component.empty().append(Component.literal("▶ ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)).append(boya(m, ad)) : m;
            } catch (RuntimeException e) { PrisonPaneli.LOG.warn("Vurgu atlandı", e); return m; }
        });
    }
    /** Adı sarı ve altı çizili yapar; tıklanan düğmeler ve renkler aynen kalır. */
    private static Component boya(Component m, String ad) {
        MutableComponent c = Component.empty(); String k = Sohbet.katla(ad);
        m.visit((stil, yazi) -> {
            String y = Sohbet.katla(yazi); int bas = 0;
            for (int i; (i = Sohbet.bul(y, k, bas)) >= 0; bas = i + ad.length()) {
                c.append(Component.literal(yazi.substring(bas, i)).withStyle(stil));
                c.append(Component.literal(yazi.substring(i, i + ad.length())).withStyle(stil.withColor(ChatFormatting.YELLOW).withBold(true).withUnderlined(true)));
            }
            c.append(Component.literal(yazi.substring(bas)).withStyle(stil));
            return Optional.empty();
        }, Style.EMPTY);
        return c;
    }
    /** Asistan bildirimi: zil + sağ üstte kart. */
    static void bildir(String baslik, String yazi) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.0F, 0.8F));
            SystemToast.add(mc.getToastManager(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION, Component.literal(baslik), Component.literal(yazi));
            if (!mc.isWindowActive()) GLFW.glfwRequestWindowAttention(mc.getWindow().handle());
        });
    }
    private static void haber(String s) {
        long t = System.currentTimeMillis(); if (t - sonHaber < 1500) return; sonHaber = t;
        Minecraft mc = Minecraft.getInstance(); int i = s.indexOf('»');
        String on = (i < 0 ? "" : s.substring(0, i)).strip(), kim = on.substring(on.lastIndexOf(' ') + 1), ne = s.substring(i + 1).strip();
        mc.execute(() -> {
            if (PrisonPaneli.ayar.adSes) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL.value(), 1.4F, 1.0F));
            SystemToast.add(mc.getToastManager(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION, Component.literal(Sohbet.oyuncuYazisi(s) ? kim + " sana seslendi" : "Sana mesaj var"), Component.literal(ne.length() > 60 ? ne.substring(0, 60) + "…" : ne));
            if (!mc.isWindowActive()) GLFW.glfwRequestWindowAttention(mc.getWindow().handle());
        });
    }
}
