package app.aquamonitor.lecturas;

import android.app.Activity;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class MainActivity extends Activity {
    private static final String HOST = "aqua-monitor-gamma.vercel.app";
    private static final String READINGS_PATH = "/_aquamonitor_android";
    private static final String SIGN_OUT_PATH = "/_aquamonitor_android/salir";
    private static final String ORIGIN = "https://" + HOST;
    private WebView web;
    private boolean redirecting;

    @Override
    protected void onCreate(Bundle savedState) {
        super.onCreate(savedState);
        getWindow().setStatusBarColor(Color.rgb(16, 44, 59));
        getWindow().setNavigationBarColor(Color.rgb(16, 44, 59));
        web = new WebView(this);
        setContentView(web);

        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(web, false);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (!isProject(uri)) return true;
                if (!request.isForMainFrame()) return false;
                if (SIGN_OUT_PATH.equals(uri.getPath())) {
                    cookies.removeAllCookies(removed -> {
                        cookies.flush();
                        if (!isFinishing() && !isDestroyed()) view.loadUrl(ORIGIN + READINGS_PATH);
                    });
                    return true;
                }
                return openReadingsAfterLogin(view, uri);
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                Uri uri = Uri.parse(url);
                if (isProject(uri) && READINGS_PATH.equals(uri.getPath())) redirecting = false;
                openReadingsAfterLogin(view, uri);
            }

            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean reload) {
                if (url != null) openReadingsAfterLogin(view, Uri.parse(url));
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (isProject(uri) && READINGS_PATH.equals(uri.getPath()) && "GET".equals(request.getMethod())) {
                    return readingsResponse();
                }
                return null;
            }
        });
        web.loadUrl(ORIGIN + READINGS_PATH);
    }

    private static boolean isProject(Uri uri) {
        return "https".equals(uri.getScheme()) && HOST.equals(uri.getHost())
            && (uri.getPort() == -1 || uri.getPort() == 443) && uri.getUserInfo() == null;
    }

    private boolean openReadingsAfterLogin(WebView view, Uri uri) {
        if (!isProject(uri) || !"/dashboard".equals(uri.getPath())) return false;
        if (!redirecting) {
            redirecting = true;
            view.post(() -> {
                if (!isFinishing() && !isDestroyed()) view.loadUrl(ORIGIN + READINGS_PATH);
            });
        }
        return true;
    }

    private WebResourceResponse readingsResponse() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Cache-Control", "no-store");
        headers.put("X-Content-Type-Options", "nosniff");
        headers.put("Content-Security-Policy", "default-src 'none'; script-src 'unsafe-inline'; "
            + "style-src 'unsafe-inline'; connect-src " + ORIGIN + "; base-uri 'none'; form-action 'none'");
        // La pantalla se sirve localmente bajo el origen HTTPS del proyecto para reutilizar su sesión.
        try {
            return new WebResourceResponse("text/html", "UTF-8", 200, "OK", headers, getAssets().open("readings.html"));
        } catch (IOException failure) {
            byte[] message = "No se pudo abrir Aqua Monitor.".getBytes(StandardCharsets.UTF_8);
            return new WebResourceResponse("text/plain", "UTF-8", 500, "Local error", headers,
                new ByteArrayInputStream(message));
        }
    }

    @Override
    protected void onPause() {
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
