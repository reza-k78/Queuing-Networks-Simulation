public class Test4 {

    static lcgrand lc = new lcgrand();

    public static void main(String[] args) {
        int n = 5000;

        for (int lag = 1; lag < 7; lag++) {
            int h = (int) ((n - 1) / lag) - 1;
            float sum = 0.0F;
            float[] arr = new float[n];
            for (int i = 0; i < n; i++) {
                arr[i] = (float) lc.lc(1);
            }
            for (int index = 0; index <= h; index++) {
                sum += arr[index * lag] * arr[(index + 1) * lag];
            }
            float ro = 12 * sum / (h + 1) - 3;
            double var = (13 * h + 7) / Math.pow(h + 1, 2);
            double A = ro / Math.sqrt(var);
            System.out.println(A);
        }
    }
}
