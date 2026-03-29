package uk.ac.kingston.ku2450100.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

public class CSVParser {

    public CSVParser() {
        super();
    }

    /**
     *  Read CSV line by line, skipping header and parsing each row.
     *  It returns LinkedList since it expects each row will be processed further outside of this method.
     * @param filePath
     * @return
     * @throws IOException
     */
    public List<LinkedList<String>> fromFile(File file) throws IOException {
        FileReader fileReader = new FileReader(file);
        BufferedReader bufferedReader = new BufferedReader(fileReader);
        List<LinkedList<String>> lines = new ArrayList<LinkedList<String>>();
        String line;

        // Skip header line
        bufferedReader.readLine();

        // Read every line, one by one
        while ((line = bufferedReader.readLine()) != null) {
            // Read the line itself
            lines.add(
                // Split by comma
                Arrays.stream(line.split(","))
                    .map((String part) -> {
                        // replace with comma
                        return part.replaceAll("%%%%|////", ",");
                    })
                    .collect(Collectors.toCollection(LinkedList::new))
            );
        }

        bufferedReader.close();
        return lines;
    }

    // Serialise the file, too lazy to make a new class for that
    public void writeToFile(File file, List<LinkedList<String>> data)
        throws IOException {
        FileWriter fileWriter = new FileWriter(file, false);

        // Write header
        fileWriter.write("Section,Sub-Section,Variants\n");

        // Write rows
        for (LinkedList<String> row : data) {
            String rowString = row
                .stream()
                .map(part -> part.replaceAll(",", "%%%%"))
                .collect(Collectors.joining(","));

            fileWriter.write(rowString);
            fileWriter.write("\n");
        }

        fileWriter.close();
    }
}
