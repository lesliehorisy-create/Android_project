package ee.example.activity_fragmenttabhost;

import android.annotation.SuppressLint;
import android.app.Fragment;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

public class NewContentFragment extends Fragment {

    @SuppressLint("ValidFragment")
    NewContentFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fg_content, container, false);
        TextView txtContent = (TextView) view.findViewById(R.id.txt_content);
        TextView txtTitle = (TextView) view.findViewById(R.id.txt_content_title);
        ImageView imageView = (ImageView) view.findViewById(R.id.iv_content_image);
        Bundle bundle = getArguments();
        if (bundle != null) {
            txtContent.setText(bundle.getString("content"));
            txtTitle.setText(bundle.getString("title"));
            String imageUri = bundle.getString("imageUri");
            int imageResId = bundle.getInt("imageResId", 0);
            double lat = bundle.getDouble("latitude", 0.0);
            double lon = bundle.getDouble("longitude", 0.0);
            TextView txtCoord = (TextView) view.findViewById(R.id.txt_content_coord);
            if (txtCoord != null) {
                if (lat != 0.0 || lon != 0.0) {
                    txtCoord.setText(String.format("位置：%.6f, %.6f", lat, lon));
                    txtCoord.setVisibility(View.VISIBLE);
                } else {
                    txtCoord.setText("位置：未知");
                }
            }
            Button btnView = (Button) view.findViewById(R.id.btn_view_location);
            if (btnView != null) {
                if (lat != 0.0 || lon != 0.0) {
                    btnView.setVisibility(View.VISIBLE);
                    final double fl = lat;
                    final double fn = lon;
                    final String titleForMap = bundle.getString("title");
                    btnView.setOnClickListener(v -> {
                        Intent it = new Intent(getActivity(), MapViewActivity.class);
                        it.putExtra(MapViewActivity.EXTRA_LAT, fl);
                        it.putExtra(MapViewActivity.EXTRA_LON, fn);
                        it.putExtra(MapViewActivity.EXTRA_TITLE, titleForMap);
                        startActivity(it);
                    });
                } else {
                    btnView.setVisibility(View.GONE);
                }
            }
            Button btnDelete = (Button) view.findViewById(R.id.btn_delete_spot);
            if (btnDelete != null) {
                final long spotId = bundle.getLong("id", 0L);
                if (spotId > 0) {
                    btnDelete.setVisibility(View.VISIBLE);
                    btnDelete.setOnClickListener(v -> {
                        // 确认删除
                        new android.app.AlertDialog.Builder(getActivity())
                                .setTitle("删除")
                                .setMessage("确定要删除该景点吗？")
                                .setPositiveButton("删除", (dialog, which) -> {
                                    boolean ok = ScenicRepository.deleteScenicSpot(getActivity(), spotId);
                                    if (ok) {
                                        android.widget.Toast.makeText(getActivity(), "已删除", android.widget.Toast.LENGTH_SHORT).show();
                                        // 立即回到列表并刷新
                                        android.app.FragmentManager fm = getActivity().getFragmentManager();
                                        fm.popBackStackImmediate();
                                        android.app.Fragment frag = fm.findFragmentById(R.id.fl_content);
                                        if (frag instanceof NewListFragment) {
                                            ((NewListFragment) frag).refreshList();
                                        }
                                    } else {
                                        android.widget.Toast.makeText(getActivity(), "删除失败", android.widget.Toast.LENGTH_SHORT).show();
                                    }
                                })
                                .setNegativeButton("取消", null)
                                .show();
                    });
                } else {
                    btnDelete.setVisibility(View.GONE);
                }
            }
            if (!TextUtils.isEmpty(imageUri)) {
                Glide.with(this)
                        .load(Uri.parse(imageUri))
                        .centerCrop()
                        .into(imageView);
            } else if (imageResId != 0) {
                Glide.with(this)
                        .load(imageResId)
                        .centerCrop()
                        .into(imageView);
            }
        }
        return view;
    }

}
