package com.example.englishapp;

import android.os.Bundle;
import android.util.Log;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ActivityWeb extends AppCompatActivity {
    private WebView webView;
    private String english_word, web;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_web);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initViews();

        getIntentData();

        setWebView();
    }
    private void initViews(){
        webView = findViewById(R.id.webView);
    }

    private void getIntentData(){
        english_word = getIntent().getStringExtra("english_word");
        web = getIntent().getStringExtra("web");
    }

    private void setWebView(){
        webView.getSettings().setJavaScriptEnabled(true); // 啟用 JS
        //alb
        webView.getSettings().setDomStorageEnabled(true); // ✅ YouGlish 需要


        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        webView.setWebChromeClient(new WebChromeClient());


        Log.d("web", web);
        if(web.equals("cambridge")) {
            String web_link = "https://dictionary.cambridge.org/zht/%E8%A9%9E%E5%85%B8/%E8%8" +
                    "B%B1%E8%AA%9E-%E6%BC%A2%E8%AA%9E-%E7%B9%81%E9%AB%94/" + english_word;
            webView.loadUrl(web_link);
            Log.d("link", web_link);
        }else if(web.equals("youglish")){
            String web_link = "https://youglish.com/" + english_word;
            webView.loadUrl(web_link);
            Log.d("link", web_link);
        }else{
            Log.d("link", "error");
        }
    }
}