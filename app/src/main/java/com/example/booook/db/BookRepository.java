package com.example.booook.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.booook.model.Book;
import com.example.booook.model.Genre;

import java.util.ArrayList;
import java.util.List;

// Чтение и запись данных в базу: insert, query, update, delete.
// Активити будут работать с базой только через этот класс.

public class BookRepository {

    private final DatabaseHelper helper;

    public BookRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    // Запись

    // Добавляет книгу. Возвращает id новой строки или -1, если была ошибка
    public long insertBook(Book book) {
        SQLiteDatabase db = helper.getWritableDatabase(); //открывает базу для записи
        book.setAddedAt(System.currentTimeMillis()); // время добавления «сейчас»
        long id = db.insert(DBContract.BookEntry.TABLE_NAME, null, toValues(book));
        book.setId(id);
        return id;
    }

    // Меняет данные книги. Возвращает true, если строка найдена и изменена
    public boolean updateBook(Book book) {
        SQLiteDatabase db = helper.getWritableDatabase();
        String selection = DBContract.BookEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(book.getId())};
        return db.update(DBContract.BookEntry.TABLE_NAME, toValues(book), selection, selectionArgs) > 0;
        // (таблица, данные, условие поиска, значение для условия)
        // сформировали where запрос
    }

    // Удаляет книгу по id
    public boolean deleteBook(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        String selection = DBContract.BookEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        return db.delete(DBContract.BookEntry.TABLE_NAME, selection, selectionArgs) > 0;
    }

    // Чтение

    // Все книги, новые сверху
    public List<Book> getAllBooks() {
        List<Book> result = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.query(
                DBContract.BookEntry.TABLE_NAME,
                null,   // все столбцы
                null,   // без условия WHERE
                null,
                null,
                null,
                DBContract.BookEntry.COLUMN_NAME_ADDED_AT + " DESC");
        while (cursor.moveToNext()) {
            result.add(fromCursor(cursor));
        }
        cursor.close();
        return result;
    }

    // Одна книга по id или null, если такой нет
    public Book getBook(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String selection = DBContract.BookEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        Cursor cursor = db.query(DBContract.BookEntry.TABLE_NAME, null,
                selection, selectionArgs, null, null, null);
        Book book = null;
        if (cursor.moveToFirst()) {
            book = fromCursor(cursor);
        }
        cursor.close();
        return book;
    }

    // Все жанры по алфавиту
    public List<Genre> getGenres() {
        List<Genre> result = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.query(DBContract.GenreEntry.TABLE_NAME, null, null, null,
                null, null, DBContract.GenreEntry.COLUMN_NAME_NAME);
        int idCol = cursor.getColumnIndexOrThrow(DBContract.GenreEntry._ID); //получает номер (индекс) столбца по его имени
        int nameCol = cursor.getColumnIndexOrThrow(DBContract.GenreEntry.COLUMN_NAME_NAME);
        int colorCol = cursor.getColumnIndexOrThrow(DBContract.GenreEntry.COLUMN_NAME_COLOR);
        while (cursor.moveToNext()) {
            result.add(new Genre(cursor.getLong(idCol), cursor.getString(nameCol), cursor.getString(colorCol)));
        }
        cursor.close();
        return result;
    }

    // Цвет жанра по id
    public String getGenreColor(long genreId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.query(DBContract.GenreEntry.TABLE_NAME,
                new String[]{DBContract.GenreEntry.COLUMN_NAME_COLOR},
                DBContract.GenreEntry._ID + " = ?", new String[]{String.valueOf(genreId)},
                null, null, null);
        String color = "#9E9E9E";
        if (cursor.moveToFirst()) {
            color = cursor.getString(0);
        }
        cursor.close();
        return color;
    }


    // Кладёт поля книги в ContentValues
    // ключ - это название колонки в БД, а значение - данные из Java-объекта
    private ContentValues toValues(Book book) {
        ContentValues values = new ContentValues();
        values.put(DBContract.BookEntry.COLUMN_NAME_TITLE, book.getTitle());
        values.put(DBContract.BookEntry.COLUMN_NAME_AUTHOR, book.getAuthor());
        if (book.getGenreId() > 0) {
            values.put(DBContract.BookEntry.COLUMN_NAME_GENRE_ID, book.getGenreId());
        } else {
            values.putNull(DBContract.BookEntry.COLUMN_NAME_GENRE_ID);
        }
        values.put(DBContract.BookEntry.COLUMN_NAME_STATUS, book.getStatus());
        values.put(DBContract.BookEntry.COLUMN_NAME_RATING, book.getRating());
        values.put(DBContract.BookEntry.COLUMN_NAME_NOTE, book.getNote());
        values.put(DBContract.BookEntry.COLUMN_NAME_ADDED_AT, book.getAddedAt());
        return values;
    }

    // Собирает книгу из текущей строки курсора
    // превращает строку из БД в объект
    private Book fromCursor(Cursor c) {
        Book book = new Book();
        book.setId(c.getLong(c.getColumnIndexOrThrow(DBContract.BookEntry._ID)));
        book.setTitle(c.getString(c.getColumnIndexOrThrow(DBContract.BookEntry.COLUMN_NAME_TITLE)));
        book.setAuthor(c.getString(c.getColumnIndexOrThrow(DBContract.BookEntry.COLUMN_NAME_AUTHOR)));
        book.setGenreId(c.getLong(c.getColumnIndexOrThrow(DBContract.BookEntry.COLUMN_NAME_GENRE_ID)));
        book.setStatus(c.getInt(c.getColumnIndexOrThrow(DBContract.BookEntry.COLUMN_NAME_STATUS)));
        book.setRating(c.getFloat(c.getColumnIndexOrThrow(DBContract.BookEntry.COLUMN_NAME_RATING)));
        book.setNote(c.getString(c.getColumnIndexOrThrow(DBContract.BookEntry.COLUMN_NAME_NOTE)));
        book.setAddedAt(c.getLong(c.getColumnIndexOrThrow(DBContract.BookEntry.COLUMN_NAME_ADDED_AT)));
        return book;
    }
}