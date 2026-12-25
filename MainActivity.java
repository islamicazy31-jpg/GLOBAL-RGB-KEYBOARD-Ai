package com.globalrgb.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 48, 48, 48);
        box.setFitsSystemWindows(true);
        TextView title = new TextView(this);
        title.setText("GLOBAL-RGB-KEYBOARD");
        title.setTextSize(24);
        box.addView(title);
        button(box, "১. কিবোর্ড চালু করুন", () -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        button(box, "২. কিবোর্ড বেছে নিন", () -> ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
        EditText test = new EditText(this);
        test.setHint("এখানে লিখে দেখুন");
        box.addView(test);
        setContentView(box);
    }
    private void button(LinearLayout box, String text, Runnable r) {
        Button x = new Button(this);
        x.setText(text);
        x.setOnClickListener(v -> r.run());
        box.addView(x);
    }
}
