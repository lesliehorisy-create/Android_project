package ee.example.activity_fragmenttabhost;


import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public  class DataBaseHelper extends SQLiteOpenHelper {
    private static DataBaseHelper instance;
    private static String CREATE_USERS="create table users"
            +"(id integer primary key autoincrement,"
            +"name text,"
            +"password text)";
    private static final String CREATE_SCENIC = "create table scenic_spots ("
            + "id integer primary key autoincrement,"
            + "title text,"
            + "content_title text,"
            + "description text,"
            + "image_uri text,"
            + "image_res_id integer,"
            + "latitude real,"
            + "longitude real)";


    public DataBaseHelper(@Nullable Context context, @Nullable String name, @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {

        sqLiteDatabase.execSQL(CREATE_USERS);
        sqLiteDatabase.execSQL(CREATE_SCENIC);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        // 简单升级逻辑：如果从旧版本升级到包含景点表的版本，创建表
        if (i < 3 && i1 >= 3) {
            sqLiteDatabase.execSQL(CREATE_SCENIC);
        }
    }

    public static DataBaseHelper getInstance(Context context){
        if(instance==null)
        instance =new DataBaseHelper(context,"travel.db",null,3);
        return instance;
    }
}