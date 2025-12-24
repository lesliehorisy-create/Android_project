package ee.example.activity_fragmenttabhost;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class TabFragment_Find extends Fragment {
    private ListView listView;
    private DiscoverAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_find_list, container, false);
        listView = v.findViewById(R.id.list_find);
        ArrayList<Data2> spots = ScenicRepository.getScenicSpots(getActivity());
        adapter = new DiscoverAdapter(spots, getActivity());
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Data2 s = (Data2) adapter.getItem(position);
            long sid = s.getId() > 0 ? s.getId() : s.getNew_title().hashCode();
            Intent it = new Intent(getActivity(), DiscoverDetailActivity.class);
            it.putExtra("spot_id", sid);
            it.putExtra("spot_title", s.getNew_title());
            startActivity(it);
        });
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) adapter.notifyDataSetChanged();
    }
}


