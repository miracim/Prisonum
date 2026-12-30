package prisonpaneli;

import com.aesirmcmod.client.module.*;

/** Yalnızca uyumlu HUD düzenleyicisi açıkken yüklenir. */
@A(N="Prisonum", L="Prisonum", I=M.VISUALS, H=true, D=true)
public final class PrisonHud extends G {
    public PrisonHud() { toggled=true; }
    @Override public void toggle() { toggled=!toggled; }
}
