package com.example.myexpenses;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ExpenseDatabase db;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = ExpenseDatabase.getDatabase(this);

        EditText etName = findViewById(R.id.et_category_name);
        EditText etBudget = findViewById(R.id.et_category_budget);
        Button btnAdd = findViewById(R.id.btn_add_category);
        RecyclerView rvCategories = findViewById(R.id.rv_categories);

        adapter = new CategoryAdapter(new CategoryAdapter.OnCategoryListener() {
            @Override
            public void onCategoryClick(CategoryTotal category) {
                Intent intent = new Intent(MainActivity.this, ExpensesActivity.class);
                intent.putExtra("CATEGORY_ID", category.id);
                intent.putExtra("CATEGORY_NAME", category.name);
                startActivity(intent);
            }

            @Override
            public void onCategoryLongClick(CategoryTotal category) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("حذف التصنيف")
                        .setMessage("هل أنت متأكد من حذف \"" + category.name + "\"؟ سيتم حذف جميع مصاريفه أيضاً.")
                        .setPositiveButton("حذف", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Category toDelete = new Category(category.name, category.budget);
                                toDelete.id = category.id;
                                ExpenseDatabase.databaseWriteExecutor.execute(new Runnable() {
                                    @Override
                                    public void run() {
                                        db.categoryDao().delete(toDelete);
                                    }
                                });
                            }
                        })
                        .setNegativeButton("إلغاء", null)
                        .show();
            }
        });

        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        rvCategories.setAdapter(adapter);

        db.categoryDao().getCategoriesWithTotal().observe(this, new Observer<List<CategoryTotal>>() {
            @Override
            public void onChanged(List<CategoryTotal> categories) {
                adapter.setCategories(categories);
            }
        });

        db.expenseDao().getGrandTotal().observe(this, new Observer<Double>() {
            @Override
            public void onChanged(Double grandTotal) {
                double totalValue = (grandTotal != null) ? grandTotal : 0.0;
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Total: " + totalValue);
                } else {
                    setTitle("Total: " + totalValue);
                }
            }
        });

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String budgetStr = etBudget.getText().toString().trim();

                if (name.isEmpty() || budgetStr.isEmpty()) {
                    Toast.makeText(MainActivity.this, "أدخل الاسم والميزانية", Toast.LENGTH_SHORT).show();
                    return;
                }

                double budget = Double.parseDouble(budgetStr);
                Category category = new Category(name, budget);

                ExpenseDatabase.databaseWriteExecutor.execute(new Runnable() {
                    @Override
                    public void run() {
                        db.categoryDao().insert(category);
                    }
                });

                etName.setText("");
                etBudget.setText("");
            }
        });
    }
}