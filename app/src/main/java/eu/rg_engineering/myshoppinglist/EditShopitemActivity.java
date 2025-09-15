package eu.rg_engineering.myshoppinglist;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceManager;

import java.util.ArrayList;
import java.util.Date;

public class EditShopitemActivity extends AppCompatActivity {

    private final String TAG = "EditShopitem";

    private EditText editTextItemName;
    private EditText editTextItemCount;

    private Spinner selectItemShop;
    private Spinner SelectItemCategory;
    private Spinner SelectItemUnit;



    private String selectedShop = "";
    private String selectedCategory = "";
    private String selectedUnit = "";



    private Button buttonEdit;
    private Button buttonCancel;

    private ShoppingItem item;
    private int index = -1;
    private boolean isEdit = false;

    private String mAddedBy;
    private Date mAdded;
    private String mID = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_shoppingitem);

        setupViews();
        initItem();
        setButtonCancelListener();
        setButtonEditListener();

        editTextItemName.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(editTextItemName, InputMethodManager.SHOW_IMPLICIT);


        FillSpinners();
    }

    private void setupViews() {
        editTextItemName = findViewById(R.id.editTextItemName);
        editTextItemCount = findViewById(R.id.editTextItemCount);

        selectItemShop = findViewById(R.id.selectItemShop);
        SelectItemCategory = findViewById(R.id.selectItemCategory);
        SelectItemUnit = findViewById(R.id.selectItemUnit);


        buttonEdit = findViewById(R.id.buttonSave);
        buttonCancel = findViewById(R.id.buttonCancel);
    }

    private void initItem() {
        Intent intent = getIntent();
        if (intent != null) {
            isEdit = intent.getBooleanExtra(Constants.ITEM_INTENT_EDIT, false);
            if (isEdit) {
                item = intent.getParcelableExtra(Constants.ITEM_INTENT_OBJECT);
                index = intent.getIntExtra(Constants.ITEM_INTENT_INDEX, -1);
                if (index == -1) {
                    setResult(RESULT_CANCELED);
                    finish();
                }
                editTextItemName.setText(item.getName());
                editTextItemCount.setText(String.valueOf(item.getCount()));

                selectedShop = item.getShop();
                selectedCategory = item.getCategory();
                selectedUnit = item.getUnit();

                mAdded = item.getAdded();
                mAddedBy = item.getAddedBy();
                mID = item.getId();

                buttonEdit.setText(getString(R.string.button_edit));
            } else {
                item = new ShoppingItem("new Item", 0);
                mID = item.getId();
                buttonEdit.setText(getString(R.string.button_add));
            }
        }
    }


    private void FillSpinners() {

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        String shops = sharedPreferences.getString("shops", "");
        String categories = sharedPreferences.getString("categories", "");
        String units = sharedPreferences.getString("units", "");

        String[] aShops = shops.split(",");
        String[] aCategories = categories.split(",");
        String[] aUnits = units.split(",");

        ArrayList<String> listShops = new ArrayList<>();
        //todo 'egal' übersetzen
        listShops.add("egal");
        int idx=1;
        int idxSelectedShop=0;
        for (String shop : aShops) {
            listShops.add(shop);
            if (selectedShop!=null && shop.toLowerCase().contains(selectedShop.toLowerCase())){
                idxSelectedShop=idx;
            }
            idx++;
        }

        ArrayList<String> listCategories = new ArrayList<>();
        //todo 'egal' übersetzen
        listCategories.add("egal");
        int idxSelectedCategory=0;
        idx=1;
        for (String category : aCategories) {
            listCategories.add(category);
            if (selectedCategory!=null && category.toLowerCase().contains(selectedCategory.toLowerCase())){
                idxSelectedCategory=idx;
            }
            idx++;
        }

        ArrayList<String> listUnits = new ArrayList<>();

        int idxSelectedUnit=0;
        idx=0;
        for (String unit : aUnits) {
            listUnits.add(unit);
            if (selectedUnit!=null && unit.toLowerCase().contains(selectedUnit.toLowerCase())){
                idxSelectedUnit=idx;
            }
            idx++;
        }

        ArrayAdapter<String> adapterShops = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listShops);
        adapterShops.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        selectItemShop.setAdapter(adapterShops);
        selectItemShop.setSelection(idxSelectedShop);
        selectItemShop.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d(TAG, "spinnerShop item selected " + position);

                selectedShop = listShops.get(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.d(TAG, "spinnerShop nothing selected ");
            }
        });
        ArrayAdapter<String> adapterCategories = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listCategories);
        adapterCategories.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        SelectItemCategory.setAdapter(adapterCategories);
        SelectItemCategory.setSelection(idxSelectedCategory);
        SelectItemCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d(TAG, "spinnerCategories item selected " + position);

                selectedCategory = listCategories.get(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.e(TAG, "spinnerCategories nothing selected ");
            }
        });

        ArrayAdapter<String> adapterUnits = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listUnits);
        adapterUnits.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        SelectItemUnit.setAdapter(adapterUnits);
        SelectItemUnit.setSelection(idxSelectedUnit);
        SelectItemUnit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d(TAG, "spinnerUnits item selected " + position);

                selectedUnit = listUnits.get(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.e(TAG, "spinnerUnits nothing selected ");
            }
        });
    }

    private void setButtonCancelListener() {
        buttonCancel.setOnClickListener(e -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void setButtonEditListener() {
        buttonEdit.setOnClickListener(e -> {
            String name = editTextItemName.getText().toString().trim();
            String count = editTextItemCount.getText().toString().trim();

            item.setName(name);
            item.setCount(count);
            item.setShop(selectedShop);
            item.setCategory(selectedCategory);
            item.setUnit(selectedUnit);
            item.setAdded(mAdded);
            item.setAddedBy(mAddedBy);
            item.setID(mID);

            Intent intent = new Intent();
            Bundle bundle = new Bundle();
            bundle.putParcelable(Constants.ITEM_INTENT_OBJECT, item);
            bundle.putBoolean(Constants.ITEM_INTENT_EDIT, isEdit);
            bundle.putInt(Constants.ITEM_INTENT_INDEX, index);
            intent.putExtras(bundle);

            setResult(RESULT_OK, intent);
            finish();
        });
    }
}