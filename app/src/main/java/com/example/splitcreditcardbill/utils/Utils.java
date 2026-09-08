package com.example.splitcreditcardbill.utils;

import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.splitcreditcardbill.R;
import com.example.splitcreditcardbill.models.StatementConfig;
import com.itextpdf.io.font.IExtraEncoding;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;

import org.apache.commons.lang3.Strings;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;

public class Utils {
    public static File getFileFromUri(Context context, Uri uri) {
        if (uri == null) return null;
        switch (uri.getScheme()) {
            case Constants.URI_SCHEME_FILE -> {
                return new File(uri.getPath());
            }
            case Constants.URI_SCHEME_CONTENT -> {
                return getFileFromContentUri(context, uri);
            }
            default -> {
                Log.d("Debug", String.format("Unknown Uri scheme: %s", uri.getScheme()));
                return null;
            }
        }
    }

    public static File getFileFromContentUri(Context context, @NonNull Uri uri) {
        try {
            // Create a temporary file in your app's cache folder
            File tempFile = new File(context.getCacheDir(), "temp_file_" + System.currentTimeMillis());
            tempFile.deleteOnExit(); // Clean up automatically when the VM shuts down

            try (InputStream inputStream = context.getContentResolver().openInputStream(uri);
                 OutputStream outputStream = new FileOutputStream(tempFile)) {

                if (inputStream == null) return null;

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
                return tempFile;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean extractTransactionFromPage(PdfPage page, StatementConfig config, boolean transactionStarted, List<StringBuilder> groups) {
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
