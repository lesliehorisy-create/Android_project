package ee.example.activity_fragmenttabhost;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;

import androidx.appcompat.app.AppCompatActivity;

public class MapViewActivity extends AppCompatActivity {

    public static final String EXTRA_LAT = "extra_lat";
    public static final String EXTRA_LON = "extra_lon";
    public static final String EXTRA_TITLE = "extra_title";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_view);
        WebView webView = findViewById(R.id.webview_map_single);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);

        double lat = getIntent().getDoubleExtra(EXTRA_LAT, 0.0);
        double lon = getIntent().getDoubleExtra(EXTRA_LON, 0.0);
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        if (title == null) title = "";

        String amapKey = getString(R.string.amap_web_api_key);
        String centerLng = String.valueOf(lon != 0.0 ? lon : 116.397428);
        String centerLat = String.valueOf(lat != 0.0 ? lat : 39.90923);

        String markerJs = "";
        if (lat != 0.0 || lon != 0.0) {
            markerJs = "var marker = new AMap.Marker({position:[" + centerLng + "," + centerLat + "],title:\"" + escapeJs(title) + "\"});"
                    + "marker.setMap(map);"
                    + "var info = new AMap.InfoWindow({content:'<div style=\"padding:6px 10px\">'+\"" + escapeJs(title) + "\" +'</div>'});"
                    + "marker.on('click',function(){info.open(map,marker.getPosition());});";
        }

        String html = "<!DOCTYPE html><html><head><meta charset='utf-8'/><meta name='viewport' content='initial-scale=1.0, user-scalable=no'/>"
                + "<style>html,body,#map{height:100%;margin:0;padding:0}</style>"
                + "<script src='https://webapi.amap.com/maps?v=1.4.15&key=" + amapKey + "'></script>"
                + "</head><body><div id='map'></div><script>"
                + "var map = new AMap.Map('map',{resizeEnable:true,zoom:15,center:[" + centerLng + "," + centerLat + "]});"
                + markerJs
                + "</script></body></html>";

        webView.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
    }

    private String escapeJs(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}



