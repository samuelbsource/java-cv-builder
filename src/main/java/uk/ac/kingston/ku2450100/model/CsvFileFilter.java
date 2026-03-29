package uk.ac.kingston.ku2450100.model;

import java.io.File;
import javax.swing.filechooser.FileFilter;

public class CsvFileFilter extends FileFilter {

    public boolean accept(File f) {
        if (f.isDirectory()) {
            return true;
        }

        String extension = FileUtils.getExtension(f);
        if (extension != null) {
            if ("csv".equals(extension)) {
                return true;
            } else {
                return false;
            }
        }

        return false;
    }

    public String getDescription() {
        return "Only CSV files";
    }
}
