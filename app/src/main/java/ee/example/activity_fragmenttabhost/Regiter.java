package ee.example.activity_fragmenttabhost;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Regiter extends AppCompatActivity {
    private EditText name;
    private EditText password;
    private Button queren;
    private Button quxiao;
    private DataBaseHelper dbHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.regiter);
        dbHelper=DataBaseHelper.getInstance(this);
        iniview();
        quxiao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        queren.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String Name= name.getText().toString();
                String Password= password.getText().toString();
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                if(Name.equals("")){
                    Toast.makeText(Regiter.this,"账号不能为空",Toast.LENGTH_SHORT).show();
                }
                else {
                    if(Password.equals("")){
                        Toast.makeText(Regiter.this,"密码不能为空",Toast.LENGTH_SHORT).show();
                    }
                    else{
                        Cursor cursor = db.rawQuery("select name from users where name=? ", new String[]{Name});
                        //用户是否存在
                        if (cursor.moveToNext()){
                            Toast.makeText(Regiter.this,"该用户已经存在",Toast.LENGTH_SHORT).show();
                            cursor.close();
                        }else{
                            db.execSQL("insert into users(name,password)values(?,?)", new String[]{Name, Password});
                            Toast.makeText(Regiter.this,"注册成功",Toast.LENGTH_SHORT).show();
                            cursor.close();
                            finish();
                        }
                    }
                }
            }
        });
    }

    private void iniview(){
        name=findViewById(R.id.zhanghao);
        password=findViewById(R.id.mima);
        queren=findViewById(R.id.queding);
        quxiao=findViewById(R.id.quxiao);
    }
}