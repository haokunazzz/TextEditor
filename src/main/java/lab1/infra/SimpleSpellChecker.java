package lab1.infra;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 简易占位拼写检查器：使用一个小型常见错误词表进行匹配。
 * 可替换为真实第三方库的适配器实现。
 */
public class SimpleSpellChecker implements SpellChecker {
    private static final Map<String, String> COMMON_MISSPELL = Map.of(
            "recieve", "receive",
            "occured", "occurred",
            "seperate", "separate",
            "definately", "definitely",
            "adress", "address",
            "Itallian", "Italian",
            "Rowlling", "Rowling"
    );

    @Override
    public List<Issue> checkText(String content) {
        List<Issue> out = new ArrayList<>();
        String[] lines = content.split("\r?\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            int col = 1;
            for (String token : tokenize(line)) {
                if (COMMON_MISSPELL.containsKey(token)) {
                    out.add(new Issue("第" + (i+1) + "行，第" + col + "列", token, COMMON_MISSPELL.get(token)));
                }
                col += token.length() + 1;
            }
        }
        return out;
    }

    @Override
    public List<Issue> checkXmlElements(Map<String, String> elementTexts) {
        List<Issue> out = new ArrayList<>();
        for (var e : elementTexts.entrySet()) {
            String id = e.getKey();
            String text = e.getValue();
            if (text == null) continue;
            for (String token : tokenize(text)) {
                if (COMMON_MISSPELL.containsKey(token)) {
                    out.add(new Issue("元素 " + id, token, COMMON_MISSPELL.get(token)));
                }
            }
        }
        return out;
    }

    private List<String> tokenize(String s) {
        List<String> list = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetter(c)) cur.append(c);
            else {
                if (cur.length() > 0) { list.add(cur.toString()); cur.setLength(0);} }
        }
        if (cur.length() > 0) list.add(cur.toString());
        return list;
    }
}
