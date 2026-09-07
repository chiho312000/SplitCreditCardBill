package com.example.splitcreditcardbill.activities;

import android.net.Uri;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;

import com.example.splitcreditcardbill.R;
import com.example.splitcreditcardbill.models.StatementConfig;
import com.example.splitcreditcardbill.models.Transaction;
import com.example.splitcreditcardbill.models.TransactionGroup;
import com.example.splitcreditcardbill.utils.Constants;
import com.example.splitcreditcardbill.utils.StandardEncoding;
import com.example.splitcreditcardbill.utils.Utils;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.navigation.fragment.NavHostFragment;

import com.example.splitcreditcardbill.databinding.ActivityMainBinding;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;

import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;
    private ActivityResultLauncher filePicker;
    private List<TransactionGroup> transactionGroups;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        PdfEncodings.addExtraEncoding(StandardEncoding.ENCODING_NAME, new StandardEncoding());
        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        transactionGroups = new ArrayList<>();
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);

        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();

            appBarConfiguration = new AppBarConfiguration.Builder(navController.getGraph()).build();
            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        }

        filePicker = registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::handlePDF);
        binding.fab.setOnClickListener(this::onBtnActionClicked);
    }

    public void onBtnActionClicked(View btn) {
        try {
            this.transactionGroups = new ArrayList<>();
            filePicker.launch(List.of(Constants.APPLICATION_PDF).toArray(new String[] {}));
        } catch (Exception e) {
            Log.e("Error", e.getMessage());
        }

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        boolean handled = false;
        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            handled = NavigationUI.navigateUp(navController, appBarConfiguration);
        }
        return handled || super.onSupportNavigateUp();
    }

    public void handlePDF(Uri uri) {
        if (uri == null) return;
        StatementConfig config = StatementConfig.testConfig();
        List<TransactionGroup> tgs = new ArrayList<>();
        try {
            PdfReader reader = new PdfReader(Utils.getFileFromUri(getApplicationContext(), uri));
            PdfDocument document = new PdfDocument(reader);
            int pages = document.getNumberOfPages();
            boolean transactionStarted = false;
            List<StringBuilder> groups = new ArrayList<>();
            for (int i = 1; i <= pages; i++) {
                PdfPage page = document.getPage(i);
                transactionStarted = extractTransactionFromPage(page, config, transactionStarted, groups);
            }
            NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.CANADA);
            for (StringBuilder group: groups) {
//                Log.i("iText", String.format("Extracted: %s", group.toString()));
                int firstNewLine = group.indexOf("\n");

                String cardHolder = (firstNewLine != -1) ? group.substring(0, firstNewLine) : group.toString();
                Log.i("iText", String.format("card holder: %s", cardHolder));
                Matcher matcher = config.getTransactionRegexPattern().matcher(group);
                List<Transaction> transactions = new ArrayList<>();
                while (matcher.find()) {
                    if (StringUtils.isBlank(matcher.group(0))) continue;
                    if (config.getTransactionIgnoreRegexPattern().matcher(matcher.group(0)).find()) {
                        continue;
                    }
                    String date = matcher.group(1);
                    String name = matcher.group(2);
                    double amount = 0d;
                    try {
                        amount = numberFormat.parse(matcher.group(3)).doubleValue();
                    } catch (Exception e) {
                        Log.e("NumberFormat", e.getMessage());
                    }
                    transactions.add(new Transaction(name, cardHolder, amount, date));
                    Log.i("iText", String.format("date: %s, name: %s, amount: %.2f", date, name, amount));
                }
                tgs.add(new TransactionGroup(cardHolder, transactions));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.transactionGroups = tgs;

    }

    private boolean extractTransactionFromPage(PdfPage page, StatementConfig config, boolean transactionStarted, List<StringBuilder> groups) {
        String extracted = PdfTextExtractor.getTextFromPage(page);
        if (Strings.CS.contains(extracted, config.getTransactionStart())) {
            transactionStarted = true;
            Log.i("iText", "Transaction history start");
        }
        if (transactionStarted) {
            StringBuilder transactions = new StringBuilder();
            for (StatementConfig.RegexConfig regex: config.getTransactionGroupRegex()) {
                if (regex.isAppend() && !groups.isEmpty()) {
                    transactions = groups.get(groups.size() - 1);
                    transactions.append('\n');
                }
                Matcher matcher = regex.getPattern().matcher(extracted);
                while (matcher.find()) {
                    MatchResult matchResult = matcher.toMatchResult();
                    transactions.append(matchResult.group(regex.getMatchIndex()));
                    if (!regex.isAppend()) groups.add(transactions);
                    transactions = new StringBuilder();
                }
            }
        }

        if (Strings.CS.contains(extracted, config.getTransactionEnd())) {
            transactionStarted = false;
            Log.i("iText", "Transaction History end");
        }
        return transactionStarted;
    }


}