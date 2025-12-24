package ee.example.activity_fragmenttabhost;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class DiscoverAdapter extends BaseAdapter {
    private final ArrayList<Data2> data;
    private final Context ctx;

    public DiscoverAdapter(ArrayList<Data2> data, Context ctx) {
        this.data = data;
        this.ctx = ctx;
    }

    @Override
    public int getCount() { return data.size(); }

    @Override
    public Object getItem(int position) { return data.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder vh;
        if (convertView == null) {
            convertView = LayoutInflater.from(ctx).inflate(R.layout.discover_list_item, parent, false);
            vh = new ViewHolder();
            vh.img = convertView.findViewById(R.id.img_item_cover);
            vh.title = convertView.findViewById(R.id.txt_item_title);
            vh.desc = convertView.findViewById(R.id.txt_item_desc);
            vh.likeCount = convertView.findViewById(R.id.txt_like_count);
            vh.commentCount = convertView.findViewById(R.id.txt_comment_count);
            vh.btnLike = convertView.findViewById(R.id.btn_like);
            vh.btnComment = convertView.findViewById(R.id.btn_comment);
            convertView.setTag(vh);
        } else {
            vh = (ViewHolder) convertView.getTag();
        }

        Data2 s = data.get(position);
        vh.title.setText(s.getNew_title());
        vh.desc.setText(s.getNew_content());
        if (s.hasLocalImage()) {
            Glide.with(ctx).load(Uri.parse(s.getImageUri())).centerCrop().into(vh.img);
        } else if (s.getImageResId() != 0) {
            Glide.with(ctx).load(s.getImageResId()).centerCrop().into(vh.img);
        } else {
            vh.img.setImageResource(R.drawable.fj1);
        }

        long sid = s.getId() > 0 ? s.getId() : s.getNew_title().hashCode();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(ctx);
        int likes = prefs.getInt("likes_" + sid, 0);
        int comments = 0;
        try {
            String commentsJson = prefs.getString("comments_" + sid, "[]");
            org.json.JSONArray arr = new org.json.JSONArray(commentsJson);
            comments = arr.length();
        } catch (Exception ignored) {}
        vh.likeCount.setText("赞 " + likes);
        vh.commentCount.setText("评 " + comments);

        vh.btnLike.setOnClickListener(v -> {
            int l = prefs.getInt("likes_" + sid, 0) + 1;
            prefs.edit().putInt("likes_" + sid, l).apply();
            vh.likeCount.setText("赞 " + l);
            Toast.makeText(ctx, "已点赞", Toast.LENGTH_SHORT).show();
        });
        vh.btnComment.setOnClickListener(v -> {
            // open comments activity
            android.content.Intent it = new android.content.Intent(ctx, CommentsActivity.class);
            it.putExtra("spot_id", sid);
            it.putExtra("spot_title", s.getNew_title());
            ctx.startActivity(it);
        });

        return convertView;
    }

    private static class ViewHolder {
        ImageView img;
        TextView title, desc, likeCount, commentCount;
        ImageButton btnLike, btnComment;
    }
}



