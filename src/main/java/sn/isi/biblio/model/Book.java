package sn.isi.biblio.model;

public class Book {
    private Integer id;
    private String isbn;
    private String title;
    private Integer publicationYear;
    private String publisher;
    private Integer pageCount;
    private int totalCopies;
    private int availableCopies;
    private Integer categoryId;
    private Integer authorId;

    private String categoryLabel;
    private String authorName;

    public Book() { }

    public Book(String isbn, String title, Integer publicationYear, String publisher,
                Integer pageCount, int totalCopies, int availableCopies,
                Integer categoryId, Integer authorId) {
        this.isbn = isbn;
        this.title = title;
        this.publicationYear = publicationYear;
        this.publisher = publisher;
        this.pageCount = pageCount;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.categoryId = categoryId;
        this.authorId = authorId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Integer getPublicationYear() { return publicationYear; }
    public void setPublicationYear(Integer publicationYear) { this.publicationYear = publicationYear; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public Integer getPageCount() { return pageCount; }
    public void setPageCount(Integer pageCount) { this.pageCount = pageCount; }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public Integer getAuthorId() { return authorId; }
    public void setAuthorId(Integer authorId) { this.authorId = authorId; }

    public String getCategoryLabel() { return categoryLabel; }
    public void setCategoryLabel(String categoryLabel) { this.categoryLabel = categoryLabel; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    @Override
    public String toString() {
        return "[" + id + "] " + title + " | " + isbn
                + (authorName == null ? "" : " | " + authorName)
                + (categoryLabel == null ? "" : " | " + categoryLabel)
                + " | " + availableCopies + "/" + totalCopies + " dispo";
    }
}
