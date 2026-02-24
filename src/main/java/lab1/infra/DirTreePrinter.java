package lab1.infra;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DirTreePrinter {
    public String print(Path root) throws IOException {
        StringBuilder sb = new StringBuilder();
        if (!Files.exists(root)) return "路径不存在";
        sb.append(root.getFileName() == null ? root.toString() : root.getFileName().toString()).append(System.lineSeparator());
        walk(root, "", sb, 0, 5);
        return sb.toString();
    }

    private void walk(Path dir, String prefix, StringBuilder sb, int depth, int maxDepth) throws IOException {
        if (depth >= maxDepth) return;
        if (!Files.isDirectory(dir)) return;
        List<Path> children = new ArrayList<>();
        try (var stream = Files.list(dir)) { stream.forEach(children::add); }
        children.sort(Comparator.comparing(p -> p.getFileName().toString().toLowerCase()));
        for (int i = 0; i < children.size(); i++) {
            Path child = children.get(i);
            boolean last = (i == children.size() - 1);
            String branch = last ? "└── " : "├── ";
            sb.append(prefix).append(branch).append(child.getFileName()).append(System.lineSeparator());
            String newPrefix = prefix + (last ? "    " : "│   ");
            if (Files.isDirectory(child)) {
                walk(child, newPrefix, sb, depth + 1, maxDepth);
            }
        }
    }
}
