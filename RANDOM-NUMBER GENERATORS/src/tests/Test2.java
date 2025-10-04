public class Test2 {
    public static void main(String[] args) {
        int n = 32768;
        int k = 64;

        lcgrand lc = new lcgrand();

        int[][] f = new int[k][k];

        for (int i = 0; i < n; i++) {
            float unif = (float) lc.lc(2);
            int point1 = (int) (unif * k);
            unif = (float) lc.lc(2);
            int point2 = (int) (unif * k);

            f[point1][point2] += 1;
        }

        float X = 0;
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                X += Math.pow(f[i][j] - n / k / k, 2);
            }
        }
        X = X * k * k / n;

        System.out.println(X);
    }
}
