package com.example.booook.model;


public class Book {

    // Статусы чтения (хранятся в БД как целое число)
    public static final int STATUS_WANT = 0;     // хочу прочитать
    public static final int STATUS_READING = 1;  // читаю
    public static final int STATUS_READ = 2;     // прочитана

    private long id;
    private String title;
    private String author;
    private long genreId;
    // Заполняется при чтении из БД через JOIN с таблицей genres
    private String genreName;
    private String genreColor;
    private int status = STATUS_WANT;
    private float rating;
    private String note;

    private long addedAt;

    public Book() {
    }

    public Book(String title, String author, long genreId, int status) {
        this.title = title;
        this.author = author;
        this.genreId = genreId;
        this.status = status;
    }

    public static String initials(String title) {
        if (title == null) return "";
        String[] words = title.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.length() <= 2) continue;
            for (int i = 0; i < w.length(); i++) {
                if (Character.isLetterOrDigit(w.charAt(i))) {
                    sb.append(Character.toUpperCase(w.charAt(i)));
                    break;
                }
            }
            if (sb.length() >= 2) break;
        }
        return sb.toString();
    }

    public static boolean isValidStatus(int status) {
        return status == STATUS_WANT || status == STATUS_READING || status == STATUS_READ;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public long getGenreId() { return genreId; }
    public void setGenreId(long genreId) { this.genreId = genreId; }

    public String getGenreName() { return genreName; }
    public void setGenreName(String genreName) { this.genreName = genreName; }

    public String getGenreColor() { return genreColor; }
    public void setGenreColor(String genreColor) { this.genreColor = genreColor; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public long getAddedAt() { return addedAt; }
    public void setAddedAt(long addedAt) { this.addedAt = addedAt; }
}