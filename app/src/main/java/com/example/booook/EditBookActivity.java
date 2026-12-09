package com.example.booook;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.booook.db.BookRepository;
import com.example.booook.model.Book;
import com.example.booook.model.Genre;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.List;

//Добавление новой книги или изменение существующей.
//Если в Intent есть "book_id", экран открыт для изменения.

public class EditBookActivity extends BaseActivity {

    private BookRepository repository;
    private EditText inputTitle, inputAuthor, inputNote;
    private Spinner spinnerGenre;
    private MaterialButtonToggleGroup groupStatus;
    private RatingBar ratingBar;
    private List<Genre> genres;
    private Book editedBook; // null, если добавляем новую

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_book);

        repository = new BookRepository(this);
        inputTitle = findViewById(R.id.input_title);
        inputAuthor = findViewById(R.id.input_author);
        inputNote = findViewById(R.id.input_note);
        spinnerGenre = findViewById(R.id.spinner_genre);
        groupStatus = findViewById(R.id.group_status);
        ratingBar = findViewById(R.id.rating_bar);
        MaterialButton saveButton = findViewById(R.id.save_button);

        setupBottomNav(R.id.nav_add);

        // Жанры из БД показываем в выпадающем списке
        genres = repository.getGenres();
        ArrayAdapter<Genre> genreAdapter =
                new ArrayAdapter<>(this, R.layout.spinner_item, genres);
        genreAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerGenre.setAdapter(genreAdapter);

        // Режим изменения: заполняем поля данными книги
        long bookId = getIntent().getLongExtra("book_id", -1);
        if (bookId != -1) {
            editedBook = repository.getBook(bookId);
        }
        if (editedBook != null) {
            ((TextView) findViewById(R.id.screen_title)).setText(R.string.edit_title_change);
            inputTitle.setText(editedBook.getTitle());
            inputAuthor.setText(editedBook.getAuthor());
            inputNote.setText(editedBook.getNote());
            ratingBar.setRating(editedBook.getRating());
            for (int i = 0; i < genres.size(); i++) {
                if (genres.get(i).getId() == editedBook.getGenreId()) {
                    spinnerGenre.setSelection(i);
                }
            }
            if (editedBook.getStatus() == Book.STATUS_READING) {
                groupStatus.check(R.id.btn_reading);
            } else if (editedBook.getStatus() == Book.STATUS_READ) {
                groupStatus.check(R.id.btn_read);
            }
        }

        saveButton.setOnClickListener(v -> save());

        // Отмена: возвращаемся, ничего не сохраняя
        findViewById(R.id.cancel_button).setOnClickListener(v -> {
            if (editedBook == null) {
                startActivity(new Intent(this, ShelfActivity.class));
            }
            finish();
        });
    }

    private void save() {
        String title = inputTitle.getText().toString().trim();
        String author = inputAuthor.getText().toString().trim();
        if (title.isEmpty() || author.isEmpty()) {
            Toast.makeText(this, R.string.toast_fill, Toast.LENGTH_SHORT).show();
            return;
        }

        int status = Book.STATUS_WANT;
        int checked = groupStatus.getCheckedButtonId();
        if (checked == R.id.btn_reading) {
            status = Book.STATUS_READING;
        } else if (checked == R.id.btn_read) {
            status = Book.STATUS_READ;
        }

        Genre genre = (Genre) spinnerGenre.getSelectedItem();
        long genreId = genre.getId();

        if (editedBook == null) {
            Book book = new Book(title, author, genreId, status);
            book.setRating(ratingBar.getRating());
            book.setNote(inputNote.getText().toString().trim());
            repository.insertBook(book);
        } else {
            editedBook.setTitle(title);
            editedBook.setAuthor(author);
            editedBook.setGenreId(genreId);
            editedBook.setStatus(status);
            editedBook.setRating(ratingBar.getRating());
            editedBook.setNote(inputNote.getText().toString().trim());
            repository.updateBook(editedBook);
        }

        Toast.makeText(this, R.string.toast_saved, Toast.LENGTH_SHORT).show();
        // После сохранения показываем полку
        startActivity(new Intent(this, ShelfActivity.class));
        finish();
    }
}