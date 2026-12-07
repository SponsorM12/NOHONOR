package zver.nohonor.utilit;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;

public class TooltipHelper {
//ХЕЛПЕР
//====================================ЦВЕТОВЫЕ ПРЕСЕТЫ========================================
    public static final int GOLD = 0xFFD700; //Золотой
    public static final int EMINENCE = 0x754A71; //Фиолетово-бледный
    public static final int YELLOWGREEN = 0xA3E330; //Зелёный
    public static final int LAVENDER = 0xFFE6F4; //Жемчужно-серебряный
    public static final int MEDIUM_PURPLE = 0x9783DF; //Фиолетовый
    public static final int EDWARD = 0x929593; //Зеленоватый но серый
    public static final int SUBMARINE = 0x85A2A1; //Зеленоватый но не болотный
    public static final int CHETWODE = 0x6367A3; //Фиолетово-синий
    public static final int HOPBUSH = 0xD95E9F; //Темно-розовый
    public static final int PERFUME = 0xBBA0E8; //Лаванда
    public static final int COLUMBIA = 0x95E6FC; //Люмель - голубой
    public static final int ILLUSION = 0xF69CAF; //Щерба'руна - розовый
    public static final int VISTA = 0x9CD4BA; //Висмут - светло-зеленый
    public static final int CARAMEL = 0xFED791; //Латунь - бледно желтоватый
    public static final int CUMULUS = 0xFFFEBA; //Цвет как у облаков в закате +-
    public static final int MARGUERITE = 0x6E4FBD; //Чистый Фиолетовый
    public static final int CASABLANCA = 0xF0B057; //Оранжевый
    public static final int ORCHID = 0xE073C2; //Фиолетовый
    public static final int LIPSTICK = 0x9B2346; //NOUS - малиновый
    public static final int PERANO = 0xA8BBFF; //Звездно голубой
    public static final int PICASSO = 0xFEEF8B; //Бледно желтый
    public static final int MANDY = 0xE15B5E; //Бледно красный
    public static final int PICTON_BLUE = 0x6BA8D1; //Серо голубой
    public static final int TUMBLEWEED = 0xE1A371; //Кремово-коричневый
    public static final int MEDIUM_ORCHID = 0xB46ED7; //Фиолетовый
    public static final int CLASSIC_ROSE = 0xEDC0DB; //Нежный розовый
    public static final int HAVELOCK_BLUE = 0x577CB3; //Темно голубой

    //Метод для добавления строк описания
    public static void appendLines(String descKey, int lines, Consumer<Component> tooltip) {
        if (descKey == null) return;
        if (lines == 1) {
            tooltip.accept(Component.translatable(descKey));
        } else {
            for (int i = 1; i <= lines; i++) {
                tooltip.accept(Component.translatable(descKey + ".line" + i));
            }
        }
    }

    //Покраска названия предмета
    public static Component getColoredName(Component originalName, Integer color) {
        if (color == null) {
            return originalName; // Если цвет не передан, возвращаем обычное имя
        }
        //Копируем компонент и применяем кастомный цвет
        return originalName.copy().withStyle(style -> style.withColor(color));
    }
    //я всё еще не понимаю почему мы МОЖЕМ применять цвет какой хотим по hex?

    //Верхняя граница числа строк описания, заданных вручную в lang-файле (на случай ошибки в нём: цикл не бесконечен)
    private static final int MAX_LINES = 12;

    //РУЧНОЙ вариант (включён, так выводятся описания протоколов): число строк определяется по lang-файлу, а переносы ставишь ты сам.
    //Есть ключ descKey + ".line1" - описание многострочное: выводятся descKey.line1, descKey.line2 ... подряд, пока такие ключи есть
    //(не больше MAX_LINES). Нет - выводится одна строка по самому ключу descKey, как раньше. Переносы строк код не трогает.
    //Чтобы разбить описание на строки: в lang-файле замени ключ "protocol.nohonor.X.desc" на "protocol.nohonor.X.desc.line1", "...line2" и т.д.
    //(каждая строка с префиксом §7). Число строк в коде указывать не нужно.
    public static void appendLines(String descKey, Consumer<Component> tooltip) {
        if (descKey == null) return;
        int lines = countLines(descKey);
        if (lines == 0) {
            tooltip.accept(Component.translatable(descKey));
            return;
        }
        for (int i = 1; i <= lines; i++) {
            tooltip.accept(Component.translatable(descKey + ".line" + i));
        }
    }

    //Сколько подряд идущих ключей descKey.line1, .line2 ... есть в текущем языке (0 - ключа .line1 нет, строки не заданы вручную)
    public static int countLines(String descKey) {
        Language language = Language.getInstance();
        int lines = 0;
        while (lines < MAX_LINES && language.has(descKey + ".line" + (lines + 1))) {
            lines++;
        }
        return lines;
    }

