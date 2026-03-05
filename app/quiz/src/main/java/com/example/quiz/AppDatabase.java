package com.example.quiz;

import static com.example.quiz.MainActivity.loadQuestionsFromAsset;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.List;
import java.util.concurrent.Executors;

@Database(entities = {Question.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
   
   private static AppDatabase db;


   public abstract QuestionDao questionDao();
  
   public static AppDatabase getDatabase(final Context context) {
       if (db == null) {
           db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "quiz_database")
                   .addCallback(new RoomDatabase.Callback(){
                       @Override
                       public void onCreate(@NonNull SupportSQLiteDatabase db) {
                           super.onCreate(db);
                           Executors.newSingleThreadExecutor().execute(() -> {
                               List<Question> questions = loadQuestionsFromAsset(context);
                               getDatabase(context).questionDao().insertAll(questions);
                           });

                       }}).build();
       }
       return db;
   }
}

