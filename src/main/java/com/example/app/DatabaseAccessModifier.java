package com.example.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseAccessModifier extends SQLiteOpenHelper {
    public static final String MOVIEREVIEW = "MOVIEREVIEW";
    public static final String ID = "ID";
    public static final String MOVIE_NAME = "MOVIE_NAME";
    public static final String DIRECTOR = "DIRECTOR";
    public static final String GENRE = "GENRE";
    public static final String YEAR = "YEAR";
    public static final String DURATION = "DURATION";
    public static final String RATING = "RATING";
    public static final String ENGLISH_MOVIE = "ENGLISH_MOVIE";
    public static final String SPANISH_MOVIE = "SPANISH_MOVIE";
    public static final String FRENCH_MOVIE = "FRENCH_MOVIE";
    public static final String REVIEW_TEXT = "REVIEW_TEXT";
    private static final String DATABASE_NAME = "moviereview.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseAccessModifier(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + MOVIEREVIEW + " (" +
                ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                MOVIE_NAME + " TEXT NOT NULL, " +
                DIRECTOR + " TEXT NOT NULL, " +
                GENRE + " TEXT NOT NULL, " +
                YEAR + " INTEGER NOT NULL, " +
                DURATION + " INTEGER NOT NULL, " +
                RATING + " FLOAT NOT NULL, " +
                ENGLISH_MOVIE + " TEXT, " +
                SPANISH_MOVIE + " TEXT, " +
                FRENCH_MOVIE + " TEXT, " +
                REVIEW_TEXT + " TEXT)";

        String createIndexMovieName = "CREATE INDEX idx_movie_name ON " + MOVIEREVIEW + "(" + MOVIE_NAME + ")";
        String createIndexDirector = "CREATE INDEX idx_director ON " + MOVIEREVIEW + "(" + DIRECTOR + ")";

        db.execSQL(createTable);
        db.execSQL(createIndexMovieName);
        db.execSQL(createIndexDirector);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + MOVIEREVIEW);
        onCreate(db);
    }

    public boolean addOne(MovieReview review) {
        if (review == null || review.getMovieName().isEmpty() || review.getDirector().isEmpty() ||
                review.getGenre().isEmpty()) {
            return false;
        }

        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(MOVIE_NAME, review.getMovieName());
            cv.put(DIRECTOR, review.getDirector());
            cv.put(GENRE, review.getGenre());
            cv.put(YEAR, review.getYear());
            cv.put(DURATION, review.getDuration());
            cv.put(RATING, review.getRatingBar());
            cv.put(ENGLISH_MOVIE, review.getEnglishMovie());
            cv.put(SPANISH_MOVIE, review.getSpanishMovie());
            cv.put(FRENCH_MOVIE, review.getFrenchMovie());
            cv.put(REVIEW_TEXT, review.getReviewText());

            long insert = db.insert(MOVIEREVIEW, null, cv);
            return insert != -1;
        } catch (Exception e) {
            return false;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    public boolean updateOne(MovieReview review) {
        if (review == null || review.getId() <= 0 || review.getMovieName().isEmpty() ||
                review.getDirector().isEmpty() || review.getGenre().isEmpty()) {
            return false;
        }

        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(MOVIE_NAME, review.getMovieName());
            cv.put(DIRECTOR, review.getDirector());
            cv.put(GENRE, review.getGenre());
            cv.put(YEAR, review.getYear());
            cv.put(DURATION, review.getDuration());
            cv.put(RATING, review.getRatingBar());
            cv.put(ENGLISH_MOVIE, review.getEnglishMovie());
            cv.put(SPANISH_MOVIE, review.getSpanishMovie());
            cv.put(FRENCH_MOVIE, review.getFrenchMovie());
            cv.put(REVIEW_TEXT, review.getReviewText());

            int rows = db.update(MOVIEREVIEW, cv, ID + " = ?", new String[]{String.valueOf(review.getId())});
            return rows > 0;
        } catch (Exception e) {
            return false;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    public boolean deleteOne(MovieReview review) {
        if (review == null || review.getId() <= 0) {
            return false;
        }

        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            int rows = db.delete(MOVIEREVIEW, ID + " = ?", new String[]{String.valueOf(review.getId())});
            return rows > 0;
        } catch (Exception e) {
            return false;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    public List<MovieReview> getResultList() {
        List<MovieReview> result = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM " + MOVIEREVIEW, null);

            if (cursor.moveToFirst()) {
                do {
                    MovieReview review = new MovieReview(
                            cursor.getInt(0),      // ID
                            cursor.getString(1),   // MOVIE_NAME
                            cursor.getString(2),   // DIRECTOR
                            cursor.getString(3),   // GENRE
                            cursor.getInt(4),      // YEAR
                            cursor.getInt(5),      // DURATION
                            cursor.getFloat(6),    // RATING
                            cursor.getString(7),   // ENGLISH_MOVIE
                            cursor.getString(8),   // SPANISH_MOVIE
                            cursor.getString(9),   // FRENCH_MOVIE
                            cursor.getString(10)   // REVIEW_TEXT
                    );
                    result.add(review);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            // Log exception for debugging
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return result;
    }

    public List<MovieReview> searchReviews(String query) {
        List<MovieReview> result = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            String sql = query.isEmpty() ?
                    "SELECT * FROM " + MOVIEREVIEW :
                    "SELECT * FROM " + MOVIEREVIEW + " WHERE " + MOVIE_NAME + " LIKE ? OR " +
                            DIRECTOR + " LIKE ? OR " + REVIEW_TEXT + " LIKE ?";
            cursor = query.isEmpty() ?
                    db.rawQuery(sql, null) :
                    db.rawQuery(sql, new String[]{"%" + query + "%", "%" + query + "%", "%" + query + "%"});

            if (cursor.moveToFirst()) {
                do {
                    MovieReview review = new MovieReview(
                            cursor.getInt(0),      // ID
                            cursor.getString(1),   // MOVIE_NAME
                            cursor.getString(2),   // DIRECTOR
                            cursor.getString(3),   // GENRE
                            cursor.getInt(4),      // YEAR
                            cursor.getInt(5),      // DURATION
                            cursor.getFloat(6),    // RATING
                            cursor.getString(7),   // ENGLISH_MOVIE
                            cursor.getString(8),   // SPANISH_MOVIE
                            cursor.getString(9),   // FRENCH_MOVIE
                            cursor.getString(10)   // REVIEW_TEXT
                    );
                    result.add(review);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            // Log exception for debugging
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return result;
    }

    public void closeDatabase() {
        SQLiteDatabase db = getWritableDatabase();
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}