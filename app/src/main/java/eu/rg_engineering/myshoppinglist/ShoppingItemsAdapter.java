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
import android.widget.Toast;

import androidx.annotation.NonNull;

import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

//import eu.rg_engineering.myshoppinglist.ui.shops.ShopsFragment;
import eu.rg_engineering.myshoppinglist.utils.ItemTouchHelperAdapter;
import eu.rg_engineering.myshoppinglist.utils.OnChangeShopitemListener;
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

    private final String TAG = "ShoppingItemsAdapter";
    private final List<ShoppingItem> mItems;
    private final List<ShoppingItem> mItemsAll;
    private ItemTouchHelper mTouchHelper;
    private final OnEditShopitemListener editListener;
    private final OnDeleteShopitemListener deleteListener;
    private final OnChangeShopitemListener changeListener;
    Context mContext;
    ShoppingItemsAdapterListener mCommunication;
    private int mFilterIdx=0;

    public interface ShoppingItemsAdapterListener {
        void messageFromShoppingItemsAdapter(String msg, String item, int position);
    }

    // Pass in the contact array into the constructor
    public ShoppingItemsAdapter(List<ShoppingItem> items, OnEditShopitemListener editListener, OnDeleteShopitemListener deleteListener, OnChangeShopitemListener changeListener) {
        this.editListener = editListener;
        this.deleteListener = deleteListener;
        this.changeListener = changeListener;

        mItemsAll = items;
        mItems = ShoppingItem.createItemsList(0);
        UpdateData();

    }


    public void UpdateData(){

        mItems.clear();
        //todo filter beachten???
        mItems.addAll(mItemsAll);
    }

    @NonNull
    @Override
    public ShoppingItemsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);

        // Inflate the custom layout
        View itemView = inflater.inflate(R.layout.shopping_item, parent, false);

        // Return a new holder instance
        return new ViewHolder(itemView, this);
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
        cbisClosed.setChecked(item.getIsClosed());
        cbisClosed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPos = viewHolder.getBindingAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION) {

                    String sId=mItems.get(currentPos).getId();
                    Log.d(TAG, "clicked 111 " + currentPos + " / " + sId);

                    if (currentPos>-1 && currentPos< mItems.size() && !sId.isEmpty()) {


                        int pos = FindItemInList(mItemsAll,sId );

                        if (pos > -1) {
                            boolean newValue;
                            newValue = !mItems.get(currentPos).getIsClosed();
                            cbisClosed.setChecked(newValue);
                            mItems.get(currentPos).setIsClosed(newValue);


                            mItemsAll.get(pos).setIsClosed(newValue);

                            if (changeListener != null) {
                                changeListener.itemClosed(pos, newValue);
                            }
                        }
                    }
                    else{
                        Log.e(TAG, "currentpos out of range, max: " + mItems.size());

                    }
                }
            }
        });


    }

    @Override
    public int getItemCount() {
        int cnt=0;

        if (mItems!=null){
            cnt=mItems.size();
        }

        return cnt;
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);

        Log.d(TAG, "onAttachedToRecyclerView");

        Context context = recyclerView.getContext();
        mCommunication = (ShoppingItemsAdapterListener) context;
        mContext = context;
    }

    @Override
    public void onItemMoved(int fromPosition, int toPosition) {

        Log.d(TAG, "item moved, from " + fromPosition + " to " + toPosition);

        //int posFromAll= FindItemInList(mItemsAll,mItems.get(fromPosition).getId());
        int posToAll= FindItemInList(mItemsAll,mItems.get(toPosition).getId());

        ShoppingItem item = mItems.get(fromPosition);

        RemoveItem(item, true);

        mItems.add(toPosition, item);
        mItemsAll.add(posToAll, item);

        notifyItemMoved(fromPosition, toPosition);
        //just inform parent class
        if (deleteListener!=null) {
            deleteListener.ItemDeleted();
        }
    }

    //todo open dialog to undo
    private void RemoveItem(ShoppingItem item, boolean bothList){
        mItems.remove(item);
        if (bothList) {
            mItemsAll.remove(item);
        }
    }
    //todo open dialog to undo
    private void RemoveItemOnPos(int position) {
        //int pos = FindItemInList(mItemsAll, mItems.get(position).getId());
        //if (pos > -1) {
        //    mItemsAll.remove(pos);
        //}
        String item = mItems.get(position).getName();
        String text = item + " deleted";
        mCommunication.messageFromShoppingItemsAdapter(text, item, position);
        //mItems.remove(position);

    }

    public void RemoveItemOnPosAfterConfirmation(int position) {
        int pos = FindItemInList(mItemsAll, mItems.get(position).getId());
        if (pos > -1) {
            mItemsAll.remove(pos);
        }
        String item = mItems.get(position).getName();
        String text = item + " deleted";

        mItems.remove(position);

        notifyItemRemoved(position);
        //just inform parent class
        if (deleteListener!=null) {
            deleteListener.ItemDeleted();
        }

        mCommunication.messageFromShoppingItemsAdapter(text, item, -22);

    }

    public void Nothing2Delete(){
        notifyDataSetChanged();
    }

    @Override
    public void onItemSwiped(int position) {

        Log.d(TAG,"item swiped, position " + position);



        RemoveItemOnPos(position);

        /*
        notifyItemRemoved(position);
        //just inform parent class
        if (deleteListener!=null) {
            deleteListener.ItemDeleted();
        }

         */
    }


    public void setTouchHelper (ItemTouchHelper touchHelper)
    {
        this.mTouchHelper = touchHelper;
    }

    @Override
    public void editItem(int index) {
        if (editListener!=null) {
            editListener.editItem(mItems.get(index), index);
        }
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

        Filter oRet;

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

                Log.d(TAG,"filter set " + constraint + " " + mItemsAll.size() );
                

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

                Log.d(TAG, "filter set " + constraint + " " + mItemsAll.size());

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

                Log.d(TAG, "filter set " + constraint + " " + mItemsAll.size());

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

        private final OnEditShopitemListener1 editListener;
        GestureDetector mGestureDetector;

        // We also create a constructor that accepts the entire item row
        // and does the view lookups to find each subview
        public ViewHolder(View itemView, OnEditShopitemListener1 editListener) {
            // Stores the itemView in a public final member variable that can be used
            // to access the context from any ViewHolder instance.
            super(itemView);

            nameTextView = itemView.findViewById(R.id.item_name);
            countTextView = itemView.findViewById(R.id.item_count);
            unitTextView = itemView.findViewById(R.id.item_unit);
            shopTextView = itemView.findViewById(R.id.item_shop);
            categoryTextView = itemView.findViewById(R.id.item_category);
            isClosed = itemView.findViewById((R.id.cbDone));

            mGestureDetector = new GestureDetector(itemView.getContext(),this);

            this.editListener=editListener;

            itemView.setOnTouchListener(this);
        }

        @Override
        public boolean onDown(@NonNull MotionEvent e) {
            return false;
        }

        @Override
        public void onShowPress(@NonNull MotionEvent e) {

        }

        @Override
        public boolean onSingleTapUp(@NonNull MotionEvent e) {
            Log.d(TAG,"onSingleTapUp position " + this.getAdapterPosition());

            if (editListener!=null) {
                editListener.editItem(getAdapterPosition());
            }
            return true;
        }

        @Override
        public boolean onScroll(MotionEvent e1, @NonNull MotionEvent e2, float distanceX, float distanceY) {
            return false;
        }

        @Override
        public void onLongPress(@NonNull MotionEvent e) {
            if (mTouchHelper!=null) {
                mTouchHelper.startDrag(this);
            }
        }

        @Override
        public boolean onFling(MotionEvent e1, @NonNull MotionEvent e2, float velocityX, float velocityY) {
            return false;
        }



        @Override
        public boolean onTouch(View v, MotionEvent event) {
            mGestureDetector.onTouchEvent(event);
            v.performClick();
            return true;
        }
    }

    public String GetSerializedData()
    {
        StringBuilder sRet= new StringBuilder();

        for (int i =0; i< mItems.size(); i++) {
            sRet.append(mItems.get(i).Serialize2());
        }
        return sRet.toString();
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

        getFilter().filter("");

    }


    private int FindItemInList(List<ShoppingItem> list, String id){
        int nRet=-1;

        try {
            if (list != null && !id.isEmpty()) {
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
            Log.e(TAG, "exception in FindItemInList " + ex);
        }
        return nRet;
    }

}
