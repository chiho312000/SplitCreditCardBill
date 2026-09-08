package com.example.splitcreditcardbill.utils;

public class Constants {

    public enum BANK_TYPE {
        ROGERS_BANK,
        RBC,
        TD,
        CIBC
    }

    public enum VIEW_TYPE {
        HEADER,
        CONTENT,
        SUMMARY
    }

    public static final int CREATE_FILE = 1;
    public static final int PICK_PDF_FILE = 2;
    public static final String APPLICATION_PDF = "application/pdf";

    public static final String URI_SCHEME_FILE = "file";
    public static final String URI_SCHEME_CONTENT = "content";
}
