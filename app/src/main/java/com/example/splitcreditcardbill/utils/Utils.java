package com.example.splitcreditcardbill.utils;

import static androidx.core.app.ActivityCompat.startActivityForResult;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.DocumentsContract;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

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



}
