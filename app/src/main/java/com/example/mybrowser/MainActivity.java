package com.example.mybrowser;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

public class MainActivity extends Activity {
    private WebView web;
    private EditText address;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        address = new EditText(this);
        address.setSingleLine(true);
        address.setHint("Search or type address");
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        address.setOnEditorActionListener((v, id, event) -> {
            open(address.getText().toString().trim());
            return true;
        });

        LinearLayout bar = new LinearLayout(this);
        bar.setBackgroundColor(Color.rgb(25, 118, 210));
        addButton(bar, "Back", () -> { if (web.canGoBack()) web.goBack(); });
        addButton(bar, "Next", () -> { if (web.canGoForward()) web.goForward(); });
        addButton(bar, "Reload", () -> web.reload());

        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap icon) {
                address.setText(url);
            }
        });

        root.addView(address);
        root.addView(bar);
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        web.loadUrl("https://www.google.com");
    }

    private void addButton(LinearLayout bar, String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(v -> action.run());
        bar.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private void open(String text) {
        if (text.isEmpty()) return;
        if (text.startsWith("http://") || text.startsWith("https://")) {
            web.loadUrl(text);
        } else if (text.contains(".") && !text.contains(" ")) {
            web.loadUrl("https://" + text);
        } else {
            web.loadUrl("https://www.google.com/search?q=" + Uri.encode(text));
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
