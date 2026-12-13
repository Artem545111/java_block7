import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Processors {
    static class Node {
        int min;
        String record;
        List<Node> children = new ArrayList<>(4);

        Node(int key, String data) {
            min = key;
            record = data;
        }

        Node(Node left, Node right) {
            children.add(left);
            children.add(right);
            update();
        }

        boolean leaf() { return record != null; }

        void update() { min = children.get(0).min; }

        int position(int key) {
            int i = 0;
            while (i + 1 < children.size() && key >= children.get(i + 1).min) i++;
            return i;
        }

        String label() {
            if (leaf()) return Integer.toString(min);
            return children.get(1).min + " " +
                    (children.size() == 2 ? "–" : Integer.toString(children.get(2).min));
        }
    }

    Node root;

    boolean contains(int key) {
        Node p = root;
        if (p == null) return false;
        while (!p.leaf()) p = p.children.get(p.position(key));
        return p.min == key;
    }

    boolean add(int key, String row) {
        if (contains(key)) return false;
        Node item = new Node(key, row);
        if (root == null) root = item;
        else if (root.leaf()) {
            root = key < root.min ? new Node(item, root) : new Node(root, item);
        } else {
            Node right = insert(root, item);
            if (right != null) root = new Node(root, right);
        }
        return true;
    }

    private Node insert(Node p, Node item) {
        List<Node> c = p.children;
        int i = p.position(item.min);
        if (c.get(i).leaf()) {
            c.add(item.min < p.min ? 0 : i + 1, item);
        } else {
            Node right = insert(c.get(i), item);
            if (right != null) c.add(i + 1, right);
        }
        p.update();
        if (c.size() <= 3) return null;
        Node right = new Node(c.get(2), c.get(3));
        c.subList(2, 4).clear();
        return right;
    }

    boolean delete(int key) {
        if (!contains(key)) return false;
        if (root.leaf()) root = null;
        else {
            remove(root, key);
            if (root.children.size() == 1) root = root.children.get(0);
        }
        return true;
    }

    private void remove(Node p, int key) {
        int i = p.position(key);
        Node child = p.children.get(i);
        if (child.leaf()) p.children.remove(i);
        else {
            remove(child, key);
            if (child.children.size() == 1) repair(p, i);
        }
        p.update();
    }

    private void repair(Node p, int i) {
        List<Node> c = p.children;
        Node a = c.get(i);
        Node left = i > 0 ? c.get(i - 1) : null;
        Node right = i + 1 < c.size() ? c.get(i + 1) : null;
        if (left != null && left.children.size() == 3) {
            a.children.add(0, left.children.remove(2));
            a.update();
        } else if (right != null && right.children.size() == 3) {
            a.children.add(right.children.remove(0));
            right.update();
        } else if (left != null) {
            left.children.addAll(a.children);
            c.remove(i);
        } else {
            a.children.addAll(right.children);
            c.remove(i + 1);
        }
    }

    void printLevels() {
        if (root == null) {
            System.out.println("Дерево пусто.");
            return;
        }
        Deque<Node> level = new ArrayDeque<>();
        Deque<Node> next = new ArrayDeque<>();
        level.push(root);
        while (!level.isEmpty()) {
            StringJoiner line = new StringJoiner(", ");
            while (!level.isEmpty()) {
                Node p = level.pop();
                line.add(p.label());
                for (Node child : p.children) next.push(child);
            }
            System.out.println(line);
            while (!next.isEmpty()) level.push(next.pop());
        }
    }

    void load(Path file) throws IOException {
        if (!Files.exists(file)) return;
        try (BufferedReader in = Files.newBufferedReader(file)) {
            String row;
            while ((row = in.readLine()) != null) {
                row = row.replace("\uFEFF", "").trim();
                if (row.isEmpty()) continue;
                int key = Integer.parseInt(row.split(",", 2)[0].trim());
                if (!add(key, row)) throw new IOException("Повтор ключа " + key);
            }
        }
    }

    void save(Path file) throws IOException {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(file))) {
            Deque<Node> stack = new ArrayDeque<>();
            if (root != null) stack.push(root);
            while (!stack.isEmpty()) {
                Node p = stack.pop();
                if (p.leaf()) out.println(p.record);
                for (int i = p.children.size() - 1; i >= 0; i--)
                    stack.push(p.children.get(i));
            }
            if (out.checkError()) throw new IOException("Ошибка записи " + file);
        }
    }

    static int number(String s, int low) {
        int n = Integer.parseInt(s);
        if (n < low || n == Integer.MAX_VALUE) throw new IllegalArgumentException();
        return n;
    }

    static String readRow(Scanner input, int key) {
        String[] fields = {"Название процессора", "Частота (ГГц)", "Кеш (Кб)",
                "Частота шины (ГГц)", "SPECint", "SPECfp"};
        String row = Integer.toString(key);
        for (int i = 0; i < fields.length; i++) {
            while (true) {
                System.out.print(fields[i] + " > ");
                String s = input.nextLine().trim();
                try {
                    if (i == 0) {
                        if (s.isEmpty() || s.length() > 30 || s.contains(","))
                            throw new IllegalArgumentException();
                    } else if (i == 1 || i == 3) {
                        s = s.replace(',', '.');
                        double value = Double.parseDouble(s);
                        if (!Double.isFinite(value) || value <= 0) throw new IllegalArgumentException();
                    } else number(s, i == 2 ? 0 : 1);
                    row += ", " + s;
                    break;
                } catch (IllegalArgumentException ex) {
                    System.out.println("Некорректное значение. Повторите ввод.");
                }
            }
        }
        return row;
    }

    public static void main(String[] args) throws IOException {
        Path file = Paths.get(args.length == 0 ? "PROCS.TXT" : args[0]);
        Processors tree = new Processors();
        tree.load(file);
        Scanner in = new Scanner(System.in);
        System.out.println("L — вывод | A n — добавить | D n — удалить | S — сохранить | E — выход");
        while (in.hasNextLine()) {
            String[] parts = in.nextLine().trim().toUpperCase(Locale.ROOT).split("\\s+");
            String cmd = parts[0];
            try {
                if (cmd.equals("A") || cmd.equals("D")) {
                    if (parts.length != 2) throw new IllegalArgumentException();
                    int key = number(parts[1], 1);
                    if (cmd.equals("D")) {
                        System.out.println(tree.delete(key) ? "Удалено." : "Ключ не найден.");
                    } else if (tree.contains(key)) System.out.println("Ключ уже существует.");
                    else {
                        tree.add(key, readRow(in, key));
                        System.out.println("Добавлено.");
                    }
                } else if (parts.length != 1) throw new IllegalArgumentException();
                else if (cmd.equals("E")) return;
                else if (cmd.equals("L")) tree.printLevels();
                else if (cmd.equals("S")) {
                    tree.save(file);
                    System.out.println("Файл сохранён.");
                } else throw new IllegalArgumentException();
            } catch (IllegalArgumentException ex) {
                System.out.println("Проверьте команду и ключ.");
            } catch (NoSuchElementException ex) {
                return;
            }
        }
    }
}
