import java.util.*;

public class JohnsonTrotter {
    static boolean next(int[] a, int[] direction) {
        int position = -1;
        int largest = 0;
        for (int i = 0; i < a.length; i++) {
            int j = i + direction[a[i]];
            if (j >= 0 && j < a.length && a[i] > a[j] && a[i] > largest) {
                position = i;
                largest = a[i];
            }
        }
        if (position == -1) return false;
        int neighbor = position + direction[largest];
        a[position] = a[neighbor];
        a[neighbor] = largest;
        for (int x = largest + 1; x <= a.length; x++) {
            direction[x] = -direction[x];
        }
        return true;
    }

    public static void main(String[] args) {
        int n = new Scanner(System.in).nextInt();
        if (n < 1) {
            System.out.println("Введите натуральное число N.");
            return;
        }
        int[] a = new int[n];
        int[] direction = new int[n + 1];
        Arrays.fill(direction, -1);
        for (int i = 0; i < n; i++) a[i] = i + 1;
        do {
            StringJoiner line = new StringJoiner(" ");
            for (int x : a) line.add(Integer.toString(x));
            System.out.println(line);
        } while (next(a, direction));
    }
}
