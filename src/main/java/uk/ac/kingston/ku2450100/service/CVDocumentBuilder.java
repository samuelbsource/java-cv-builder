package uk.ac.kingston.ku2450100.service;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.security.InvalidParameterException;
import java.util.LinkedList;
import java.util.List;
import javax.swing.JEditorPane;
import javax.swing.JFrame;

public class CVDocumentBuilder extends JFrame {

    JEditorPane editor;

    public CVDocumentBuilder(
        String title,
        String name,
        String email,
        String position1,
        String position2
    ) {
        setSize(600, 800);

        editor = new JEditorPane();
        editor.setContentType("text/html");
        editor.setText(
            generateDocument(title, name, email, position1, position2)
        );
        editor.setVisible(true);

        add(editor);
    }

    // "Print" the editor into image
    public BufferedImage captureImage() {
        setVisible(true);
        doLayout();
        revalidate();
        BufferedImage image = new BufferedImage(
            editor.getWidth(),
            editor.getHeight(),
            BufferedImage.TYPE_INT_RGB
        );
        Graphics2D graphics = image.createGraphics();
        editor.printAll(graphics);
        graphics.dispose();
        setVisible(false);
        return image;
    }

    private String generateDocument(
        String title,
        String name,
        String email,
        String position1,
        String position2
    ) {
        LinkedList<String> htmlDocument = new LinkedList<>(
            List.of("<html><body>")
        );

        if (name == null) {
            throw new InvalidParameterException("Name cannot be null");
        }

        // Generate name:
        if (title != null) {
            htmlDocument.add("<h1>" + title + " " + name + "</h1>");
        } else {
            htmlDocument.add("<h1>" + name + "</h1>");
        }

        // Generate email:
        if (email != null) {
            htmlDocument.add(
                "<p>Email: <a href=\"mailto:" +
                    email +
                    "\">" +
                    email +
                    "</a></p>"
            );
        }

        if (position1 != null || position2 != null) {
            htmlDocument.add("<h3>Experience</h3><ul>");

            // Generate Position 1:
            if (position1 != null) {
                htmlDocument.add("<li><i>" + position1 + "</i></li>");
            }

            // Generate Position 2:
            if (position2 != null) {
                htmlDocument.add("<li><i>" + position2 + "</i></li>");
            }

            htmlDocument.add("</ul></body></html>");
        } else {
            htmlDocument.add("</body></html>");
        }

        return String.join("", htmlDocument);
    }
}
