package com.example.myexpenses;

import android.app.AlertDialog;
import android.content.DialogInterface;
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

public class ExpensesActivity extends AppCompatActivity {

    private ExpenseDatabase db;
    private ExpenseAdapter adapter;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);

        categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);
        String categoryName = getIntent().getStringExtra("CATEGORY_NAME");

        if (getSupportActionBar() != null && categoryName != null) {
            getSupportActionBar().setTitle(categoryName);
        } else if (categoryName != null) {
            setTitle(categoryName);
        }

        db = ExpenseDatabase.getDatabase(this);

        EditText etTitle = findViewById(R.id.et_expense_title);
        EditText etAmount = findViewById(R.id.et_expense_amount);
        Button btnAdd = findViewById(R.id.btn_add_expense);
        RecyclerView rvExpenses = findViewById(R.id.rv_expenses);

        adapter = new ExpenseAdapter(new ExpenseAdapter.OnExpenseLongClickListener() {
            @Override
            public void onExpenseLongClick(Expense expense) {
                new AlertDialog.Builder(ExpensesActivity.this)
                        .setTitle("حذف المصروف")
                        .setMessage("هل تريد حذف مصروف \"" + expense.title + "\"؟")
                        .setPositiveButton("حذف", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                ExpenseDatabase.databaseWriteExecutor.execute(new Runnable() {
                                    @Override
                                    public void run() {
                                        db.expenseDao().delete(expense);
                                    }
                                });
                            }
                        })
                        .setNegativeButton("إلغاء", null)
                        .show();
            }
        });

        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvExpenses.setAdapter(adapter);

        db.expenseDao().getByCategory(categoryId).observe(this, new Observer<List<Expense>>() {
            @Override
            public void onChanged(List<Expense> expenses) {
                adapter.setExpenses(expenses);
            }
        });

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etTitle.getText().toString().trim();
                String amountStr = etAmount.getText().toString().trim();

                if (title.isEmpty() || amountStr.isEmpty() || categoryId == -1) {
                    Toast.makeText(ExpensesActivity.this, "أدخل الوصف والمبلغ", Toast.LENGTH_SHORT).show();
                    return;
                }

                double amount = Double.parseDouble(amountStr);
                Expense expense = new Expense(categoryId, title, amount, System.currentTimeMillis());

                ExpenseDatabase.databaseWriteExecutor.execute(new Runnable() {
                    @Override
                    public void run() {
                        db.expenseDao().insert(expense);
                    }
                });

                etTitle.setText("");
                etAmount.setText("");
            }
        });
    }
}