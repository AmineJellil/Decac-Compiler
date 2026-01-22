import java.util.Random;

public class SinCompareFloat {

    // ---------------- Constantes (float) ----------------
    static final float PI         = 3.1415927f;
    static final float PI_2       = 1.5707964f;          // PI/2
    static final float DEUX_SUR_PI= 0.63661975f;         // 2/PI
    static final float PAS        = 0.049087387f;        // PI/64
    static final float INV_PAS    = 1.0f / PAS;

    // Table sin/cos de i*pi/64, i=0..16 (en float)
    static final float[] SIN_T = new float[] {
            0.00000000000000000000f,
            0.04906767432741801425f,
            0.09801714032956060199f,
            0.14673047445536175166f,
            0.19509032201612826785f,
            0.24298017990326388995f,
            0.29028467725446236764f,
            0.33688985339222005069f,
            0.38268343236508977173f,
            0.42755509343028209432f,
            0.47139673682599764856f,
            0.51410274419322172659f,
            0.55557023301960222474f,
            0.59569930449243334347f,
            0.63439328416364549822f,
            0.67155895484701840063f,
            0.70710678118654752440f
    };

    static final float[] COS_T = new float[] {
            1.00000000000000000000f,
            0.99879545620517239271f,
            0.99518472667219688624f,
            0.98917650996478097345f,
            0.98078528040323044913f,
            0.97003125319454399260f,
            0.95694033573220886494f,
            0.94154406518302077841f,
            0.92387953251128675613f,
            0.90398929312344333159f,
            0.88192126434835493853f,
            0.85772861000027211809f,
            0.83146961230254523567f,
            0.80320753148064490981f,
            0.77301045336273696081f,
            0.74095112535495910588f,
            0.70710678118654752440f
    };

    // ---------------- Outils ----------------

    // Arrondi au plus proche (O(1)) via cast + correction, ties away-from-zero.
    static int arrondInt(float x) {
        int t = (int) x; // troncature vers 0
        if (x >= 0.0f) {
            if (x - (float) t >= 0.5f) return t + 1;
            return t;
        } else {
            if ((float) t - x >= 0.5f) return t - 1;
            return t;
        }
    }

    // Distance en ULP (entier) entre deux floats.
    static int ulpDistance(float a, float b) {
        int ia = Float.floatToRawIntBits(a);
        int ib = Float.floatToRawIntBits(b);

        // Ordre "lexicographique" compatible avec l'ordre numérique
        if (ia < 0) ia = 0x80000000 - ia;
        if (ib < 0) ib = 0x80000000 - ib;

        int d = ia - ib;
        if (d < 0) d = -d;
        return d;
    }

    // sin(d) pour |d| <= pi/128 environ
    static float sinSmall(float d) {
        float d2 = d * d;
        return d * (1.0f
                + d2 * (-1.0f / 6.0f
                + d2 * ( 1.0f / 120.0f
                + d2 * (-1.0f / 5040.0f))));
    }

    static float cosSmall(float d) {
        float d2 = d * d;
        return 1.0f
                + d2 * (-1.0f / 2.0f
                + d2 * ( 1.0f / 24.0f
                + d2 * (-1.0f / 720.0f)));
    }

    // ---------------- sinApprox / cosApprox en float ----------------

    static float sinApprox(float x) {
        int n = arrondInt(x * DEUX_SUR_PI);
        float alpha = x - (float) n * PI_2;

        int q = n % 4;
        if (q < 0) q += 4;

        boolean negAlpha = false;
        if (alpha < 0.0f) {
            alpha = -alpha;
            negAlpha = true;
        }

        if (alpha > (PI * 0.25f)) alpha = PI * 0.25f;

        int i = arrondInt(alpha * INV_PAS);
        if (i < 0) i = 0;
        if (i > 16) i = 16;

        float base = (float) i * PAS;
        float d = alpha - base;

        float sb = SIN_T[i];
        float cb = COS_T[i];

        float sd = sinSmall(d);
        float cd = cosSmall(d);

        float sinA = sb * cd + cb * sd;
        float cosA = cb * cd - sb * sd;

        if (negAlpha) sinA = -sinA;

        // reconstruction
        if (q == 0) return sinA;
        if (q == 1) return cosA;
        if (q == 2) return -sinA;
        return -cosA; // q==3
    }

    static float cosApprox(float x) {
        int n = arrondInt(x * DEUX_SUR_PI);
        float alpha = x - (float) n * PI_2;

        int q = n % 4;
        if (q < 0) q += 4;

        if (alpha < 0.0f) alpha = -alpha;
        if (alpha > (PI * 0.25f)) alpha = PI * 0.25f;

        int i = arrondInt(alpha * INV_PAS);
        if (i < 0) i = 0;
        if (i > 16) i = 16;

        float base = (float) i * PAS;
        float d = alpha - base;

        float sb = SIN_T[i];
        float cb = COS_T[i];

        float sd = sinSmall(d);
        float cd = cosSmall(d);

        float sinA = sb * cd + cb * sd;
        float cosA = cb * cd - sb * sd;

        // reconstruction correcte pour cos :
        // q=0:  cos(x)= cos(alpha)
        // q=1:  cos(x)= -sin(alpha)
        // q=2:  cos(x)= -cos(alpha)
        // q=3:  cos(x)=  sin(alpha)
        if (q == 0) return cosA;
        if (q == 1) return -sinA;
        if (q == 2) return -cosA;
        return sinA;
    }

    // ---------------- Comparaison ----------------

    static void compareAt(float x) {
        float a = sinApprox(x);
        float b = (float) Math.sin((double) x); // référence Java, puis cast en float32

        float absErr = Math.abs(a - b);
        float ulp = Math.ulp(b);
        float ulpErr = (ulp == 0.0f) ? absErr : (absErr / ulp);

        System.out.println("x = " + x);
        System.out.println("  sinApprox = " + a);
        System.out.println("  refFloat  = " + b);
        System.out.println("  absErr    = " + absErr);
        System.out.println("  ulp(ref)  = " + ulp);
        System.out.println("  absErr/ulp(ref) = " + ulpErr);
    }

    public static void main(String[] args) {
        System.out.println("=== Tests stochastiques U([-100, 100]) ===");

        Random rng = new Random(0);

        float maxAbsErr = 0.0f;
        int maxUlpDist = 0;
        float worstXAbs = 0.0f;
        float worstXUlp = 0.0f;

        for (int t = 0; t < 1000; t++) {
            float x = (rng.nextFloat() * 20.0f) - 10.0f;

            float a = sinApprox(x);
            float b = (float) Math.sin((double) x);

            float absErr = Math.abs(a - b);
            int ud = ulpDistance(a, b);

            if (absErr > maxAbsErr) { maxAbsErr = absErr; worstXAbs = x; }
            if (ud > maxUlpDist)    { maxUlpDist = ud;    worstXUlp = x; }
        }

        System.out.println("\n=== Pire cas (absErr) ===");
        compareAt(worstXAbs);

        System.out.println("\n=== Pire cas (ULP) ===");
        compareAt(worstXUlp);
    }
}
