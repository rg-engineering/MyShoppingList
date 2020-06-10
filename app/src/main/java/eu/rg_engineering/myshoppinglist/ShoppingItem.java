package eu.rg_engineering.myshoppinglist;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;

public class ShoppingItem implements Parcelable {

    private String mName;
    private int mCount;

    public ShoppingItem(String name, int count) {
        mName = name;
        mCount = count;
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
    public void setCount(String count) {mCount = Integer.parseInt(count);}
    public void setCount(Integer count) {mCount = count;}



    private static int lastItemId = 0;

    public static ArrayList<ShoppingItem> createItemsList(int numItems) {
        ArrayList<ShoppingItem> items = new ArrayList<ShoppingItem>();

        for (int i = 1; i <= numItems; i++) {
            items.add(new ShoppingItem("Item " + ++lastItemId, 12));
        }

        return items;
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
