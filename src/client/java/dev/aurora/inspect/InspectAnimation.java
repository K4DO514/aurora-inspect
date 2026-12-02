package dev.aurora.inspect;

/** Keyframe animasi v1.2 (pose pamer di tengah layar). Edit angka di FRAMES buat nyetel. */
public final class InspectAnimation {
    // { tick, geserX, geserY, geserZ, rotX, rotY, rotZ, skala }   (20 tick = 1 detik)
    // geser = jarak dari posisi biasa. X negatif = ke kiri (ke tengah), Y positif = naik.
    // rotZ negatif = bilah miring ke kanan/mendatar. skala 1 = ukuran normal.
    private static final float[][] FRAMES = {
        {  0,   0.00f, 0.00f,  0.00f,    0,    0,    0, 1.00f },
        { 10,  -0.40f, 0.12f, -0.04f,    0,  -10,  -25, 1.25f },  // meluncur ke tengah
        { 20,  -0.66f, 0.20f, -0.08f,    0,  -35,  -55, 1.55f },  // pamer mendatar, sisi 1
        { 36,  -0.66f, 0.20f, -0.08f,   10,   35,  -50, 1.55f },  // muter pelan, sisi 2
        { 46,  -0.66f, 0.20f, -0.08f,    0,    0,  -70, 1.50f },  // ancang-ancang
        { 54,  -0.62f, 0.38f, -0.12f,    0,    0,  290, 1.45f },  // lempar, muter
        { 62,  -0.62f, 0.42f, -0.12f,    0,    0,  650, 1.40f },  // puncak, muter lagi
        { 69,  -0.40f, 0.14f, -0.06f,    0,    0,  735, 1.20f },  // turun, mau ditangkep
        { 76,   0.00f, 0.00f,  0.00f,    0,    0,  720, 1.00f },  // tangkep, balik normal
    };
    public static final int LENGTH_TICKS = 76;

    /** Hasil: { x, y, z, rotX, rotY, rotZ, skala } pada waktu t. */
    public static float[] sample(float t) {
        int i = 0;
        while (i < FRAMES.length - 2 && t > FRAMES[i + 1][0]) i++;
        float[] a = FRAMES[i], b = FRAMES[i + 1];
        float p = Math.max(0f, Math.min(1f, (t - a[0]) / (b[0] - a[0])));
        p = p * p * (3f - 2f * p);   // easing halus
        float[] out = new float[7];
        for (int k = 0; k < 7; k++) out[k] = a[k + 1] + (b[k + 1] - a[k + 1]) * p;
        return out;
    }
}
