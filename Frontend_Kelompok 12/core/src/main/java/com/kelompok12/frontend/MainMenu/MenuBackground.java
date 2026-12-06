package com.kelompok12.frontend.MainMenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

public class MenuBackground {
    private static final float W = 1280f, H = 720f; // ukuran asli gambar

    private final Texture sky, starsA, starsB, clouds, beam, city, glow,
        backA, backB, frontA, frontB, vignette;
    private final TextureRegion beamRegion;
    private float t = 0f;

    // posisi pangkal sinar & lampu (koordinat gambar, y dari ATAS)
    private final float[][] beamApex = {{624, 390}, {1096, 390}};
    private final float[][] bulbs = {{178, 341}, {490, 399}, {1122, 341}};
    private final float[] bulbSize = {190, 100, 190};

    private static Texture load(String n) {
        Texture tx = new Texture(Gdx.files.internal("menu/" + n));
        tx.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return tx;
    }

    public MenuBackground() {
        sky = load("sky.png"); starsA = load("stars_a.png"); starsB = load("stars_b.png");
        clouds = load("clouds.png");
        clouds.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.ClampToEdge);
        beam = load("beam.png"); city = load("city.png"); glow = load("glow.png");
        backA = load("crowd_back_a.png"); backB = load("crowd_back_b.png");
        frontA = load("crowd_front_a.png"); frontB = load("crowd_front_b.png");
        vignette = load("vignette.png");
        beamRegion = new TextureRegion(beam);
    }

    public void update(float delta) { t += delta; }

    // batch.begin() dipanggil dari luar. sw/sh = ukuran layar saat ini.
    public void render(SpriteBatch batch, float sw, float sh) {
        // "cover": isi seluruh layar tanpa gepeng, bagian lebih dipotong
        float s = Math.max(sw / W, sh / H);
        float ox = (sw - W * s) / 2f, oy = (sh - H * s) / 2f;

        batch.setColor(1, 1, 1, 1);
        batch.draw(sky, ox, oy, W * s, H * s);

        float pa = 0.55f + 0.45f * MathUtils.sin(MathUtils.PI2 * t / 4f);
        batch.setColor(1, 1, 1, pa);        batch.draw(starsA, ox, oy, W * s, H * s);
        batch.setColor(1, 1, 1, 1.1f - pa); batch.draw(starsB, ox, oy, W * s, H * s);

        drawClouds(batch, s, ox, oy, 40, 9f, 0f, 0.75f);
        drawClouds(batch, s, ox, oy, 170, 17f, 300f, 0.55f);

        // lampu sorot: putar di sekitar pangkalnya
        float[] ang = {12 + 22 * MathUtils.sin(MathUtils.PI2 * t / 9f),
            -12 - 22 * MathUtils.sin(MathUtils.PI2 * t / 11f + 1f)};
        batch.setColor(1, 1, 1, 0.9f);
        for (int i = 0; i < 2; i++) {
            float ax = ox + beamApex[i][0] * s;
            float ay = oy + (H - beamApex[i][1]) * s;
            float bw = beam.getWidth() * s, bh = beam.getHeight() * s;
            // pangkal sinar ada di tengah-bawah gambar beam.png
            batch.draw(beamRegion, ax - bw / 2, ay, bw / 2, 0, bw, bh, 1, 1, -ang[i]);
        }

        batch.setColor(1, 1, 1, 1);
        batch.draw(city, ox, oy, W * s, H * s);

        // glow lampu jalan berkedip
        for (int i = 0; i < bulbs.length; i++) {
            float k = 0.8f + 0.12f * MathUtils.sin(MathUtils.PI2 * t / 3f + i)
                + 0.08f * MathUtils.sin(MathUtils.PI2 * t * 7.3f + i * 2f);
            float sz = bulbSize[i] * s;
            batch.setColor(1, 1, 1, MathUtils.clamp(k, 0, 1));
            batch.draw(glow, ox + bulbs[i][0] * s - sz / 2, oy + (H - bulbs[i][1]) * s - sz / 2, sz, sz);
        }

        // massa rakyat: dua lapis, tiap lapis dua kelompok beda fase
        batch.setColor(1, 1, 1, 1);
        batch.draw(backA, ox, oy - bob(5, 1.6f, 0f) * s, W * s, H * s);
        batch.draw(backB, ox, oy - bob(5, 1.6f, 2.2f) * s, W * s, H * s);
        batch.draw(frontA, ox, oy - bob(6, 2.2f, 1.2f) * s, W * s, H * s);
        batch.draw(frontB, ox, oy - bob(6, 2.2f, 3.4f) * s, W * s, H * s);

        batch.draw(vignette, ox, oy, W * s, H * s);
        batch.setColor(1, 1, 1, 1);
    }

    private float bob(float amp, float period, float phase) {
        return amp * (0.5f + 0.5f * MathUtils.sin(MathUtils.PI2 * t / period + phase));
    }

    private void drawClouds(SpriteBatch batch, float s, float ox, float oy,
                            float topY, float speed, float phase, float alpha) {
        float u = ((speed * t + phase) % 1024f) / 1024f;
        batch.setColor(1, 1, 1, alpha);
        float w = W * s, h = 256 * s;
        // wrap Repeat: geser UV, 1280px = 1.25x lebar tekstur
        batch.draw(clouds, ox, oy + (H - topY - 256) * s, w, h, u, 1f, u + 1.25f, 0f);
    }

    public void dispose() {
        for (Texture x : new Texture[]{sky, starsA, starsB, clouds, beam, city, glow,
            backA, backB, frontA, frontB, vignette}) x.dispose();
    }
}
