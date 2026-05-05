package com.shahjahansadik.earthquake.activity;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.shahjahansadik.earthquake.R;

public class Detail_Activity extends AppCompatActivity {

    WebView web_view;

    public static String URL;

    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        web_view = findViewById(R.id.web_view);
        progressBar = findViewById(R.id.progressBar);


        // WebView সেটআপ
        WebSettings webSettings = web_view.getSettings();
        webSettings.setJavaScriptEnabled(true); // যদি জাভাস্ক্রিপ্ট দরকার হয়

        web_view.setWebViewClient(new WebViewClient()); // একই Activity তে লোড হবে

        // URL নেওয়া intent থেকে

        // Loading দেখানোর জন্য WebChromeClient ব্যবহার
        web_view.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
        });

        web_view.loadUrl(URL);
    }

    @Override
    public void onBackPressed() {
        if (web_view.canGoBack()) {
            web_view.goBack();
        } else {
            super.onBackPressed();
        }
    }
}