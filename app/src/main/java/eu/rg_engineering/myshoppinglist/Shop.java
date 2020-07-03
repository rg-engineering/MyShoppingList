package eu.rg_engineering.myshoppinglist;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.Date;

public class Shop implements Parcelable {

    private String mName;



    private String TAG = "Shop";

    public Shop(String name, String dummy) {
        mName = name;
    }

    public Shop(String serialised) {
        //Item 1
        String[] separated = serialised.split(",");

        if (separated.length == 1) {
            mName = separated[0];

        } else {
            mName = "unbekannt";
        }


    }

    protected Shop(Parcel in) {
        mName = in.readString();

    }

    public static final Creator<Shop> CREATOR = new Creator<Shop>() {
        @Override
        public Shop createFromParcel(Parcel in) {
            return new Shop(in);
        }

        @Override
        public Shop[] newArray(int size) {
            return new Shop[size];
        }
    };

    public String getName() {
        return mName;
    }



    public void setName(String name) {mName=name;}



    private static int lastItemId = 0;

    public static ArrayList<Shop> createShops(int numItems) {
        ArrayList<Shop> shops = new ArrayList<Shop>();


        for (int i = 1; i <= numItems; i++) {
            shops.add(new Shop("Shop","dummy"));
        }

        return shops;
    }

    public String Serialize(){
        return mName +System.getProperty("line.separator");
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

