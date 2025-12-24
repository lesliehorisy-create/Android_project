package ee.example.activity_fragmenttabhost;

import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;
import android.os.Bundle;
import android.view.View;

public class Data {

    public static Boolean sta_dl=true;
    public static Boolean sta_np=false;
    public static String sta_name;
    public static String sta_password;
    public static int sat_con=0;
    public static ArrayList<Integer> images = new ArrayList<Integer>();
    public static void initView()
  {


      images.add(R.drawable.fj1);
      images.add(R.drawable.fj2);
      images.add(R.drawable.fj3);
      images.add(R.drawable.fj4);
      images.add(R.drawable.fj5);




    /*imageTitle.add("西柏坡");
    imageTitle.add("2");
    imageTitle.add("3");
    imageTitle.add("4");
    imageTitle.add("5");
    imageTitle.add("6");*/

  }
}