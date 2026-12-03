import java.io.*;
import java.nio.charset.*;
import java.security.*;
import java.util.zip.*;

public class SecurityAndZipHelper {

    public String hashPasswordMd5(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }

    public String xorEncryptDecrypt(String text, String key) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            char k = key.charAt(i % key.length());
            result.append((char) (c ^ k));
        }
        return result.toString();
    }

    public void zipFile(String sourceFilePath, String zipFilePath) throws IOException {
        File zipFile = new File(zipFilePath);
        if (zipFile.getParentFile() != null) {
            zipFile.getParentFile().mkdirs();
        }

        FileInputStream fis = new FileInputStream(sourceFilePath);
        FileOutputStream fos = new FileOutputStream(zipFile);
        ZipOutputStream zos = new ZipOutputStream(fos);

        String entryName = new File(sourceFilePath).getName();
        zos.putNextEntry(new ZipEntry(entryName));

        byte[] buffer = new byte[1024];
        int length;
        while ((length = fis.read(buffer)) > 0) {
            zos.write(buffer, 0, length);
        }

        zos.closeEntry();
        zos.close();
        fis.close();
    }

    public void unzipFile(String zipFilePath, String destFilePath) throws IOException {
        File destFile = new File(destFilePath);
        if (destFile.getParentFile() != null) {
            destFile.getParentFile().mkdirs();
        }

        FileInputStream fis = new FileInputStream(zipFilePath);
        ZipInputStream zis = new ZipInputStream(fis);
        FileOutputStream fos = new FileOutputStream(destFile);

        ZipEntry entry = zis.getNextEntry();
        if (entry != null) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = zis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
            zis.closeEntry();
        }

        fos.close();
        zis.close();
        fis.close();
    }
}
