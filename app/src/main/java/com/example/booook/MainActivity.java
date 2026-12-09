package com.example.booook;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Context;

import com.example.booook.db.BookRepository;
import com.example.booook.model.Book;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

// Главный экран

public class MainActivity extends BaseActivity {

    private LinearLayout readingContainer;
    private TextView readCount;
    private BookRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = new BookRepository(this);
        readingContainer = findViewById(R.id.reading_container);
        readCount = findViewById(R.id.read_count);

        setupBottomNav(R.id.nav_home);

        // Колокольчик открывает настройки уведомлений (явное намерение)
        ImageButton bell = findViewById(R.id.bell_button);
        bell.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        // Кнопка на баннере открывает форму новой книги
        MaterialButton bannerButton = findViewById(R.id.banner_button);
        bannerButton.setOnClickListener(v -> startActivity(new Intent(this, EditBookActivity.class)));

        // Если в настройках включены напоминания, показываем уведомление при открытии
        boolean remindersOn = getSharedPreferences("settings", Context.MODE_PRIVATE)
                .getBoolean("reminders", false);
        if (remindersOn) {
            NotificationHelper.show(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        showBooks();
    }

    private void showBooks() {
        List<Book> books = repository.getAllBooks();
        int readCounter = 0;
        readingContainer.removeAllViews();

        for (Book book : books) {
            if (book.getStatus() == Book.STATUS_READ) {
                readCounter++;
            }
            if (book.getStatus() == Book.STATUS_READING) {
                readingContainer.addView(createCover(book));
            }
        }
        readCount.setText(getString(R.string.home_read_count, readCounter, books.size()));
    }

    /** Собирает обложку книги из макета item_cover.xml. */
    private View createCover(Book book) {
        View item = getLayoutInflater().inflate(R.layout.item_cover, readingContainer, false);
        MaterialCardView card = item.findViewById(R.id.cover_card);
        TextView initials = item.findViewById(R.id.cover_initials);
        TextView title = item.findViewById(R.id.cover_title);

        card.setCardBackgroundColor(parseColor(repository.getGenreColor(book.getGenreId())));
        initials.setText(Book.initials(book.getTitle()));
        title.setText(book.getTitle());

        // Нажатие на обложку открывает карточку книги
        item.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookActivity.class);
            intent.putExtra("book_id", book.getId());
            startActivity(intent);
        });
        return item;
    }

    private int parseColor(String hex) {
        try {
            return Color.parseColor(hex);
        } catch (IllegalArgumentException e) {
            return Color.GRAY;
        }
    }
}