package com.example.labex7;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddEditBookActivity extends AppCompatActivity {

    private TextView formTitleTextView;
    private EditText titleEditText, authorEditText, genreEditText, yearEditText;
    private Button saveButton, cancelButton;
    private DatabaseHelper dbHelper;
    private int bookId = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_book);

        formTitleTextView = findViewById(R.id.formTitleTextView);
        titleEditText = findViewById(R.id.titleEditText);
        authorEditText = findViewById(R.id.authorEditText);
        genreEditText = findViewById(R.id.genreEditText);
        yearEditText = findViewById(R.id.yearEditText);
        saveButton = findViewById(R.id.saveButton);
        cancelButton = findViewById(R.id.cancelButton);

        dbHelper = new DatabaseHelper(this);

        // Check if editing existing book
        if (getIntent().hasExtra("book_id")) {
            isEditMode = true;
            bookId = getIntent().getIntExtra("book_id", -1);
            formTitleTextView.setText("Edit Book");

            titleEditText.setText(getIntent().getStringExtra("book_title"));
            authorEditText.setText(getIntent().getStringExtra("book_author"));
            genreEditText.setText(getIntent().getStringExtra("book_genre"));
            yearEditText.setText(String.valueOf(getIntent().getIntExtra("book_year", 0)));
        }

        saveButton.setOnClickListener(v -> saveBook());
        cancelButton.setOnClickListener(v -> finish());
    }

    private void saveBook() {
        String title = titleEditText.getText().toString().trim();
        String author = authorEditText.getText().toString().trim();
        String genre = genreEditText.getText().toString().trim();
        String yearStr = yearEditText.getText().toString().trim();

        if (title.isEmpty() || author.isEmpty() || genre.isEmpty() || yearStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid year", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isEditMode) {
            // Update existing book
            Book book = new Book(bookId, title, author, genre, year);
            dbHelper.updateBook(book);
            Toast.makeText(this, "Book updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            // Add new book
            Book book = new Book(title, author, genre, year);
            dbHelper.addBook(book);
            Toast.makeText(this, "Book added successfully", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}