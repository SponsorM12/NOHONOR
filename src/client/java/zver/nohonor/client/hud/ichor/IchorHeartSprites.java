package zver.nohonor.client.hud.ichor;

import net.minecraft.resources.Identifier;
import zver.nohonor.NOHONOR;

//Спрайты сердечек при эффекте Ихор: 8 штук, как у ванильных Яда и Иссушения (poisoned_*, withered_*):
//ichor_full, ichor_full_blinking, ichor_half, ichor_half_blinking и те же четыре с приставкой hardcore (ichor_hardcore_full ...).
//Лежат в assets/nohonor/textures/gui/sprites/hud/heart/ (большой атлас GUI подхватывает их сам, регистрировать не надо).
//Папку или префикс имени можно сменить здесь - больше нигде они не записаны
public final class IchorHeartSprites {

    private static final String DIRECTORY = "hud/heart/";
    private static final String PREFIX = "ichor_";

    //Индекс: 4 - хардкор, 2 - половинка, 1 - мигание (белая вспышка при потере здоровья)
    private static final Identifier[] SPRITES = new Identifier[8];

    static {
        for (int index = 0; index < SPRITES.length; index++) {
            boolean hardcore = (index & 4) != 0;
            boolean half = (index & 2) != 0;
            boolean blinking = (index & 1) != 0;
            String name = DIRECTORY + PREFIX + (hardcore ? "hardcore_" : "") + (half ? "half" : "full") + (blinking ? "_blinking" : "");
            SPRITES[index] = Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, name);
        }
    }

    private IchorHeartSprites() {
    }

    public static Identifier get(boolean hardcore, boolean half, boolean blinking) {
        return SPRITES[(hardcore ? 4 : 0) | (half ? 2 : 0) | (blinking ? 1 : 0)];
    }

}
