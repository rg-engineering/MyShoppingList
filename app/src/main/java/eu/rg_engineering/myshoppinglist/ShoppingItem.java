package eu.rg_engineering.myshoppinglist;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.UUID;


public class ShoppingItem implements Parcelable {

    private String mName;
    private int mCount;
    private Date mAdded;
    private String mAddedBy;
    private String mShop;
    private String mCategory;
    private String mUnit;
    private String mID;
    private Boolean mIsClosed;

    private String TAG = "ShoppingItem";

    public ShoppingItem(String name, int count) {
        mName = name;
        mCount = count;
        mAdded = new Date();
        mAddedBy = "";
        mShop = "";
        mCategory="";
        mUnit="";
        mIsClosed=false;
        mID = UUID.randomUUID().toString();



    }

    public ShoppingItem(String serialised) {
        //Item 1,12
        String[] separated = serialised.split(",");

        mID="";
        if (separated.length >= 2) {
            mName = separated[0];
            try {
                mCount = Integer.parseInt(separated[1]);
            } catch (NumberFormatException ex) {
                Log.v(TAG, "Exception in ShoppingItem (parseInt) " + ex.getLocalizedMessage());
                mCount=1;
            }

            if (separated.length >= 4) {

                mAdded = ConvertString2Date(separated[2]);

                mAddedBy = separated[3];

                if (separated.length >= 6) {
                    mShop = separated[4];
                    mCategory = separated[5];

                    if (separated.length >= 7) {
                        mUnit = separated[6];

                        if (separated.length >= 8) {
                            mID = separated[7];

                            if (separated.length >= 9) {
                                try {
                                    mIsClosed = Boolean.parseBoolean(separated[8]);
                                } catch (Exception ex) {
                                    Log.v(TAG, "Exception in ShoppingItem (parseBoolean) " + ex.getLocalizedMessage());
                                }
                            }
                        }
                    }
                }
            }
        } else {
            mName = "unbekannt";
            mCount = 1;
        }
        if (mID == null || mID.isEmpty() || mID.length()<6){
            mID = UUID.randomUUID().toString();
        }
        if (mIsClosed==null){
            mIsClosed=false;
        }
        if (mUnit==null){
            mUnit="Stk";
        }
        if (mShop==null){
            mShop="egal";
        }
        if(mCategory==null){
            mCategory="egal";
        }
        if(mCount<0){
            mCount=0;
        }
        if(mAdded==null){
            mAdded=new Date();
        }
    }





    protected ShoppingItem(Parcel in) {
        mName = in.readString();
        mCount = in.readInt();

        mAdded = ConvertString2Date(in.readString());

        mAddedBy = in.readString();

        mShop = in.readString();
        mCategory = in.readString();
        mUnit = in.readString();
        mID = in.readString();

        try {
            mIsClosed = Boolean.parseBoolean(in.readString());
        } catch (Exception ex) {
            Log.v(TAG, "Exception in ShoppingItem (parseBoolean) " + ex.getLocalizedMessage());
        }
    }

    private Date ConvertString2Date(String sDate)
    {
        Date oDate= new Date();
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy'T'HH:mm");
            oDate = dateFormat.parse(sDate);
        } catch (ParseException ex) {
            Log.v(TAG, "Exception in ConvertString2Date " + ex.getLocalizedMessage());
        }

        return oDate;
    }

    private String ConvertDate2String(Date oDate) {
        String sDate = "";
        try {

            if (oDate==null) {
                oDate=new Date();
                Log.e(TAG, "date is null, creating new date ");
            }
            oDate.toString();
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy'T'HH:mm");
            sDate = dateFormat.format(oDate);

        } catch (Exception ex) {
            Log.e(TAG, "Exception in ConvertString2Date " + ex.getLocalizedMessage());
        }

        return sDate;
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

    public String getName() {return mName;}
    public String getShop() {
        if (mShop!=null){
            return mShop;
        }
        else {
            return "";
        }
    }
    public String getCategory() {
        if (mCategory!=null){
            return mCategory;
        }
        else {
            return "";
        }
    }
    public String getUnit() {
        if (mUnit!=null) {
            return mUnit;
        }
        else {
            return "";
        }
    }
    public int getCount() {return mCount;}
    public Date getAdded() { return mAdded;}
    public String getAddedBy() { return mAddedBy;}
    public String getId()  { return mID; }

    public Boolean getIsClosed()  { return mIsClosed; }

    public void setName(String name) {mName=name;}
    public void setShop(String name) {mShop=name;}
    public void setCategory(String name) {mCategory=name;}
    public void setUnit(String name) {mUnit=name;}
    public void setAdded(Date added) {mAdded=added;}
    public void setAddedBy(String addedBy) {mAddedBy=addedBy;}

    public void setIsClosed(Boolean val) {mIsClosed=val;}

    public void setCount(String count) {
        try {
            mCount = Integer.parseInt(count);
        } catch (NumberFormatException e) {
            mCount = 1;
        }
    }

    public void setID(String id) {mID=id;}

    public void setCount(Integer count) {mCount = count;}


    private static int lastItemId = 0;

    public static ArrayList<ShoppingItem> createItemsList(int numItems) {
        ArrayList<ShoppingItem> items = new ArrayList<ShoppingItem>();


        for (int i = 1; i <= numItems; i++) {
            items.add(new ShoppingItem("Item " + ++lastItemId, 12));
        }

        return items;
    }

    public String Serialize2() {
        String sRet="";
        sRet += String.valueOf(mCount);
        sRet += " ";
        if (mUnit!="null") {
            sRet += mUnit;
            sRet += " ";
        }
        sRet += mName;
        sRet += System.getProperty("line.separator");
        return sRet ;
    }

    public String Serialize(Boolean all) {
        String sRet=mName;
        sRet += "," + String.valueOf(mCount);

        if (all) {
            sRet += "," + ConvertDate2String(mAdded);
            sRet += "," + mAddedBy;
            sRet += "," + mShop;
            sRet += "," + mCategory;
            sRet += "," + mUnit;
            sRet += "," + mID;
            sRet += "," + mIsClosed.toString();
        }
        sRet += System.getProperty("line.separator");
        return sRet ;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mName);
        dest.writeInt(mCount);
        if (mAdded!=null) {
            dest.writeString(ConvertDate2String(mAdded));
        }
        else {
            dest.writeString("");
        }
        dest.writeString(mAddedBy);

        dest.writeString(mShop);
        dest.writeString(mCategory);
        dest.writeString(mUnit);
        dest.writeString(mID);
        dest.writeString(mIsClosed.toString());

    }
}