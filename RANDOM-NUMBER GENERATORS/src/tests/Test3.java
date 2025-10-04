public class Test3 {
    public static void main(String[] args) {
        int n = 5000;

        lcgrand lc = new lcgrand();
        float[] B = { 1f / 6, 5f / 24, 11f / 120, 19f / 720, 29f / 5040, 1f / 840 };
        int[] r = new int[6];
        float[][] A = {{ 4.5294F, 9.0449F, 13.568F, 18.091F, 22.615F, 27.892F },{ 9.0449F, 18.097F, 27.139F, 36.187F, 45.234F, 55.789F },{ 13.568F, 27.139F, 40.721F, 54.281F, 67.852F, 836.85F },{ 18.091F, 36.187F, 54.281F, 72.414F, 90.470F, 111.580F },{ 22.615F, 45.234F, 67.852F, 90.470F, 113.262F, 139.476F },{ 27.892F, 55.789F, 83.685F, 111.580F, 139.476F, 172.860F }};
        int size = 1;
        float unif1 = (float) lc.lc(1);
        int index;
        for (int i = 0; i < n - 1; i++) {
            float unif2 = (float) lc.lc(2);
            if (unif2 >= unif1) {
                size += 1;
                unif1 = unif2;
            } else {
                if (size >= 6) {
                    index = 5;
                } else {
                    index = size - 1;
                }
                size = 0;
                r[index] += 1;
                unif1 = 0;
            }
        }
        float R = 0;
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 6; j++) {
                R = 10 *A[i][j] * (r[i] - n * B[i]) * (r[j] - n * B[j]);
            }
        }
        R = R / n;
        System.out.println(R);
    }
}
