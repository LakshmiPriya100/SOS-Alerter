package org.sosalerter.app;

import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class FakeCallActivity extends AppCompatActivity {
    private ToneGenerator tone;
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fake_call);
        TextView tvTimer = findViewById(R.id.tvFakeCallTimer);
        tone = new ToneGenerator(AudioManager.STREAM_RING, 80);
        timer = new CountDownTimer(15000, 1000) {
            @Override public void onTick(long left) {
                tvTimer.setText("Incoming call • " + ((left / 1000) + 1) + "s");
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, 180);
            }
            @Override public void onFinish() { tvTimer.setText("Incoming call"); }
        }.start();
        findViewById(R.id.btnAcceptFakeCall).setOnClickListener(v -> finish());
        findViewById(R.id.btnDeclineFakeCall).setOnClickListener(v -> finish());
    }

    @Override protected void onDestroy() {
        if (timer != null) timer.cancel();
        if (tone != null) tone.release();
        super.onDestroy();
    }
}
