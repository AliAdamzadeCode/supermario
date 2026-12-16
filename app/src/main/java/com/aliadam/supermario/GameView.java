package com.aliadam.supermario;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class GameView extends View {
    public interface ExitListener { void onExit(); }

    private static class Coin {
        float x, y, radius, rotation;
        Coin(float x, float y, float radius) {
            this.x = x; this.y = y; this.radius = radius;
        }
    }

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private final ArrayList<Coin> coins = new ArrayList<>();
    private final ExitListener exitListener;
    private long lastFrame = 0;
    private long lastSpawn = 0;
    private int score = 0;
    private int stage = 1;
    private float playerX = 0;
    private float playerY = 0;
    private float moveDirection = 0;
    private float worldScale = 1;
    private boolean started = false;
    private final float playerWidth = 58;
    private final float playerHeight = 76;

    public GameView(Context context, ExitListener listener) {
        super(context);
        exitListener = listener;
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() == 0 || getHeight() == 0) return;
        worldScale = getWidth() / 400f;
        canvas.save();
        canvas.scale(worldScale, worldScale);
        float w = 400;
        float h = getHeight() / worldScale;
        drawWorld(canvas, w, h);
        if (!started) {
            playerX = w / 2f;
            playerY = h - 105;
            started = true;
        }
        updateGame(w, h);
        drawCoins(canvas);
        drawMario(canvas);
        drawHud(canvas, w);
        canvas.restore();
        postInvalidateOnAnimation();
    }

    private void drawWorld(Canvas c, float w, float h) {
        p.setShader(new LinearGradient(0, 0, 0, h, 0xFF55C9F5, 0xFFB5F1FF, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);

        // Soft clouds
        p.setColor(0xEFFFFFFF);
        for (int i = 0; i < 4; i++) {
            float x = 35 + i * 112;
            float y = 105 + (i % 2) * 55;
            c.drawCircle(x, y, 22, p);
            c.drawCircle(x + 24, y - 10, 28, p);
            c.drawCircle(x + 50, y, 21, p);
            c.drawRoundRect(x - 3, y, x + 53, y + 18, 9, 9, p);
        }

        // Distant hills
        p.setColor(0xFF68C66A);
        c.drawOval(-65, h - 205, 145, h - 70, p);
        c.drawOval(230, h - 220, 475, h - 65, p);
        p.setColor(0xFF35A853);
        c.drawOval(90, h - 165, 300, h - 58, p);

        // Ground
        p.setColor(0xFF9A5A2A);
        c.drawRect(0, h - 38, w, h, p);
        p.setColor(0xFF54C64D);
        c.drawRect(0, h - 46, w, h - 34, p);
        p.setColor(0xFF713B20);
        for (int x = 8; x < w; x += 42) {
            c.drawRect(x, h - 25, x + 22, h - 20, p);
        }
        // Floating brick decorations
        for (int i = 0; i < 5; i++) {
            float x = 18 + i * 82;
            float y = h * 0.43f + (i % 2) * 42;
            p.setColor(0xFFB85D2A);
            c.drawRoundRect(x, y, x + 42, y + 32, 5, 5, p);
            p.setColor(0xFFFFC078);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(3);
            c.drawRoundRect(x + 1, y + 1, x + 41, y + 31, 4, 4, p);
            p.setStyle(Paint.Style.FILL);
        }
    }

    private void updateGame(float w, float h) {
        long now = SystemClock.uptimeMillis();
        if (lastFrame == 0) lastFrame = now;
        float dt = Math.min((now - lastFrame) / 1000f, 0.04f);
        lastFrame = now;

        playerX += moveDirection * 270f * dt;
        playerX = Math.max(playerWidth / 2f + 5, Math.min(w - playerWidth / 2f - 5, playerX));

        stage = score / 10 + 1;
        float speed = 155f + (stage - 1) * 34f;
        long spawnDelay = Math.max(260, 850 - (stage - 1) * 65);
        if (now - lastSpawn > spawnDelay) {
            float x = 24 + random.nextFloat() * (w - 48);
            coins.add(new Coin(x, -25, 15 + random.nextFloat() * 3));
            lastSpawn = now;
        }

        Iterator<Coin> it = coins.iterator();
        while (it.hasNext()) {
            Coin coin = it.next();
            coin.y += speed * dt;
            coin.rotation += 210 * dt;
            float dx = Math.abs(coin.x - playerX);
            float dy = Math.abs(coin.y - (playerY - 5));
            if (dx < 34 && dy < 43) {
                score++;
                it.remove();
            } else if (coin.y > h + 30) {
                it.remove();
            }
        }
    }

    private void drawCoins(Canvas c) {
        for (Coin coin : coins) {
            c.save();
            c.rotate(coin.rotation, coin.x, coin.y);
            p.setColor(0xFFFFB900);
            c.drawCircle(coin.x, coin.y, coin.radius, p);
            p.setColor(0xFFFFE76A);
            c.drawCircle(coin.x, coin.y, coin.radius * 0.68f, p);
            p.setColor(0xFFB66A00);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(coin.radius * 1.15f);
            p.setTypeface(android.graphics.Typeface.create("sans-serif-black", 1));
            c.drawText("$", coin.x, coin.y + coin.radius * 0.42f, p);
            c.restore();
        }
    }

    private void drawMario(Canvas c) {
        float x = playerX;
        float y = playerY;
        // Shadow
        p.setColor(0x55333333);
        c.drawOval(x - 29, y + 27, x + 29, y + 38, p);
        // Shoes
        p.setColor(0xFF6B351D);
        c.drawRoundRect(x - 27, y + 19, x - 2, y + 34, 6, 6, p);
        c.drawRoundRect(x + 2, y + 19, x + 27, y + 34, 6, 6, p);
        // Blue overalls
        p.setColor(0xFF1766D1);
        c.drawRoundRect(x - 21, y - 12, x + 21, y + 25, 8, 8, p);
        p.setColor(0xFFFFD34E);
        c.drawCircle(x - 11, y - 3, 3, p);
        c.drawCircle(x + 11, y - 3, 3, p);
        // Red shirt and arms
        p.setColor(0xFFE53935);
        c.drawRoundRect(x - 27, y - 25, x + 27, y - 7, 8, 8, p);
        c.drawRoundRect(x - 32, y - 22, x - 22, y - 3, 5, 5, p);
        c.drawRoundRect(x + 22, y - 22, x + 32, y - 3, 5, 5, p);
        // Face
        p.setColor(0xFFFFC58A);
        c.drawOval(x - 19, y - 55, x + 19, y - 19, p);
        // Hair / moustache
        p.setColor(0xFF6A321C);
        c.drawOval(x - 19, y - 57, x + 19, y - 39, p);
        c.drawOval(x - 12, y - 32, x + 12, y - 23, p);
        // Cap
        p.setColor(0xFFD91F26);
        c.drawRoundRect(x - 22, y - 64, x + 22, y - 48, 7, 7, p);
        c.drawRoundRect(x - 27, y - 52, x + 24, y - 46, 4, 4, p);
        // Eyes
        p.setColor(0xFF222222);
        c.drawCircle(x - 7, y - 39, 2.2f, p);
        c.drawCircle(x + 7, y - 39, 2.2f, p);
    }

    private void drawHud(Canvas c, float w) {
        p.setColor(0xCC102A56);
        c.drawRoundRect(12, 14, 230, 66, 18, 18, p);
        p.setColor(0xFFFFFFFF);
        p.setTypeface(android.graphics.Typeface.create("sans-serif-black", 1));
        p.setTextSize(20);
        p.setTextAlign(Paint.Align.LEFT);
        c.drawText("COINS  " + score, 27, 47, p);
        p.setTextSize(13);
        c.drawText("LEVEL  " + stage, 29, 62, p);

        p.setColor(0xFFD93636);
        c.drawRoundRect(w - 103, 14, w - 12, 55, 14, 14, p);
        p.setColor(0xFFFFFFFF);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(14);
        c.drawText("EXIT  ✕", w - 57, 39, p);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX() / worldScale;
        float y = event.getY() / worldScale;
        if (event.getAction() == MotionEvent.ACTION_DOWN ||
                event.getAction() == MotionEvent.ACTION_MOVE) {
            if (event.getAction() == MotionEvent.ACTION_DOWN &&
                    y < 75 && x > getWidth() / worldScale - 115) {
                exitListener.onExit();
                return true;
            }
            moveDirection = x < 200 ? -1 : 1;
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_UP ||
                event.getAction() == MotionEvent.ACTION_CANCEL) {
            moveDirection = 0;
            return true;
        }
        return true;
    }
}
