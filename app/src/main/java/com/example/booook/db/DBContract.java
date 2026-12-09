package com.example.booook.db;

import android.provider.BaseColumns;

/** Контрактный класс: контейнер констант с именами таблиц и столбцов.*/
public final class DBContract {

    private DBContract() {}

    /** Таблица жанров. */
    public static class GenreEntry implements BaseColumns {
        public static final String TABLE_NAME = "genres";
        public static final String COLUMN_NAME_NAME = "name";    // TEXT, уникальное
        public static final String COLUMN_NAME_COLOR = "color";  // TEXT, #RRGGBB
    }

    /** Таблица книг. */
    public static class BookEntry implements BaseColumns {
        public static final String TABLE_NAME = "books";
        public static final String COLUMN_NAME_TITLE = "title";            // TEXT
        public static final String COLUMN_NAME_AUTHOR = "author";          // TEXT
        public static final String COLUMN_NAME_GENRE_ID = "genre_id";      // INTEGER → genres._id
        public static final String COLUMN_NAME_STATUS = "status";          // INTEGER 0/1/2
        public static final String COLUMN_NAME_RATING = "rating";          // REAL 0..5
        public static final String COLUMN_NAME_NOTE = "note";              // TEXT
        public static final String COLUMN_NAME_ADDED_AT = "added_at";      // INTEGER, мс
    }
}