import java.util.*;

public class Huffman {
    static class Node {
        int symbol;
        int weight;
        Node left, right;

        Node(int symbol, int weight) {
            this.symbol = symbol;
            this.weight = weight;
        }

        Node(Node a, Node b) {
            left = a;
            right = b;
            weight = a.weight + b.weight;
            symbol = Math.min(a.symbol, b.symbol);
        }

        boolean leaf() { return left == null; }
    }

    static Node build(Map<Integer, Integer> frequencies) {
        PriorityQueue<Node> queue = new PriorityQueue<>(
                Comparator.comparingInt((Node n) -> n.weight).thenComparingInt(n -> n.symbol));
        frequencies.forEach((s, count) -> queue.add(new Node(s, count)));
        while (queue.size() > 1) {
            Node a = queue.remove();
            Node b = queue.remove();
            queue.add(new Node(a, b));
        }
        return queue.poll();
    }

    static void assign(Node p, String prefix, Map<Integer, String> codes) {
        if (p.leaf()) {
            codes.put(p.symbol, prefix.isEmpty() ? "0" : prefix);
            return;
        }
        assign(p.left, prefix + "0", codes);
        assign(p.right, prefix + "1", codes);
    }

    static String decode(Node root, String bits) {
        StringBuilder text = new StringBuilder();
        Node p = root;
        for (int i = 0; i < bits.length(); i++) {
            if (!root.leaf()) p = bits.charAt(i) == '0' ? p.left : p.right;
            if (p.leaf()) {
                text.appendCodePoint(p.symbol);
                p = root;
            }
        }
        return text.toString();
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.println("Введите строку. Нажмите Enter для примера из работы.");
        String text = input.hasNextLine() ? input.nextLine() : "";
        Map<Integer, Integer> freq = new TreeMap<>();
        if (text.isEmpty()) {
            int[] counts = {12, 40, 15, 8, 25};
            for (int i = 0; i < counts.length; i++) freq.put('a' + i, counts[i]);
            text = "bcd";
        } else {
            text.codePoints().forEach(s -> freq.merge(s, 1, Integer::sum));
        }

        Node root = build(freq);
        Map<Integer, String> codes = new TreeMap<>();
        assign(root, "", codes);
        long total = 0;
        System.out.println("Символ | Частота | Код");
        for (int s : freq.keySet()) {
            System.out.printf("  '%s'  | %7d | %s%n", Character.toString(s), freq.get(s), codes.get(s));
            total += (long) freq.get(s) * codes.get(s).length();
        }
        System.out.printf(Locale.forLanguageTag("ru"), "Средняя длина кода %.2f бит/символ%n",
                (double) total / root.weight);
        StringBuilder bits = new StringBuilder();
        text.codePoints().forEach(s -> bits.append(codes.get(s)));
        System.out.println("Исходный текст → " + text);
        System.out.println("Код → " + bits);
        System.out.println("Декодирование → " + decode(root, bits.toString()));
    }
}
