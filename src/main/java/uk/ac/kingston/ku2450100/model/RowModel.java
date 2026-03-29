package uk.ac.kingston.ku2450100.model;

public class RowModel {

    private String section;
    private String subsection;
    private String variant;
    private Boolean isSelected;

    public RowModel(String section, String subsection, String variant) {
        this.section = section;
        this.subsection = subsection;
        this.variant = variant;
        this.isSelected = false;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getSubsection() {
        return subsection;
    }

    public void setSubsection(String subsection) {
        this.subsection = subsection;
    }

    public String getVariant() {
        return variant;
    }

    public void setVariant(String variant) {
        this.variant = variant;
    }

    public Boolean getIsSelected() {
        return isSelected;
    }

    public void setIsSelected(Boolean isSelected) {
        this.isSelected = isSelected;
    }
}
