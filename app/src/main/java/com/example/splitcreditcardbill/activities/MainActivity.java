package com.example.splitcreditcardbill.activities;

import android.content.Intent;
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
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.navigation.fragment.NavHostFragment;

import com.example.splitcreditcardbill.databinding.ActivityMainBinding;
import com.example.splitcreditcardbill.viewModels.FirebaseViewModel;
import com.example.splitcreditcardbill.viewModels.TransactionGroupViewModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.remoteconfig.ConfigUpdate;
import com.google.firebase.remoteconfig.ConfigUpdateListener;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;

import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;

import lombok.Data;
import lombok.Getter;

public class MainActivity extends AppCompatActivity implements ConfigUpdateListener, OnCompleteListener<Boolean>, SearchView.OnQueryTextListener {
    private AppBarConfiguration appBarConfiguration;
    private ActivityResultLauncher<String[]> filePicker;

    @Getter
    private TransactionGroupViewModel transactionGroupViewModel;
    private FirebaseViewModel firebaseViewModel;
    private ActivityMainBinding binding;
    private List<StatementConfig> statementConfigs;
    private Uri pdfUri;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        PdfEncodings.addExtraEncoding(StandardEncoding.ENCODING_NAME, new StandardEncoding());
        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        this.binding = binding;
        transactionGroupViewModel = new ViewModelProvider(this).get(TransactionGroupViewModel.class);
        transactionGroupViewModel.setSelectedTransactionGroups(new ArrayList<>());
        firebaseViewModel = new ViewModelProvider(this).get(FirebaseViewModel.class);
        firebaseViewModel.setFirebaseReady(false);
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

            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                boolean onFirstFragment = destination.getId() == R.id.FirstFragment;
                binding.statementHeaderLayout.setVisibility(onFirstFragment ? View.VISIBLE : View.GONE);
            });

            binding.backButton.setOnClickListener(v -> navController.popBackStack());
        }
        filePicker = registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::handlePDF);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Boolean.FALSE.equals(firebaseViewModel.getFirebaseReady().getValue())) {
            setUpFirebase();
        }
        processIntentIfNeeded();
    }

    public void processIntentIfNeeded() {
        Intent intent = getIntent();
        if (intent == null || intent.getAction() == null) return;
        switch (intent.getAction()) {
            case Intent.ACTION_SEND, Intent.ACTION_VIEW -> {
                if (Strings.CI.equals(intent.getType(), "application/pdf")) {
                    // Get the content URI of the PDF file
                    Uri uri = intent.getData();
                    if (uri == null) {
                        uri = intent.getParcelableExtra(Intent.EXTRA_STREAM);
                    }
                    pdfUri = uri;
                }
            }
        }
    }

    private void showOverflowMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.inflate(R.menu.menu_main);
        popupMenu.show();
    }

    public void onBtnActionClicked(View btn) {
        try {
            filePicker.launch(List.of(Constants.APPLICATION_PDF).toArray(new String[] {}));
        } catch (Exception e) {
            Log.e("Error", e.getMessage());
        }

    }

    public void setUpFirebase() {
        FirebaseRemoteConfig mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600)
                .build();
        mFirebaseRemoteConfig.setConfigSettingsAsync(configSettings);
        mFirebaseRemoteConfig.fetchAndActivate().addOnCompleteListener(this);
        mFirebaseRemoteConfig.addOnConfigUpdateListener(this);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
//        getMenuInflater().inflate(R.menu.menu_main, menu);
//        if (binding.toolbar.getOverflowIcon() != null) {
//            binding.toolbar.getOverflowIcon().setTint(ContextCompat.getColor(this, android.R.color.black));
//        }
        MenuInflater inflater = getMenuInflater();
        // inflate the menu
        inflater.inflate(R.menu.search_menu, menu);

        // get the search menu item
        MenuItem searchItem = menu.findItem(R.id.actionSearch);

        // get the SearchView from the menu item
        SearchView searchView = (SearchView) searchItem.getActionView();

        // set the on query text listener for the SearchView
        if (searchView != null) searchView.setOnQueryTextListener(this);
        return true;
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        // call a method to filter your RecyclerView
        transactionGroupViewModel.filter(newText);
        return false;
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

    public void handlePDFIfNeeded() {
        if (pdfUri == null) return;
        handlePDF(pdfUri);
    }

    public void handlePDF(Uri uri) {
        if (uri == null) return;
        if (statementConfigs == null || statementConfigs.isEmpty()) return;
        StatementConfig config = statementConfigs.get(0);
//        StatementConfig config = StatementConfig.testConfig();
        List<TransactionGroup> tgs = new ArrayList<>();
        try {
            PdfReader reader = new PdfReader(Utils.getFileFromUri(getApplicationContext(), uri));
            PdfDocument document = new PdfDocument(reader);
            int pages = document.getNumberOfPages();
            boolean transactionStarted = false;
            List<StringBuilder> groups = new ArrayList<>();
            for (int i = 1; i <= pages; i++) {
                PdfPage page = document.getPage(i);
                String extracted = PdfTextExtractor.getTextFromPage(page);
                if (config.getStatementPeriodRegexPattern() != null) {
                    Matcher periodMatcher = config.getStatementPeriodRegexPattern().matcher(extracted);
                    if (periodMatcher.find()) {
                        binding.statementTitleTextView.setText(periodMatcher.group(0));
                    }
                }
                transactionStarted = Utils.extractTransactionFromPage(extracted, config, transactionStarted, groups);
            }
            NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.CANADA);
            for (StringBuilder group: groups) {
                int firstNewLine = group.indexOf("\n");

                String cardHolder = (firstNewLine != -1) ? group.substring(0, firstNewLine) : group.toString();
                if (config.getTransactionRegexPattern() == null) continue;
                Matcher matcher = config.getTransactionRegexPattern().matcher(group);
                List<Transaction> transactions = new ArrayList<>();
                while (matcher.find()) {
                    if (StringUtils.isBlank(matcher.group(0))) continue;
                    if (config.getTransactionIgnoreRegexPattern() != null && config.getTransactionIgnoreRegexPattern().matcher(matcher.group(0)).find()) {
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
//                    Log.i("iText", String.format("date: %s, name: %s, amount: %.2f", date, name, amount));
                }
                tgs.add(new TransactionGroup(cardHolder, transactions));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        transactionGroupViewModel.setSelectedTransactionGroups(tgs);

    }

    public void setupStatementConfigs() {
        FirebaseRemoteConfig mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        statementConfigs = Utils.getStatementConfig(mFirebaseRemoteConfig.getString("statementConfig"));
        firebaseViewModel.setFirebaseReady(true);
        Toast.makeText(MainActivity.this, "Fetch and activate succeeded",
                Toast.LENGTH_SHORT).show();
        handlePDFIfNeeded();
    }


    @Override
    public void onUpdate(@NonNull ConfigUpdate configUpdate) {
        Set<String> keys = configUpdate.getUpdatedKeys();
        if (keys.stream().anyMatch(key -> StringUtils.countMatches(key, "statementConfig") > 0)) {
            setupStatementConfigs();
        }

    }

    @Override
    public void onError(@NonNull FirebaseRemoteConfigException error) {
        Toast.makeText(MainActivity.this, "Update failed",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onComplete(@NonNull Task<Boolean> task) {
        if (task.isSuccessful()) {
            setupStatementConfigs();
            Toast.makeText(MainActivity.this, "Fetch and activate succeeded",
                    Toast.LENGTH_SHORT).show();

        } else {
            Toast.makeText(MainActivity.this, "Fetch failed",
                    Toast.LENGTH_SHORT).show();

        }
    }
}