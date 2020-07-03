package eu.rg_engineering.myshoppinglist;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class EditShopActivity extends AppCompatActivity {

    private EditText editTextItemName;

    private Button buttonEdit;
    private Button buttonCancel;

    private Shop shop;
    private int index = -1;
    private boolean isEdit = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_shop);

        setupViews();
        initItem();
        setButtonCancelListener();
        setButtonEditListener();

        editTextItemName.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(editTextItemName, InputMethodManager.SHOW_IMPLICIT);

    }

    private void setupViews() {
        editTextItemName = findViewById(R.id.editTextShopName);
        buttonEdit = findViewById(R.id.buttonShopEdit);
        buttonCancel = findViewById(R.id.buttonShopCancel);
    }

    private void initItem() {
        Intent intent = getIntent();
        if (intent != null) {
            isEdit = intent.getBooleanExtra(Constants.SHOP_INTENT_EDIT, false);
            if (isEdit) {
                shop = intent.getParcelableExtra(Constants.SHOP_INTENT_OBJECT);
                index = intent.getIntExtra(Constants.SHOP_INTENT_INDEX, -1);
                if (index == -1) {
                    setResult(RESULT_CANCELED);
                    finish();
                }
                editTextItemName.setText(shop.getName());

                buttonEdit.setText(getString(R.string.button_edit));
            } else {
                shop = new Shop("new Shop", "dummy");
                buttonEdit.setText(getString(R.string.button_add));
            }
        }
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

            shop.setName(name);


            Intent intent = new Intent();
            Bundle bundle = new Bundle();
            bundle.putParcelable(Constants.SHOP_INTENT_OBJECT, shop);
            bundle.putBoolean(Constants.SHOP_INTENT_EDIT, isEdit);
            bundle.putInt(Constants.SHOP_INTENT_INDEX, index);
            intent.putExtras(bundle);

            setResult(RESULT_OK, intent);
            finish();
        });
    }
}
