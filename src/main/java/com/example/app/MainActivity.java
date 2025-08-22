package com.example.app;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    EditText movie_name, director, year, duration, review_text, search_query;
    RatingBar ratingBar;
    CheckBox englishMovie, spanishMovie, frenchMovie;
    Button btnSave, btnUpdate, btnClear;
    Spinner genreSpinner;
    ListView listView;
    Toolbar toolbar;
    DatabaseAccessModifier databaseAccessModifier;
    CustomReviewAdapter arrayAdapter;
    MovieReview selectedReview = null;
    String[] genres = {"Action", "Comedy", "Drama", "Horror", "Sci-Fi", "Romance", "Thriller"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        movie_name = findViewById(R.id.movie_name);
        director = findViewById(R.id.director);
        year = findViewById(R.id.year);
        duration = findViewById(R.id.duration);
        review_text = findViewById(R.id.review_text);
        search_query = findViewById(R.id.search_query);
        ratingBar = findViewById(R.id.ratingBar);
        englishMovie = findViewById(R.id.englishMovie);
        spanishMovie = findViewById(R.id.spanishMovie);
        frenchMovie = findViewById(R.id.frenchMovie);
        btnSave = findViewById(R.id.btnSave);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnClear = findViewById(R.id.btnClear);
        genreSpinner = findViewById(R.id.genre_spinner);
        listView = findViewById(R.id.listView);

        databaseAccessModifier = new DatabaseAccessModifier(this);

        ArrayAdapter<String> genreAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, genres);
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genreSpinner.setAdapter(genreAdapter);

        arrayAdapter = new CustomReviewAdapter(this, databaseAccessModifier.getResultList());
        listView.setAdapter(arrayAdapter);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnSave.setOnClickListener(v -> {
            if (validateInputs()) {
                try {
                    MovieReview review = createReviewFromInputs(-1);
                    boolean success = databaseAccessModifier.addOne(review);
                    Toast.makeText(this, success ? "Review Saved!" : "Failed to save review",
                            Toast.LENGTH_SHORT).show();
                    if (success) {
                        clearInputs();
                        updateListView();
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnUpdate.setOnClickListener(v -> {
            if (selectedReview == null) {
                Toast.makeText(this, "Please select a review to update", Toast.LENGTH_SHORT).show();
                return;
            }
            if (validateInputs()) {
                try {
                    MovieReview review = createReviewFromInputs(selectedReview.getId());
                    boolean success = databaseAccessModifier.updateOne(review);
                    Toast.makeText(this, success ? "Review Updated!" : "Failed to update review",
                            Toast.LENGTH_SHORT).show();
                    if (success) {
                        clearInputs();
                        updateListView();
                        selectedReview = null;
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnClear.setOnClickListener(v -> {
            clearInputs();
            selectedReview = null;
            Toast.makeText(this, "Form cleared", Toast.LENGTH_SHORT).show();
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            selectedReview = arrayAdapter.getItem(position);
            populateInputs(selectedReview);
            Toast.makeText(this, "Selected: " + selectedReview.getMovieName(),
                    Toast.LENGTH_SHORT).show();
        });

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            MovieReview review = arrayAdapter.getItem(position);
            new AlertDialog.Builder(this)
                    .setTitle("Delete Review")
                    .setMessage("Are you sure you want to delete '" + review.getMovieName() + "'?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        boolean success = databaseAccessModifier.deleteOne(review);
                        Toast.makeText(this, success ? "Review deleted" : "Failed to delete review",
                                Toast.LENGTH_SHORT).show();
                        if (success) {
                            updateListView();
                            if (selectedReview != null && selectedReview.getId() == review.getId()) {
                                clearInputs();
                                selectedReview = null;
                            }
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });

        search_query.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                updateListView(s.toString().trim());
            }
        });
    }

    private boolean validateInputs() {
        boolean isValid = true;
        String movieName = movie_name.getText().toString().trim();
        String directorName = director.getText().toString().trim();
        String yearStr = year.getText().toString().trim();
        String durationStr = duration.getText().toString().trim();

        if (movieName.isEmpty()) {
            movie_name.setError("Movie title is required");
            isValid = false;
        } else if (movieName.length() > 100) {
            movie_name.setError("Title too long (max 100 characters)");
            isValid = false;
        }

        if (directorName.isEmpty()) {
            director.setError("Director name is required");
            isValid = false;
        } else if (directorName.length() > 100) {
            director.setError("Director name too long (max 100 characters)");
            isValid = false;
        }

        if (yearStr.isEmpty()) {
            year.setError("Year is required");
            isValid = false;
        } else {
            try {
                int yearValue = Integer.parseInt(yearStr);
                if (yearValue < 1888 || yearValue > 2100) {
                    year.setError("Year must be between 1888 and 2100");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                year.setError("Invalid year format");
                isValid = false;
            }
        }

        if (durationStr.isEmpty()) {
            duration.setError("Duration is required");
            isValid = false;
        } else {
            try {
                int durationValue = Integer.parseInt(durationStr);
                if (durationValue < 1 || durationValue > 600) {
                    duration.setError("Duration must be between 1 and 600 minutes");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                duration.setError("Invalid duration format");
                isValid = false;
            }
        }

        if (!englishMovie.isChecked() && !spanishMovie.isChecked() && !frenchMovie.isChecked()) {
            Toast.makeText(this, "Please select at least one language", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (genreSpinner.getSelectedItem() == null || genreSpinner.getSelectedItem().toString().isEmpty()) {
            Toast.makeText(this, "Please select a genre", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        return isValid;
    }

    private MovieReview createReviewFromInputs(int id) {
        return new MovieReview(
                id,
                movie_name.getText().toString().trim(),
                director.getText().toString().trim(),
                genreSpinner.getSelectedItem().toString(),
                Integer.parseInt(year.getText().toString().trim()),
                Integer.parseInt(duration.getText().toString().trim()),
                ratingBar.getRating(),
                englishMovie.isChecked() ? "English" : "",
                spanishMovie.isChecked() ? "Spanish" : "",
                frenchMovie.isChecked() ? "French" : "",
                review_text.getText().toString().trim()
        );
    }

    private void populateInputs(MovieReview review) {
        movie_name.setText(review.getMovieName());
        director.setText(review.getDirector());
        year.setText(String.valueOf(review.getYear()));
        duration.setText(String.valueOf(review.getDuration()));
        ratingBar.setRating(review.getRatingBar());
        review_text.setText(review.getReviewText());
        englishMovie.setChecked(!review.getEnglishMovie().isEmpty());
        spanishMovie.setChecked(!review.getSpanishMovie().isEmpty());
        frenchMovie.setChecked(!review.getFrenchMovie().isEmpty());

        for (int i = 0; i < genres.length; i++) {
            if (genres[i].equals(review.getGenre())) {
                genreSpinner.setSelection(i);
                break;
            }
        }
    }

    private void clearInputs() {
        movie_name.setText("");
        director.setText("");
        year.setText("");
        duration.setText("");
        ratingBar.setRating(0);
        review_text.setText("");
        englishMovie.setChecked(false);
        spanishMovie.setChecked(false);
        frenchMovie.setChecked(false);
        genreSpinner.setSelection(0);
        movie_name.setError(null);
        director.setError(null);
        year.setError(null);
        duration.setError(null);
    }

    private void updateListView() {
        updateListView("");
    }

    private void updateListView(String query) {
        arrayAdapter.clear();
        arrayAdapter.addAll(query.isEmpty() ? databaseAccessModifier.getResultList() :
                databaseAccessModifier.searchReviews(query));
        arrayAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseAccessModifier != null) {
            databaseAccessModifier.closeDatabase();
        }
    }

    private class CustomReviewAdapter extends ArrayAdapter<MovieReview> {
        private final Context context;
        private final List<MovieReview> reviews;

        public CustomReviewAdapter(Context context, List<MovieReview> reviews) {
            super(context, R.layout.review_list_item, reviews);
            this.context = context;
            this.reviews = reviews;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.review_list_item, parent, false);
                holder = new ViewHolder();
                holder.title = convertView.findViewById(R.id.review_title);
                holder.details = convertView.findViewById(R.id.review_details);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            MovieReview review = reviews.get(position);
            holder.title.setText(review.getMovieName());
            holder.details.setText(String.format("Year: %d | Rating: %.1f | Genre: %s",
                    review.getYear(), review.getRatingBar(), review.getGenre()));

            return convertView;
        }

        private class ViewHolder {
            TextView title;
            TextView details;
        }
    }
}