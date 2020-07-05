package eu.rg_engineering.myshoppinglist;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.Date;

public class ShoppingItem implements Parcelable {

    private String mName;
    private int mCount;
    private Date mAdded;
    private String mAddedBy;
    private String mShop;
    private String mCategory;



    private String TAG = "ShoppingItem";

    public ShoppingItem(String name, int count) {
        mName = name;
        mCount = count;
        mAdded = new Date();
        mAddedBy = "";
        mShop = "";
        mCategory="";

    }

    public ShoppingItem(String serialised) {
        //Item 1,12
        String[] separated = serialised.split(",");

        if (separated.length == 2) {
            mName = separated[0];
            mCount = Integer.parseInt(separated[1]);
        } else {
            mName = "unbekannt";
            mCount = 1;
        }
        mAdded = new Date();
        mAddedBy = "";

    }

    protected ShoppingItem(Parcel in) {
        mName = in.readString();
        mCount = in.readInt();
    }

    public static final Creator<ShoppingItem> CREATOR = new Creator<ShoppingItem>() {
        @Override
        public ShoppingItem createFromParcel(Parcel in) {
            return new ShoppingItem(in);
        }

        @Override
        public ShoppingItem[] newArray(int size) {
            return new ShoppingItem[size];
        }
    };

    public String getName() {
        return mName;
    }
    public int getCount() {
        return mCount;
    }


    public void setName(String name) {mName=name;}

    public void setCount(String count) {
        try {
            mCount = Integer.parseInt(count);
        } catch (NumberFormatException e) {
            mCount = 1;
        }
    }


    public void setCount(Integer count) {mCount = count;}


    private static int lastItemId = 0;

    public static ArrayList<ShoppingItem> createItemsList(int numItems) {
        ArrayList<ShoppingItem> items = new ArrayList<ShoppingItem>();


        for (int i = 1; i <= numItems; i++) {
            items.add(new ShoppingItem("Item " + ++lastItemId, 12));
        }

        return items;
    }

    public String Serialize(){
        return mName + "," + String.valueOf(mCount)+System.getProperty("line.separator");
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mName);
        dest.writeInt(mCount);

    }
}