package com.test.executor;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.FrameLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.view.View;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setPadding(32, 32, 32, 32);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(12, 10, 32), Color.rgb(48, 18, 80), Color.rgb(8, 40, 64)}));

        LinearLayout main = panel();
        main.setGravity(Gravity.CENTER);
        main.addView(text("Gilla Temporary Ban Remover Tool v1.4", 26, Color.WHITE));
        Button inject = new Button(this);
        inject.setText("Inject Unban Payload");
        inject.setTextColor(Color.WHITE);
        inject.setBackground(box(Color.rgb(124, 58, 237)));
        inject.setPadding(48, 24, 48, 24);
        main.addView(inject, new LinearLayout.LayoutParams(-2, -2));
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        main.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        TextView status = text("Ready", 18, Color.LTGRAY);
        main.addView(status);

        LinearLayout settings = panel();
        settings.addView(text("Settings", 22, Color.WHITE));
        choices(settings, "Injection protocol", "G-ject1", "kai's injector");
        RadioGroup theme = choices(settings, "Theme", "Purple", "Green", "Red");
        choices(settings, "Server settings", "Use Gilla's servers", "Local-hosted server");
        theme.setOnCheckedChangeListener((g, id) -> {
            int i = g.indexOfChild(g.findViewById(id));
            int[][] themes = {
                    {Color.rgb(12, 10, 32), Color.rgb(48, 18, 80), Color.rgb(8, 40, 64)},
                    {Color.rgb(5, 20, 12), Color.rgb(10, 70, 40), Color.rgb(6, 35, 40)},
                    {Color.rgb(28, 6, 10), Color.rgb(90, 16, 28), Color.rgb(40, 10, 40)}};
            root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, themes[i]));
            inject.setBackground(box(new int[]{Color.rgb(124, 58, 237),
                    Color.rgb(22, 163, 74), Color.rgb(220, 38, 38)}[i]));
        });

        inject.setOnClickListener(v -> {
            inject.setEnabled(false);
            status.setTextColor(Color.LTGRAY);
            status.setText("Please wait...");
            bar.setIndeterminate(true);
            new Thread(() -> {
                boolean granted = hasRoot();
                status.postDelayed(() -> {
                    bar.setIndeterminate(false);
                    status.setTextColor(Color.rgb(255, 90, 90));
                    status.setText(granted
                            ? "ERROR: gilla: ban modifications are blacklisted. code: UP-(illegal action requested)"
                            : "ERROR: superuser access required");
                    inject.setEnabled(true);
                }, 3000);
            }).start();
        });

        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(0, -1, 2);
        left.setMarginEnd(24);
        root.addView(main, left);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(settings);
        root.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1));
        FrameLayout screen = new FrameLayout(this);
        screen.addView(root, new FrameLayout.LayoutParams(-1, -1));
        TextView mock = text("v1.4 \u2022 latest build", 14, Color.WHITE);
        mock.setPadding(12, 4, 12, 4);
        mock.setBackgroundColor(Color.argb(200, 0, 0, 0));
        screen.addView(mock, new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END));
        setContentView(screen);
    }

    private RadioGroup choices(LinearLayout parent, String heading, String... options) {
        parent.addView(text(heading, 17, Color.LTGRAY));
        RadioGroup group = new RadioGroup(this);
        for (String option : options) {
            RadioButton b = new RadioButton(this);
            b.setId(View.generateViewId());
            b.setText(option);
            b.setTextColor(Color.WHITE);
            group.addView(b);
        }
        group.check(group.getChildAt(0).getId());
        parent.addView(group);
        return group;
    }

    private GradientDrawable box(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(24);
        return d;
    }

    private LinearLayout panel() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(32, 32, 32, 32);
        l.setBackground(box(Color.argb(120, 0, 0, 0)));
        return l;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, 16, 0, 16);
        return t;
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
