package com.noirvault.joint;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private double balance = 60.0;
    private final List<String> rows = new ArrayList<>();
    private TxAdapter adapter;
    private TextView tvBalance;
    private TextView tvTxHeader;
    private RecyclerView rvTx;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvBalance = findViewById(R.id.tvBalance);
        tvTxHeader = findViewById(R.id.tvTxHeader);
        rvTx = findViewById(R.id.rvTx);

        rvTx.setLayoutManager(new LinearLayoutManager(this));
        seedTransactions();

        adapter = new TxAdapter(rows);
        rvTx.setAdapter(adapter);
        refreshHeader();

        findViewById(R.id.btnWithdraw).setOnClickListener(v -> showAmountDialog("Withdraw", true));
        tvBalance.setOnClickListener(v -> showSetBalanceDialog());
    }
        private void showAmountDialog(String mode, boolean isWithdraw) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Amount in KES (e.g. 30)");

        new AlertDialog.Builder(this)
                .setTitle(mode + " — Victor & Spencer")
                .setView(input)
                .setPositiveButton("Confirm", (d, w) -> {
                    String raw = input.getText().toString().trim();
                    if (raw.isEmpty()) return;
                    double amt = Double.parseDouble(raw);
                    if (amt <= 0) return;

                    if (isWithdraw) {
                        if (amt > balance) {
                            Toast.makeText(this, "Insufficient balance", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        balance -= amt;
                        prependRow(String.format(Locale.US, "Today • Withdrawal (Victor & Spencer)  -KES %.2f", amt));
                    } else {
                        balance += amt;
                        prependRow(String.format(Locale.US, "Today • Deposit (Spencer)  +KES %.2f", amt));
                    }
                    refreshBalance();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showSetBalanceDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(String.format(Locale.US, "%.2f", balance));

        new AlertDialog.Builder(this)
                .setTitle("Set Demo Balance (KES)")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    String raw = input.getText().toString().trim();
                    if (raw.isEmpty()) return;
                    balance = Double.parseDouble(raw);
                    refreshBalance();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void prependRow(String entry) {
        rows.add(0, entry);
        adapter.notifyItemInserted(0);
        rvTx.scrollToPosition(0);
        refreshHeader();
    }

    private void refreshBalance() {
        tvBalance.setText(String.format(Locale.US, "KES %.2f", balance));
    }

    private void refreshHeader() {
        tvTxHeader.setText("Transaction History (" + rows.size() + ")");
    }
    
