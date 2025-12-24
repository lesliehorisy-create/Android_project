package ee.example.activity_fragmenttabhost;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.content.Intent;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class PickLocationActivity extends AppCompatActivity {

    public static final String EXTRA_INIT_LAT = "extra_init_lat";
    public static final String EXTRA_INIT_LON = "extra_init_lon";

    private WebView webView;
    private static final int REQUEST_LOCATION_PERMISSION_PICK = 4001;
    private double initLat;
    private double initLon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pick_location);
        webView = findViewById(R.id.webview_pick_location);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        webView.addJavascriptInterface(new JSBridge(), "AndroidBridge");
        ws.setGeolocationEnabled(true);
        webView.setWebChromeClient(new android.webkit.WebChromeClient(){
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, android.webkit.GeolocationPermissions.Callback callback) {
                // 直接授予地理定位权限给页面
                callback.invoke(origin, true, false);
            }
        });

        android.widget.Button btnConfirm = findViewById(R.id.btn_confirm_location);
        btnConfirm.setOnClickListener(v -> {
            // 从 JS 获取 marker 位置并返回
            webView.evaluateJavascript("(function(){ if(window.marker){ return JSON.stringify({lat:window.marker.getPosition().lat,lng:window.marker.getPosition().lng}); } else { return null; } })();", value -> {
                // value is a JSON string literal or "null"
                if (value == null || value.equals("null")) {
                    setResult(RESULT_CANCELED);
                    finish();
                    return;
                }
                // value is quoted string, strip outer quotes and unescape
                String json = value;
                if (json.startsWith("\"") && json.endsWith("\"")) {
                    json = json.substring(1, json.length() - 1);
                    // unescape backslashes and escaped quotes returned by evaluateJavascript
                    json = json.replace("\\\\", "\\");
                    json = json.replace("\\\"", "\"");
                }
                try {
                    org.json.JSONObject o = new org.json.JSONObject(json);
                    double lat = o.optDouble("lat", 0.0);
                    double lon = o.optDouble("lng", 0.0);
                    Intent it = new Intent();
                    it.putExtra("selected_lat", lat);
                    it.putExtra("selected_lon", lon);
                    setResult(RESULT_OK, it);
                } catch (Exception e) {
                    e.printStackTrace();
                    setResult(RESULT_CANCELED);
                }
                finish();
            });
        });

        initLat = getIntent().getDoubleExtra(EXTRA_INIT_LAT, 0.0);
        initLon = getIntent().getDoubleExtra(EXTRA_INIT_LON, 0.0);
        // request runtime location permission if not granted, then load html
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_PERMISSION_PICK);
        } else {
            loadHtml(initLat, initLon);
        }
    }

    private void loadHtml(double initLat, double initLon) {
        String centerLng = String.valueOf(initLon != 0.0 ? initLon : 116.397428);
        String centerLat = String.valueOf(initLat != 0.0 ? initLat : 39.90923);
        String amapKey = getString(R.string.amap_web_api_key);

        String html = "<!DOCTYPE html><html><head><meta charset='utf-8'/><meta name='viewport' content='initial-scale=1.0, user-scalable=no'/>"
                + "<style>html,body,#map{height:100%;margin:0;padding:0}</style>"
                + "<script src='https://webapi.amap.com/maps?v=1.4.15&key=" + amapKey + "'></script>"
                + "</head><body><div id='map'></div><script>"
                + "var map = new AMap.Map('map',{resizeEnable:true,zoom:15,center:[" + centerLng + "," + centerLat + "]});"
                + "var marker = null;"
                + "function placeMarker(lng,lat){"
                + "  if(marker) marker.setMap(null);"
                + "  marker = new AMap.Marker({position:[lng,lat],draggable:true});"
                + "  marker.setMap(map);"
                + "  marker.on('dragend', function(e){ /* marker moved */ });"
                + "}"
                + "map.on('click', function(e){"
                + "  placeMarker(e.lnglat.lng,e.lnglat.lat);"
                + "});"
                + "if(navigator.geolocation){"
                + "  navigator.geolocation.getCurrentPosition(function(pos){"
                + "    var lat = pos.coords.latitude;"
                + "    var lng = pos.coords.longitude;"
                + "    map.setCenter([lng,lat]);"
                + "    placeMarker(lng,lat);"
                + "  }, function(){ /* fail silently */ });"
                + "}"
                + "</script></body></html>";

        webView.loadDataWithBaseURL("https://webapi.amap.com/", html, "text/html", "utf-8", null);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION_PICK) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadHtml(initLat, initLon);
            } else {
                // still load HTML but geolocation won't center automatically
                loadHtml(initLat, initLon);
            }
        }
    }

    private class JSBridge {
        @JavascriptInterface
        public void onLocationSelected(double lat, double lon) {
            Intent it = new Intent();
            it.putExtra("selected_lat", lat);
            it.putExtra("selected_lon", lon);
            setResult(RESULT_OK, it);
            runOnUiThread(() -> finish());
        }
    }
}


