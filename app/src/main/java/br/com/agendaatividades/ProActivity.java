package br.com.agendaatividades;

import android.app.Activity;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Offline web organizer, isolated from the legacy SQLite agenda. */
public final class ProActivity extends Activity {
    private WebView web;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        web = new WebView(this);
        web.setWebViewClient(new WebViewClient());
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setBlockNetworkLoads(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setJavaScriptEnabled(true);
        setContentView(web);
        try (BufferedReader input = new BufferedReader(new InputStreamReader(
                getAssets().open("index.html"), StandardCharsets.UTF_8))) {
            StringBuilder html = new StringBuilder();
            String line;
            while ((line = input.readLine()) != null) html.append(line).append('\n');
            web.loadDataWithBaseURL("https://appassets.androidplatform.net/",
                    html.toString(), "text/html", "UTF-8", null);
        } catch (IOException e) {
            throw new IllegalStateException("Organizador indisponível", e);
        }
    }

    @Override public void onBackPressed() {
        web.evaluateJavascript("typeof goBack==='function' && goBack()", handled -> {
            if (!"true".equals(handled)) finish();
        });
    }

    @Override protected void onPause() {
        web.evaluateJavascript("if(typeof finish==='function')finish()", null);
        super.onPause();
    }

    @Override protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
