package com.example.hk6350rremote;

import android.app.Activity;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Map;

/**
 * Minimal IR remote control for the Harman Kardon HK6350R, built from
 * HK-3270RC remote codes (see HkIrCodes.java for important caveats).
 *
 * Requires a device with a built-in IR blaster (ConsumerIrManager.hasIrEmitter() == true).
 *
 * This version avoids GridLayout and wraps all IR-related calls in try/catch,
 * so the app shows an error message on screen instead of crashing/closing.
 */
public class MainActivity extends Activity {

    private ConsumerIrManager irManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            buildUi();
        } catch (Throwable t) {
            TextView errorView = new TextView(this);
            errorView.setPadding(32, 32, 32, 32);
            errorView.setText("Ошибка запуска приложения:\n\n" + t);
            setContentView(errorView);
        }
    }

    private void buildUi() {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 24, 24, 24);
        layout.setLayoutParams(new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scrollView.addView(layout);
        setContentView(scrollView);

        Object service = null;
        try {
            service = getSystemService(CONSUMER_IR_SERVICE);
        } catch (Throwable ignored) {
        }

        if (!(service instanceof ConsumerIrManager)) {
            addInfoText(layout, "Системная служба ИК (ConsumerIrManager) недоступна на этом устройстве.");
            return;
        }

        irManager = (ConsumerIrManager) service;

        boolean hasEmitter;
        try {
            hasEmitter = irManager.hasIrEmitter();
        } catch (Throwable t) {
            addInfoText(layout, "Не удалось проверить наличие ИК-передатчика: " + t);
            return;
        }

        if (!hasEmitter) {
            addInfoText(layout, "На этом устройстве нет встроенного ИК-передатчика (IR blaster). " +
                    "Приложение не может отправлять команды.");
            return;
        }

        Map<String, int[]> codes;
        try {
            codes = HkIrCodes.all();
        } catch (Throwable t) {
            addInfoText(layout, "Ошибка загрузки списка команд: " + t);
            return;
        }

        for (Map.Entry<String, int[]> entry : codes.entrySet()) {
            Button btn = new Button(this);
            btn.setText(entry.getKey());
            btn.setOnClickListener(v -> sendCode(entry.getKey(), entry.getValue()));
            layout.addView(btn);
        }
    }

    private void addInfoText(LinearLayout layout, String message) {
        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setPadding(8, 8, 8, 8);
        layout.addView(tv);
    }

    private void sendCode(String name, int[] pattern) {
        try {
            irManager.transmit(HkIrCodes.CARRIER_FREQUENCY, pattern);
            Toast.makeText(this, "Отправлено: " + name, Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            Toast.makeText(this, "Ошибка передачи: " + t, Toast.LENGTH_LONG).show();
        }
    }
}
