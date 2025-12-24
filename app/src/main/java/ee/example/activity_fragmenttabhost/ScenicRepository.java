package ee.example.activity_fragmenttabhost;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;

/**
 * Central place to manage scenic spot data so new uploads immediately reflect across UI.
 */
public final class ScenicRepository {

    private static final ArrayList<Data2> scenicSpots = new ArrayList<>();
    private static boolean initialized = false;

    private ScenicRepository() {
        // no-op
    }

    public static synchronized ArrayList<Data2> getScenicSpots(Context context) {
        if (!initialized) {
            // 先从数据库加载用户上传的景点；如果数据库为空则使用默认示例
            loadFromDb(context);
            if (scenicSpots.isEmpty()) {
                seedDefaults(context);
            }
            initialized = true;
        }
        return scenicSpots;
    }

    public static synchronized void addScenicSpot(Data2 data2) {
        // 保留向内存列表添加的旧方法（不带上下文）。
        scenicSpots.add(0, data2);
    }

    public static synchronized void addScenicSpot(Context context, Data2 data2) {
        // 将景点保存到数据库后再插入内存列表顶部
        try {
            SQLiteDatabase db = DataBaseHelper.getInstance(context).getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("title", data2.getNew_title());
            values.put("content_title", data2.getContent_title());
            values.put("description", data2.getNew_content());
            values.put("image_uri", data2.getImageUri());
            values.put("image_res_id", data2.getImageResId());
            values.put("latitude", data2.getLatitude());
            values.put("longitude", data2.getLongitude());
            long rowId = db.insert("scenic_spots", null, values);
            if (rowId != -1) {
                data2.setId(rowId);
            }
        } catch (Exception e) {
            // 忽略数据库写入失败，仍然把内容加入内存以便立即可见
            e.printStackTrace();
        }
        scenicSpots.add(0, data2);
    }

    private static void loadFromDb(Context context) {
        scenicSpots.clear();
        Cursor cursor = null;
        try {
            SQLiteDatabase db = DataBaseHelper.getInstance(context).getReadableDatabase();
            cursor = db.rawQuery("SELECT id,title,content_title,description,image_uri,image_res_id,latitude,longitude FROM scenic_spots ORDER BY id DESC", null);
            while (cursor != null && cursor.moveToNext()) {
                long id = cursor.getLong(0);
                String title = cursor.getString(1);
                String contentTitle = cursor.getString(2);
                String description = cursor.getString(3);
                String imageUri = cursor.getString(4);
                int imageResId = cursor.getInt(5);
                double lat = 0.0;
                double lon = 0.0;
                try { lat = cursor.getDouble(6); } catch (Exception ignored) {}
                try { lon = cursor.getDouble(7); } catch (Exception ignored) {}
                Data2 spot = new Data2(title, contentTitle, description, imageUri, lat, lon);
                spot.setImageResId(imageResId);
                spot.setId(id);
                scenicSpots.add(spot);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public static synchronized boolean deleteScenicSpot(Context context, long id) {
        if (id <= 0) return false;
        boolean removedFromDb = false;
        try {
            SQLiteDatabase db = DataBaseHelper.getInstance(context).getWritableDatabase();
            int deleted = db.delete("scenic_spots", "id = ?", new String[]{String.valueOf(id)});
            removedFromDb = deleted > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 从内存列表中移除
        for (int i = 0; i < scenicSpots.size(); i++) {
            Data2 d = scenicSpots.get(i);
            if (d != null && d.getId() == id) {
                scenicSpots.remove(i);
                break;
            }
        }
        return removedFromDb;
    }

    public static synchronized Data2 getScenicSpotById(Context context, long id) {
        if (!initialized) {
            getScenicSpots(context);
        }
        for (Data2 d : scenicSpots) {
            if (d != null && d.getId() == id) return d;
        }
        return null;
    }

    private static void seedDefaults(Context context) {
        scenicSpots.clear();
        // 保留真实示例景点，移除占位“精选景点”列表，用户上传内容将持久化到数据库后再加载
        scenicSpots.add(new Data2("承德避暑山庄", "承德避暑山庄", context.getString(R.string.con11), R.drawable.bishu));
    }
}

