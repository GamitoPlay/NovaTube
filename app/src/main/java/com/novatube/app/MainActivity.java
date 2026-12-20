package com.novatube.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {

    // A pagina (assets/index.html) e carregada com esta origem real em https.
    // O player do YouTube so toca quando a pagina tem uma origem https valida
    // (abrir como file:// da erro 150/153). Se voce hospedar em outro endereco,
    // troque aqui.
    private static final String BASE_URL = "https://gamitoplay.github.io/NovaTube/";

    private WebView web;
    private FrameLayout root;
    private static final int REQ_FILE = 41;
    private ValueCallback<Uri[]> fileCb;   // Android 5+
    private ValueCallback<Uri> fileCbOld;  // Android 4.4
    private View customView;
    private WebChromeClient.CustomViewCallback customCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        root = new FrameLayout(this);
        root.setBackgroundColor(0xFF262624);
        web = new WebView(this);
        web.setBackgroundColor(0xFF262624);
        root.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        if (Build.VERSION.SDK_INT >= 17) {
            s.setMediaPlaybackRequiresUserGesture(false);
        }

        web.setWebViewClient(new WebViewClient() {
            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                return handleUrl(url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                if (!request.isForMainFrame()) {
                    return false; // iframes (player do YouTube) ficam dentro do app
                }
                return handleUrl(request.getUrl().toString());
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback cb) {
                if (customView != null) {
                    cb.onCustomViewHidden();
                    return;
                }
                customView = view;
                customCallback = cb;
                root.addView(view, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                web.setVisibility(View.GONE);
                immersive(true);
            }

            @Override
            public void onHideCustomView() {
                hideCustom();
            }

            // Botao "Adicionar videos" da aba Meus videos (Android 5+)
            @Override
            public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (fileCb != null) {
                    fileCb.onReceiveValue(null);
                }
                fileCb = cb;
                try {
                    startActivityForResult(params.createIntent(), REQ_FILE);
                } catch (Exception e) {
                    fileCb = null;
                    return false;
                }
                return true;
            }

            // Mesmo botao no Android 4.4 (metodo oculto do WebView, sem @Override)
            public void openFileChooser(ValueCallback<Uri> cb, String acceptType, String capture) {
                if (fileCbOld != null) {
                    fileCbOld.onReceiveValue(null);
                }
                fileCbOld = cb;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("video/*");
                try {
                    startActivityForResult(Intent.createChooser(i, "Escolher video"), REQ_FILE);
                } catch (Exception e) {
                    fileCbOld = null;
                }
            }
        });

        web.loadDataWithBaseURL(BASE_URL, readAsset("index.html"), "text/html", "UTF-8", null);
    }

    /** true = o app tratou (abriu fora); false = continua dentro do WebView. */
    private boolean handleUrl(String url) {
        if (url.startsWith(BASE_URL) || url.startsWith("about:") || url.startsWith("data:")
                || url.contains("youtube.com/embed/") || url.contains("youtube-nocookie.com/embed/")
                || url.contains("youtube.com/iframe_api") || url.contains("ytimg.com")) {
            return false;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            // sem app para abrir o link
        }
        return true;
    }

    private void hideCustom() {
        if (customView == null) {
            return;
        }
        root.removeView(customView);
        customView = null;
        web.setVisibility(View.VISIBLE);
        immersive(false);
        if (customCallback != null) {
            customCallback.onCustomViewHidden();
            customCallback = null;
        }
    }

    private void immersive(boolean on) {
        if (Build.VERSION.SDK_INT >= 19) {
            int flags = 0;
            if (on) {
                flags = View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            }
            getWindow().getDecorView().setSystemUiVisibility(flags);
        }
    }

    private String readAsset(String name) {
        try {
            InputStream in = getAssets().open(name);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            in.close();
            return out.toString("UTF-8");
        } catch (Exception e) {
            return "<html><body style='background:#262624;color:#fff'>Erro ao abrir o app.</body></html>";
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_FILE) {
            if (fileCb != null) {
                Uri[] r = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
                fileCb.onReceiveValue(r);
                fileCb = null;
            }
            if (fileCbOld != null) {
                Uri u = (resultCode == RESULT_OK && data != null) ? data.getData() : null;
                fileCbOld.onReceiveValue(u);
                fileCbOld = null;
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onBackPressed() {
        if (customView != null) {
            hideCustom();
            return;
        }
        String js = "(function(){return (window.ntBack&&window.ntBack())?'y':'n'})()";
        if (Build.VERSION.SDK_INT < 19) {
            finish();
            return;
        }
        web.evaluateJavascript(js, new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String v) {
                if (v == null || !v.contains("y")) {
                    finish();
                }
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
        }
        super.onDestroy();
    }
}
