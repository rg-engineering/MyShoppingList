package eu.rg_engineering.myshoppinglist;

import android.content.Context;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


import eu.rg_engineering.myshoppinglist.utils.ItemTouchHelperAdapter;
import eu.rg_engineering.myshoppinglist.utils.OnDeleteShopitemListener;
import eu.rg_engineering.myshoppinglist.utils.OnEditShopitemListener;
import eu.rg_engineering.myshoppinglist.utils.OnEditShopitemListener1;

// Create the basic adapter extending from RecyclerView.Adapter
// Note that we specify the custom ViewHolder which gives us access to our views
public class ShoppingItemsAdapter extends
        RecyclerView.Adapter<ShoppingItemsAdapter.ViewHolder> implements
        Filterable,
        ItemTouchHelperAdapter,
        OnEditShopitemListener1
{
    private String filename = "ShoppingList";
    private  String TAG = "ShoppingItemsAdapter";

    private List<ShoppingItem> mItems;
    private List<ShoppingItem> mItemsAll;

    private ItemTouchHelper mTouchHelper;

    private OnEditShopitemListener editListener;
    private OnDeleteShopitemListener deleteListener;

    private FragmentActivity myParentActivity;
    private int mFilterIdx=0;

    // Pass in the contact array into the constructor
    public ShoppingItemsAdapter(FragmentActivity parent, OnEditShopitemListener editListener, OnDeleteShopitemListener deleteListener) {
        this.editListener = editListener;
        this.deleteListener = deleteListener;
        this.myParentActivity = parent;

        mItems = ShoppingItem.createItemsList(0);
        mItemsAll = ShoppingItem.createItemsList(0);
    }


    @NonNull
    @Override
    public ShoppingItemsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);

        // Inflate the custom layout
        View contactView = inflater.inflate(R.layout.shopping_item, parent, false);

        // Return a new holder instance
        ViewHolder viewHolder = new ViewHolder(contactView,this);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int position) {
// Get the data model based on position
        ShoppingItem item = mItems.get(position);

        // Set item views based on your views and data model
        TextView nametextView = viewHolder.nameTextView;
        nametextView.setText(item.getName());
        TextView counttextView = viewHolder.countTextView;
        counttextView.setText(String.valueOf(item.getCount()));

        TextView unittextView = viewHolder.unitTextView;
        unittextView.setText(String.valueOf(item.getUnit()));

        TextView shoptextView = viewHolder.shopTextView;
        shoptextView.setText(item.getShop());

        TextView categorytextView = viewHolder.categoryTextView;
        categorytextView.setText(item.getCategory());

        /*
        personViewHolder.getView().setOnClickListener(e -> {
            editListener.editItem(mItems.get(position), position);
        });
        */

        CheckBox cbisClosed = viewHolder.isClosed;
        cbisClosed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "clicked 111 ");
            }
        });


    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }

    @Override
    public void onItemMoved(int fromPosition, int toPosition) {

        Log.d(TAG, "item moved, from " + fromPosition + " to " + toPosition);

        //int posFromAll= FindItemInList(mItemsAll,mItems.get(fromPosition).getId());
        int posToAll= FindItemInList(mItemsAll,mItems.get(toPosition).getId());

        ShoppingItem item = mItems.get(fromPosition);
        mItems.remove(item);
        mItemsAll.remove(item);

        mItems.add(toPosition, item);
        mItemsAll.add(posToAll, item);

        notifyItemMoved(fromPosition, toPosition);
        //just inform parent class
        deleteListener.ItemDeleted();
    }

    @Override
    public void onItemSwiped(int position) {

        Log.d(TAG,"item swiped, position " + position);

        int pos = FindItemInList(mItemsAll,mItems.get(position).getId());

        if (pos>-1) {
            mItemsAll.remove(pos);
        }
        mItems.remove(position);

        notifyItemRemoved(position);
        //just inform parent class
        deleteListener.ItemDeleted();
    }


    public void setTouchHelper (ItemTouchHelper touchHelper)
    {
        this.mTouchHelper = touchHelper;
    }

    @Override
    public void editItem(int index) {
        editListener.editItem(mItems.get(index), index);
    }

    public void setFilterIdx(int idx){
        mFilterIdx=idx;
    }

    private String mFilterTextShop="";
    private String mFilterTextCategories="";
    public void setFilterShop(String text){
        mFilterTextShop=text;
    }
    public void setFilterCategories(String text){
        mFilterTextCategories=text;
    }

    @Override
    public Filter getFilter() {
        Log.d(TAG,"getFilter #" + mFilterIdx );

        Filter oRet = null;

        switch (mFilterIdx)
        {
            case 1:
                oRet= filterShop;
                break;
            case 2:
                oRet= filterCategories;
                break;
            case 3:
                oRet= filterShopCategories;
                break;
            default:
                oRet= filterItemname;
                break;

        }

        return oRet;
    }

    Filter filterItemname = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {

            List<ShoppingItem> filteredList = new ArrayList<>();

            if (constraint.toString().isEmpty()){

                Log.d(TAG,"no filter set " + mItemsAll.size());

                filteredList.addAll(mItemsAll);

            } else {

                Log.d(TAG,"filter set " + constraint.toString() + " " + mItemsAll.size() );
                

                for (ShoppingItem item:mItemsAll) {

                    Log.d(TAG,"compare " +  item.getName().toLowerCase()  + " ?= " + constraint.toString().toLowerCase());

                    if (item.getName().toLowerCase().contains(constraint.toString().toLowerCase())){
                        filteredList.add(item);
                    }
                }
            }

            FilterResults filterResults = new FilterResults();
            filterResults.values = filteredList;
            return filterResults;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            mItems.clear();

            mItems.addAll((Collection<? extends ShoppingItem>) results.values);

            notifyDataSetChanged();
        }
    };

    Filter filterShop = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {

            List<ShoppingItem> filteredList = new ArrayList<>();

            if (constraint.toString().isEmpty()) {

                Log.d(TAG, "no filter set " + mItemsAll.size());

                filteredList.addAll(mItemsAll);

            } else {

                Log.d(TAG, "filter set " + constraint.toString() + " " + mItemsAll.size());

                for (ShoppingItem item : mItemsAll) {

                    Log.d(TAG, "compare " + item.getShop().toLowerCase() + " ?= " + constraint.toString().toLowerCase());

                    if (item.getShop().toLowerCase().contains(constraint.toString().toLowerCase())) {
                        filteredList.add(item);
                    }
                }
            }

            FilterResults filterResults = new FilterResults();
            filterResults.values = filteredList;
            return filterResults;
        }
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            mItems.clear();

            mItems.addAll((Collection<? extends ShoppingItem>) results.values);

            notifyDataSetChanged();
        }
    };

    Filter filterCategories = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {

            List<ShoppingItem> filteredList = new ArrayList<>();

            if (constraint.toString().isEmpty()) {

                Log.d(TAG, "no filter set " + mItemsAll.size());

                filteredList.addAll(mItemsAll);

            } else {

                Log.d(TAG, "filter set " + constraint.toString() + " " + mItemsAll.size());

                for (ShoppingItem item : mItemsAll) {

                    Log.d(TAG, "compare " + item.getCategory().toLowerCase() + " ?= " + constraint.toString().toLowerCase());

                    if (item.getCategory().toLowerCase().contains(constraint.toString().toLowerCase())) {
                        filteredList.add(item);
                    }
                }
            }

            FilterResults filterResults = new FilterResults();
            filterResults.values = filteredList;
            return filterResults;
        }
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            mItems.clear();

            mItems.addAll((Collection<? extends ShoppingItem>) results.values);

            notifyDataSetChanged();
        }
    };

    Filter filterShopCategories = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {

            List<ShoppingItem> filteredList1 = new ArrayList<>();
            List<ShoppingItem> filteredList2 = new ArrayList<>();

            if (mFilterTextShop.isEmpty() && mFilterTextCategories.isEmpty()) {

                Log.d(TAG, "no filter set " + mItemsAll.size());

                filteredList2.addAll(mItemsAll);

            } else {

                Log.d(TAG, "filter set " + mFilterTextShop + " " +  mFilterTextCategories);

                if (!mFilterTextShop.isEmpty()) {
                    for (ShoppingItem item : mItemsAll) {

                        Log.d(TAG, "compare " + item.getShop().toLowerCase() + " ?= " + mFilterTextShop.toLowerCase());

                        if (item.getShop().toLowerCase().contains(mFilterTextShop.toLowerCase())) {
                            filteredList1.add(item);
                        }
                    }
                }
                else {
                    filteredList1.addAll(mItemsAll);
                }

                if (!mFilterTextCategories.isEmpty()) {
                    for (ShoppingItem item : filteredList1) {

                        Log.d(TAG, "compare " + item.getCategory().toLowerCase() + " ?= " + mFilterTextCategories.toLowerCase());

                        if (item.getCategory().toLowerCase().contains(mFilterTextCategories.toLowerCase())) {
                            filteredList2.add(item);
                        }
                    }
                }
                else {
                    filteredList2.addAll(filteredList1);
                }

            }

            FilterResults filterResults = new FilterResults();
            filterResults.values = filteredList2;
            return filterResults;
        }
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            mItems.clear();

            mItems.addAll((Collection<? extends ShoppingItem>) results.values);

            notifyDataSetChanged();
        }
    };


    // Provide a direct reference to each of the views within a data item
    // Used to cache the views within the item layout for fast access
    public class ViewHolder extends RecyclerView.ViewHolder implements
            View.OnTouchListener,

            GestureDetector.OnGestureListener
    {
        // Your holder should contain a member variable
        // for any view that will be set as you render a row
        public TextView nameTextView;
        public TextView countTextView;
        public TextView unitTextView;
        public TextView shopTextView;
        public TextView categoryTextView;
        public CheckBox isClosed;

        private OnEditShopitemListener1 editListener;
        GestureDetector mGestureDetector;

        // We also create a constructor that accepts the entire item row
        // and does the view lookups to find each subview
        public ViewHolder(View itemView, OnEditShopitemListener1 editListener) {
            // Stores the itemView in a public final member variable that can be used
            // to access the context from any ViewHolder instance.
            super(itemView);

            nameTextView = (TextView) itemView.findViewById(R.id.item_name);
            countTextView = (TextView) itemView.findViewById(R.id.item_count);
            unitTextView = (TextView) itemView.findViewById(R.id.item_unit);
            shopTextView = (TextView) itemView.findViewById(R.id.item_shop);
            categoryTextView = (TextView) itemView.findViewById(R.id.item_category);
            isClosed = (CheckBox) itemView.findViewById((R.id.cbDone));

            mGestureDetector = new GestureDetector(itemView.getContext(),this);

            this.editListener=editListener;

            itemView.setOnTouchListener(this);
        }

        @Override
        public boolean onDown(MotionEvent e) {
            return false;
        }

        @Override
        public void onShowPress(MotionEvent e) {

        }

        @Override
        public boolean onSingleTapUp(MotionEvent e) {
            Log.d(TAG,"onSingleTapUp position " + this.getAdapterPosition());

            editListener.editItem(getAdapterPosition());
            return true;
        }

        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            return false;
        }

        @Override
        public void onLongPress(MotionEvent e) {
            mTouchHelper.startDrag(this);
        }

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            return false;
        }



        @Override
        public boolean onTouch(View v, MotionEvent event) {
            mGestureDetector.onTouchEvent(event);
            return true;
        }


    }


    public void LoadData() {

        Log.d(TAG,"load data ");

        readFromFile(filename);

        Log.d(TAG,"data loaded,  " + mItemsAll.size() + " entries");
    }

    public void SaveData() {
        Log.d(TAG,"save date ");
        String Contents = "";
        try {

            //File oriFile = new File(getFilesDir(), filename);

            //OutputStream outStream = new FileOutputStream(oriFile);

            for (int i =0; i< mItemsAll.size(); i++) {
                Contents += mItemsAll.get(i).Serialize(true);
            }

            writeToFile(Contents,filename);

        }
        catch (Exception ex){
            Log.d(TAG,"exception in save file " + ex.toString());
        }
    }


    private void writeToFile(String data,String filename) {
        try {
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(myParentActivity.openFileOutput(filename, Context.MODE_PRIVATE));
            outputStreamWriter.write(data);
            outputStreamWriter.close();
        }
        catch (IOException e) {
            Log.e("Exception", "File write failed: " + e.toString());
        }


    }

    private String readFromFile(String filename) {

        String ret = "";

        try {
            InputStream inputStream = myParentActivity.openFileInput(filename);

            if ( inputStream != null ) {
                InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
                String receiveString = "";
                //StringBuilder stringBuilder = new StringBuilder();

                while ( (receiveString = bufferedReader.readLine()) != null ) {
                    //stringBuilder.append("\n").append(receiveString);

                    ShoppingItem item = new ShoppingItem(receiveString);

                    mItems.add(item);
                    mItemsAll.add(item);
                }

                inputStream.close();
                //ret = stringBuilder.toString();
            }
        }
        catch (FileNotFoundException e) {
            Log.e(TAG, "File not found: " + e.toString());
        } catch (IOException e) {
            Log.e(TAG, "Can not read file: " + e.toString());
        }


        return ret;
    }

    public String GetSerializedData()
    {
        String sRet="";

        for (int i =0; i< mItems.size(); i++) {
            sRet += mItems.get(i).Serialize(false);
        }
        return sRet;
    }

    public void ChangeItem(int index, ShoppingItem item)
    {
        Log.d(TAG,"change item " + item.getName() + " " + item.getId());
        mItems.set(index, item);

        int pos = FindItemInList(mItemsAll, item.getId());

        if (pos > -1) {
            mItemsAll.set(pos, item);
        }


    }

    public void AddItem(ShoppingItem item)
    {
        Log.d(TAG,"add item " + item.getName());

        mItems.add(item);
        mItemsAll.add(item);
    }


    private int FindItemInList(List<ShoppingItem> list, String id){
        int nRet=-1;

        try {
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {

                    Log.d(TAG, "check item " + list.get(i).getName() + " " + list.get(i).getId() + " =? " + id);

                    if (list.get(i).getId().toLowerCase().contains(id.toLowerCase())) {

                        Log.d(TAG, "item found at " + i);
                        nRet = i;
                    }
                }
            }
        }
        catch (Exception ex){
            Log.e(TAG, "exception in FindItemInList " + ex.toString());
        }
        return nRet;
    }

}
