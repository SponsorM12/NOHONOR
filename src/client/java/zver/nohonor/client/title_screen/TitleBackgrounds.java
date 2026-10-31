package zver.nohonor.client.title_screen;

import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class TitleBackgrounds {

    /** Текстура + её родные размеры (нужны для cover-масштабирования). */
    public record Background(Identifier texture, int width, int height) {}

    private static final List<Background> ALL = List.of(
            bg("background_0",   3840, 1080),
            bg("background_1", 3840, 1080)
            //bg("background_2", 2560, 1440)
    );

    // Выбирается один раз при первом обращении, то есть за запуск игры
    private static final Background SESSION = random();

    private static Background bg(String name, int w, int h) {
        return new Background(
                Identifier.fromNamespaceAndPath("nohonor", "textures/gui/title/" + name + ".png"),
                w, h);
    }

    public static Background random() {
        return ALL.get(ThreadLocalRandom.current().nextInt(ALL.size()));
    }

    public static Background session() {
        return SESSION;
    }

    private TitleBackgrounds() {}
}