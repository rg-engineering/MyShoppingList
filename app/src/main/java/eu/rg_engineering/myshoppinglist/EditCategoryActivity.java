package eu.rg_engineering.myshoppinglist;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class EditCategoryActivity extends AppCompatActivity {

    private EditText editTextItemName;

    private Button buttonEdit;
    private Button buttonCancel;

    private Category category;
    private int index = -1;
    private boolean isEdit = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_category);

        setupViews();
        initItem();
        setButtonCancelListener();
        setButtonEditListener();

        editTextItemName.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(editTextItemName, InputMethodManager.SHOW_IMPLICIT);

    }

    private void setupViews() {
        editTextItemName = findViewById(R.id.editTextCategoryName);
        buttonEdit = findViewById(R.id.buttonCategoryEdit);
        buttonCancel = findViewById(R.id.buttonCategoryCancel);
    }

    private void initItem() {
        Intent intent = getIntent();
        if (intent != null) {
            isEdit = intent.getBooleanExtra(Constants.CATEGORY_INTENT_EDIT, false);
            if (isEdit) {
                category = intent.getParcelableExtra(Constants.CATEGORY_INTENT_OBJECT);
                index = intent.getIntExtra(Constants.CATEGORY_INTENT_INDEX, -1);
                if (index == -1) {
                    setResult(RESULT_CANCELED);
                    finish();
                }
                editTextItemName.setText(category.getName());

                buttonEdit.setText(getString(R.string.button_edit));
            } else {
                category = new Category("new Category", "dummy");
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

            category.setName(name);


            Intent intent = new Intent();
            Bundle bundle = new Bundle();
            bundle.putParcelable(Constants.CATEGORY_INTENT_OBJECT, category);
            bundle.putBoolean(Constants.CATEGORY_INTENT_EDIT, isEdit);
            bundle.putInt(Constants.CATEGORY_INTENT_INDEX, index);
            intent.putExtras(bundle);

            setResult(RESULT_OK, intent);
            finish();
        });
    }
}
