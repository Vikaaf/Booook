package com.example.booook;

import android.os.Bundle;
import android.widget.TextView;

import com.example.booook.db.BookRepository;
import com.example.booook.model.Book;

import java.util.List;

// О приложении: описание и статистика, которая считается по данным из БД.

public class AboutActivity extends BaseActivity {

    private BookRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        repository = new BookRepository(this);
        setupBottomNav(R.id.nav_about);
    }


    @Override
    protected void onResume() {
        super.onResume();

        List<Book> books = repository.getAllBooks();
        int read = 0;
        int reading = 0;
        for (Book book : books) {
            if (book.getStatus() == Book.STATUS_READ) read++;
            if (book.getStatus() == Book.STATUS_READING) reading++;
        }

        ((TextView) findViewById(R.id.stat_books)).setText(String.valueOf(books.size()));
        ((TextView) findViewById(R.id.stat_read)).setText(String.valueOf(read));
        ((TextView) findViewById(R.id.stat_reading)).setText(String.valueOf(reading));
        ((TextView) findViewById(R.id.stat_genres))
                .setText(String.valueOf(repository.getGenres().size()));
    }
}