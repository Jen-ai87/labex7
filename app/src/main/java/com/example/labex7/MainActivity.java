package com.example.labex7;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ListView booksListView;
    private Button addBookButton;
    private DatabaseHelper dbHelper;
    private ArrayAdapter<Book> adapter;
    private List<Book> bookList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        booksListView = findViewById(R.id.booksListView);
        addBookButton = findViewById(R.id.addBookButton);

        dbHelper = new DatabaseHelper(this);

        loadBooks();

        addBookButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditBookActivity.class);
            startActivity(intent);
        });

        booksListView.setOnItemClickListener((parent, view, position, id) -> {
            Book selectedBook = bookList.get(position);
            showBookOptionsDialog(selectedBook);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }

    private void loadBooks() {
        bookList = dbHelper.getAllBooks();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, bookList);
        booksListView.setAdapter(adapter);
    }

    private void showBookOptionsDialog(Book book) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(book.getTitle());
        builder.setItems(new CharSequence[]{"Edit", "Delete"}, (dialog, which) -> {
            if (which == 0) {
                // Edit Book
                Intent intent = new Intent(MainActivity.this, AddEditBookActivity.class);
                intent.putExtra("book_id", book.getId());
                intent.putExtra("book_title", book.getTitle());
                intent.putExtra("book_author", book.getAuthor());
                intent.putExtra("book_genre", book.getGenre());
                intent.putExtra("book_year", book.getYear());
                startActivity(intent);
            } else {
                // Delete Book - Confirm modal before delete
                showDeleteConfirmation(book);
            }
        });
        builder.show();
    }

    private void showDeleteConfirmation(Book book) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Book");
        builder.setMessage("Are you sure you want to delete \"" + book.getTitle() + "\"?");
        builder.setPositiveButton("Delete", (dialog, which) -> {
            dbHelper.deleteBook(book.getId());
            loadBooks();
            Toast.makeText(MainActivity.this, "Book deleted", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}