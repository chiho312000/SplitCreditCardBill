package com.example.splitcreditcardbill.utils;

import com.itextpdf.io.font.IExtraEncoding;

public class StandardEncoding implements IExtraEncoding {

    public static final String ENCODING_NAME = "StandardEncoding";
    @Override
    public byte[] charToByte(String text, String encoding) {
        return text.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
    }

    @Override
    public byte[] charToByte(char char1, String encoding) {
        return new byte[] { (byte) char1 };
    }

    @Override
    public String byteToChar(byte[] b, String encoding) {
        return new String(b, java.nio.charset.StandardCharsets.ISO_8859_1);
    }
}