    //==================================================================================================================================
    //АВТОМАТИЧЕСКИЙ ВАРИАНТ (сейчас ОТКЛЮЧЁН: закомментирован, не компилируется и нигде не вызывается).
    //Это отдельный способ, не смешанный с ручным: он берёт перевод самого descKey и режет его на ровные строки не длиннее WRAP_WIDTH знаков,
    //ключи .lineN не читает. Чтобы включить: удали две строки "/*" и "*/" ниже, а в ProtocolItem замени вызов
    //TooltipHelper.appendLines(...) на TooltipHelper.appendWrappedLines(...). Код проверен на стенде в раскомментированном виде.
    //==================================================================================================================================
    /*
    //Ширина автоматического переноса: описание длиннее стольких видимых знаков делится на строки (самые длинные строки описаний предметов мода - 52 знака)
    public static final int WRAP_WIDTH = 52;

    //Выводит описание, перенося его само: не длиннее WRAP_WIDTH знаков - как раньше, одной строкой по ключу, длиннее - несколькими обычными строками.
    public static void appendWrappedLines(String descKey, Consumer<Component> tooltip) {
        if (descKey == null) return;
        java.util.List<String> lines = wrap(Language.getInstance().getOrDefault(descKey), WRAP_WIDTH);
        if (lines.size() == 1) {
            tooltip.accept(Component.translatable(descKey));
        } else {
            for (String line : lines) {
                tooltip.accept(Component.literal(line));
            }
        }
    }

    //Делит text по пробелам на строки не длиннее width видимых знаков (коды вида §7 в длину не считаются).
    //Строк получается минимум, и они стараются быть ровными: берётся наименьшая ширина, при которой строк столько же, сколько при ширине width.
    //Цвет и начертание, действующие в конце строки, повторяются в начале следующей. Слово длиннее width остаётся целым на своей строке.
    //Текст, который помещается в width, возвращается без изменений одним элементом.
    public static java.util.List<String> wrap(String text, int width) {
        java.util.List<String> result = new java.util.ArrayList<>();
        String[] words = text.trim().split(" +");
        int[] size = new int[words.length];
        int longest = 0;
        int total = words.length - 1;
        for (int i = 0; i < words.length; i++) {
            size[i] = visibleLength(words[i]);
            longest = Math.max(longest, size[i]);
            total += size[i];
        }
        if (total <= width || words.length == 1) {
            result.add(text);
            return result;
        }
        int maxLimit = Math.max(width, longest);
        int lines = greedyStarts(size, maxLimit).size();
        int limit = Math.max(longest, (total - (lines - 1) + lines - 1) / lines);
        while (greedyStarts(size, limit).size() > lines) {
            limit++;
        }
        java.util.List<Integer> starts = greedyStarts(size, limit);
        StringBuilder active = new StringBuilder();
        for (int line = 0; line < starts.size(); line++) {
            int from = starts.get(line);
            int to = line + 1 < starts.size() ? starts.get(line + 1) : words.length;
            StringBuilder sb = new StringBuilder(active);
            for (int i = from; i < to; i++) {
                if (i > from) sb.append(' ');
                sb.append(words[i]);
                trackCodes(words[i], active);
            }
            result.add(sb.toString());
        }
        return result;
    }

    //Номера слов, с которых начинаются строки, если набирать строки жадно: слово переносится, когда не помещается в limit
    private static java.util.List<Integer> greedyStarts(int[] size, int limit) {
        java.util.List<Integer> starts = new java.util.ArrayList<>();
        starts.add(0);
        int used = size[0];
        for (int i = 1; i < size.length; i++) {
            if (used + 1 + size[i] > limit) {
                starts.add(i);
                used = size[i];
            } else {
                used += 1 + size[i];
            }
        }
        return starts;
    }

    //Длина слова без кодов форматирования (§ и следующий за ним знак)
    private static int visibleLength(String word) {
        int length = 0;
        for (int i = 0; i < word.length(); i++) {
            if (word.charAt(i) == '\u00a7' && i + 1 < word.length()) {
                i++;
            } else {
                length++;
            }
        }
        return length;
    }

    //Обновляет набор кодов, действующих после слова: цвет заменяет прежние коды, начертание добавляется, §r всё сбрасывает
    private static void trackCodes(String word, StringBuilder active) {
        for (int i = 0; i + 1 < word.length(); i++) {
            if (word.charAt(i) != '\u00a7') continue;
            char code = Character.toLowerCase(word.charAt(i + 1));
            i++;
            if (code == 'r') {
                active.setLength(0);
            } else if ((code >= '0' && code <= '9') || (code >= 'a' && code <= 'f')) {
                active.setLength(0);
                active.append('\u00a7').append(code);
            } else if ("klmno".indexOf(code) >= 0) {
                active.append('\u00a7').append(code);
            }
        }
    }
    */

}