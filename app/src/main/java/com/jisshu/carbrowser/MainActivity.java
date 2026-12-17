package com.jisshu.carbrowser;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView web;
    private EditText address;
    private SharedPreferences prefs;
    private static final String HOME = "https://www.google.com";
    private static final String LAST_URL = "last_url";
    private static final String CUSTOM_URL = "custom_url";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("browser", MODE_PRIVATE);
        buildScreen();
        configureWebView();

        if (state != null && web.restoreState(state) != null) {
            // WebView history and page restored.
        } else {
            String last = prefs.getString(LAST_URL, HOME);
            web.loadUrl(last);
        }
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(16, 20, 28));

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(8, 8, 8, 8);
        bar.setBackgroundColor(Color.rgb(27, 34, 46));

        address = new EditText(this);
        address.setSingleLine(true);
        address.setTextColor(Color.WHITE);
        address.setHintTextColor(Color.LTGRAY);
        address.setHint("Website address");
        address.setTextSize(14);
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        bar.addView(address, new LinearLayout.LayoutParams(0, 48, 1));

        Button go = button("GO");
        go.setOnClickListener(v -> openAddress());
        bar.addView(go);

        root.addView(bar);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        actions.setPadding(4, 4, 4, 4);
        actions.setBackgroundColor(Color.rgb(20, 26, 36));

        addAction(actions, "Back", v -> goBack());
        addAction(actions, "Home", v -> loadHome());
        addAction(actions, "YouTube", v -> web.loadUrl("https://m.youtube.com"));
        addAction(actions, "My Site", v -> openSavedSite());
        addAction(actions, "Reload", v -> web.reload());
        root.addView(actions);

        web = new WebView(this);
        root.addView(web, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(11);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(47, 62, 82)));
        return b;
    }

    private void addAction(LinearLayout row, String label, View.OnClickListener click) {
        Button b = button(label);
        b.setOnClickListener(click);
        row.addView(b, new LinearLayout.LayoutParams(0, 48, 1));
    }

    private void configureWebView() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setMediaPlaybackRequiresUserGesture(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                address.setText(url);
                prefs.edit().putString(LAST_URL, url).apply();
            }
        });
        web.setWebChromeClient(new WebChromeClient());
    }

    private void openAddress() {
        String raw = address.getText().toString().trim();
        if (raw.isEmpty()) return;
        String url = raw.matches("(?i)^https?://.*") ? raw : "https://" + raw;
        web.loadUrl(url);
    }

    private void loadHome() { web.loadUrl(HOME); }

    private void openSavedSite() {
        String saved = prefs.getString(CUSTOM_URL, "");
        if (saved.isEmpty()) {
            EditText input = new EditText(this);
            input.setSingleLine(true);
            input.setHint("https://your-website.com");
            new android.app.AlertDialog.Builder(this)
                .setTitle("Set your website")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    String value = input.getText().toString().trim();
                    if (!value.isEmpty()) {
                        if (!value.matches("(?i)^https?://.*")) value = "https://" + value;
                        prefs.edit().putString(CUSTOM_URL, value).apply();
                        web.loadUrl(value);
                    }
                }).show();
        } else {
            web.loadUrl(saved);
        }
    }

    private void goBack() {
        if (web != null && web.canGoBack()) web.goBack();
        else Toast.makeText(this, "Pichhla page nahi hai", Toast.LENGTH_SHORT).show();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null) web.saveState(out);
    }

    @Override protected void onPause() {
        if (web != null) {
            prefs.edit().putString(LAST_URL, web.getUrl() == null ? HOME : web.getUrl()).apply();
            web.onPause();
        }
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }

    @Override public void onBackPressed() { goBack(); }

    @Override protected void onDestroy() {
        if (web != null) {
            web.stopLoading();
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
