package eu.rg_engineering.myshoppinglist.ui.shops;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;

import eu.rg_engineering.myshoppinglist.Constants;
import eu.rg_engineering.myshoppinglist.EditShopActivity;
import eu.rg_engineering.myshoppinglist.EditShopitemActivity;
import eu.rg_engineering.myshoppinglist.R;
import eu.rg_engineering.myshoppinglist.Shop;
import eu.rg_engineering.myshoppinglist.ShopsAdapter;
import eu.rg_engineering.myshoppinglist.utils.MyItemTouchHelper;
import eu.rg_engineering.myshoppinglist.utils.OnDeleteShopListener;
import eu.rg_engineering.myshoppinglist.utils.OnEditShopListener;

public class ShopsFragment extends Fragment implements
        OnEditShopListener,
        OnDeleteShopListener {

    private ShopsViewModel shopsViewModel;
    ArrayList<Shop> shops;
    private RecyclerView rvShops;
    private ShopsAdapter ShopsAdapter;
    private FloatingActionButton btnAddShop;
    private String TAG = "ShopsFragment";
    private String filename = "Shops";

    private final int REQUEST_CODE_EDIT = 101;

    ShopFragmentListener mCommunication;
    public ShopsFragment() {}// Required empty public constructor

    //Interface for communication
    public interface ShopFragmentListener {
        void messageFromShopFragment(String msg);
    }
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mCommunication = (ShopFragmentListener) context;
    }
    @Override
    public void onDetach() {
        super.onDetach();
        mCommunication = null;
    }



    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        shopsViewModel =
                ViewModelProviders.of(this).get(ShopsViewModel.class);
        View root = inflater.inflate(R.layout.fragment_shops, container, false);

        rvShops = (RecyclerView) root.findViewById(R.id.rvShops);
        btnAddShop = root.findViewById(R.id.addShop);

// Initialize items
        shops = Shop.createShops(0);
        LoadData();
        // Create adapter passing in the sample user data
        ShopsAdapter = new ShopsAdapter(shops,this, this);

        ItemTouchHelper.Callback callback = new MyItemTouchHelper(ShopsAdapter);
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(callback);
        ShopsAdapter.setTouchHelper(itemTouchHelper);
        itemTouchHelper.attachToRecyclerView(rvShops);
        // Attach the adapter to the recyclerview to populate items
        rvShops.setAdapter(ShopsAdapter);
        // Set layout manager to position the items
        rvShops.setLayoutManager(new LinearLayoutManager(getActivity()));
        // That's all!


        setAddShopButtonListener();

        return root;
    }

    private void setAddShopButtonListener() {
        btnAddShop.setOnClickListener(e -> {
            Intent intent = new Intent(getActivity(), EditShopActivity.class);
            intent.putExtra(Constants.SHOP_INTENT_EDIT, false);
            try {
                startActivityForResult(intent, REQUEST_CODE_EDIT);
            } catch (android.content.ActivityNotFoundException ex) {
                // Toast.makeText(MainActivity.this, "There is no email client installed.", Toast.LENGTH_SHORT).show();
                Log.e(TAG,"error " + ex.toString());
            }
        });
    }
    @Override
    public void editShop(Shop shop, int index) {
        Intent intent = new Intent(getActivity(), EditShopActivity.class);
        intent.putExtra(Constants.SHOP_INTENT_EDIT, true);
        intent.putExtra(Constants.SHOP_INTENT_INDEX, index);
        intent.putExtra(Constants.SHOP_INTENT_OBJECT, (Parcelable) shop);
        startActivityForResult(intent, REQUEST_CODE_EDIT);
    }
    private void SaveData() {
        String Contents = "";
        try {

            //File oriFile = new File(getFilesDir(), filename);

            //OutputStream outStream = new FileOutputStream(oriFile);

            for (Shop shop:shops) {
                Contents += shop.Serialize();
            }

            writeToFile(Contents,filename);

        }
        catch (Exception ex){
            Log.d(TAG,"exception in read file " + ex.toString());
        }

        SendData2Shoppinglist();
    }

    private void LoadData() {
        readFromFile(filename);

        SendData2Shoppinglist();
    }

    private void SendData2Shoppinglist()
    {
        Log.d(TAG, "sending data ");

        String msg ="";
        for (Shop shop:shops) {
            msg += shop.getName();
            msg += ";";
        }

        mCommunication.messageFromShopFragment(msg);
    }


    private void writeToFile(String data,String filename) {
        try {
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(getActivity().openFileOutput(filename, Context.MODE_PRIVATE));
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
            InputStream inputStream = getActivity().openFileInput(filename);

            if ( inputStream != null ) {
                InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
                String receiveString = "";
                //StringBuilder stringBuilder = new StringBuilder();

                while ( (receiveString = bufferedReader.readLine()) != null ) {
                    //stringBuilder.append("\n").append(receiveString);

                    Shop shop = new Shop(receiveString);
                    shops.add(shop);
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == REQUEST_CODE_EDIT){
            if(resultCode == Activity.RESULT_OK){
                if(data == null){
                    return;
                }
                boolean isEdit = data.getBooleanExtra(Constants.SHOP_INTENT_EDIT, false);
                Shop shop = data.getParcelableExtra(Constants.SHOP_INTENT_OBJECT);
                if(isEdit){
                    int index = data.getIntExtra(Constants.SHOP_INTENT_INDEX, -1);
                    if(index == -1){
                        return;
                    }
                    shops.set(index, shop);
                    ShopsAdapter.notifyDataSetChanged();
                }else{
                    shops.add(shop);
                    ShopsAdapter.notifyDataSetChanged();
                }
                SaveData();
            }
        }
    }

    //save nach delete item
    @Override
    public void ShopDeleted() {
        SaveData();
    }
}