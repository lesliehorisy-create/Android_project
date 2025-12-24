package ee.example.activity_fragmenttabhost;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import java.util.List;

public class MyAdapter2 extends BaseAdapter {

    private List<Data2> mData;
    private Context mContext;

    public MyAdapter2(List<Data2> mData, Context mContext) {
        this.mData = mData;
        this.mContext = mContext;
    }

    @Override
    public int getCount() {
        return mData.size();
    }

    @Override
    public Object getItem(int position) {
        return mData.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = LayoutInflater.from(mContext).inflate(R.layout.list_item, parent, false);
            viewHolder = new ViewHolder();
            viewHolder.imgCover = (ImageView) convertView.findViewById(R.id.img_item_cover);
            viewHolder.txt_item_title = (TextView) convertView.findViewById(R.id.txt_item_title);
            viewHolder.txt_item_desc = (TextView) convertView.findViewById(R.id.txt_item_desc);
            viewHolder.txt_item_coord = (TextView) convertView.findViewById(R.id.txt_item_coord);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        Data2 data2 = mData.get(position);
        viewHolder.txt_item_title.setText(data2.getNew_title());
        viewHolder.txt_item_desc.setText(data2.getNew_content());
        double lat = data2.getLatitude();
        double lon = data2.getLongitude();
        if (lat != 0.0 || lon != 0.0) {
            viewHolder.txt_item_coord.setText(String.format("位置：%.6f, %.6f", lat, lon));
            viewHolder.txt_item_coord.setVisibility(View.VISIBLE);
        } else {
            viewHolder.txt_item_coord.setText("位置：未知");
        }
        if (data2.hasLocalImage()) {
            Glide.with(mContext)
                    .load(Uri.parse(data2.getImageUri()))
                    .centerCrop()
                    .placeholder(R.drawable.fj1)
                    .into(viewHolder.imgCover);
        } else if (data2.getImageResId() != 0) {
            Glide.with(mContext)
                    .load(data2.getImageResId())
                    .centerCrop()
                    .into(viewHolder.imgCover);
        } else {
            viewHolder.imgCover.setImageResource(R.drawable.fj1);
        }
        return convertView;
    }

    private static class ViewHolder {
        ImageView imgCover;
        TextView txt_item_title;
        TextView txt_item_desc;
        TextView txt_item_coord;
    }

}