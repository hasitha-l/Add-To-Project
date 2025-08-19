package com.s23010277.petcarepro;



import android.content.ContentValues;

import android.content.Context;

import android.database.Cursor;

import android.database.sqlite.SQLiteDatabase;

import android.database.sqlite.SQLiteOpenHelper;



public class DBHelper extends SQLiteOpenHelper {



    private static final String DATABASE_NAME = "petcarepro2.db";

    private static final int DATABASE_VERSION = 2; // Increment version if schema changes



// Table names

    public static final String TABLE_USERS = "Users";

    public static final String TABLE_RESERVATIONS = "Reservations";

    public static final String TABLE_REMINDERS = "Reminders";



    public DBHelper(Context context) {

        super(context, DATABASE_NAME, null, DATABASE_VERSION);

    }



    @Override

    public void onCreate(SQLiteDatabase db) {

// Create Users table

        db.execSQL(

                "CREATE TABLE " + TABLE_USERS + " (" +

                        "UserID INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        "Name TEXT NOT NULL, " +

                        "Email TEXT UNIQUE NOT NULL, " + // Email must be unique

                        "Password TEXT NOT NULL)"

        );



// Create Reservations table

        db.execSQL(

                "CREATE TABLE " + TABLE_RESERVATIONS + " (" +

                        "ReservationID INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        "UserID INTEGER NOT NULL, " +

                        "SpotID TEXT NOT NULL, " +

                        "TimeStamp TEXT NOT NULL, " +

                        "FOREIGN KEY(UserID) REFERENCES " + TABLE_USERS + "(UserID))"

        );



// Create Reminders table

        db.execSQL(

                "CREATE TABLE " + TABLE_REMINDERS + " (" +

                        "ReminderID INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        "Type TEXT NOT NULL, " +

                        "Date TEXT NOT NULL, " +

                        "Time TEXT NOT NULL, " +

                        "Notify INTEGER NOT NULL)" // 0 for false, 1 for true

        );

    }



    @Override

    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

// This method is called when the database needs to be upgraded.

// For simplicity, we drop and recreate all tables, which means data will be lost.

// In a real app, you would perform ALTER TABLE statements to preserve data.

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REMINDERS);

        onCreate(db); // Recreate tables with the new schema

    }



    /**

     * Inserts a new user into the Users table.

     * @param name The name of the user.

     * @param email The email of the user (must be unique).

     * @param password The password of the user.

     * @return true if the user was inserted successfully, false otherwise (e.g., email already exists).

     */

    public boolean insertUser(String name, String email, String password) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("Name", name);

        values.put("Email", email);

        values.put("Password", password);



// insert() returns the row ID of the newly inserted row, or -1 if an error occurred.

        long result = db.insert(TABLE_USERS, null, values);

        db.close(); // Close the database connection

        return result != -1;

    }



    /**

     * Checks if a user exists with the given email and password.

     * @param email The email to check.

     * @param password The password to check.

     * @return true if a user with matching credentials is found, false otherwise.

     */

    public boolean checkUser(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = null;

        boolean exists = false;

        try {

            cursor = db.rawQuery(

                    "SELECT * FROM " + TABLE_USERS + " WHERE Email = ? AND Password = ?",

                    new String[]{email, password}

            );

            exists = (cursor != null && cursor.moveToFirst());

        } finally {

            if (cursor != null) {

                cursor.close(); // Ensure cursor is closed

            }

            db.close(); // Close the database connection

        }

        return exists;

    }



    /**

     * Inserts a new reservation into the Reservations table.

     * @param userId The ID of the user making the reservation.

     * @param spotId The ID of the spot being reserved.

     * @param timestamp The timestamp of the reservation.

     */

    public void insertReservation(int userId, String spotId, String timestamp) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("UserID", userId);

        values.put("SpotID", spotId);

        values.put("TimeStamp", timestamp);

        db.insert(TABLE_RESERVATIONS, null, values);

        db.close();

    }



    /**

     * Fetches all reservations from the Reservations table.

     * @return A Cursor containing all reservation records. Remember to close the cursor after use.

     */

    public Cursor getAllReservations() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery("SELECT * FROM " + TABLE_RESERVATIONS, null);

    }



    /**

     * Adds a new reminder to the Reminders table.

     * @param type The type of reminder (e.g., "Vaccination", "Medication").

     * @param date The date of the reminder (e.g., "DD/MM/YYYY").

     * @param time The time of the reminder (e.g., "HH:MM AM/PM").

     * @param notify A boolean indicating whether notifications should be enabled (true for 1, false for 0).

     * @return true if the reminder was added successfully, false otherwise.

     */

    public boolean addReminder(String type, String date, String time, boolean notify) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("Type", type);

        values.put("Date", date);

        values.put("Time", time);

        values.put("Notify", notify ? 1 : 0); // Convert boolean to integer for SQLite

        long result = db.insert(TABLE_REMINDERS, null, values);

        db.close();

        return result != -1;

    }



    /**

     * Fetches all reminders from the Reminders table, ordered by newest first.

     * @return A Cursor containing all reminder records. Remember to close the cursor after use.

     */

    public Cursor getAllReminders() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery("SELECT * FROM " + TABLE_REMINDERS + " ORDER BY ReminderID DESC", null);

    }

}