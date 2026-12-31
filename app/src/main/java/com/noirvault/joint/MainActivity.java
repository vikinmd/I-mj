package com.noirvault.joint;

import android.os.Bundle;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tvBalance = findViewById(R.id.tvBalance);
        TextView tvTxHeader = findViewById(R.id.tvTxHeader);
        RecyclerView rvTx = findViewById(R.id.rvTx);

        rvTx.setLayoutManager(new LinearLayoutManager(this));
        seedTransactions();

        adapter = new TxAdapter(rows);
        rvTx.setAdapter(adapter);
        tvTxHeader.setText("Transaction History (" + rows.size() + ")");

        findViewById(R.id.btnWithdraw).setOnClickListener(v -> {
            if (balance >= 30.0) {
                balance -= 30.0;
                tvBalance.setText(String.format(Locale.US, "KES %.2f", balance));
                rows.add(0, "Today • Withdrawal (Victor & Spencer)  -KES 30.00");
                adapter.notifyItemInserted(0);
                rvTx.scrollToPosition(0);
                tvTxHeader.setText("Transaction History (" + rows.size() + ")");
            } else {
                Toast.makeText(this, "Insufficient balance", Toast.LENGTH_SHORT).show();
            }
        });
    }
      private void seedTransactions() {
        String[] names = {
            "Brian Otieno", "Faith Wanjiku", "Kevin Mwangi", "Mercy Chebet",
            "Dennis Kiprop", "Sharon Achieng", "Ian Kamau", "Beatrice Njoroge",
            "Caleb Mutua", "Linet Moraa", "Allan Ochieng", "Purity Wambui",
            "George Karanja", "Esther Nyambura", "Collins Kiplagat", "Diana Akinyi",
            "Samuel Kariuki", "Joy Jepchumba", "Felix Omondi", "Grace Makena"
        };
        int[] dailyCounts = {11, 10, 12, 10, 11, 12, 10, 11, 10, 12, 11, 10, 12, 10, 11};
        int nameIndex = 0;

        for (int day = 31; day >= 15; day--) {
            String label = (day == 31) ? "Today (Dec 31)"
                         : (day == 30) ? "Yesterday (Dec 30)"
                         : "Dec " + day;
            int count = (day >= 30) ? 2 : dailyCounts[31 - day - 2];

            for (int i = 0; i < count; i++) {
                String sender = names[(nameIndex + day) % names.length];
                nameIndex++;
                rows.add(label + " • " + sender + "  +KES 30.00");
            }
        }
    }
}
