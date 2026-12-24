package com.test.executor;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.rgb(18, 18, 24));

        TextView title = new TextView(this);
        title.setText("Gilla Temporary Ban Remover Tool v1.3");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setPadding(32, 0, 32, 48);

        Button begin = new Button(this);
        begin.setText("Begin Modified Session");

        TextView status = new TextView(this);
        status.setGravity(Gravity.CENTER);
        status.setTextSize(18);
        status.setPadding(32, 48, 32, 0);

        begin.setOnClickListener(v -> {
            begin.setEnabled(false);
            status.setTextColor(Color.LTGRAY);
            status.setText("Please wait...");
            new Thread(() -> {
                boolean root = hasRoot();
                status.postDelayed(() -> {
                    status.setTextColor(Color.RED);
                    status.setText(root
                            ? "ERROR: gilla: ban modifications are blacklisted"
                            : "ERROR: superuser access required");
                    begin.setEnabled(true);
                }, 3000);
            }).start();
        });

        layout.addView(title);
        layout.addView(begin, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        layout.addView(status);
        setContentView(layout);
    }

    // Only asks "who am I" as root. Changes nothing on the device.
    private boolean hasRoot() {
        try {
            Process p = new ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start();
            String line = new java.io.BufferedReader(
                    new java.io.InputStreamReader(p.getInputStream())).readLine();
            p.waitFor();
            return line != null && line.contains("uid=0");
        } catch (Exception e) {
            return false;
        }
    }
}
