package ee.example.activity_fragmenttabhost;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;


public class LoginActivity extends Activity {
    private EditText name;
    private EditText password;
    private TextView jum;
    private Button zhuce;
    private Button denglu;
    private CheckBox cb1;
    private CheckBox cb2;
    static private String SPdata="SPdata";
    static private String SPname="name";
    static private String SPpassword="password";
    static private String SPauto="auto";
    static private String spname;
    static private String spassword;
    static private boolean spauto;
    private DataBaseHelper dbHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //setStatusBar();
        //getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        //getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);
        intiview();
        dbHelper=DataBaseHelper.getInstance(this);
        spauto=false;
        checkIfRemember();
        if(Data.sta_dl==true)
            if(spauto==true) {
                Intent intent=new Intent(LoginActivity.this,MainActivity.class);
                Data.sta_np=true;
                startActivity(intent);
                finish();
            }
        jum.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(LoginActivity.this,MainActivity.class);
                startActivity(intent);
                Data.sta_np=false;
                finish();
            }
        });

        zhuce.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(LoginActivity.this, Regiter.class);
                startActivity(intent);
            }
        });

        denglu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SQLiteDatabase db=dbHelper.getWritableDatabase();
                String Name=name.getText().toString();
                String Password=password.getText().toString();
                if(Name.equals("")){
                    Toast.makeText(LoginActivity.this,"账号不能为空",Toast.LENGTH_SHORT).show();
                }
                else {
                    if(Password.equals("")){
                        Toast.makeText(LoginActivity.this,"密码不能为空",Toast.LENGTH_SHORT).show();
                    }
                    else{
                        Cursor cursor;
                        cursor = db.rawQuery("select password from users where name=?",new String[]{Name});
                        if(cursor.moveToNext()){
                            @SuppressLint("Range")
                            String true_password = cursor.getString(cursor.getColumnIndex("password"));
                            cursor.close();
                            if(true_password.equals(Password)){
                                if(cb1.isChecked()){
                                    if(cb2.isChecked()) {
                                        spauto=true;
                                        rememberMe(Name, Password,spauto);
                                        Data.sta_dl=true;}
                                    else { spauto=false ;rememberMe(Name,Password,spauto);}     //将用户的帐号与密码存入SharedPreferences
                                }
                                else { spauto=false ;rememberMe(null,null,spauto);}
                                Toast.makeText(LoginActivity.this,"登录成功",Toast.LENGTH_SHORT).show();
                                Intent intent=new Intent(LoginActivity.this,MainActivity.class);
                                Data.sta_np=true;
                                Data.sta_name=Name;
                                Data.sta_password=true_password;
                                startActivity(intent);
                                finish();
                            }
                            else  Toast.makeText(LoginActivity.this,"密码错误，密码应为"+true_password,Toast.LENGTH_SHORT).show();
                        }
                        else Toast.makeText(LoginActivity.this,"无此账号,先去注册一个吧",Toast.LENGTH_SHORT).show();
                        cursor.close();
                    }
                }
            }
        });


    }

    private void intiview(){
        name=findViewById(R.id.main_zhanghao);
        password=findViewById(R.id.main_mima);
        zhuce=findViewById(R.id.main_zhuce);
        denglu=findViewById(R.id.main_denglu);
        jum=findViewById(R.id.tiaoguo);
        cb1=findViewById(R.id.Check_Box1);
        cb2=findViewById(R.id.Check_Box2);
    }

    public void checkIfRemember(){
        SharedPreferences sp = getSharedPreferences(SPdata,MODE_PRIVATE); //获得SharedPreferences
        spname = sp.getString(SPname, null);              //取键值对中的帐号值
        spassword = sp.getString(SPpassword, null);            //取键值对中的密码值
        spauto = sp.getBoolean(SPauto, false);            //取键值对中的密码值
        if(spname != null && spassword!= null){
            Data.sta_name=spname;
            Data.sta_password=spassword;
            name.setText(spname);                        //给EditText控件赋帐号
            password.setText(spassword);                        //给EditText控件赋密码
            cb1.setChecked(true);
            if(spauto==true) cb2.setChecked(true);
        }
    }

    public void rememberMe(String name1,String password1,boolean auto1){
        SharedPreferences sp = getSharedPreferences(SPdata,MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();	    //获得Editor
        editor.putString(SPname, name1);					    //将用户的帐号存入Preferences
        editor.putString(SPpassword, password1);					//将密码存入Preferences
        editor.putBoolean(SPauto , auto1);
        editor.commit();
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void setStatusBar(){
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//注意要清除 FLAG_TRANSLUCENT_STATUS flag
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        getWindow().setStatusBarColor(getResources().getColor(R.color.xml_color));//设置要显示的颜色（Color.TRANSPARENT为透明）
    }

}
