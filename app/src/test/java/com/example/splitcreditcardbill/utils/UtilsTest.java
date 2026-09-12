package com.example.splitcreditcardbill.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import com.example.splitcreditcardbill.models.StatementConfig;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class UtilsTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    // ---- getFileFromUri / getFileFromContentUri ----

    @Test
    public void getFileFromUri_returnsNull_whenUriIsNull() {
        assertNull(Utils.getFileFromUri(mock(Context.class), null));
    }

    @Test
    public void getFileFromUri_returnsNull_forUnknownScheme() {
        Uri uri = mock(Uri.class);
        when(uri.getScheme()).thenReturn("http");

        assertNull(Utils.getFileFromUri(mock(Context.class), uri));
    }

    @Test
    public void getFileFromUri_returnsFileDirectly_forFileScheme() {
        Uri uri = mock(Uri.class);
        when(uri.getScheme()).thenReturn(Constants.URI_SCHEME_FILE);
        when(uri.getPath()).thenReturn("/tmp/statement.pdf");

        File file = Utils.getFileFromUri(mock(Context.class), uri);

        assertEquals(new File("/tmp/statement.pdf"), file);
    }

    @Test
    public void getFileFromUri_copiesContentUriToCacheFile_forContentScheme() throws Exception {
        Uri uri = mock(Uri.class);
        when(uri.getScheme()).thenReturn(Constants.URI_SCHEME_CONTENT);

        byte[] sourceBytes = "%PDF-1.4 fake statement contents".getBytes(StandardCharsets.UTF_8);
        ContentResolver contentResolver = mock(ContentResolver.class);
        when(contentResolver.openInputStream(uri)).thenReturn(new ByteArrayInputStream(sourceBytes));

        Context context = mock(Context.class);
        when(context.getContentResolver()).thenReturn(contentResolver);
        when(context.getCacheDir()).thenReturn(temporaryFolder.getRoot());

        File result = Utils.getFileFromUri(context, uri);

        assertTrue(result.exists());
        assertEquals("%PDF-1.4 fake statement contents", Files.readString(result.toPath(), StandardCharsets.UTF_8));
    }

    @Test
    public void getFileFromContentUri_returnsNull_whenInputStreamIsNull() throws Exception {
        Uri uri = mock(Uri.class);
        ContentResolver contentResolver = mock(ContentResolver.class);
        when(contentResolver.openInputStream(uri)).thenReturn(null);

        Context context = mock(Context.class);
        when(context.getContentResolver()).thenReturn(contentResolver);
        when(context.getCacheDir()).thenReturn(temporaryFolder.getRoot());

        assertNull(Utils.getFileFromContentUri(context, uri));
    }

    // ---- extractTransactionFromPage ----

    @Test
    public void extractTransactionFromPage_startsTransactionCapture_onStartMarker() {
        StatementConfig config = StatementConfig.testConfig();
        PdfPage page = mock(PdfPage.class);

        try (MockedStatic<PdfTextExtractor> extractor = mockStatic(PdfTextExtractor.class)) {
            extractor.when(() -> PdfTextExtractor.getTextFromPage(page)).thenReturn("Statement Summary\nNo transactions yet");
            String extracted = PdfTextExtractor.getTextFromPage(page);
            boolean started = Utils.extractTransactionFromPage(extracted, config, false, new ArrayList<>());

            assertTrue(!started);
        }
    }

    @Test
    public void extractTransactionFromPage_detectsStartMarkerAndCapturesCardSection() {
        StatementConfig config = StatementConfig.testConfig();
        PdfPage page = mock(PdfPage.class);
        String pageText = "Transaction Details\n"
                + "Card Number ending 1234 - John Doe\n"
                + "Jan 05 Jan 06 Restaurant 20.00\n";

        try (MockedStatic<PdfTextExtractor> extractor = mockStatic(PdfTextExtractor.class)) {
            extractor.when(() -> PdfTextExtractor.getTextFromPage(page)).thenReturn(pageText);

            List<StringBuilder> groups = new ArrayList<>();
            String extracted = PdfTextExtractor.getTextFromPage(page);
            boolean started = Utils.extractTransactionFromPage(extracted, config, false, groups);

            assertTrue(started);
            assertEquals(1, groups.size());
            String group = groups.get(0).toString();
            assertTrue(group.startsWith("Card Number ending 1234 - John Doe"));
            assertTrue(group.contains("Jan 05 Jan 06 Restaurant 20.00"));
        }
    }

    @Test
    public void extractTransactionFromPage_appendsContinuationLinesToLastGroup_acrossPages() {
        StatementConfig config = StatementConfig.testConfig();
        PdfPage pageOne = mock(PdfPage.class);
        PdfPage pageTwo = mock(PdfPage.class);

        String pageOneText = "Transaction Details\n"
                + "Card Number ending 1234 - John Doe\n"
                + "Jan 05 Jan 06 Restaurant 20.00\n";
        String pageTwoText = "Date Date Description Amount ($)\n"
                + "Jan 07 Jan 08 Coffee Shop 5.00\n"
                + "Interest Rate Chart\n";

        try (MockedStatic<PdfTextExtractor> extractor = mockStatic(PdfTextExtractor.class)) {
            extractor.when(() -> PdfTextExtractor.getTextFromPage(any(PdfPage.class))).thenAnswer(invocation -> {
                PdfPage page = invocation.getArgument(0);
                return page == pageOne ? pageOneText : pageTwoText;
            });

            List<StringBuilder> groups = new ArrayList<>();
            String extractedOne = PdfTextExtractor.getTextFromPage(pageOne);
            String extractedTwo = PdfTextExtractor.getTextFromPage(pageTwo);
            boolean started = Utils.extractTransactionFromPage(extractedOne, config, false, groups);
            started = Utils.extractTransactionFromPage(extractedTwo, config, started, groups);

            assertTrue(!started);
            assertEquals(1, groups.size());
            String group = groups.get(0).toString();
            assertTrue(group.contains("Jan 05 Jan 06 Restaurant 20.00"));
            assertTrue(group.contains("Jan 07 Jan 08 Coffee Shop 5.00"));
        }
    }

    @Test
    public void extractTransactionFromPage_createsSeparateGroups_forEachCardSectionOnSamePage() {
        StatementConfig config = StatementConfig.testConfig();
        PdfPage page = mock(PdfPage.class);
        String pageText = "Transaction Details\n"
                + "Card Number ending 1234 - John Doe\n"
                + "Jan 05 Jan 06 Restaurant 20.00\n"
                + "Card Number ending 5678 - Jane Doe\n"
                + "Jan 09 Jan 10 Grocery Store 45.99\n";

        try (MockedStatic<PdfTextExtractor> extractor = mockStatic(PdfTextExtractor.class)) {
            extractor.when(() -> PdfTextExtractor.getTextFromPage(page)).thenReturn(pageText);

            List<StringBuilder> groups = new ArrayList<>();
            String extracted = PdfTextExtractor.getTextFromPage(page);
            Utils.extractTransactionFromPage(extracted, config, false, groups);

            assertEquals(2, groups.size());
            assertTrue(groups.get(0).toString().contains("John Doe"));
            assertTrue(groups.get(1).toString().contains("Jane Doe"));
        }
    }

    @Test
    public void extractTransactionFromPage_stopsCaptureOnEndMarker() {
        StatementConfig config = StatementConfig.testConfig();
        PdfPage page = mock(PdfPage.class);

        try (MockedStatic<PdfTextExtractor> extractor = mockStatic(PdfTextExtractor.class)) {
            extractor.when(() -> PdfTextExtractor.getTextFromPage(page)).thenReturn("Interest Rate Chart\nsome legal text");

            String extracted = PdfTextExtractor.getTextFromPage(page);
            boolean started = Utils.extractTransactionFromPage(extracted, config, true, new ArrayList<>());

            assertTrue(!started);
        }
    }
}
