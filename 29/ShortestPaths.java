import java.util.Scanner;

public class ShortestPaths {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int n = input.nextInt();
        int[][] d = new int[n][n];
        final int INF = 1_000_000_000;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int weight = input.nextInt();
                d[i][j] = weight == 0 ? INF : weight;
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
                }
            }
        }
        for (int[] row : d) {
            for (int j = 0; j < n; j++) {
                if (j > 0) System.out.print(" ");
                System.out.print(row[j] == INF ? 0 : row[j]);
            }
            System.out.println();
        }
    }
}
