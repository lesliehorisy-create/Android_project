package ee.example.activity_fragmenttabhost;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

public class Data2 {

    private String new_title;
    private String new_content;
    private String content_title;
    private String imageUri;
    private @DrawableRes int imageResId;
    private double latitude;
    private double longitude;
    private long id;

    public Data2(String new_title, String content_title, String new_content) {
        this(new_title, content_title, new_content, 0);
    }

    public Data2(String new_title, String content_title, String new_content, @DrawableRes int imageResId) {
        this.new_title = new_title;
        this.new_content = new_content;
        this.content_title = content_title;
        this.imageResId = imageResId;
    }

    public Data2(String new_title, String content_title, String new_content, String imageUri, double latitude, double longitude) {
        this.new_title = new_title;
        this.new_content = new_content;
        this.content_title = content_title;
        this.imageUri = imageUri;
        this.imageResId = 0;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getNew_title() {
        return new_title;
    }

    public String getContent_title() {
        return content_title;
    }

    public String getNew_content() {
        return new_content;
    }

    public void setNew_title(String new_title) {
        this.new_title = new_title;
    }

    public void setNew_content(String new_content) {
        this.new_content = new_content;
    }

    public @DrawableRes int getImageResId() {
        return imageResId;
    }

    public void setImageResId(@DrawableRes int imageResId) {
        this.imageResId = imageResId;
    }

    public @Nullable String getImageUri() {
        return imageUri;
    }

    public void setImageUri(@Nullable String imageUri) {
        this.imageUri = imageUri;
    }

    public boolean hasLocalImage() {
        return imageUri != null && !imageUri.isEmpty();
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}
