package com.group8.appcarservice.data.local.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.group8.appcarservice.data.local.BookingDao;
import com.group8.appcarservice.data.local.CarDao;
import com.group8.appcarservice.data.local.ConversationDao;
import com.group8.appcarservice.data.local.MessageDao;
import com.group8.appcarservice.data.local.PostDao;
import com.group8.appcarservice.data.local.ReviewDao;
import com.group8.appcarservice.data.local.UserDao;
import com.group8.appcarservice.data.local.db.entity.BookingEntity;
import com.group8.appcarservice.data.local.db.entity.CarEntity;
import com.group8.appcarservice.data.local.db.entity.ConversationEntity;
import com.group8.appcarservice.data.local.db.entity.MessageEntity;
import com.group8.appcarservice.data.local.db.entity.PostEntity;
import com.group8.appcarservice.data.local.db.entity.ReviewEntity;
import com.group8.appcarservice.data.local.db.entity.UserEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                UserEntity.class,
                CarEntity.class,
                BookingEntity.class,
                ReviewEntity.class,
                ConversationEntity.class,
                MessageEntity.class,
                PostEntity.class
        },
        version = 3, // Increased version to fix schema mismatch
        exportSchema = false
)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract UserDao userDao();

    public abstract CarDao carDao();

    public abstract BookingDao bookingDao();

    public abstract ReviewDao reviewDao();

    public abstract ConversationDao conversationDao();

    public abstract MessageDao messageDao();

    public abstract PostDao postDao();

    private static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "app_car_service.db"
                            )
                            .allowMainThreadQueries()
                            .addCallback(new Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    databaseWriteExecutor.execute(() ->
                                            DatabaseSeeder.seed(getInstance(context)));
                                }
                            })
                            .fallbackToDestructiveMigration() // Add this for dev
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    public static ExecutorService getExecutor() {
        return databaseWriteExecutor;
    }
}
