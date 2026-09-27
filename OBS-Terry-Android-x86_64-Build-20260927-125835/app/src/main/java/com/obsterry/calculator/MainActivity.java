package com.obsterry.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private static final int FILE_CHOOSER_REQUEST = 1001;

    private ValueCallback<Uri[]> filePathCallback;

    private WebView webView;

    @Override
    protected void onCreate(Bundle state) {

        super.onCreate(state);

        webView = new WebView(this);

        WebSettings settings =
            webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);

        settings.setMixedContentMode(
            WebSettings.MIXED_CONTENT_NEVER_ALLOW
        );

        webView.setWebViewClient(
            new WebViewClient()
        );

        webView.setWebChromeClient(
            new WebChromeClient() {

                @Override
                public boolean onShowFileChooser(
                    WebView webView,
                    ValueCallback<Uri[]> callback,
                    FileChooserParams params
                ) {
                    if(filePathCallback != null){
                        filePathCallback.onReceiveValue(null);
                    }

                    filePathCallback=callback;

                    try{
                        startActivityForResult(
                            params.createIntent(),
                            FILE_CHOOSER_REQUEST
                        );
                        return true;
                    }catch(Exception error){
                        filePathCallback=null;
                        return false;
                    }
                }
            }
        );

        setContentView(webView);

        webView.loadUrl(
            getString(R.string.app_url)
        );
    }

    @Override
    public void onBackPressed() {

        if (
            webView != null &&
            webView.canGoBack()
        ) {
            webView.goBack();
            return;
        }

        super.onBackPressed();
    }


    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {
        if(
            requestCode == FILE_CHOOSER_REQUEST
            && filePathCallback != null
        ){
            Uri[] result=
                WebChromeClient.FileChooserParams
                    .parseResult(
                        resultCode,
                        data
                    );

            filePathCallback.onReceiveValue(result);
            filePathCallback=null;
            return;
        }

        super.onActivityResult(
            requestCode,
            resultCode,
            data
        );
    }
}
