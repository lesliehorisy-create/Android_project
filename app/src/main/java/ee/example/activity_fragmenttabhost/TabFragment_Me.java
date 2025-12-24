package ee.example.activity_fragmenttabhost;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class TabFragment_Me extends Fragment {
    protected View mView;
    protected Context mContext;
    private Button me_Tuichu;
    private Button me_Gaimima;
    // private Button me_Gainicheng;
    private TextView me_Zhanghu;

    @Override
    public void onActivityCreated( Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        intiview();

        me_Tuichu.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                //Data.sta_dl=false;Intent intent=new Intent(getActivity(),LoginActivity.class);
                Data.sta_dl=false;Intent intent=new Intent(getActivity(),LoginActivity.class);
                startActivity(intent);
                Data.images.clear();
                getActivity().finish();
            }
        });

        me_Gaimima.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent =new Intent(getActivity(),MainChangemima.class);
                startActivity(intent);
                Data.images.clear();
                getActivity().finish();
            }
        });

        if(Data.sta_np==true){
            me_Zhanghu.setText("当前账户为："+ Data.sta_name+"      密码为："+ Data.sta_password);
        }
        else { me_Zhanghu.setText("当前为游客登陆");}

    }

    @Override
    public void onCreate( Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        mContext=getActivity();
        mView=inflater.inflate(R.layout.me,container,false);
        return mView;
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    private void intiview(){
        me_Tuichu=getActivity().findViewById(R.id.me_tuichu);
        me_Zhanghu=getActivity().findViewById(R.id.me_zhanghu);
        me_Gaimima=getActivity().findViewById(R.id.me_gaimima);
        //me_Gainicheng=getActivity().findViewById(R.id.me_gainicheng);

    }

}
