package dev.aurora.inspect;

/** Keyframe animasi. Edit angka di FRAMES buat ganti gaya inspect. */
public final class InspectAnimation {
    // { tick, geserX, geserY, geserZ, rotX, rotY, rotZ }   (20 tick = 1 detik)
    private static final float[][] FRAMES = {
        {  0,   0.00f, 0.00f,  0.00f,    0,    0,    0 },
        {  8,  -0.30f, 0.14f, -0.10f,    0,  -20,   18 },  // angkat ke tengah
        { 16,  -0.38f, 0.16f, -0.12f,  -10,  -65,   28 },  // pamer sisi bilah
        { 24,  -0.32f, 0.16f, -0.12f,    8,   35,   10 },  // balik ke sisi lain
        { 28,  -0.28f, 0.12f, -0.14f,    0,    0,  -15 },  // ancang-ancang
        { 40,  -0.25f, 0.15f, -0.18f,    0,    0,  375 },  // spin 360
        { 50,   0.00f, 0.00f,  0.00f,    0,    0,  360 },  // balik normal
    };
    public static final int LENGTH_TICKS = 50;

    /** Hasil: { x, y, z, rotX, rotY, rotZ } pada waktu t. */
    public static float[] sample(float t) {
        int i = 0;
        while (i < FRAMES.length - 2 && t > FRAMES[i + 1][0]) i++;
        float[] a = FRAMES[i], b = FRAMES[i + 1];
        float p = Math.max(0f, Math.min(1f, (t - a[0]) / (b[0] - a[0])));
        p = p * p * (3f - 2f * p);   // easing halus
        float[] out = new float[6];
        for (int k = 0; k < 6; k++) out[k] = a[k + 1] + (b[k + 1] - a[k + 1]) * p;
        return out;
    }
}
