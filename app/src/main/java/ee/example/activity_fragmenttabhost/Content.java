package ee.example.activity_fragmenttabhost;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

public class Content extends AppCompatActivity {
 private ImageView imageView1;
 private TextView textView1,textView2;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_content);
        intidata();
        if(Data.sat_con==0){
            imageView1.setImageResource(R.drawable.jinianguan);
            textView1.setText(R.string.con1);
            textView2.setText(R.string.con11);
        }
        else if(Data.sat_con==1){
            imageView1.setImageResource(R.drawable.jinian2);
            textView1.setText(R.string.con2);
            textView2.setText(R.string.con22);
        }
    }

    private void intidata(){
        imageView1=(ImageView)findViewById(R.id.conImage1);
        textView1=findViewById(R.id.conText1);
        textView2=findViewById(R.id.conText2);
    }
}