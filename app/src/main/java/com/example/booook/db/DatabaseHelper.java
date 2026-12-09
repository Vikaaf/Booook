package com.example.booook.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.booook.model.Book;


public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "booook.db";
    public static final int DATABASE_VERSION = 2;

    private static final String SQL_CREATE_GENRES = "CREATE TABLE " + DBContract.GenreEntry.TABLE_NAME + " ("
            + DBContract.GenreEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + DBContract.GenreEntry.COLUMN_NAME_NAME + " TEXT NOT NULL UNIQUE, "
            + DBContract.GenreEntry.COLUMN_NAME_COLOR + " TEXT NOT NULL)";

    private static final String SQL_CREATE_BOOKS = "CREATE TABLE " + DBContract.BookEntry.TABLE_NAME + " ("
            + DBContract.BookEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + DBContract.BookEntry.COLUMN_NAME_TITLE + " TEXT NOT NULL, "
            + DBContract.BookEntry.COLUMN_NAME_AUTHOR + " TEXT NOT NULL, "
            + DBContract.BookEntry.COLUMN_NAME_GENRE_ID + " INTEGER REFERENCES " + DBContract.GenreEntry.TABLE_NAME + "(" + DBContract.GenreEntry._ID + ") ON DELETE SET NULL, "
            + DBContract.BookEntry.COLUMN_NAME_STATUS + " INTEGER NOT NULL DEFAULT 0, "
            + DBContract.BookEntry.COLUMN_NAME_RATING + " REAL NOT NULL DEFAULT 0, "
            + DBContract.BookEntry.COLUMN_NAME_NOTE + " TEXT, "
            + DBContract.BookEntry.COLUMN_NAME_ADDED_AT + " INTEGER NOT NULL)";

    // Жанры по умолчанию: название и цвет обложки
    static final String[][] DEFAULT_GENRES = {
            {"Классика", "#6C5CE7"},
            {"Фэнтези", "#00A389"},
            {"Детектив", "#2D3436"},
            {"Фантастика", "#0984E3"},
            {"Роман", "#E17055"},
            {"Нон-фикшн", "#FDCB6E"},
            {"Поэзия", "#E84393"},
            {"Учебная литература", "#636E72"}
    };

    // Книги: название, автор, номер жанра, статус, оценка
    static final Object[][] SAMPLE_BOOKS = {
            {"Мастер и Маргарита", "Михаил Булгаков", 0, Book.STATUS_READ, 5f},
            {"Преступление и наказание", "Фёдор Достоевский", 0, Book.STATUS_READING, 0f},
            {"Хоббит", "Джон Р. Р. Толкин", 1, Book.STATUS_WANT, 0f},
            {"Убийство в «Восточном экспрессе»", "Агата Кристи", 2, Book.STATUS_READ, 4.5f},
            {"Пикник на обочине", "Аркадий и Борис Стругацкие", 3, Book.STATUS_WANT, 0f}
    };

    private static DatabaseHelper instance;

    // Один экземпляр на всё приложение
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext(), DATABASE_NAME);
        }
        return instance;
    }


    public DatabaseHelper(Context context, String name) {
        super(context, name, null, DATABASE_VERSION);
    }

    //включает проверку внешних ключей
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Вызывается один раз - когда базы ещё нет на устройстве
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_GENRES);
        db.execSQL(SQL_CREATE_BOOKS);
        fillStartData(db);
    }

    /** Вызывается, когда увеличили DATABASE_VERSION. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + DBContract.BookEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + DBContract.GenreEntry.TABLE_NAME);
        onCreate(db);
    }

    /** Записывает в таблицы начальные жанры и книги. */
    private void fillStartData(SQLiteDatabase db) {
        long[] genreIds = new long[DEFAULT_GENRES.length];
        for (int i = 0; i < DEFAULT_GENRES.length; i++) {
            ContentValues cv = new ContentValues();
            cv.put(DBContract.GenreEntry.COLUMN_NAME_NAME, DEFAULT_GENRES[i][0]);
            cv.put(DBContract.GenreEntry.COLUMN_NAME_COLOR, DEFAULT_GENRES[i][1]);
            genreIds[i] = db.insert(DBContract.GenreEntry.TABLE_NAME, null, cv);
        }
        long now = System.currentTimeMillis();
        for (int i = 0; i < SAMPLE_BOOKS.length; i++) {
            Object[] b = SAMPLE_BOOKS[i];
            ContentValues cv = new ContentValues();
            cv.put(DBContract.BookEntry.COLUMN_NAME_TITLE, (String) b[0]);
            cv.put(DBContract.BookEntry.COLUMN_NAME_AUTHOR, (String) b[1]);
            cv.put(DBContract.BookEntry.COLUMN_NAME_GENRE_ID, genreIds[(Integer) b[2]]);
            cv.put(DBContract.BookEntry.COLUMN_NAME_STATUS, (Integer) b[3]);
            cv.put(DBContract.BookEntry.COLUMN_NAME_RATING, (Float) b[4]);
            cv.put(DBContract.BookEntry.COLUMN_NAME_ADDED_AT, now - (SAMPLE_BOOKS.length - i) * 60_000L);
            db.insert(DBContract.BookEntry.TABLE_NAME, null, cv);
        }
    }
}