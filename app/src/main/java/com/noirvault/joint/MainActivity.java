package com.noirvault.joint;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private double balance = 60.0;
    private boolean masked = true;
    private boolean showingAll = false;
    private final List<String> allRows = new ArrayList<>();
    private final List<String> visibleRows = new ArrayList<>();
    private TxAdapter adapter;
    private TextView tvBalance;
    private TextView tvTxHeader;
    private TextView btnSeeMore;
    private ScrollView scrollMain;
    private RecyclerView rvTx;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        scrollMain = findViewById(R.id.scrollMain);
        tvBalance = findViewById(R.id.tvBalance);
        tvTxHeader = findViewById(R.id.tvTxHeader);
        btnSeeMore = findViewById(R.id.btnSeeMore);
        rvTx = findViewById(R.id.rvTx);

        rvTx.setLayoutManager(new LinearLayoutManager(this));
        seedTransactions();
        syncVisibleRows();

        adapter = new TxAdapter(visibleRows);
        rvTx.setAdapter(adapter);
        renderBalance();

        findViewById(R.id.btnToggleMask).setOnClickListener(v -> {
            masked = !masked;
            renderBalance();
        });
        tvBalance.setOnClickListener(v -> showSetBalanceDialog());

        findViewById(R.id.btnDeposit).setOnClickListener(v ->
                showTransferDialog("Deposit to I&M", "Source / Phone", "07XXXXXXXX", false));
        findViewById(R.id.btnWithdraw).setOnClickListener(v ->
                showTransferDialog("Withdraw Funds", "Phone Number", "07XXXXXXXX", true));
        findViewById(R.id.btnLipaMpesa).setOnClickListener(v ->
                showTransferDialog("Lipa na M-PESA", "Till / Paybill & Phone", "522522 / 07XX", true));
        findViewById(R.id.btnPayBiz).setOnClickListener(v ->
                showTransferDialog("Pay I&M BIZ", "Business Number", "BIZ-XXXX", true));
        findViewById(R.id.btnSendMoney).setOnClickListener(v ->
                showTransferDialog("Send Money", "Phone / Account", "07XXXXXXXX", true));
        findViewById(R.id.btnMyBills).setOnClickListener(v ->
                showTransferDialog("Pay Bill", "Account / Meter No.", "ACC-XXXX", true));
        findViewById(R.id.btnBuyAirtime).setOnClickListener(v ->
                showTransferDialog("Buy Airtime", "Phone Number", "07XXXXXXXX", true));
        findViewById(R.id.cardKplc).setOnClickListener(v ->
                showTransferDialog("KPLC Token", "Meter Number", "METER-XXXX", true));
        findViewById(R.id.cardExpress).setOnClickListener(v ->
                showTransferDialog("Expressway Top-Up", "Tag / Vehicle Reg", "KXX 000X", true));
        findViewById(R.id.cardMoneyPool).setOnClickListener(v ->
                showTransferDialog("Money Pool", "Contributor Phone", "07XXXXXXXX", false));
        findViewById(R.id.cardEvents).setOnClickListener(v ->
                showTransferDialog("Events Ticket", "Phone Number", "07XXXXXXXX", true));

        findViewById(R.id.btnStandingOrder).setOnClickListener(v ->
                Toast.makeText(this, "Standing Order active: KES 30.00 daily (Victor & Spencer)", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnOverdraftBanner).setOnClickListener(v ->
                Toast.makeText(this, "I&M Joint Overdraft limit ready: KES 25,000.00", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnCards).setOnClickListener(v ->
                Toast.makeText(this, "I&M Virtual Debit •••• 4821 active", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnStatement).setOnClickListener(v -> jumpToTransactionsLive());
        findViewById(R.id.bannerSalary).setOnClickListener(v ->
                Toast.makeText(this, "I&M Salary Account linked to Victor & Spencer", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnGetStarted).setOnClickListener(v ->
                Toast.makeText(this, "I&M Salary Account linked to Victor & Spencer", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnProfile).setOnClickListener(v ->
                Toast.makeText(this, "Joint Account: Victor & Spencer", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnSupport).setOnClickListener(v ->
                Toast.makeText(this, "I&M Care 24/7 ready", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnAlerts).setOnClickListener(v -> jumpToTransactionsLive());

        btnSeeMore.setOnClickListener(v -> {
            showingAll = !showingAll;
            syncVisibleRows();
            btnSeeMore.setText(showingAll ? "Show Less" : "See More");
        });

        findViewById(R.id.navPay).setOnClickListener(v -> scrollMain.smoothScrollTo(0, 0));
        findViewById(R.id.navDiscover).setOnClickListener(v ->
                scrollMain.smoothScrollTo(0, findViewById(R.id.bannerSalary).getTop()));
        findViewById(R.id.navGrow).setOnClickListener(v -> jumpToTransactionsLive());
    }
        private void jumpToTransactionsLive() {
        showingAll = true;
        syncVisibleRows();
        btnSeeMore.setText("Show Less");
        renderBalance();
        View target = findViewById(R.id.sectionTransactions);
        scrollMain.smoothScrollTo(0, target.getTop());
    }

    private void showTransferDialog(String title, String targetLabel, String hint, boolean deduct) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 24, 48, 8);

        EditText phoneInput = new EditText(this);
        phoneInput.setInputType(InputType.TYPE_CLASS_PHONE);
        phoneInput.setHint(targetLabel + " (" + hint + ")");

        EditText amountInput = new EditText(this);
        amountInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        amountInput.setHint("Amount in KES (e.g. 30)");

        box.addView(phoneInput);
        box.addView(amountInput);

        new AlertDialog.Builder(this)
                .setTitle(title + " — Victor & Spencer")
                .setView(box)
                .setPositiveButton(deduct ? "Confirm & Deduct" : "Confirm Deposit", (d, w) -> {
                    String dest = phoneInput.getText().toString().trim();
                    String rawAmt = amountInput.getText().toString().trim();
                    if (rawAmt.isEmpty()) return;
                    double amt = Double.parseDouble(rawAmt);
                    if (amt <= 0) return;

                    String stamp = new SimpleDateFormat("MM/dd HH:mm", Locale.US).format(new Date());
                    String who = dest.isEmpty() ? "Victor & Spencer" : dest;

                    if (deduct) {
                        if (amt > balance) {
                            Toast.makeText(this, "Insufficient I&M balance", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        balance -= amt;
                        prependTx(String.format(Locale.US, "%s • -KES %.2f\n%s", title, amt, stamp + " · " + who));
                    } else {
                        balance += amt;
                        prependTx(String.format(Locale.US, "%s • +KES %.2f\n%s", title, amt, stamp + " · " + who));
                    }
                    masked = false;
                    renderBalance();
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
                    masked = false;
                    renderBalance();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void prependTx(String entry) {
        allRows.add(0, entry);
        syncVisibleRows();
        rvTx.scrollToPosition(0);
    }

    private void syncVisibleRows() {
        visibleRows.clear();
        int limit = showingAll ? allRows.size() : Math.min(5, allRows.size());
        for (int i = 0; i < limit; i++) {
            visibleRows.add(allRows.get(i));
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        tvTxHeader.setText("Transaction History (" + allRows.size() + ")");
    }

    private void renderBalance() {
        tvBalance.setText(masked ? "****" : String.format(Locale.US, "KES %.2f", balance));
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
            String label = (day == 31) ? "Today (12/31)"
                         : (day == 30) ? "Yesterday (12/30)"
                         : "12/" + day;
            int count = (day >= 30) ? 2 : dailyCounts[31 - day - 2];

            for (int i = 0; i < count; i++) {
                String sender = names[(nameIndex + day) % names.length];
                nameIndex++;
                allRows.add("Send Money to M-Pes... • +KES 30.00\n" + label + " · " + sender);
            }
        }
    }
}
