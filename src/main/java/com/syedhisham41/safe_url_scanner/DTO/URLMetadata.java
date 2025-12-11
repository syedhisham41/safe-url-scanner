package com.syedhisham41.safe_url_scanner.DTO;

public class URLMetadata {

    private String title;

    private String description;

    public URLMetadata() {
    }

    public URLMetadata(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}
