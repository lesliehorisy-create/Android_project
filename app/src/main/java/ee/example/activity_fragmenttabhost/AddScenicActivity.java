package ee.example.activity_fragmenttabhost;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import android.os.AsyncTask;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import android.location.Location;
import android.location.LocationManager;
import android.Manifest;
import androidx.core.content.PermissionChecker;

public class AddScenicActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_PICK = 2001;
    private static final int REQUEST_STORAGE_PERMISSION = 2002;
    private static final int REQUEST_LOCATION_PERMISSION = 2003;
    private static final int REQUEST_PICK_LOCATION = 3001;

    private ImageView ivPreview;
    private EditText etTitle;
    private EditText etDescription;
    private Uri selectedImageUri;
    private double currentLat = 0.0;
    private double currentLon = 0.0;
    private boolean userPickedLocation = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_scenic);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.upload_spot_title);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        ivPreview = findViewById(R.id.iv_image_preview);
        etTitle = findViewById(R.id.et_title);
        etDescription = findViewById(R.id.et_description);
        Button btnChooseImage = findViewById(R.id.btn_choose_image);
        Button btnSubmit = findViewById(R.id.btn_submit);
        Button btnPickLocation = findViewById(R.id.btn_pick_location);
        TextView tvSelectedLocation = findViewById(R.id.tv_selected_location);

        btnChooseImage.setOnClickListener(v -> requestStoragePermissionIfNeeded());
        btnSubmit.setOnClickListener(v -> submitScenicSpot());
        btnPickLocation.setOnClickListener(v -> {
            // 打开位置选择器
            android.content.Intent it = new android.content.Intent(AddScenicActivity.this, PickLocationActivity.class);
            startActivityForResult(it, REQUEST_PICK_LOCATION);
        });
    }

    private void requestStoragePermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    REQUEST_STORAGE_PERMISSION);
        } else {
            openGallery();
        }
    }

    private void requestLocationPermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
        }
    }

    private void openGallery() {
        Intent pickIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickIntent.setType("image/*");
        startActivityForResult(Intent.createChooser(pickIntent, getString(R.string.choose_image)), REQUEST_IMAGE_PICK);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, R.string.pick_image_hint, Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_LOCATION_PERMISSION) {
            // 权限结果回调，不阻塞上传；如果用户同意，下次提交会读取到位置
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "已允许定位权限，提交时将尝试读取当前位置", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "未允许定位权限，将使用地址解析或手动输入位置", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) {
            // still allow handling pick location which may return RESULT_OK
            if (requestCode != REQUEST_PICK_LOCATION) {
                return;
            }
        }
        if (requestCode == REQUEST_IMAGE_PICK) {
            selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                Glide.with(this)
                        .load(selectedImageUri)
                        .centerCrop()
                        .into(ivPreview);
            }
        } else if (requestCode == REQUEST_PICK_LOCATION) {
            double lat = data.getDoubleExtra("selected_lat", 0.0);
            double lon = data.getDoubleExtra("selected_lon", 0.0);
            if (lat != 0.0 || lon != 0.0) {
                currentLat = lat;
                currentLon = lon;
                userPickedLocation = true;
                TextView tvSelectedLocation = findViewById(R.id.tv_selected_location);
                if (tvSelectedLocation != null) {
                    tvSelectedLocation.setText(String.format("%.6f, %.6f", lat, lon));
                }
            }
        }
    }

    private void submitScenicSpot() {
        final String title = etTitle.getText().toString().trim();
        final String description = etDescription.getText().toString().trim();
        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description) || selectedImageUri == null) {
            Toast.makeText(this, R.string.missing_spot_info, Toast.LENGTH_SHORT).show();
            return;
        }

        // 尝试优先使用设备当前定位（需权限），若没有则回退到高德地址解析
        double foundLat = 0.0;
        double foundLon = 0.0;
        boolean haveLocation = false;
        // 若用户手动选择位置，优先使用
        if (userPickedLocation) {
            foundLat = currentLat;
            foundLon = currentLon;
            haveLocation = true;
        }
        // 仅当用户未手动选择位置时，尝试使用设备当前位置（避免覆盖用户选择的位置）
        if (!userPickedLocation) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                try {
                    LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
                    Location loc = null;
                    if (lm != null) {
                        loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                        if (loc == null) {
                            loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                        }
                    }
                    if (loc != null) {
                        foundLat = loc.getLatitude();
                        foundLon = loc.getLongitude();
                        haveLocation = true;
                    }
                } catch (SecurityException se) {
                    se.printStackTrace();
                }
            } else {
                // 请求定位权限，用户同意后下次提交可直接使用位置；同时我们仍然继续用地理编码作为回退
                requestLocationPermissionIfNeeded();
            }
        }

        if (haveLocation) {
            Data2 data2 = new Data2(title, title, description);
            data2.setImageUri(selectedImageUri.toString());
            data2.setLatitude(foundLat);
            data2.setLongitude(foundLon);
            ScenicRepository.addScenicSpot(AddScenicActivity.this, data2);
            Toast.makeText(AddScenicActivity.this, R.string.upload_success, Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
            return;
        }

        // 回退：使用高德地理编码
        new AsyncTask<Void, Void, Boolean>() {
            private double foundLat = 0.0;
            private double foundLon = 0.0;

            @Override
            protected Boolean doInBackground(Void... voids) {
                try {
                    String apiKey = getString(R.string.amap_web_api_key);
                    if (apiKey == null || apiKey.isEmpty() || apiKey.equals("YOUR_AMAP_WEB_SERVICE_KEY")) {
                        // 未配置高德 key，跳过地理编码
                        return true;
                    }
                    String address = URLEncoder.encode(title, "UTF-8");
                    String urlStr = "https://restapi.amap.com/v3/geocode/geo?address=" + address + "&key=" + apiKey;
                    URL url = new URL(urlStr);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(8000);
                    conn.setReadTimeout(8000);
                    conn.setRequestMethod("GET");
                    conn.connect();
                    int code = conn.getResponseCode();
                    if (code == 200) {
                        InputStream is = conn.getInputStream();
                        BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            sb.append(line);
                        }
                        reader.close();
                        JSONObject root = new JSONObject(sb.toString());
                        JSONArray geocodes = root.optJSONArray("geocodes");
                        if (geocodes != null && geocodes.length() > 0) {
                            JSONObject first = geocodes.getJSONObject(0);
                            String location = first.optString("location"); // "lng,lat"
                            if (location != null && !location.isEmpty() && location.contains(",")) {
                                String[] parts = location.split(",");
                                foundLon = Double.parseDouble(parts[0]);
                                foundLat = Double.parseDouble(parts[1]);
                            }
                        }
                        return true;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return true;
            }

            @Override
            protected void onPostExecute(Boolean ok) {
                Data2 data2 = new Data2(title, title, description);
                data2.setImageUri(selectedImageUri.toString());
                data2.setLatitude(foundLat);
                data2.setLongitude(foundLon);
                ScenicRepository.addScenicSpot(AddScenicActivity.this, data2);
                Toast.makeText(AddScenicActivity.this, R.string.upload_success, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }
        }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }
}

