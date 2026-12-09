package com.example.booook;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.booook.db.BookRepository;
import com.example.booook.model.Book;
import com.example.booook.model.Genre;
import com.google.android.material.card.MaterialCardView;

import java.text.DateFormat;
import java.util.Date;

// Карточка книги: данные, кнопки «Изменить» и «Удалить».

public class BookActivity extends BaseActivity implements DeleteBookDialog.Listener {

    private BookRepository repository;
    private long bookId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book);

        repository = new BookRepository(this);
        bookId = getIntent().getLongExtra("book_id", -1);

        setupBottomNav(R.id.nav_shelf);

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        findViewById(R.id.edit_button).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditBookActivity.class);
            intent.putExtra("book_id", bookId);
            startActivity(intent);
        });

        findViewById(R.id.delete_button).setOnClickListener(v ->
                new DeleteBookDialog().show(getSupportFragmentManager(), "delete"));
    }


    @Override
    protected void onResume() {
        super.onResume();
        showBook();
    }

    private void showBook() {
        Book book = repository.getBook(bookId);
        if (book == null) {
            finish();
            return;
        }

        MaterialCardView cover = findViewById(R.id.book_cover);
        cover.setCardBackgroundColor(parseColor(repository.getGenreColor(book.getGenreId())));
        ((TextView) findViewById(R.id.book_initials)).setText(Book.initials(book.getTitle()));
        ((TextView) findViewById(R.id.book_name)).setText(book.getTitle());
        ((TextView) findViewById(R.id.book_author)).setText(book.getAuthor());

        // название жанра ищем в списке жанров по id
        String genreName = "";
        for (Genre genre : repository.getGenres()) {
            if (genre.getId() == book.getGenreId()) {
                genreName = genre.getName();
            }
        }
        ((TextView) findViewById(R.id.book_genre)).setText(genreName);

        int statusText = R.string.status_want;
        if (book.getStatus() == Book.STATUS_READING) statusText = R.string.status_reading;
        if (book.getStatus() == Book.STATUS_READ) statusText = R.string.status_read;
        ((TextView) findViewById(R.id.book_status)).setText(statusText);

        ((RatingBar) findViewById(R.id.book_rating)).setRating(book.getRating());

        // заметка: если пустая, карточку прячем
        String note = book.getNote();
        boolean hasNote = note != null && !note.trim().isEmpty();
        findViewById(R.id.note_card).setVisibility(hasNote ? View.VISIBLE : View.GONE);
        ((TextView) findViewById(R.id.book_note)).setText(note);

        // дата показывается в формате языка телефона
        DateFormat format = DateFormat.getDateInstance(DateFormat.LONG);
        ((TextView) findViewById(R.id.book_date)).setText(format.format(new Date(book.getAddedAt())));
    }

    // Вызывается из окна, когда нажали «Да»
    @Override
    public void onDeleteConfirmed() {
        repository.deleteBook(bookId);
        Toast.makeText(this, R.string.toast_deleted, Toast.LENGTH_SHORT).show();
        finish();
    }

    private int parseColor(String hex) {
        try {
            return Color.parseColor(hex);
        } catch (IllegalArgumentException e) {
            return Color.GRAY;
        }
    }
}