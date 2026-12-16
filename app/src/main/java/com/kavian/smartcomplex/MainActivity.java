
package com.kavian.smartcomplex;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import android.content.Intent;
import android.net.Uri;

public class MainActivity extends Activity {
    private static final String PREFS = "kavian_settings";
    private static final String KEY_URL = "server_url";

    private SharedPreferences prefs;
    private WebView webView;
    private ProgressBar progress;
    private TextView status;
    private LinearLayout root;

    @Override
    public void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        CookieManager.getInstance().setAcceptCookie(true);
        buildShell();

        String url = prefs.getString(KEY_URL, "");
        if (url.isEmpty()) {
            showWelcome();
        } else {
            loadServer(url);
        }
    }

    private void buildShell() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(9, 17, 30));

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(18, 12, 12, 12);
        bar.setBackgroundColor(Color.rgb(13, 28, 48));

        TextView brand = new TextView(this);
        brand.setText("KAVIAN  |  SmartComplex");
        brand.setTextColor(Color.WHITE);
        brand.setTextSize(17);
        brand.setTypeface(null, 1);
        bar.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        Button settings = new Button(this);
        settings.setText("سرور");
        settings.setTextColor(Color.WHITE);
        settings.setOnClickListener(v -> askServerAddress());
        bar.addView(settings);

        root.addView(bar);

        progress = new ProgressBar(
            this, null,
            android.R.attr.progressBarStyleHorizontal
        );
        progress.setMax(100);
        root.addView(progress, new LinearLayout.LayoutParams(-1, 4));

        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        status.setPadding(18, 10, 18, 10);
        status.setVisibility(View.GONE);
        root.addView(status);

        webView = new WebView(this);

        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setLoadsImagesAutomatically(true);
        ws.setJavaScriptCanOpenWindowsAutomatically(false);
        ws.setSupportMultipleWindows(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int p) {
                progress.setProgress(p);
                progress.setVisibility(
                    p >= 100 ? View.GONE : View.VISIBLE
                );
            }
        });

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view,
                WebResourceRequest request
            ) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme() == null
                    ? ""
                    : uri.getScheme();

                if ("https".equalsIgnoreCase(scheme)
                    || "http".equalsIgnoreCase(scheme)) {
                    return false;
                }

                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) {}

                return true;
            }

            @Override
            public void onReceivedError(
                WebView view,
                WebResourceRequest request,
                android.webkit.WebResourceError error
            ) {
                if (request.isForMainFrame()) {
                    showStatus(
                        "اتصال به سرور برقرار نشد. آدرس سرور و دسترسی اینترنت را بررسی کنید."
                    );
                }
            }

            @Override
            public void onReceivedSslError(
                WebView view,
                android.webkit.SslErrorHandler handler,
                android.net.http.SslError error
            ) {
                handler.cancel();
                showStatus(
                    "گواهی HTTPS معتبر نیست؛ اتصال برای امنیت لغو شد."
                );
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                status.setVisibility(View.GONE);
            }
        });

        root.addView(
            webView,
            new LinearLayout.LayoutParams(-1, 0, 1)
        );

        setContentView(root);
    }

    private void showWelcome() {
        showStatus("آدرس سرور KAVIAN را وارد کنید.");
        askServerAddress();
    }

    private void showStatus(String message) {
        status.setText(message);
        status.setVisibility(View.VISIBLE);
    }

    private void askServerAddress() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(prefs.getString(KEY_URL, ""));
        input.setHint("http://2.180.17.155:8503");
        input.setTextColor(Color.BLACK);
        input.setHintTextColor(Color.GRAY);

        new AlertDialog.Builder(this)
            .setTitle("آدرس سرور KAVIAN")
            .setMessage(
                "آدرس کامل سرور را با http:// یا https:// وارد کنید."
            )
            .setView(input)
            .setNegativeButton("انصراف", (d, w) -> {})
            .setPositiveButton("ذخیره و اتصال", (d, w) -> {

                String url = input.getText().toString().trim();

                if (url.endsWith("/")) {
                    url = url.substring(0, url.length() - 1);
                }

                if (!url.matches("^https?://[^\\s]+$")) {
                    Toast.makeText(
                        this,
                        "آدرس باید با http:// یا https:// شروع شود.",
                        Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                prefs.edit().putString(KEY_URL, url).apply();
                loadServer(url);
            })
            .show();
    }

    private void loadServer(String url) {
        showStatus("در حال اتصال به KAVIAN...");
        webView.loadUrl(url);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
        }
        super.onDestroy();
    }
}
