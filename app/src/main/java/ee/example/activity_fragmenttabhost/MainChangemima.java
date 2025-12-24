package ee.example.activity_fragmenttabhost;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainChangemima extends AppCompatActivity {
    private  SQLiteDatabase db;
    private DataBaseHelper helper;
    private EditText main_Gzhanghao;
    private EditText main_Oldmima;
    private EditText main_Newmima;
    private Button main_Gquxiao;
    private Button main_Gqueding;
    static private String SPdata="SPdata";
    static private String SPname="name";
    static private String SPpassword="password";
    static private String SPauto="auto";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_changemima);
        intiview();

        main_Gquxiao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent =new Intent(MainChangemima.this,MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        main_Gqueding.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String zhanghao=main_Gzhanghao.getText().toString();
                String oldmima=main_Oldmima.getText().toString();
                String newmima=main_Newmima.getText().toString();

                if(zhanghao.equals("")){
                    Toast.makeText(MainChangemima.this,"账号不能为空",Toast.LENGTH_SHORT).show();
                }
                else {
                    if(oldmima.equals("")&&newmima.equals("")){
                        Toast.makeText(MainChangemima.this,"新密码或旧密码不能为空",Toast.LENGTH_SHORT).show();
                    }
                    else{
                        Cursor cursor;
                        cursor = db.rawQuery("select password from users where name=?",new String[]{zhanghao});
                        if(cursor.moveToNext()){
                            @SuppressLint("Range")
                            String true_password = cursor.getString(cursor.getColumnIndex("password"));
                            cursor.close();
                            if(true_password.equals(oldmima)){
                                db.execSQL("update users set password=? where name=?",new String[]{newmima,zhanghao});
                                Intent intent = new Intent(MainChangemima.this,MainActivity.class);
                                rememberMe(null, null, false);
                                startActivity(intent);
                                finish();

                            }
                            else  Toast.makeText(MainChangemima.this,"旧密码错误"+true_password,Toast.LENGTH_SHORT).show();
                        }
                        else Toast.makeText(MainChangemima.this,"无此账号,先去注册一个吧",Toast.LENGTH_SHORT).show();
                        cursor.close();
                    }
                }
            }
        });
    }

    private void intiview(){
        helper=DataBaseHelper.getInstance(this);
        db=helper.getWritableDatabase();
        main_Gzhanghao=findViewById(R.id.main_gzhanghao);
        main_Oldmima=findViewById(R.id.main_oldmima);
        main_Newmima=findViewById(R.id.main_newmima);
        main_Gquxiao=findViewById(R.id.main_gquxiao);
        main_Gqueding=findViewById(R.id.main_gqueding);
    }
    public void rememberMe(String name1,String password1,boolean auto1){
        SharedPreferences sp = getSharedPreferences(SPdata,MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();	    //获得Editor
        editor.putString(SPname, name1);					    //将用户的帐号存入Preferences
        editor.putString(SPpassword, password1);					//将密码存入Preferences
        editor.putBoolean(SPauto , auto1);
        editor.commit();
    }
    @Override
    //按两次back键退出
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        //获取按键并比较两次按back的时间大于2s不退出，否则退出
        if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == 0) {
            Intent intent =new Intent(MainChangemima.this,MainActivity.class);
            startActivity(intent);
            finish();
        }
        return super.onKeyDown(keyCode, event);
    }
}