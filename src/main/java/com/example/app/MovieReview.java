package com.example.app;

import android.os.Parcel;
import android.os.Parcelable;

public class MovieReview implements Parcelable {
    private int id;
    private String movieName;
    private String director;
    private String genre;
    private int year;
    private int duration;
    private float ratingBar;
    private String englishMovie;
    private String spanishMovie;
    private String frenchMovie;
    private String reviewText;

    public MovieReview(int id, String movieName, String director, String genre, int year,
                       int duration, float ratingBar, String englishMovie, String spanishMovie,
                       String frenchMovie, String reviewText) {
        this.id = id;
        this.movieName = movieName != null ? movieName.trim() : "";
        this.director = director != null ? director.trim() : "";
        this.genre = genre != null ? genre.trim() : "";
        this.year = validateYear(year);
        this.duration = validateDuration(duration);
        this.ratingBar = validateRating(ratingBar);
        this.englishMovie = englishMovie != null ? englishMovie.trim() : "";
        this.spanishMovie = spanishMovie != null ? spanishMovie.trim() : "";
        this.frenchMovie = frenchMovie != null ? frenchMovie.trim() : "";
        this.reviewText = reviewText != null ? reviewText.trim() : "";
    }

    protected MovieReview(Parcel in) {
        id = in.readInt();
        movieName = in.readString();
        director = in.readString();
        genre = in.readString();
        year = in.readInt();
        duration = in.readInt();
        ratingBar = in.readFloat();
        englishMovie = in.readString();
        spanishMovie = in.readString();
        frenchMovie = in.readString();
        reviewText = in.readString();
    }

    public static final Creator<MovieReview> CREATOR = new Creator<MovieReview>() {
        @Override
        public MovieReview createFromParcel(Parcel in) {
            return new MovieReview(in);
        }

        @Override
        public MovieReview[] newArray(int size) {
            return new MovieReview[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(movieName);
        dest.writeString(director);
        dest.writeString(genre);
        dest.writeInt(year);
        dest.writeInt(duration);
        dest.writeFloat(ratingBar);
        dest.writeString(englishMovie);
        dest.writeString(spanishMovie);
        dest.writeString(frenchMovie);
        dest.writeString(reviewText);
    }

    @Override
    public String toString() {
        // For ListView display
        return movieName + " (" + year + ")";
    }

    public String toDetailedString() {
        return "MovieReview{" +
                "id=" + id +
                ", movieName='" + movieName + '\'' +
                ", director='" + director + '\'' +
                ", genre='" + genre + '\'' +
                ", year=" + year +
                ", duration=" + duration +
                ", ratingBar=" + ratingBar +
                ", englishMovie='" + englishMovie + '\'' +
                ", spanishMovie='" + spanishMovie + '\'' +
                ", frenchMovie='" + frenchMovie + '\'' +
                ", reviewText='" + reviewText + '\'' +
                '}';
    }

    private int validateYear(int year) {
        if (year < 1888 || year > 2100) {
            return 2000; // Default to a reasonable year if invalid
        }
        return year;
    }

    private int validateDuration(int duration) {
        if (duration < 1 || duration > 600) {
            return 120; // Default to 2 hours if invalid
        }
        return duration;
    }

    private float validateRating(float rating) {
        if (rating < 0 || rating > 5) {
            return 0; // Default to 0 if invalid
        }
        return rating;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMovieName() {
        return movieName != null ? movieName : "";
    }

    public void setMovieName(String movieName) {
        this.movieName = movieName != null ? movieName.trim() : "";
    }

    public String getDirector() {
        return director != null ? director : "";
    }

    public void setDirector(String director) {
        this.director = director != null ? director.trim() : "";
    }

    public String getGenre() {
        return genre != null ? genre : "";
    }

    public void setGenre(String genre) {
        this.genre = genre != null ? genre.trim() : "";
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = validateYear(year);
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = validateDuration(duration);
    }

    public float getRatingBar() {
        return ratingBar;
    }

    public void setRatingBar(float ratingBar) {
        this.ratingBar = validateRating(ratingBar);
    }

    public String getEnglishMovie() {
        return englishMovie != null ? englishMovie : "";
    }

    public void setEnglishMovie(String englishMovie) {
        this.englishMovie = englishMovie != null ? englishMovie.trim() : "";
    }

    public String getSpanishMovie() {
        return spanishMovie != null ? spanishMovie : "";
    }

    public void setSpanishMovie(String spanishMovie) {
        this.spanishMovie = spanishMovie != null ? spanishMovie.trim() : "";
    }

    public String getFrenchMovie() {
        return frenchMovie != null ? frenchMovie : "";
    }

    public void setFrenchMovie(String frenchMovie) {
        this.frenchMovie = frenchMovie != null ? frenchMovie.trim() : "";
    }

    public String getReviewText() {
        return reviewText != null ? reviewText : "";
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText != null ? reviewText.trim() : "";
    }
}