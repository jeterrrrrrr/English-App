package com.example.englishapp;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

import android.database.Cursor;
import android.util.Log;


import com.google.gson.Gson;

import java.io.IOException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class MySQLiteOpenHelper extends SQLiteOpenHelper {
    private  final Context context;
    private static final String DATABASE_NAME = "vocabulary.db";
    private static final int DATABASE_VERSION = 2;
    public static final String TABLE_NAME = "words";

    // 欄位名稱
    private static final String COLUMN_ID = "_id";
    private static final String COLUMN_ENGLISH_WORD = "english_word";
    private static final String COLUMN_CHINESE_TEXT = "chinese_text";
    private static final String COLUMN_PART_OF_SPEECH = "part_of_speech";
    private static final String COLUMN_FIRST_CHAR = "first_char";
    private static final String COLUMN_LEVEL = "level";
    private static final String COLUMN_IS_FAVORITE = "is_favorite";

    public MySQLiteOpenHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ENGLISH_WORD + " TEXT NOT NULL COLLATE NOCASE, " +
                COLUMN_PART_OF_SPEECH + " TEXT, " +
                COLUMN_CHINESE_TEXT + " TEXT, " +
                COLUMN_FIRST_CHAR + " TEXT, " +
                COLUMN_LEVEL + " INTEGER, " +
                COLUMN_IS_FAVORITE + " INTEGER DEFAULT 0)";

        db.execSQL(CREATE_TABLE);

        importJsonToDB(db, "vocabulary.json");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public class WordEntry {
        public String word;
        public int level;
        public String text;
        public String partOfSpeech;

        // 無參數建構子（Gson 需要）
        public WordEntry() {
        }
    }

    // ✅ 改成傳入 db
    private void importJsonToDB(SQLiteDatabase db, String assetFileName) {
        try {
            db.beginTransaction();

            InputStream is = context.getAssets().open(assetFileName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder builder = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }

            reader.close();
            is.close();

            Gson gson = new Gson();
            WordEntry[] wordArray = gson.fromJson(builder.toString(), WordEntry[].class);

            for (WordEntry entry : wordArray) {
                ContentValues values = new ContentValues();
                values.put(COLUMN_ENGLISH_WORD, entry.word);
                values.put(COLUMN_CHINESE_TEXT, entry.text);
                values.put(COLUMN_PART_OF_SPEECH, entry.partOfSpeech);
                values.put(COLUMN_FIRST_CHAR, String.valueOf(entry.word.charAt(0)));
                values.put(COLUMN_LEVEL, entry.level);
                db.insert(TABLE_NAME, null, values);
            }

            Log.d("DB_IMPORT", "匯入成功：" + wordArray.length + " 筆");
            db.setTransactionSuccessful();
        } catch (IOException e) {
            Log.d("DB_IMPORT", "匯入失敗：" + e.getMessage());
            e.printStackTrace();
        } finally {
            db.endTransaction();
        }
    }



    public void setFavorite(String englishWord, String chineseText, boolean isFavorite) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_FAVORITE, isFavorite ? 1 : 0);

        int rowsAffected = db.update(
                TABLE_NAME,
                values,
                COLUMN_ENGLISH_WORD + " = ? COLLATE NOCASE AND " + COLUMN_CHINESE_TEXT + " = ?",
                new String[]{englishWord, chineseText}
        );

        if (rowsAffected == 0) {
            Log.w("DB_UPDATE", "找不到單字：" + englishWord);
        } else {
            Log.d("DB_UPDATE", "已更新 favorite 狀態：" + englishWord + " = " + isFavorite);
        }
    }

    public Map<String, ArrayList<String>> getFilteredData(Map<String, String> filters) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        Map<String, ArrayList<String>> resultMap = new HashMap<>();

        String[] allColumns = {COLUMN_ID, COLUMN_ENGLISH_WORD, COLUMN_CHINESE_TEXT, COLUMN_PART_OF_SPEECH,
                COLUMN_FIRST_CHAR, COLUMN_LEVEL, COLUMN_IS_FAVORITE};

        try {
            StringBuilder queryBuilder = new StringBuilder();
            ArrayList<String> selectionArgsList = new ArrayList<>();

            queryBuilder.append("SELECT * FROM ").append(TABLE_NAME);

            // WHERE 條件
            int count = 0;
            for (Map.Entry<String, String> entry : filters.entrySet()) {
                if (entry.getValue().equals("all")) continue;

                if (count == 0) {
                    queryBuilder.append(" WHERE ");
                } else {
                    queryBuilder.append(" AND ");
                }

                queryBuilder.append(entry.getKey()).append(" = ?");
                selectionArgsList.add(entry.getValue());
                count++;
            }

            String[] selectionArgs = selectionArgsList.toArray(new String[0]);
            cursor = db.rawQuery(queryBuilder.toString(), selectionArgs);

            for (String column : allColumns) {
                resultMap.put(column, new ArrayList<String>());
            }

            if (cursor.moveToFirst()) {
                do {
                    for (String column : allColumns) {
                        int columnIndex = cursor.getColumnIndex(column);
                        if (columnIndex == -1) continue;
                        String value = cursor.isNull(columnIndex) ? "" : cursor.getString(columnIndex);
                        resultMap.get(column).add(value);
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DB_ERROR", "查詢失敗", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }

        return resultMap;
    }

    public Map<String, ArrayList<String>> getRandomData(Map<String, String> filters, int limit) {
        if (limit <= 0) return null;

        Map<String, ArrayList<String>> mapAllData = getFilteredData(filters);
        Map<String, ArrayList<String>> resultMap = new HashMap<>();

        String[] allColumns = {COLUMN_ID, COLUMN_ENGLISH_WORD, COLUMN_CHINESE_TEXT, COLUMN_PART_OF_SPEECH,
                COLUMN_FIRST_CHAR, COLUMN_LEVEL, COLUMN_IS_FAVORITE};

        try {

            Map<String, List<Integer>> indices = new HashMap<>();
            Map<String, String> englishToKey = new HashMap<>();
            Map<String, String> chineseToKey = new HashMap<>();

            for (int i = 0; i < mapAllData.get(COLUMN_ENGLISH_WORD).size(); i++) {
                String en = mapAllData.get(COLUMN_ENGLISH_WORD).get(i);
                String zh = mapAllData.get(COLUMN_CHINESE_TEXT).get(i);
                String existingKey = null;

                // 檢查是否已有英文或中文出現在其他 key 中
                if (englishToKey.containsKey(en)) {
                    existingKey = englishToKey.get(en);
                } else if (chineseToKey.containsKey(zh)) {
                    existingKey = chineseToKey.get(zh);
                }

                if (existingKey != null) {
                    indices.get(existingKey).add(i);
                } else {
                    String currKey = en + "::" + zh;
                    List<Integer> list = new ArrayList<>();
                    list.add(i);
                    indices.put(currKey, list);
                    englishToKey.put(en, currKey);
                    chineseToKey.put(zh, currKey);
                }
            }
            if(indices.size() < limit) return null;

            Set<Integer> selectedIndices = new HashSet<>();
            Random random = new Random();
            for (List<Integer> group : indices.values()) {
                int index = group.get(random.nextInt(group.size()));
                selectedIndices.add(index);
            }

            List<Integer> indexList = new ArrayList<>(selectedIndices);
            Collections.shuffle(indexList);
            List<Integer> randomIdx =  indexList.subList(0, limit);

            for (String column : allColumns) {
                resultMap.put(column, new ArrayList<>());
            }

            for (Integer index : randomIdx) {
                for (String column : allColumns) {
                    resultMap.get(column).add(mapAllData.get(column).get(index));
                }
            }
        } catch (Exception e) {
            Log.e("DB_ERROR", "查詢失敗", e);
        }
        return resultMap;
    }
}
