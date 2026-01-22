import java.util.Random;

public class TrigInverseCompareFloat {

    // ---------------- Constantes (float) ----------------
    static final float PI_2 = (float) (Math.PI / 2.0);

    // Table arctan(i/16), i=0..16 (stockée en float)
    static final float[] ARCTAN_TAB = {
            0.000000000000000f,
            0.062418809995957f,
            0.124354994546761f,
            0.185347949995695f,
            0.244978663126864f,
            0.302884868374971f,
            0.358770670270572f,
            0.412410441597387f,
            0.463647609000806f,
            0.512389460310738f,
            0.558599315343562f,
            0.602287346134964f,
            0.643501108793284f,
            0.682316554874748f,
            0.718829999621624f,
            0.753151280962194f,
            0.785398163397448f
    };

    // ---------------- Outils ----------------

    // Arrondi au plus proche, ties away-from-zero (O(1))
    static int arrondirEntier(float x) {
        int t = (int) x; // troncature vers 0
        if (x >= 0.0f) {
            if (x - (float) t >= 0.5f) return t + 1;
            return t;
        } else {
            if ((float) t - x >= 0.5f) return t - 1;
            return t;
        }
    }

    // Babylone/Newton pour sqrt(x) (float)
    static float racine(float x) {
        if (x <= 0.0f) return 0.0f;
        float y = (x >= 1.0f) ? x : 1.0f; // init simple et stable
        // 8-10 itérations suffisent en float, mais on garde la structure simple
        for (int k = 0; k < 12; k++) {
            y = 0.5f * (y + x / y);
        }
        return y;
    }

    // arctan(u) ≈ u - u^3/3 + u^5/5 - u^7/7 + u^9/9 - u^11/11
    static float arctanPetit(float u) {
        float u2 = u * u;
        return u * (1.0f
                + u2 * (-1.0f / 3.0f
                + u2 * ( 1.0f / 5.0f
                + u2 * (-1.0f / 7.0f
                + u2 * ( 1.0f / 9.0f
                + u2 * (-1.0f / 11.0f))))));
    }

    // ULP distance (entier) entre deux floats
    static int ulpDistance(float a, float b) {
        int ia = Float.floatToRawIntBits(a);
        int ib = Float.floatToRawIntBits(b);

        if (ia < 0) ia = 0x80000000 - ia;
        if (ib < 0) ib = 0x80000000 - ib;

        int d = ia - ib;
        return (d < 0) ? -d : d;
    }

    // ---------------- Approximations (float) ----------------

    static float arctanApprox(float x) {
        // Signe
        int signe = 1;
        if (x < 0.0f) { x = -x; signe = -1; }

        // Réduction à [0,1]
        boolean inverse = false;
        if (x > 1.0f) {
            x = 1.0f / x;
            inverse = true;
        }

        // i = round(x*16)
        int i = arrondirEntier(x * 16.0f);
        if (i < 0) i = 0;
        if (i > 16) i = 16;

        float a = (float) i / 16.0f;
        float theta = ARCTAN_TAB[i];

        // arctan(x) = theta + arctan((x-a)/(1+a x))
        float numerateur = x - a;
        float denominateur = 1.0f + a * x;
        float u = numerateur / denominateur;

        float correction = arctanPetit(u);
        float resultat = theta + correction;

        if (inverse) resultat = PI_2 - resultat;
        if (signe < 0) resultat = -resultat;

        return resultat;
    }

    // arcsin(x) = arctan(x / sqrt(1-x^2)) (domaine |x|<1),
    // + réduction près de 1 : arcsin(x)=pi/2 - 2*arcsin(sqrt((1-x)/2))
    static float arcsinApprox(float x) {
        if (x > 1.0f || x < -1.0f) return Float.NaN;

        int signe = 1;
        if (x < 0.0f) { x = -x; signe = -1; }

        float resultat;
        if (x > 0.5f) {
            float z = racine((1.0f - x) * 0.5f);      // sqrt((1-x)/2)
            float a = arcsinApprox(z);                // structure identique à ton code
            resultat = PI_2 - 2.0f * a;
        } else {
            float denom = racine(1.0f - x * x);
            resultat = arctanApprox(x / denom);
        }

        if (signe < 0) resultat = -resultat;
        return resultat;
    }

    // ---------------- Tests (même structure que SinCompareFloat) ----------------

    static void compareAtAtan(float x) {
        float a = arctanApprox(x);
        float b = (float) Math.atan((double) x); // ref float32

        float absErr = Math.abs(a - b);
        int ulpDist = ulpDistance(a, b);

        System.out.println("x = " + x);
        System.out.println("  atanApprox = " + a);
        System.out.println("  refFloat   = " + b);
        System.out.println("  absErr     = " + absErr);
        System.out.println("  ULP distance = " + ulpDist);
    }

    static void compareAtAsin(float x) {
        float a = arcsinApprox(x);
        float b = (float) Math.asin((double) x); // ref float32

        float absErr = Math.abs(a - b);

        System.out.println("x = " + x);
        System.out.println("  asinApprox = " + a);
        System.out.println("  refFloat   = " + b);
        System.out.println("  absErr     = " + absErr);
    }

    public static void main(String[] args) {
        System.out.println("\n=== Tests stochastiques atan, U([-100, 100]) ===");
        Random rng = new Random(0);

        float maxAbsErrAtan = 0.0f;
        int maxUlpDistAtan = 0;
        float worstXAbsAtan = 0.0f;
        float worstXUlpAtan = 0.0f;

        for (int t = 0; t < 20000; t++) {
            float x = (rng.nextFloat() * 200.0f) - 100.0f;

            float a = arctanApprox(x);
            float b = (float) Math.atan((double) x);

            float absErr = Math.abs(a - b);
            int ud = ulpDistance(a, b);

            if (absErr > maxAbsErrAtan) { maxAbsErrAtan = absErr; worstXAbsAtan = x; }
            if (ud > maxUlpDistAtan)    { maxUlpDistAtan = ud;    worstXUlpAtan = x; }
        }

        System.out.println("\n=== Pire cas atan (absErr) ===");
        compareAtAtan(worstXAbsAtan);

        System.out.println("\n=== Pire cas atan (ULP) ===");
        compareAtAtan(worstXUlpAtan);

        System.out.println("\n=== Tests stochastiques asin, U([-1, 1]) ===");
        float maxAbsErrAsin = 0.0f;
        int maxUlpDistAsin = 0;
        float worstXAbsAsin = 0.0f;
        float worstXUlpAsin = 0.0f;

        for (int t = 0; t < 20000; t++) {
            float x = (rng.nextFloat() * 2.0f) - 1.0f;

            float a = arcsinApprox(x);
            float b = (float) Math.asin((double) x);

            float absErr = Math.abs(a - b);
            int ud = ulpDistance(a, b);

            if (absErr > maxAbsErrAsin) { maxAbsErrAsin = absErr; worstXAbsAsin = x; }
            if (ud > maxUlpDistAsin)    { maxUlpDistAsin = ud;    worstXUlpAsin = x; }
        }

        System.out.println("\n=== Pire cas asin (absErr) ===");
        compareAtAsin(worstXAbsAsin);

        System.out.println("\n=== Pire cas asin (ULP) ===");
        compareAtAsin(worstXUlpAsin);
    }
}
