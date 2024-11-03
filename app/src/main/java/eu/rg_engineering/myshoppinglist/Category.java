package eu.rg_engineering.myshoppinglist;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;

public class Category implements Parcelable {

    private String mName;



    //private final String TAG = "Category";

    public Category(String name, String dummy) {
        mName = name;
    }

    public Category(String serialised) {
        //Item 1
        String[] separated = serialised.split(",");

        if (separated.length == 1) {
            mName = separated[0];

        } else {
            mName = "unbekannt";
        }


    }

    protected Category(Parcel in) {
        mName = in.readString();

    }

    public static final Creator<Category> CREATOR = new Creator<Category>() {
        @Override
        public Category createFromParcel(Parcel in) {
            return new Category(in);
        }

        @Override
        public Category[] newArray(int size) {
            return new Category[size];
        }
    };

    public String getName() {
        return mName;
    }



    public void setName(String name) {mName=name;}



    //private static final int lastItemId = 0;

    public static ArrayList<Category> createCategories(int numItems) {
        ArrayList<Category> categories = new ArrayList<>();


        for (int i = 1; i <= numItems; i++) {
            categories.add(new Category("Category", "dummy"));
        }

        return categories;
    }

    public String Serialize(){
        return mName + System.lineSeparator();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mName);


    }
}
