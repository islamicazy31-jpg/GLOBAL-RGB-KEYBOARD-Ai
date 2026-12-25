package com.globalrgb.keyboard;

import android.graphics.Color;
import android.graphics.drawable.*;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.view.*;
import android.view.inputmethod.InputConnection;
import android.widget.*;

public class KeyboardService extends InputMethodService {
    private static final String[][] EN = {{"q w e r t y u i o p", "a s d f g h j k l", "z x c v b n m"},
            {"Q W E R T Y U I O P", "A S D F G H J K L", "Z X C V B N M"}};
    private static final String[][] BN = {{"ৌ ৈ া ী ূ ব হ গ দ জ ড", "ো ে ্ ি ু প র ক ত চ ট", "ং ম ন ল স য় য ."},
            {"ঔ ঐ আ ঈ ঊ ভ ঙ ঘ ধ ঝ ঢ", "ও এ অ ই উ ফ ড় খ থ ছ ঠ", "ঁ ণ ঞ ঋ শ ষ ৎ ঃ ৃ ঢ় ।"}};
    private static final String[][] NUM = {{"1 2 3 4 5 6 7 8 9 0", "@ # ৳ $ % & * ( )", "- + = / : ; ! ?"},
            {"০ ১ ২ ৩ ৪ ৫ ৬ ৭ ৮ ৯", "[ ] { } < > ^ ~ |", "_ \" ' € £ ₹ × ÷"}};
    private static final String[] EMOJI = {"😀 😂 🤣 😊 😍 🥰 😘 😎", "🤔 😴 😢 😭 😡 🥳 🙄 😱", "👍 👎 👏 🙏 💪 ❤️ 💔 🔥", "🌹 🎉 🎂 ☕ 🏏 ⚽ 🌙 ⭐"};
    // start hue, hue step, saturation, brightness
    private static final float[][] THEMES = {{0, 33, .75f, .85f}, {170, 47, 1, .55f}, {330, 9, .8f, .9f}, {180, 9, .8f, .7f}};

    private LinearLayout root;
    private int mode = 0, theme = 0, count = 0;
    private boolean shift = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override public View onCreateInputView() {
        theme = getSharedPreferences("k", MODE_PRIVATE).getInt("theme", 0);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(27, 16, 64));
        root.setOnApplyWindowInsetsListener((v, i) -> {
            v.setPadding(4, 8, 4, i.getSystemWindowInsetBottom() + 8);
            return i;
        });
        draw();
        return root;
    }

    private void draw() {
        root.removeAllViews();
        count = 0;
        String[] rows = mode == 3 ? EMOJI : (mode == 0 ? EN : mode == 1 ? BN : NUM)[shift ? 1 : 0];
        for (int n = 0; n < rows.length; n++) {
            LinearLayout row = row();
            if (mode != 3 && n == 2) key(row, "⇧", 1.6f, () -> { shift = !shift; draw(); });
            for (String c : rows[n].split(" ")) key(row, c, 1, () -> type(c));
            if (mode != 3 && n == 2) repeat(key(row, "⌫", 1.6f, null));
        }
        LinearLayout row = row();
        key(row, "🎨", 1.2f, () -> {
            theme = (theme + 1) % THEMES.length;
            getSharedPreferences("k", MODE_PRIVATE).edit().putInt("theme", theme).apply();
            draw();
        });
        key(row, mode == 0 ? "বাং" : "ENG", 1.4f, () -> go(mode == 0 ? 1 : 0));
        key(row, "123", 1.2f, () -> go(2));
        key(row, "😊", 1.2f, () -> go(3));
        key(row, mode == 1 ? "বাংলা" : "space", 3, () -> type(" "));
        if (mode == 3) repeat(key(row, "⌫", 1.2f, null));
        key(row, "↵", 1.4f, () -> { if (!sendDefaultEditorAction(true)) type("\n"); });
    }

    private void go(int m) { mode = m; shift = false; draw(); }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        root.addView(r, new LinearLayout.LayoutParams(-1, dp(54)));
        return r;
    }

    private TextView key(LinearLayout row, String label, float weight, Runnable action) {
        float[] t = THEMES[theme];
        float hue = (t[0] + count++ * t[1]) % 360;
        TextView k = new TextView(this);
        k.setText(label);
        k.setTextSize(20);
        k.setTextColor(Color.WHITE);
        k.setShadowLayer(4, 0, 2, Color.BLACK);
        k.setGravity(Gravity.CENTER);
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_pressed}, face(hue, t[2] * .5f, 1));
        bg.addState(new int[]{}, face(hue, t[2], t[3]));
        k.setBackground(bg);
        k.setClickable(true);
        if (action != null) k.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            action.run();
        });
        row.addView(k, new LinearLayout.LayoutParams(0, -1, weight));
        return k;
    }

    // darker layer below the face gives the 3D look
    private Drawable face(float hue, float s, float v) {
        GradientDrawable edge = new GradientDrawable();
        edge.setColor(Color.HSVToColor(new float[]{hue, s, v * .45f}));
        edge.setCornerRadius(dp(8));
        GradientDrawable top = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{
                Color.HSVToColor(new float[]{hue, s * .65f, Math.min(1, v * 1.15f)}),
                Color.HSVToColor(new float[]{hue, s, v})});
        top.setCornerRadius(dp(8));
        LayerDrawable d = new LayerDrawable(new Drawable[]{edge, top});
        d.setLayerInset(0, dp(2), dp(4), dp(2), dp(2));
        d.setLayerInset(1, dp(2), dp(3), dp(2), dp(6));
        return d;
    }

    private void repeat(View k) {
        Runnable r = new Runnable() {
            @Override public void run() { delete(); handler.postDelayed(this, 60); }
        };
        k.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                v.setPressed(true);
                delete();
                handler.postDelayed(r, 400);
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                v.setPressed(false);
                handler.removeCallbacks(r);
            }
            return true;
        });
    }

    private void type(String s) {
        InputConnection c = getCurrentInputConnection();
        if (c != null) c.commitText(s, 1);
    }

    private void delete() {
        InputConnection c = getCurrentInputConnection();
        if (c == null) return;
        CharSequence sel = c.getSelectedText(0);
        if (sel != null && sel.length() > 0) c.commitText("", 1);
        else c.deleteSurroundingTextInCodePoints(1, 0);
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
