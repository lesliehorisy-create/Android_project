package ee.example.activity_fragmenttabhost;

import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;


public class New1 extends AppCompatActivity {

    private static final int REQUEST_CODE_ADD_SCENIC = 1001;

    private TextView txt_title;
    private ArrayList<Data2> datas = null;
    private FragmentManager fManager = null;
    private NewListFragment listFragment;
    private long exitTime = 0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);
        fManager = getFragmentManager();
        bindViews();

        datas = (ArrayList<Data2>) ScenicRepository.getScenicSpots(this);

        listFragment = new NewListFragment(fManager, datas);
        FragmentTransaction ft = fManager.beginTransaction();
        ft.replace(R.id.fl_content, listFragment);
        ft.commit();
    }

    private void bindViews() {
        txt_title = (TextView) findViewById(R.id.txt_title);
        FloatingActionButton fabAdd = findViewById(R.id.fab_add_spot);
        if (fabAdd != null) {
            fabAdd.setOnClickListener(v -> {
                Intent intent = new Intent(New1.this, AddScenicActivity.class);
                startActivityForResult(intent, REQUEST_CODE_ADD_SCENIC);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (listFragment != null) {
            listFragment.refreshList();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_ADD_SCENIC && resultCode == RESULT_OK && listFragment != null) {
            listFragment.refreshList();
        }
    }

    //点击回退键的处理：判断Fragment栈中是否有Fragment
    //没，双击退出程序，否则像是Toast提示
    //有，popbackstack弹出栈
    @Override
    public void onBackPressed() {
        if (fManager.getBackStackEntryCount() == 0) {
            if ((System.currentTimeMillis() - exitTime) > 2000) {
                Toast.makeText(getApplicationContext(), "再按一次退出程序",
                        Toast.LENGTH_SHORT).show();
                exitTime = System.currentTimeMillis();
            } else {
                super.onBackPressed();
            }
        } else {
            fManager.popBackStack();
            txt_title.setText("新闻列表");
        }
    }
}