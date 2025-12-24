package ee.example.activity_fragmenttabhost;

import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.util.ArrayList;

public class CommentsActivity extends AppCompatActivity {
    private long spotId;
    private ArrayList<String> comments = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comments);
        spotId = getIntent().getLongExtra("spot_id", 0L);
        String title = getIntent().getStringExtra("spot_title");
        TextView tvTitle = findViewById(R.id.tv_comments_title);
        tvTitle.setText(title);

        ListView lv = findViewById(R.id.lv_comments);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, comments);
        lv.setAdapter(adapter);

        loadComments();

        EditText et = findViewById(R.id.et_comment);
        Button btn = findViewById(R.id.btn_add_comment);
        btn.setOnClickListener(v -> {
            String text = et.getText().toString().trim();
            if (text.isEmpty()) return;
            comments.add(0, text);
            saveComments();
            adapter.notifyDataSetChanged();
            et.setText("");
        });
    }

    private void loadComments() {
        try {
            String key = "comments_" + spotId;
            String json = PreferenceManager.getDefaultSharedPreferences(this).getString(key, "[]");
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                comments.add(arr.getString(i));
            }
            adapter.notifyDataSetChanged();
        } catch (Exception ignored) {}
    }

    private void saveComments() {
        try {
            JSONArray arr = new JSONArray();
            for (String s : comments) arr.put(s);
            String key = "comments_" + spotId;
            PreferenceManager.getDefaultSharedPreferences(this).edit().putString(key, arr.toString()).apply();
        } catch (Exception ignored) {}
    }
}



