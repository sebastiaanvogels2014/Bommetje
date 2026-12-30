package nl.sebastiaan.bommetje;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.media.ToneGenerator;
import android.media.AudioManager;
import java.util.Random;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private ToneGenerator tones;
    private EditText minInput, maxInput;
    private CheckBox soundCheck;
    private Button startButton, resetButton;
    private TextView status;
    private boolean running = false;
    private int remaining = 0;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!running) return;
            if (remaining <= 0) {
                explode();
                return;
            }
            if (soundCheck.isChecked() && tones != null) {
                tones.startTone(ToneGenerator.TONE_PROP_BEEP, 75);
            }
            remaining--;
            handler.postDelayed(this, 1000);
        }
    };

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        tones = new ToneGenerator(AudioManager.STREAM_MUSIC, 75);
        buildScreen();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(26), dp(36), dp(26), dp(24));
        root.setBackgroundColor(Color.rgb(18, 20, 28));

        TextView title = new TextView(this);
        title.setText("💣  BOMMETJE");
        title.setTextColor(Color.WHITE);
        title.setTextSize(32);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap());

        TextView hint = new TextView(this);
        hint.setText("Geef een minimum en maximum tijd op.\nNiemand ziet wanneer hij afgaat!");
        hint.setTextColor(Color.LTGRAY);
        hint.setTextSize(16);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hp = matchWrap();
        hp.topMargin = dp(18);
        hp.bottomMargin = dp(28);
        root.addView(hint, hp);

        minInput = numberField("Minimum seconden (bijv. 10)");
        maxInput = numberField("Maximum seconden (bijv. 60)");
        minInput.setText("10");
        maxInput.setText("60");
        root.addView(minInput, fieldParams());
        root.addView(maxInput, fieldParams());

        soundCheck = new CheckBox(this);
        soundCheck.setText("Tikgeluid aan");
        soundCheck.setTextColor(Color.WHITE);
        soundCheck.setTextSize(16);
        soundCheck.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        LinearLayout.LayoutParams cp = matchWrap();
        cp.topMargin = dp(10);
        cp.bottomMargin = dp(18);
        root.addView(soundCheck, cp);

        status = new TextView(this);
        status.setText("Klaar voor de start?");
        status.setTextColor(Color.WHITE);
        status.setTextSize(24);
        status.setTypeface(null, Typeface.BOLD);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = matchWrap();
        sp.topMargin = dp(22);
        sp.bottomMargin = dp(26);
        root.addView(status, sp);

        startButton = new Button(this);
        startButton.setText("START BOMMETJE");
        startButton.setTextSize(18);
        startButton.setOnClickListener(v -> startGame());
        root.addView(startButton, buttonParams());

        resetButton = new Button(this);
        resetButton.setText("Opnieuw");
        resetButton.setVisibility(View.GONE);
        resetButton.setOnClickListener(v -> resetGame());
        root.addView(resetButton, buttonParams());

        setContentView(root);
    }

    private EditText numberField(String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setInputType(2);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.GRAY);
        e.setHint(hint);
        e.setTextSize(17);
        e.setPadding(dp(14), dp(10), dp(14), dp(10));
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(130, 140, 160)));
        return e;
    }

    private void startGame() {
        if (running) return;
        try {
            int min = Integer.parseInt(minInput.getText().toString().trim());
            int max = Integer.parseInt(maxInput.getText().toString().trim());
            if (min < 1 || max < min || max > 3600) {
                status.setText("Vul geldige tijden in (1 t/m 3600).");
                return;
            }
            remaining = min + random.nextInt(max - min + 1);
            running = true;
            minInput.setEnabled(false);
            maxInput.setEnabled(false);
            soundCheck.setEnabled(false);
            startButton.setEnabled(false);
            status.setText("💣  De bom is actief...\nGeef hem snel door!");
            handler.postDelayed(tick, 1000);
        } catch (NumberFormatException ex) {
            status.setText("Vul bij allebei een aantal seconden in.");
        }
    }

    private void explode() {
        running = false;
        handler.removeCallbacks(tick);
        status.setText("💥  BOEM!\nJij hebt de bom!");
        status.setTextSize(30);
        status.setTextColor(Color.rgb(255, 90, 60));
        if (tones != null) tones.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 700);
        resetButton.setVisibility(View.VISIBLE);
    }

    private void resetGame() {
        handler.removeCallbacks(tick);
        running = false;
        remaining = 0;
        minInput.setEnabled(true);
        maxInput.setEnabled(true);
        soundCheck.setEnabled(true);
        startButton.setEnabled(true);
        status.setText("Klaar voor de start?");
        status.setTextSize(24);
        status.setTextColor(Color.WHITE);
        resetButton.setVisibility(View.GONE);
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
    private LinearLayout.LayoutParams matchWrap() { return new LinearLayout.LayoutParams(-1, -2); }
    private LinearLayout.LayoutParams fieldParams() {
        LinearLayout.LayoutParams p = matchWrap(); p.bottomMargin = dp(12); return p;
    }
    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(58));
        p.bottomMargin = dp(12); return p;
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(tick);
        if (tones != null) tones.release();
        super.onDestroy();
    }
}
