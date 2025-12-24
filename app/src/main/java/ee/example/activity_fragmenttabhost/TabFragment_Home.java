package ee.example.activity_fragmenttabhost;

import android.content.Context;
import android.content.Intent;
import android.graphics.Outline;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageButton;
import android.widget.Toast;
import com.youth.banner.BannerConfig;
import com.youth.banner.listener.OnBannerListener;

import com.youth.banner.Banner;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;


import static ee.example.activity_fragmenttabhost.Data.initView;


public class TabFragment_Home extends Fragment {
	private static final String TAG = "TabFirstFragment";
	protected Context mContext;

	@RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
	@Override
	public void onActivityCreated(@Nullable Bundle savedInstanceState) {

			super.onActivityCreated(savedInstanceState);
			try {
				Banner banner = getActivity().findViewById(R.id.banner);
				if (banner != null) {
					banner.setImageLoader(new GlideImageLoader());//创建Gli类继承imageloader类
					// 使用景点列表中的图片作为轮播图，优先本地 URI，再资源 id
					java.util.List<Object> bannerImages = new java.util.ArrayList<>();
					java.util.ArrayList<Data2> spots = ScenicRepository.getScenicSpots(getActivity());
					for (Data2 s : spots) {
						if (s.hasLocalImage()) {
							bannerImages.add(android.net.Uri.parse(s.getImageUri()));
						} else if (s.getImageResId() != 0) {
							bannerImages.add(s.getImageResId());
						}
					}
					if (bannerImages.isEmpty()) {
						// 保留默认占位图以免 Banner 报错
						bannerImages.add(R.drawable.fj1);
					}
					// 安全设置与启动，捕获任何运行时异常以避免崩溃
					try {
						banner.setImages(bannerImages)
								.setOnBannerListener(new OnBannerListener() {
									@Override
									public void OnBannerClick(int position) {
										Toast.makeText(getActivity(), "你点了第" + (position + 1) + "张轮播图", Toast.LENGTH_SHORT).show();
									}
								})
								.start();
						banner.setIndicatorGravity(BannerConfig.CENTER);//设置指示器位置
						banner.isAutoPlay(true);
						banner.setDelayTime(2500);
						banner.setOutlineProvider(new ViewOutlineProvider() {
							@Override
							public void getOutline(View view, Outline outline) {
								outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 30);
							}
						});
						banner.setClipToOutline(true);
					} catch (Exception inner) {
						inner.printStackTrace();
						banner.setVisibility(View.GONE);
					}
				}
			} catch (Exception e) {
				// 防止任何意外在主页导致崩溃
				e.printStackTrace();
			}
			// populate hot spots (top liked)
			try {
				android.widget.LinearLayout hotContainer = getActivity().findViewById(R.id.hot_spots_container);
				if (hotContainer != null) {
					hotContainer.removeAllViews();
					java.util.ArrayList<Data2> spots = ScenicRepository.getScenicSpots(getActivity());
					android.content.SharedPreferences prefs = android.preference.PreferenceManager.getDefaultSharedPreferences(getActivity());
					// sort by likes descending
					java.util.Collections.sort(spots, (a,b) -> {
						long aid = a.getId() > 0 ? a.getId() : a.getNew_title().hashCode();
						long bid = b.getId() > 0 ? b.getId() : b.getNew_title().hashCode();
						int la = prefs.getInt("likes_"+aid, 0);
						int lb = prefs.getInt("likes_"+bid, 0);
						return Integer.compare(lb, la);
					});
					int maxShow = Math.min(5, spots.size());
					int sizePx = (int)(getResources().getDisplayMetrics().density * 96);
					for (int i=0;i<maxShow;i++) {
						Data2 s = spots.get(i);
						android.widget.FrameLayout card = new android.widget.FrameLayout(getActivity());
						android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(sizePx, sizePx);
						lp.setMargins(8,0,8,0);
						card.setLayoutParams(lp);
						android.widget.ImageView iv = new android.widget.ImageView(getActivity());
						iv.setLayoutParams(new android.widget.FrameLayout.LayoutParams(android.widget.FrameLayout.LayoutParams.MATCH_PARENT, android.widget.FrameLayout.LayoutParams.MATCH_PARENT));
						iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
						if (s.hasLocalImage()) {
							com.bumptech.glide.Glide.with(getActivity()).load(android.net.Uri.parse(s.getImageUri())).centerCrop().into(iv);
						} else if (s.getImageResId() != 0) {
							com.bumptech.glide.Glide.with(getActivity()).load(s.getImageResId()).centerCrop().into(iv);
						} else {
							iv.setImageResource(R.drawable.fj1);
						}
						card.addView(iv);
						final long sid = s.getId() > 0 ? s.getId() : s.getNew_title().hashCode();
						final String title = s.getNew_title();
						card.setOnClickListener(v -> {
							android.content.Intent it = new android.content.Intent(getActivity(), DiscoverDetailActivity.class);
							it.putExtra("spot_id", sid);
							it.putExtra("spot_title", title);
							startActivity(it);
						});
						hotContainer.addView(card);
					}
				}
			} catch (Exception ignored) {}
			ImageButton imageButton = getActivity().findViewById(R.id.imb_queding);
		imageButton.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				// 打开景点列表页面（包含上传入口）
				Intent intent = new Intent(getActivity(), New1.class);
				startActivity(intent);
			}
		});
}
	@Override
	public void onCreate( Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		initView();


		}


	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		mContext=getActivity();
		View mView = inflater.inflate(R.layout.home, container, false);
		return mView;
	}

	@Override
	public void onPause() {
		super.onPause();
	}


}

