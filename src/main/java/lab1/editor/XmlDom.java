package lab1.editor;

import java.util.*;

/**
 * 轻量级 DOM 表示，满足 Lab2 的受限 XML 语法：
 * - 唯一根元素
 * - 每个元素唯一 id
 * - 不支持混合内容（文本与子元素不可共存）
 * - 属性使用字符串键值
 */
public class XmlDom {
    public static class Node {
        public String tag;
        public String id;
        public String text; // 仅在无子元素时有效
        public final Map<String, String> attrs = new LinkedHashMap<>();
        public final List<Node> children = new ArrayList<>();
        public Node parent;

        public boolean hasChildren() { return !children.isEmpty(); }
        public boolean hasText() { return text != null && !text.isEmpty(); }
    }

    private final Node root;
    private final Map<String, Node> index = new HashMap<>();

    public XmlDom(String rootTag, String rootId) {
        this.root = new Node();
        root.tag = rootTag;
        root.id = rootId;
        index.put(rootId, root);
    }

    public Node getRoot() { return root; }

    public Node getById(String id) { return index.get(id); }

    public boolean exists(String id) { return index.containsKey(id); }

    public void ensureUniqueId(String id) {
        if (index.containsKey(id)) throw new IllegalArgumentException("id 已存在: " + id);
    }

    public void reindexId(Node n, String newId) {
        if (n == root) throw new IllegalArgumentException("不可修改根 id");
        ensureUniqueId(newId);
        index.remove(n.id);
        n.id = newId;
        index.put(newId, n);
    }

    public Node create(String tag, String id, String text) {
        ensureUniqueId(id);
        Node n = new Node();
        n.tag = tag;
        n.id = id;
        if (text != null && !text.isEmpty()) n.text = text;
        index.put(id, n);
        return n;
    }

    public void appendChild(Node parent, Node child) {
        if (parent.hasText()) throw new IllegalArgumentException("不允许混合内容：父元素已有文本");
        child.parent = parent;
        parent.children.add(child);
    }

    public void insertBefore(Node target, Node newSibling) {
        if (target == root) throw new IllegalArgumentException("不允许在根元素前插入");
        Node parent = target.parent;
        if (parent == null) throw new IllegalStateException("目标无父元素");
        if (parent.hasText()) throw new IllegalArgumentException("不允许混合内容：父元素已有文本");
        newSibling.parent = parent;
        int idx = parent.children.indexOf(target);
        if (idx < 0) throw new IllegalStateException("目标不在父元素子列表中");
        parent.children.add(idx, newSibling);
    }

    public void setText(Node node, String text) {
        if (node.hasChildren()) throw new IllegalArgumentException("不允许混合内容：元素已有子元素");
        node.text = text;
    }

    public void delete(Node node) {
        if (node == root) throw new IllegalArgumentException("不能删除根元素");
        // 递归移除索引
        removeIndexDeep(node);
        Node p = node.parent;
        if (p != null) p.children.remove(node);
    }

    private void removeIndexDeep(Node n) {
        index.remove(n.id);
        for (Node c : new ArrayList<>(n.children)) {
            removeIndexDeep(c);
        }
    }

    public List<String> printTreeLines() {
        List<String> out = new ArrayList<>();
        // 根行
        StringBuilder rootLine = new StringBuilder();
        rootLine.append(root.tag).append(" [id=\"").append(root.id).append("\"");
        for (var e : root.attrs.entrySet()) {
            rootLine.append(", ").append(e.getKey()).append("=\"").append(e.getValue()).append("\"");
        }
        rootLine.append("]");
        out.add(rootLine.toString().trim());
        // 子树
        for (int i = 0; i < root.children.size(); i++) {
            Node child = root.children.get(i);
            boolean last = (i == root.children.size() - 1);
            printSubtree(out, child, "", last);
        }
        return out;
    }

    private void printSubtree(List<String> out, Node node, String prefix, boolean isLast) {
        String branch = prefix + (isLast ? "└── " : "├── ");
        StringBuilder line = new StringBuilder();
        line.append(branch).append(node.tag).append(" [id=\"").append(node.id).append("\"");
        for (var e : node.attrs.entrySet()) {
            line.append(", ").append(e.getKey()).append("=\"").append(e.getValue()).append("\"");
        }
        line.append("]");
        out.add(line.toString());
        if (node.hasText()) {
            out.add(prefix + (isLast ? "    " : "│   ") + "└── \"" + node.text + "\"");
        } else {
            for (int i = 0; i < node.children.size(); i++) {
                Node c = node.children.get(i);
                boolean last = (i == node.children.size() - 1);
                printSubtree(out, c, prefix + (isLast ? "    " : "│   "), last);
            }
        }
    }
}
