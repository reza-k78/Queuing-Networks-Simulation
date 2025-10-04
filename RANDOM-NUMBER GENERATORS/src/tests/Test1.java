public class Test1 {
    public static void main(String[] args) {
        int k = 4096;
        int n = 32768;

        lcgrand lc = new lcgrand();

        int[] f = new int[k];

        for (int i = 0; i < n; i++) {
            float uni = (float) lc.lc(1);
            int point = (int) (uni * k);
            f[point] += 1;
        }

        float X = 0;
        for (int i = 0; i < k; i++) {
            X += Math.pow(f[i] - n / k, 2);
        }
        X = X * k / n;

        System.out.println(X);
    }
}
