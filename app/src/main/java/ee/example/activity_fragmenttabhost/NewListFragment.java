package ee.example.activity_fragmenttabhost;

import android.annotation.SuppressLint;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;


@SuppressLint("ValidFragment")
public class NewListFragment extends Fragment implements AdapterView.OnItemClickListener {
    private FragmentManager fManager;
    private ArrayList<Data2> datas;
    private ListView list_news;
    private MyAdapter2 myAdapter;

    public NewListFragment(FragmentManager fManager, ArrayList<Data2> datas) {
        this.fManager = fManager;
        this.datas = datas;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fg_newlist, container, false);
        list_news = (ListView) view.findViewById(R.id.list_news);
        myAdapter = new MyAdapter2(datas, getActivity());
        list_news.setAdapter(myAdapter);
        list_news.setOnItemClickListener(this);
        return view;
    }


    @SuppressLint("ResourceType")
    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        FragmentTransaction fTransaction = fManager.beginTransaction();
        NewContentFragment ncFragment = new NewContentFragment();
        Bundle bd = new Bundle();
        bd.putString("title", datas.get(position).getNew_title());
        bd.putString("content", datas.get(position).getNew_content());
        bd.putInt("imageResId", datas.get(position).getImageResId());
        bd.putString("imageUri", datas.get(position).getImageUri());
        bd.putDouble("latitude", datas.get(position).getLatitude());
        bd.putDouble("longitude", datas.get(position).getLongitude());
        bd.putLong("id", datas.get(position).getId());
        ncFragment.setArguments(bd);
        //获取Activity的控件
        TextView txt_title = (TextView) getActivity().findViewById(R.id.txt_title);
        if (txt_title != null) {
            txt_title.setText(datas.get(position).getNew_title());
        }

        //加上Fragment替换动画
        fTransaction.setCustomAnimations(R.anim.fragment_slide_left_enter, R.anim.fragment_slide_left_exit);
        fTransaction.replace(R.id.fl_content, ncFragment);
        //调用addToBackStack将Fragment添加到栈中
        fTransaction.addToBackStack(null);
        fTransaction.commit();
    }

    public void refreshList() {
        if (myAdapter != null) {
            myAdapter.notifyDataSetChanged();
        }
    }
}
