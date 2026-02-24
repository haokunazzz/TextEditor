package lab1.infra;

import java.util.List;

/**
 * 拼写检查抽象接口，返回检查结果列表。
 */
public interface SpellChecker {
    class Issue {
        public final String location; // 文本：line:col；XML：elementId
        public final String word;
        public final String suggestion; // 可能为空
        public Issue(String location, String word, String suggestion) {
            this.location = location;
            this.word = word;
            this.suggestion = suggestion;
        }
        @Override public String toString() {
            return location + ": \"" + word + "\"" + (suggestion != null ? " -> 建议: " + suggestion : "");
        }
    }

    List<Issue> checkText(String content);
    List<Issue> checkXmlElements(java.util.Map<String, String> elementTexts);
}
