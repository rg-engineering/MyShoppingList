package eu.rg_engineering.myshoppinglist;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class EditShopitemActivity extends AppCompatActivity {

    private EditText editTextItemName;
    private EditText editTextItemCount;
    private Button buttonEdit;
    private Button buttonCancel;

    private ShoppingItem item;
    private int index = -1;
    private boolean isEdit = false;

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

    }

    private void setupViews() {
        editTextItemName = findViewById(R.id.editTextItemName);
        editTextItemCount = findViewById(R.id.editTextItemCount);
        buttonEdit = findViewById(R.id.buttonEdit);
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
                buttonEdit.setText(getString(R.string.button_edit));
            } else {
                item = new ShoppingItem("new Item", 0);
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
            String count = editTextItemCount.getText().toString().trim();
            item.setName(name);
            item.setCount(count);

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