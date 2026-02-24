package lab1.cli;

import java.util.ArrayList;
import java.util.List;

public class CommandParser {
    public ParsedCommand parse(String line) {
        if (line == null) line = "";
        line = line.strip();
        if (line.isEmpty()) return new ParsedCommand("", List.of());
        List<String> tokens = tokenize(line);
        String name = tokens.get(0);
        List<String> args = tokens.subList(1, tokens.size());
        return new ParsedCommand(name, args);
    }

    private List<String> tokenize(String s) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inQuote) {
                if (c == '"') {
                    inQuote = false;
                } else {
                    cur.append(c);
                }
            } else {
                if (c == '"') {
                    inQuote = true;
                } else if (Character.isWhitespace(c)) {
                    if (cur.length() > 0) {
                        out.add(cur.toString());
                        cur.setLength(0);
                    }
                } else {
                    cur.append(c);
                }
            }
        }
        if (inQuote) {
            throw new IllegalArgumentException("缺少右引号\"");
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }
}
