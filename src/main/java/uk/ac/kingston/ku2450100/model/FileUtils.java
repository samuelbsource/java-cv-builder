package uk.ac.kingston.ku2450100.model;

import java.io.File;

public class FileUtils {

    public static String getExtension(File f) {
        String ext = null;
        String s = f.getName();
        int i = s.lastIndexOf('.');

        if (i > 0 && i < s.length() - 1) {
            ext = s.substring(i + 1).toLowerCase();
        }
        return ext;
    }

    public static File replaceExtension(File f, String newExt) {
        String ext = getExtension(f);
        String absPath = f.getAbsolutePath();
        if (ext == null) {
            return new File(absPath + "." + newExt);
        } else {
            return new File(
                absPath.substring(0, absPath.length() - ext.length()) + newExt
            );
        }
    }
}
