package ee.example.activity_fragmenttabhost;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTabHost;

import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TabHost;
import android.widget.TextView;

import android.view.WindowManager;


public class MainActivity extends AppCompatActivity{
    private static final String TAG = "MainActivity";

    private Bundle mBundle = new Bundle();
    private FragmentTabHost mTabHost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        Data.initView();
        setContentView(R.layout.activity_main);
        Bundle mBundle = new Bundle();
        mBundle.putString("tag", TAG);

        //初始化tabHost
        mTabHost = (FragmentTabHost) findViewById(R.id.tabhost);
        //将tabHost和FrameLayout关联
        mTabHost.setup(getApplicationContext(), getSupportFragmentManager(), R.id.tabcontent_page);

        //添加tab和其对应的fragment
        //addTab(标签，跳转的Fragment，传递参数的Bundle)
        mTabHost.addTab(
                getTabView(R.string.tab_home, R.drawable.shouye_2),
                TabFragment_Home.class,
                mBundle);
        // 发现页：添加为 Tab，显示已发布景点列表并支持点赞/评论
        mTabHost.addTab(
                getTabView(R.string.tab_find, R.drawable.faxian),
                TabFragment_Find.class,
                mBundle);
        mTabHost.addTab(
                getTabView(R.string.tab_me, R.drawable.wode_1),
                TabFragment_Me.class,
                mBundle);
        //设置tabs之间的分隔线不显示
        mTabHost.getTabWidget().setShowDividers(LinearLayout.SHOW_DIVIDER_NONE);


    }
    private TabHost.TabSpec getTabView(int textId, int imgId) {
        String text = getResources().getString(textId);
        Drawable drawable = getResources().getDrawable(imgId);
        //必须设置图片大小，否则不显示
        drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
        View view_tabitem = getLayoutInflater().inflate(R.layout.item_tabbar, null);
        TextView tv_item = (TextView) view_tabitem.findViewById(R.id.tv_item_tabbar);
        tv_item.setText(text);
        tv_item.setCompoundDrawables(null, drawable, null, null);
        TabHost.TabSpec spec = mTabHost.newTabSpec(text).setIndicator(view_tabitem);
        return spec;
    }
   @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void setStatusBar(){
        //getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//注意要清除 FLAG_TRANSLUCENT_STATUS flag
        //getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        getWindow().setStatusBarColor(getResources().getColor(R.color.xml_color));//设置要显示的颜色（Color.TRANSPARENT为透明）
    }
}
