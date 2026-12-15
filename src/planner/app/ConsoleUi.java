package planner.app;

import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
import org.jline.utils.InfoCmp;
import planner.domain.TaskPriority;

import java.util.Objects;

public class ConsoleUi {
    public enum Action {
        UP, DOWN, ENTER, OTHER
    }

    private final Terminal terminal;
    private final BindingReader bindingReader;
    private final KeyMap<Action> keyMap;
    private final LineReader lineReader;

    public ConsoleUi(Terminal terminal) {
        this.terminal = Objects.requireNonNull(terminal, "Terminal nie moze byc null.");
        this.bindingReader = new BindingReader(terminal.reader());
        this.keyMap = buildKeyMap(terminal);
        this.lineReader = LineReaderBuilder.builder()
                .terminal(terminal)
                .build();
    }

    public Terminal terminal() {
        return terminal;
    }

    public int selectWithArrows(String title, String[] options) {
        return selectWithArrows(title, null, options);
    }

    public int selectWithArrows(String title, AttributedStringBuilder extraHeader, String[] options) {
        int selected = 0;
        while (true) {
            renderMenu(title, extraHeader, options, selected);
            Action action = bindingReader.readBinding(keyMap);
            if (action == null) {
                return options.length - 1;
            }
            switch (action) {
                case UP -> selected = (selected - 1 + options.length) % options.length;
                case DOWN -> selected = (selected + 1) % options.length;
                case ENTER -> {
                    println("");
                    return selected;
                }
                case OTHER -> { }
            }
        }
    }

    public String readLine(String prompt) {
        return lineReader.readLine(prompt).trim();
    }

    public void println(String text) {
        terminal.writer().println(text);
        terminal.writer().flush();
    }

    public void printlnColored(String text, int color) {
        AttributedStringBuilder sb = new AttributedStringBuilder();
        sb.style(AttributedStyle.DEFAULT.foreground(color));
        sb.append(text).append("\n");
        printAnsi(sb);
    }

    public void printAnsi(AttributedStringBuilder sb) {
        sb.style(AttributedStyle.DEFAULT);
        terminal.writer().print(sb.toAnsi(terminal));
        terminal.flush();
    }

    public int priorityColor(TaskPriority priority) {
        if (priority == null) {
            return AttributedStyle.WHITE;
        }
        return switch (priority.name().toUpperCase()) {
            case "Niska" -> AttributedStyle.GREEN;
            case "Srednia" -> AttributedStyle.YELLOW;
            case "Wysoka" -> AttributedStyle.RED;
            default -> AttributedStyle.WHITE;
        };
    }

    private void renderMenu(String title, AttributedStringBuilder extraHeader, String[] options, int selected) {
        terminal.puts(InfoCmp.Capability.clear_screen);

        AttributedStringBuilder sb = new AttributedStringBuilder();
        sb.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.CYAN).bold());
        sb.append("=== ").append(title).append(" ===\n");

        sb.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.YELLOW));
        sb.append("(Strzalki GORA/DOL + ENTER)\n\n");

        if (extraHeader != null) {
            sb.append(extraHeader);
            sb.append("\n");
        }

        for (int i = 0; i < options.length; i++) {
            boolean isExit = isExitOption(options[i]);
            int baseColor = isExit ? AttributedStyle.RED : AttributedStyle.GREEN;

            AttributedStyle style = AttributedStyle.DEFAULT.foreground(baseColor);
            if (i == selected) {
                style = style.bold();
            }
            sb.style(style);

            String prefix = (i == selected) ? " > " : "   ";
            sb.append(prefix)
                    .append(String.valueOf(i + 1))
                    .append(". ")
                    .append(options[i])
                    .append("\n");
        }

        printAnsi(sb);
    }

    private boolean isExitOption(String option) {
        if (option == null) {
            return false;
        }
        String normalized = option.trim().toLowerCase();
        return normalized.contains("wyjscie") || normalized.contains("wyjście");
    }

    private KeyMap<Action> buildKeyMap(Terminal term) {
        KeyMap<Action> map = new KeyMap<>();
        map.setAmbiguousTimeout(100);
        map.setNomatch(Action.OTHER);

        String up = KeyMap.key(term, InfoCmp.Capability.key_up);
        String down = KeyMap.key(term, InfoCmp.Capability.key_down);
        if (up != null) {
            map.bind(Action.UP, up);
        }
        if (down != null) {
            map.bind(Action.DOWN, down);
        }
        map.bind(Action.UP, "\u001b[A");
        map.bind(Action.DOWN, "\u001b[B");
        map.bind(Action.ENTER, "\r", "\n");
        return map;
    }
}