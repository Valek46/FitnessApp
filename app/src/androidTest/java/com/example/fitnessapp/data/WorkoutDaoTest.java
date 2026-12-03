package com.example.fitnessapp.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.fitnessapp.data.model.ExerciseLog;
import com.example.fitnessapp.data.model.WorkoutLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class WorkoutDaoTest {
    private static final String FIRST_USER = "test-user-1";
    private static final String SECOND_USER = "test-user-2";

    private AppDatabase database;
    private WorkoutDao dao;

    @Before
    public void openDatabase() {
        database = Room.inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().getTargetContext(),
                AppDatabase.class
        ).build();
        dao = database.workoutDao();
    }

    @After
    public void closeDatabase() {
        database.close();
    }

    @Test
    public void savedWorkoutRetainsDetailsAndExerciseLog() throws InterruptedException {
        List<ExerciseLog> exercises = Collections.singletonList(new ExerciseLog("Squat", 3, 10));
        WorkoutLog workout = new WorkoutLog(
                FIRST_USER, "Leg day", 1_000L, "45", "Felt good", 74.5f, exercises);

        long id = dao.insertLog(workout);
        List<WorkoutLog> history = firstValue(dao.getLogsByUser(FIRST_USER));

        assertTrue(id > 0);
        assertEquals(1, history.size());
        WorkoutLog saved = history.get(0);
        assertEquals(id, saved.getId());
        assertEquals(FIRST_USER, saved.getUserId());
        assertEquals("Leg day", saved.getPlanName());
        assertEquals(1_000L, saved.getCompletedAt());
        assertEquals("45", saved.getDuration());
        assertEquals("Felt good", saved.getNotes());
        assertEquals(74.5f, saved.getWeight(), 0.001f);
        assertEquals(1, saved.getExercisesLog().size());

        ExerciseLog exercise = saved.getExercisesLog().get(0);
        assertEquals("Squat", exercise.getExerciseName());
        assertEquals(3, exercise.getCompletedSets());
        assertEquals(10, exercise.getCompletedReps());
    }

    @Test
    public void historyIsSortedByWorkoutDateNewestFirst() throws InterruptedException {
        long newest = dao.insertLog(workout(FIRST_USER, 3_000L));
        long oldest = dao.insertLog(workout(FIRST_USER, 1_000L));
        long middle = dao.insertLog(workout(FIRST_USER, 2_000L));

        List<WorkoutLog> history = firstValue(dao.getLogsByUser(FIRST_USER));

        assertEquals(3, history.size());
        assertEquals(newest, history.get(0).getId());
        assertEquals(middle, history.get(1).getId());
        assertEquals(oldest, history.get(2).getId());
    }

    @Test
    public void historyOnlyIncludesTheRequestedUsersWorkouts() throws InterruptedException {
        long first = dao.insertLog(workout(FIRST_USER, 1_000L));
        long second = dao.insertLog(workout(SECOND_USER, 2_000L));

        List<WorkoutLog> firstHistory = firstValue(dao.getLogsByUser(FIRST_USER));
        List<WorkoutLog> secondHistory = firstValue(dao.getLogsByUser(SECOND_USER));

        assertEquals(1, firstHistory.size());
        assertEquals(first, firstHistory.get(0).getId());
        assertEquals(1, secondHistory.size());
        assertEquals(second, secondHistory.get(0).getId());
    }

    private static WorkoutLog workout(String userId, long completedAt) {
        return new WorkoutLog(userId, "Training plan", completedAt, "30", "", 0,
                Collections.emptyList());
    }

    private static <T> T firstValue(LiveData<T> data) throws InterruptedException {
        AtomicReference<T> result = new AtomicReference<>();
        CountDownLatch delivered = new CountDownLatch(1);
        Observer<T> observer = value -> {
            result.set(value);
            delivered.countDown();
        };
        var instrumentation = InstrumentationRegistry.getInstrumentation();
        instrumentation.runOnMainSync(() -> data.observeForever(observer));
        try {
            assertTrue("Room did not emit a value", delivered.await(10, TimeUnit.SECONDS));
            return result.get();
        } finally {
            instrumentation.runOnMainSync(() -> data.removeObserver(observer));
        }
    }
}
