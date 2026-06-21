package com.example.hk6350rremote;

import android.app.Activity;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Map;

/**
 * Minimal IR remote control for the Harman Kardon HK6350R, built from
 * HK-3270RC remote codes (see HkIrCodes.java for important caveats).
 *
 * Requires a device with a built-in IR blaster (ConsumerIrManager.hasIrEmitter() == true).
 */
public class MainActivity extends Activity {

    private ConsumerIrManager irManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        irManager = (ConsumerIrManager) getSystemService(CONSUMER_IR_SERVICE);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        grid.setPadding(24, 24, 24, 24);
        setContentView(grid);

        if (irManager == null || !irManager.hasIrEmitter()) {
            TextView warning = new TextView(this);
            warning.setText("На этом устройстве нет ИК-передатчика (IR blaster). " +
                    "Приложение не сможет отправлять команды.");
            grid.addView(warning);
            return;
        }

        // Show supported carrier frequencies for debugging if needed
        ConsumerIrManager.CarrierFrequencyRange[] ranges = irManager.getCarrierFrequencies();

        Map<String, int[]> codes = HkIrCodes.all();
        for (Map.Entry<String, int[]> entry : codes.entrySet()) {
            Button btn = new Button(this);
            btn.setText(entry.getKey());
            btn.setOnClickListener(v -> sendCode(entry.getKey(), entry.getValue()));
            grid.addView(btn);
        }
    }

    private void sendCode(String name, int[] pattern) {
        try {
            irManager.transmit(HkIrCodes.CARRIER_FREQUENCY, pattern);
            Toast.makeText(this, "Отправлено: " + name, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка передачи: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
