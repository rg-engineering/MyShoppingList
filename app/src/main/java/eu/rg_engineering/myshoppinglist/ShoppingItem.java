package eu.rg_engineering.myshoppinglist;

import java.util.ArrayList;

public class ShoppingItem {

    private String mName;
    private int mCount;

    public ShoppingItem(String name, int count) {
        mName = name;
        mCount = count;
    }

    public String getName() {
        return mName;
    }

    public int getCount() {
        return mCount;
    }

    private static int lastItemId = 0;

    public static ArrayList<ShoppingItem> createItemsList(int numItems) {
        ArrayList<ShoppingItem> items = new ArrayList<ShoppingItem>();

        for (int i = 1; i <= numItems; i++) {
            items.add(new ShoppingItem("Item " + ++lastItemId, 12));
        }

        return items;
    }


}
