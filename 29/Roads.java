import java.util.Scanner;

public class Roads {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int n = input.nextInt();
        int roads = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int value = input.nextInt();
                if (i < j && value == 1) roads++;
            }
        }
        System.out.println(roads);
    }
}
