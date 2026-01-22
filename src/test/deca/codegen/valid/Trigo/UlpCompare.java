import java.util.Random;
public class UlpCompare {
    static int exposant(float v){
        v = Math.abs(v);
        if (v == 0.0f) return -149;
        int e = 0;
        if (v >= 1.0f) {
            while (puiss(2.0f, e) <= v) e += 1;
            return e - 1;
        } else {
            while (puiss(2.0f, e) > v) e -= 1;
            return e;
        }
    }

    static float puiss(float x, int n){
        float p;
        if(n == 0){ return 1.0f; }
        else{
            if (n % 2 == 0){
                p = puiss(x, n/2);
                return p*p;
            } else {
                if(n < 0){
                    p = puiss(x, (n+1)/2);
                    return p*p/x;
                } else {
                    p = puiss(x, (n-1)/2);
                    return p*p*x;
                }
            }
        }
    }

    static float ulp(float f) {
        if (Float.isNaN(f)) return Float.NaN;
        if (Float.isInfinite(f)) return Float.POSITIVE_INFINITY;
    
        float a = Math.abs(f);
        if (a == 0.0f) return puiss(2.0f, -149);
        if (a < puiss(2.0f, -126)) return puiss(2.0f, -149);
    
        int E = exposant(a);
        return puiss(2.0f, E - 23);
    }
    
    // =======================================

    static boolean sameSpecial(float a, float b) {
        if (Float.isNaN(a) && Float.isNaN(b)) return true;
        if (a == Float.POSITIVE_INFINITY && b == Float.POSITIVE_INFINITY) return true;
        if (a == Float.NEGATIVE_INFINITY && b == Float.NEGATIVE_INFINITY) return true;
        return false;
    }

    static void compareOne(float x) {
        float my = ulp(x);
        float ref = Math.ulp(x);

        System.out.printf("x = %s  (hex=%s)%n", x, Float.toHexString(x));
        System.out.printf("  ulpMine = %s  (hex=%s)%n", my, Float.toHexString(my));
        System.out.printf("  Math.ulp= %s  (hex=%s)%n", ref, Float.toHexString(ref));

        if (!sameSpecial(my, ref)) {
            float absErr = Math.abs(my - ref);
            float relErr = absErr / Math.max(1e-30f, Math.abs(ref));
            System.out.printf("  absErr  = %.8e%n", absErr);
            System.out.printf("  relErr  = %.8e%n", relErr);
        }
        System.out.println();
    }

    public static void main(String[] args) {
        Random rng = new Random(0);
 
        // --- Test 1: aléatoire sur tous les patterns float (y compris NaN/Inf/subnormaux) ---
        int N = 200_000;

        float maxAbsErr = 0.0f;
        float maxRelErr = 0.0f;
        float worstAbsX = 0.0f;
        float worstRelX = 0.0f;

        int nanMismatch = 0;
        int infMismatch = 0;

        for (int t = 0; t < N; t++) {
            int bits = rng.nextInt(); // uniforme sur 32 bits
            float x = Float.intBitsToFloat(bits);

            float my = ulp(x);
            float ref = Math.ulp(x);

            // cas spéciaux
            if (Float.isNaN(ref)) {
                if (!Float.isNaN(my)) nanMismatch++;
                continue;
            }
            if (Float.isInfinite(ref)) {
                if (my != ref) infMismatch++;
                continue;
            }

            // ref est fini
            if (Float.isNaN(my) || Float.isInfinite(my)) {
                // clairement faux (sauf si ref spécial, déjà filtré)
                float absErr = Float.POSITIVE_INFINITY;
                if (absErr > maxAbsErr) { maxAbsErr = absErr; worstAbsX = x; }
                continue;
            }

            float absErr = Math.abs(my - ref);
            float relErr = absErr / Math.max(1e-30f, Math.abs(ref));

            if (absErr > maxAbsErr) { maxAbsErr = absErr; worstAbsX = x; }
            if (relErr > maxRelErr) { maxRelErr = relErr; worstRelX = x; }
        }

        System.out.println("=== Résumé (patterns float aléatoires) ===");
        System.out.printf("N = %,d%n", N);
        System.out.printf("nanMismatch = %d%n", nanMismatch);
        System.out.printf("infMismatch = %d%n", infMismatch);
        System.out.printf("maxAbsErr = %s%n", maxAbsErr);
        System.out.printf("maxRelErr = %s%n", maxRelErr);
        System.out.println();

        System.out.println("=== Pires cas trouvés ===");
        System.out.println("[worstAbsX]");
        compareOne(worstAbsX);
        System.out.println("[worstRelX]");
        compareOne(worstRelX);

        // --- Test 2: tests ciblés utiles ---
        System.out.println("=== Tests ciblés ===");
        float[] tests = new float[] {
                0.0f, -0.0f,
                Float.MIN_VALUE, -Float.MIN_VALUE,           // plus petit subnormal
                Float.MIN_NORMAL, -Float.MIN_NORMAL,         // plus petit normal
                1.0f, -1.0f,
                0.5f, 2.0f, 3.1415927f,
                Float.MAX_VALUE, -Float.MAX_VALUE,
                Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY,
                Float.NaN
        };
        for (float x : tests) compareOne(x);
    }
    
}
