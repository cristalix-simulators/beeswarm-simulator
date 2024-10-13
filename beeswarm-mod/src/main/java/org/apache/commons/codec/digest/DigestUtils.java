package org.apache.commons.codec.digest;

import lombok.experimental.UtilityClass;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.binary.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@UtilityClass
public class DigestUtils {
    
    public final int STREAM_BUFFER_LENGTH = 1024;

    public byte[] digest(MessageDigest digest, InputStream data) throws IOException {
        return updateDigest(digest, data).digest();
    }

    public MessageDigest getDigest(String algorithm) {
        try {
            return MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException(e);
        }
    }

    public MessageDigest getMd2Digest() {
        return getDigest("MD2");
    }

    public MessageDigest getMd5Digest() {
        return getDigest("MD5");
    }

    public MessageDigest getSha1Digest() {
        return getDigest("SHA-1");
    }

    public MessageDigest getSha256Digest() {
        return getDigest("SHA-256");
    }

    public MessageDigest getSha384Digest() {
        return getDigest("SHA-384");
    }

    public MessageDigest getSha512Digest() {
        return getDigest("SHA-512");
    }

    public byte[] md2(byte[] data) {
        return getMd2Digest().digest(data);
    }

    public byte[] md2(InputStream data) throws IOException {
        return digest(getMd2Digest(), data);
    }

    public byte[] md2(String data) {
        return md2(StringUtils.getBytesUtf8(data));
    }

    public String md2Hex(byte[] data) {
        return Hex.encodeHexString(md2(data));
    }

    public String md2Hex(InputStream data) throws IOException {
        return Hex.encodeHexString(md2(data));
    }

    public String md2Hex(String data) {
        return Hex.encodeHexString(md2(data));
    }

    public byte[] md5(byte[] data) {
        return getMd5Digest().digest(data);
    }

    public byte[] md5(InputStream data) throws IOException {
        return digest(getMd5Digest(), data);
    }

    public byte[] md5(String data) {
        return md5(StringUtils.getBytesUtf8(data));
    }

    public String md5Hex(byte[] data) {
        return Hex.encodeHexString(md5(data));
    }

    public String md5Hex(InputStream data) throws IOException {
        return Hex.encodeHexString(md5(data));
    }

    public String md5Hex(String data) {
        return Hex.encodeHexString(md5(data));
    }

    public byte[] sha1(byte[] data) {
        return getSha1Digest().digest(data);
    }

    public byte[] sha1(InputStream data) throws IOException {
        return digest(getSha1Digest(), data);
    }

    public byte[] sha1(String data) {
        return sha1(StringUtils.getBytesUtf8(data));
    }

    public String sha1Hex(byte[] data) {
        return Hex.encodeHexString(sha1(data));
    }

    public String sha1Hex(InputStream data) throws IOException {
        return Hex.encodeHexString(sha1(data));
    }

    public String sha1Hex(String data) {
        return Hex.encodeHexString(sha1(data));
    }

    public byte[] sha256(byte[] data) {
        return getSha256Digest().digest(data);
    }

    public byte[] sha256(InputStream data) throws IOException {
        return digest(getSha256Digest(), data);
    }

    public byte[] sha256(String data) {
        return sha256(StringUtils.getBytesUtf8(data));
    }

    public String sha256Hex(byte[] data) {
        return Hex.encodeHexString(sha256(data));
    }

    public String sha256Hex(InputStream data) throws IOException {
        return Hex.encodeHexString(sha256(data));
    }

    public String sha256Hex(String data) {
        return Hex.encodeHexString(sha256(data));
    }

    public byte[] sha384(byte[] data) {
        return getSha384Digest().digest(data);
    }

    public byte[] sha384(InputStream data) throws IOException {
        return digest(getSha384Digest(), data);
    }

    public byte[] sha384(String data) {
        return sha384(StringUtils.getBytesUtf8(data));
    }

    public String sha384Hex(byte[] data) {
        return Hex.encodeHexString(sha384(data));
    }

    public String sha384Hex(InputStream data) throws IOException {
        return Hex.encodeHexString(sha384(data));
    }

    public String sha384Hex(String data) {
        return Hex.encodeHexString(sha384(data));
    }

    public byte[] sha512(byte[] data) {
        return getSha512Digest().digest(data);
    }

    public byte[] sha512(InputStream data) throws IOException {
        return digest(getSha512Digest(), data);
    }

    public byte[] sha512(String data) {
        return sha512(StringUtils.getBytesUtf8(data));
    }

    public String sha512Hex(byte[] data) {
        return Hex.encodeHexString(sha512(data));
    }

    public String sha512Hex(InputStream data) throws IOException {
        return Hex.encodeHexString(sha512(data));
    }

    public String sha512Hex(String data) {
        return Hex.encodeHexString(sha512(data));
    }

    public MessageDigest updateDigest(MessageDigest messageDigest, byte[] valueToDigest) {
        messageDigest.update(valueToDigest);
        return messageDigest;
    }

    public MessageDigest updateDigest(MessageDigest digest, InputStream data) throws IOException {
        byte[] buffer = new byte[1024];

        for(int read = data.read(buffer, 0, 1024); read > -1; read = data.read(buffer, 0, 1024)) {
            digest.update(buffer, 0, read);
        }

        return digest;
    }

    public MessageDigest updateDigest(MessageDigest messageDigest, String valueToDigest) {
        messageDigest.update(StringUtils.getBytesUtf8(valueToDigest));
        return messageDigest;
    }
    
}
