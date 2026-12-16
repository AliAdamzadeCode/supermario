package com.aliadam.supermario;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;

public class MainActivity extends Activity {
    private GameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        gameView = new GameView(this, this::confirmExit);
        setContentView(gameView);
    }

    private void confirmExit() {
        new AlertDialog.Builder(this)
                .setTitle("خروج از بازی")
                .setMessage("می‌خواهی از بازی خارج شوی؟")
                .setNegativeButton("ادامه بازی", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("خروج", (dialog, which) -> finish())
                .show();
    }

    @Override
    public void onBackPressed() {
        confirmExit();
    }
}
