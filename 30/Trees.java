import java.util.*;

public class Trees {
    static class Node {
        int key;
        Node left, right;
        Node(int key) { this.key = key; }
    }

    static Node insert(Node p, int key) {
        if (p == null) return new Node(key);
        if (key < p.key) p.left = insert(p.left, key);
        if (key > p.key) p.right = insert(p.right, key);
        return p;  // одинаковые ключи не дублируем
    }

    static Node find(Node p, int key) {
        while (p != null && p.key != key)
            p = key < p.key ? p.left : p.right;
        return p;
    }

    static Node min(Node p) {
        while (p != null && p.left != null) p = p.left;
        return p;
    }

    static Node max(Node p) {
        while (p != null && p.right != null) p = p.right;
        return p;
    }

    static Node delete(Node p, int key) {
        if (p == null) return null;
        if (key < p.key) p.left = delete(p.left, key);
        else if (key > p.key) p.right = delete(p.right, key);
        else {
            if (p.left == null) return p.right;
            if (p.right == null) return p.left;
            p.key = min(p.right).key;
            p.right = delete(p.right, p.key);
        }
        return p;
    }

    static int size(Node p) {
        return p == null ? 0 : 1 + size(p.left) + size(p.right);
    }

    static int height(Node p) {
        return p == null ? 0 : 1 + Math.max(height(p.left), height(p.right));
    }

    static int width(Node root) {
        if (root == null) return 0;
        Queue<Node> queue = new ArrayDeque<>();
        queue.add(root);
        int widest = 0;
        while (!queue.isEmpty()) {
            int count = queue.size();
            widest = Math.max(widest, count);
            for (int i = 0; i < count; i++) {
                Node p = queue.remove();
                if (p.left != null) queue.add(p.left);
                if (p.right != null) queue.add(p.right);
            }
        }
        return widest;
    }

    static Node mirror(Node p) {
        if (p == null) return null;
        Node copy = new Node(p.key);
        copy.left = mirror(p.right);
        copy.right = mirror(p.left);
        return copy;
    }

    static boolean same(Node a, Node b) {
        if (a == null || b == null) return a == b;
        return a.key == b.key && same(a.left, b.left) && same(a.right, b.right);
    }

    static boolean isBST(Node p, long low, long high) {
        if (p == null) return true;
        return low < p.key && p.key < high
                && isBST(p.left, low, p.key) && isBST(p.right, p.key, high);
    }

    static void print(Node p) {
        if (p == null) return;
        print(p.left);
        System.out.print(p.key + " ");
        print(p.right);
    }

    static void printWithStack(Node p) {
        Deque<Node> stack = new ArrayDeque<>();
        while (p != null || !stack.isEmpty()) {
            while (p != null) {
                stack.push(p);
                p = p.left;
            }
            p = stack.pop();
            System.out.print(p.key + " ");
            p = p.right;
        }
    }

    static Node build(int... values) {
        Node root = null;
        for (int x : values) root = insert(root, x);
        return root;
    }

    static Node experiment(boolean specialStart) {
        Node root = specialStart ? build(32, 16, 48) : null;
        for (int x = 1; x <= 64; x += 2) root = insert(root, x);
        for (int x = 2; x <= 64; x += 2) {
            if (specialStart && (x == 32 || x == 16 || x == 48)) continue;
            root = insert(root, x);
        }
        return root;
    }

    public static void main(String[] args) {
        Node root = build(8, 3, 10, 1, 6, 14, 4, 7, 13, 9);
        System.out.print("Исходное дерево → ");
        print(root);
        System.out.println();
        System.out.println("Узлов " + size(root) + ", высота " + height(root)
                + ", ширина " + width(root));
        System.out.println("Минимум " + min(root).key + ", максимум " + max(root).key);
        System.out.println("Поиск 6 → " + (find(root, 6) != null ? "найден" : "не найден"));
        System.out.println("Свойство BST → " + isBST(root, Long.MIN_VALUE, Long.MAX_VALUE));
        Node copy = mirror(root);
        System.out.print("Зеркальная копия → ");
        print(copy);
        System.out.println();
        System.out.println("Двойное отражение совпадает с исходным → " + same(root, mirror(copy)));

        root = delete(root, 3);
        System.out.print("После удаления 3 → ");
        printWithStack(root);
        System.out.println();
        root = null;
        copy = null;
        System.out.println("После очистки осталось узлов → " + size(root));

        System.out.println("Высота от 1 до 64, нечётные перед чётными → " + height(experiment(false)));
        System.out.println("Высота при первых ключах 32, 16, 48 → " + height(experiment(true)));
    }
}
