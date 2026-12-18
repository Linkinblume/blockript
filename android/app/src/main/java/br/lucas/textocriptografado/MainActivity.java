package br.lucas.textocriptografado;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final int REQ_OPEN = 10;
    private static final int REQ_SAVE = 11;
    private static final int REQ_UNLOCK = 12;
    private WebView web;
    private String pendingSaveContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Bloqueia captura de tela e miniatura no multitarefa.
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(false);
        s.setAllowFileAccess(true); // apenas o asset interno do app
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSafeBrowsingEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // Nenhuma navegacao externa: o app e 100% offline.
                return !request.getUrl().toString().startsWith("file:///android_asset/");
            }
        });
        web.addJavascriptInterface(new Bridge(), "AndroidApp");
        setContentView(web);
        // Pede a senha/PIN/padrao/digital do proprio celular para entrar.
        KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        if (km != null && km.isKeyguardSecure()) {
            Intent i = km.createConfirmDeviceCredentialIntent(
                    "Blockript", "Confirme a senha do celular para abrir seu caderno");
            if (i != null) {
                startActivityForResult(i, REQ_UNLOCK);
            } else {
                web.loadUrl("file:///android_asset/index.html");
            }
        } else {
            Toast.makeText(this, "Dica: ative uma senha de tela no celular para proteger o Blockript.",
                    Toast.LENGTH_LONG).show();
            web.loadUrl("file:///android_asset/index.html");
        }
    }

    public class Bridge {
        @JavascriptInterface
        public String loadVault() {
            try {
                File f = new File(getFilesDir(), "cofre.txt");
                if (!f.exists()) return "";
                byte[] data = new byte[(int) f.length()];
                try (FileInputStream in = new FileInputStream(f)) {
                    int off = 0, n;
                    while (off < data.length && (n = in.read(data, off, data.length - off)) > 0) off += n;
                }
                return new String(data, StandardCharsets.UTF_8);
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public void saveVault(String content) {
            try (FileOutputStream out = new FileOutputStream(new File(getFilesDir(), "cofre.txt"))) {
                out.write(content.getBytes(StandardCharsets.UTF_8));
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public void openFile() {
            runOnUiThread(new Runnable() { public void run() {
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("text/plain");
                startActivityForResult(i, REQ_OPEN);
            } });
        }

        @JavascriptInterface
        public void saveFile(String name, String content) {
            pendingSaveContent = content;
            runOnUiThread(new Runnable() { public void run() {
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TITLE, name);
                startActivityForResult(i, REQ_SAVE);
            } });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_UNLOCK) {
            if (resultCode == RESULT_OK) {
                web.loadUrl("file:///android_asset/index.html");
            } else {
                Toast.makeText(this, "Senha do celular nao confirmada.", Toast.LENGTH_SHORT).show();
                finish();
            }
            return;
        }
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            pendingSaveContent = null;
            return;
        }
        Uri uri = data.getData();
        try {
            if (requestCode == REQ_OPEN) {
                String name = queryName(uri);
                StringBuilder sb = new StringBuilder();
                try (InputStream in = getContentResolver().openInputStream(uri);
                     BufferedReader r = new BufferedReader(
                             new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    char[] buf = new char[8192];
                    int n;
                    while ((n = r.read(buf)) > 0) {
                        sb.append(buf, 0, n);
                        if (sb.length() > 5 * 1024 * 1024) {
                            Toast.makeText(this, "Arquivo muito grande (limite 5 MB).",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                    }
                }
                String js = "window.__openFile(" + JSONObject.quote(name) + ","
                        + JSONObject.quote(sb.toString()) + ")";
                web.evaluateJavascript(js, null);
            } else if (requestCode == REQ_SAVE && pendingSaveContent != null) {
                try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                    out.write(pendingSaveContent.getBytes(StandardCharsets.UTF_8));
                }
                pendingSaveContent = null;
                Toast.makeText(this, "Arquivo salvo trancado. 🔐", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String queryName(Uri uri) {
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) return c.getString(idx);
            }
        } catch (Exception ignored) {
        }
        return "minhas-anotacoes.txt";
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.clearCache(true);
            web.clearHistory();
            web.destroy();
        }
        super.onDestroy();
    }
}
