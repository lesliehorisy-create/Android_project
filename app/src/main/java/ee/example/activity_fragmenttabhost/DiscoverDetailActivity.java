package ee.example.activity_fragmenttabhost;

import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import org.json.JSONArray;

public class DiscoverDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fg_content);
        Intent it = getIntent();
        long spotId = it.getLongExtra("spot_id", 0L);
        String title = it.getStringExtra("spot_title");

        TextView txtTitle = findViewById(R.id.txt_content_title);
        TextView txtContent = findViewById(R.id.txt_content);
        ImageView iv = findViewById(R.id.iv_content_image);
        TextView txtCoord = findViewById(R.id.txt_content_coord);
        TextView txtLike = findViewById(R.id.txt_like_display);
        Button btnComments = findViewById(R.id.btn_open_comments);

        Data2 s = ScenicRepository.getScenicSpotById(this, spotId);
        if (s == null) {
            // Try find by title fallback
            s = new Data2(title, title, "");
        }

        txtTitle.setText(s.getNew_title());
        txtContent.setText(s.getNew_content());
        if (s.hasLocalImage()) {
            Glide.with(this).load(s.getImageUri()).centerCrop().into(iv);
        } else if (s.getImageResId() != 0) {
            Glide.with(this).load(s.getImageResId()).centerCrop().into(iv);
        }
        double lat = s.getLatitude();
        double lon = s.getLongitude();
        if (lat != 0.0 || lon != 0.0) {
            txtCoord.setText(String.format("位置：%.6f, %.6f", lat, lon));
            txtCoord.setVisibility(View.VISIBLE);
        } else {
            txtCoord.setText("位置：未知");
        }

        // load likes/comments
        int likes = PreferenceManager.getDefaultSharedPreferences(this).getInt("likes_" + spotId, 0);
        int comments = 0;
        try {
            String json = PreferenceManager.getDefaultSharedPreferences(this).getString("comments_" + spotId, "[]");
            JSONArray arr = new JSONArray(json);
            comments = arr.length();
        } catch (Exception ignored) {}
        txtLike.setText("赞 " + likes);
        final long finalSpotId = spotId;
        final String finalSpotTitle = s.getNew_title();
        btnComments.setOnClickListener(v -> {
            Intent cit = new Intent(DiscoverDetailActivity.this, CommentsActivity.class);
            cit.putExtra("spot_id", finalSpotId);
            cit.putExtra("spot_title", finalSpotTitle);
            startActivity(cit);
        });
    }
}


