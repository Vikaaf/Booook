package com.example.booook;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.example.booook.db.BookRepository;
import com.example.booook.model.Book;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;


public class ShelfActivity extends BaseActivity {

    private static final int FILTER_ALL = -1;

    private BookRepository repository;
    private android.widget.LinearLayout booksContainer;
    private TextView emptyText;
    private MaterialButton[] chips;
    // -1 = все книги, иначе значение статуса (0, 1, 2)
    private int filter = FILTER_ALL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shelf);

        repository = new BookRepository(this);
        booksContainer = findViewById(R.id.books_container);
        emptyText = findViewById(R.id.empty_text);
        setupBottomNav(R.id.nav_shelf);

        chips = new MaterialButton[]{
                findViewById(R.id.chip_all),
                findViewById(R.id.chip_want),
                findViewById(R.id.chip_reading),
                findViewById(R.id.chip_read)
        };
        // значения фильтра для кнопок по порядку
        final int[] values = {FILTER_ALL, Book.STATUS_WANT, Book.STATUS_READING, Book.STATUS_READ};
        for (int i = 0; i < chips.length; i++) {
            final int value = values[i];
            chips[i].setOnClickListener(v -> {
                filter = value;
                showBooks();
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        showBooks();
    }

    private void showBooks() {
        // подсвечиваем выбранную кнопку
        int[] values = {FILTER_ALL, Book.STATUS_WANT, Book.STATUS_READING, Book.STATUS_READ};
        for (int i = 0; i < chips.length; i++) {
            boolean on = values[i] == filter;
            chips[i].setBackgroundTintList(ColorStateList.valueOf(
                    getColor(on ? R.color.accent : R.color.lavender)));
            chips[i].setTextColor(getColor(on ? R.color.white : R.color.accent));
        }

        booksContainer.removeAllViews();
        int count = 0;
        List<Book> books = repository.getAllBooks();
        for (Book book : books) {
            if (filter == FILTER_ALL || book.getStatus() == filter) {
                booksContainer.addView(createItem(book));
                count++;
            }
        }
        emptyText.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }

    // создание карточки
    private View createItem(Book book) {
        //XML-разметка в Java-объект
        View item = getLayoutInflater().inflate(R.layout.item_book, booksContainer, false);
        MaterialCardView cover = item.findViewById(R.id.item_cover);
        TextView initials = item.findViewById(R.id.item_initials);
        TextView title = item.findViewById(R.id.item_title);
        TextView author = item.findViewById(R.id.item_author);
        TextView status = item.findViewById(R.id.item_status);

        cover.setCardBackgroundColor(parseColor(repository.getGenreColor(book.getGenreId())));
        initials.setText(Book.initials(book.getTitle()));
        title.setText(book.getTitle());
        author.setText(book.getAuthor());
        status.setText(statusName(book.getStatus()));

        item.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookActivity.class);
            intent.putExtra("book_id", book.getId());
            startActivity(intent);
        });
        return item;
    }

    private String statusName(int status) {
        if (status == Book.STATUS_READING) return getString(R.string.status_reading);
        if (status == Book.STATUS_READ) return getString(R.string.status_read);
        return getString(R.string.status_want);
    }

    private int parseColor(String hex) {
        try {
            return Color.parseColor(hex);
        } catch (IllegalArgumentException e) {
            return Color.GRAY;
        }
    }
}