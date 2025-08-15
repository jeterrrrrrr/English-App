//package com.example.englishapp;
//
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.content.res.Resources;
//import android.net.Uri;
//import android.os.Bundle;
//
//import android.util.TypedValue;
//import android.view.LayoutInflater;
//import android.view.View;
//import com.bumptech.glide.Glide;
//
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.TextView;
//import android.widget.Toast;
//
//
//import androidx.annotation.Nullable;
//import androidx.appcompat.app.AlertDialog;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.constraintlayout.widget.ConstraintLayout;
//
//import androidx.core.widget.TextViewCompat;
//import androidx.gridlayout.widget.GridLayout;
//
//import com.google.android.material.bottomsheet.BottomSheetDialog;
//
//
//import java.util.Random;
//
//
//
//public class ActivitySettings extends AppCompatActivity {
//    private ImageView imageViewAvatar;
//    private TextView textViewUsername;
//    private ConstraintLayout constraintLayoutName;
//    private static final int REQUEST_CODE_PICK_IMAGE = 1001;
//    private int[] avatarIds = {
//            R.drawable.album,
//            R.drawable.avatar1,
//            R.drawable.avatar2,
//            R.drawable.avatar3,
//            R.drawable.avatar4,
//            R.drawable.avatar5,
//            R.drawable.avatar6,
//            R.drawable.avatar7,
//            R.drawable.avatar8
//    };
//    private int selectedAvatar;
//    private String username;
//    private Uri selectedAvatarUri;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_settings);
//
//        initView();
//
//        setListeners();
//
//        getPreferenceData();
//
//        setViews();
//    }
//
//    private void initView(){
//        imageViewAvatar = findViewById(R.id.imageViewAvatar);
//        textViewUsername = findViewById(R.id.textViewUsername);
//        constraintLayoutName = findViewById(R.id.constraintLayoutName);
//    }
//
//    private void setListeners(){
//        imageViewAvatar.setOnClickListener(v -> showAvatarBottomSheet());
//        constraintLayoutName.setOnClickListener(v -> showNameDialog());
//    }
//
//    private void getPreferenceData(){
//        SharedPreferences sharedPreferences;
//        sharedPreferences = getSharedPreferences("user_data", MODE_PRIVATE);
//
//        selectedAvatar = sharedPreferences.getInt("avatar_id", R.drawable.avatar1);
//        username = sharedPreferences.getString("username", "User000");
//    }
//
//    private void setViews(){
//        imageViewAvatar.setImageResource(selectedAvatar);
//        textViewUsername.setText(username);
//    }
//
//    private void showAvatarBottomSheet() {
//        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
//        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_avatars, null);
//        GridLayout gridLayout = view.findViewById(R.id.gridAvatars);
//
//// 將 dp 轉 px
//        int paddingPx = (int) TypedValue.applyDimension(
//                TypedValue.COMPLEX_UNIT_DIP, 16, Resources.getSystem().getDisplayMetrics());
//
//        int screenWidth = Resources.getSystem().getDisplayMetrics().widthPixels;
//
//// 計算 avatarSize 和 margin
//        float avatarSizeF = (screenWidth - 2f * paddingPx) / 3.6f;
//        int avatarSize = (int) avatarSizeF;
//        int margin = (int) (avatarSizeF * 0.1f); // avatarSize * 10%
//
//// 設定 GridLayout padding
//        gridLayout.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
//        gridLayout.setColumnCount(3);
//
//        for (int avatarId : avatarIds) {
//            ImageView avatar = new ImageView(this);
//            avatar.setImageResource(avatarId);
//            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
//
//            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
//            params.width = avatarSize;
//            params.height = avatarSize;
//            params.setMargins(margin, margin, margin, margin);
//            avatar.setLayoutParams(params);
//
//            avatar.setOnClickListener(v -> {
//                selectedAvatar = avatarId;
//                imageViewAvatar.setImageResource(avatarId);
//                bottomSheetDialog.dismiss();
//                uploadPreferenceData();
//            });
//
//            gridLayout.addView(avatar);
//        }
//
////        for (int i = 0; i < avatarIds.length; i++) {
////            int avatarId = avatarIds[i];
////            ImageView avatar = new ImageView(this);
////            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
////
////            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
////            params.width = avatarSize;
////            params.height = avatarSize;
////            params.setMargins(margin, margin, margin, margin);
////            avatar.setLayoutParams(params);
////
////            avatar.setImageResource(avatarId);
////
////            if (i == 0) {
////                // 第一個是「從相簿選擇」
////                 // 改成你的相簿圖示
////                avatar.setOnClickListener(v -> {
////                    bottomSheetDialog.dismiss();
////                    // 啟動相簿選擇
////                    Intent intent = new Intent(Intent.ACTION_PICK);
////                    intent.setType("image/*");
////                    startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE);
////                });
////            } else {
////                avatar.setOnClickListener(v -> {
////                    selectedAvatar = avatarId;
////                    imageViewAvatar.setImageResource(avatarId);
////                    bottomSheetDialog.dismiss();
////                    uploadPreferenceData();
////                });
////            }
//
////            gridLayout.addView(avatar);
////        }
//
//        bottomSheetDialog.setContentView(view);
//        bottomSheetDialog.show();
//    }
//
////    @Override
////    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
////        super.onActivityResult(requestCode, resultCode, data);
////        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
////            Uri imageUri = data.getData();
////
////            // 這一步只有在 ACTION_OPEN_DOCUMENT 下才能成功
////            final int takeFlags = data.getFlags() &
////                    (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
////
////            getContentResolver().takePersistableUriPermission(imageUri, takeFlags);
////                Glide.with(this)
////                        .load(imageUri)
////                        .circleCrop()
////                        .into(imageViewAvatar);
////                selectedAvatarUri = imageUri; // 如果你有儲存使用者圖片
////                uploadPreferenceData(); // 儲存選擇結果（可改為儲存 URI）
////
////        }
////    }
//
//    private void uploadPreferenceData() {
//        SharedPreferences sharePrefer = getSharedPreferences("user_data", MODE_PRIVATE);
//        SharedPreferences.Editor editor = sharePrefer.edit();
//
////        if (selectedAvatarUri != null) {
////            // 如果是從相簿選的，儲存 Uri 字串
////            editor.putString("avatar_uri", selectedAvatarUri.toString());
////            editor.remove("avatar_id"); // 清除預設 avatar id
////        } else {
////            // 使用內建頭像資源 id
////            editor.putInt("avatar_id", selectedAvatar);
////            editor.remove("avatar_uri"); // 清除相簿 Uri
////        }
////        editor.remove("avatar_uri");
//        editor.putInt("avatar_id", selectedAvatar);
//        editor.putString("username", username);
//        editor.apply();
//    }
//
//    private void showNameDialog() {
//        View dialogView = LayoutInflater.from(ActivitySettings.this).inflate(R.layout.dialog_set_name, null);
//        EditText editTextName = dialogView.findViewById(R.id.editTextName);
//        Button buttonCancel = dialogView.findViewById(R.id.buttonCancel);
//        Button buttonOk = dialogView.findViewById(R.id.buttonOk);
//
//        AutoSizeHelper.autoSize(buttonCancel, 12, 18);
//        AutoSizeHelper.autoSize(buttonOk, 12, 18);
//
//        editTextName.setText(username);
//
//        AlertDialog dialog = new AlertDialog.Builder(ActivitySettings.this)
//                .setView(dialogView)
//                .setCancelable(true)
//                .create();
//        buttonCancel.setOnClickListener(view -> {
//            dialog.dismiss();
//        });
//
//        buttonOk.setOnClickListener(view -> {
//            if(editTextName.getText().toString().trim().length() <= 10) {
//                username = editTextName.getText().toString().trim();
//                textViewUsername.setText(username);
//                uploadPreferenceData();
//                dialog.dismiss();
//            }else{
//                Toast.makeText(this, "名稱不能超過10個字元", Toast.LENGTH_SHORT).show();
//            }
//        });
//
//        dialog.show();
//    }
//}




package com.example.englishapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.gridlayout.widget.GridLayout;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.yalantis.ucrop.UCrop;
import com.yalantis.ucrop.UCropActivity;
import com.yalantis.ucrop.UCrop.Options;

import java.io.File;
import java.util.Random;

public class ActivitySettings extends AppCompatActivity {

    private ActivityResultLauncher<Intent> cropImageLauncher;
    private ImageView imageViewAvatar;
    private TextView textViewUsername;
    private ConstraintLayout constraintLayoutName;
    private static final int REQUEST_CODE_PICK_IMAGE = 1001;

    private int[] avatarIds = {
                R.drawable.album,
            R.drawable.avatar1,
            R.drawable.avatar2,
            R.drawable.avatar3,
            R.drawable.avatar4,
            R.drawable.avatar5,
            R.drawable.avatar6,
            R.drawable.avatar7,
            R.drawable.avatar8
    };
    private int selectedAvatar;
    private Uri selectedAvatarUri;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initView();
        getPreferenceData();
        setListeners();
        setViews();

        cropImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> { doAfterCrop(result); } );

    }
    //-------------------------------------------------------------------------------
    private void doAfterCrop(ActivityResult result)
    {
        if (result.getResultCode() == RESULT_OK)
        {
            Uri resultUri = UCrop.getOutput(result.getData());
            if (resultUri != null)
            {
                selectedAvatarUri = resultUri;
                selectedAvatar = 0;
//                Glide.with(this).load(resultUri).circleCrop().into(imageViewAvatar);
                Glide.with(this).load(resultUri).circleCrop() .skipMemoryCache(true).diskCacheStrategy(DiskCacheStrategy.NONE).into(imageViewAvatar);
                uploadPreferenceData();
            }
        } else if (result.getResultCode() == UCrop.RESULT_ERROR)
        {
            Throwable cropError = UCrop.getError(result.getData());
            Toast.makeText(this, "裁切失敗：" + cropError.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    //-------------------------------------------------------------------------------
    private void initView() {
        imageViewAvatar = findViewById(R.id.imageViewAvatar);
        textViewUsername = findViewById(R.id.textViewUsername);
        constraintLayoutName = findViewById(R.id.constraintLayoutName);
    }

    private void setListeners() {
        imageViewAvatar.setOnClickListener(v -> showAvatarBottomSheet());
        constraintLayoutName.setOnClickListener(v -> showNameDialog());
    }

    private void getPreferenceData() {
        SharedPreferences sharedPreferences = getSharedPreferences("user_data", MODE_PRIVATE);
        selectedAvatar = sharedPreferences.getInt("avatar_id", R.drawable.avatar1);
        username = sharedPreferences.getString("username", "User000");
        String uriStr = sharedPreferences.getString("avatar_uri", null);
        if (uriStr != null) {
            selectedAvatarUri = Uri.parse(uriStr);
            selectedAvatar = 0;
        }
    }
    private void setViews()
    {
        if (selectedAvatarUri != null)
        {
            Glide.with(this).load(selectedAvatarUri).circleCrop().into(imageViewAvatar);
        }
        else if (selectedAvatar != 0)
        {
            imageViewAvatar.setImageResource(selectedAvatar);
        } else
        {
            imageViewAvatar.setImageResource(R.drawable.avatar1); // fallback
        }
        textViewUsername.setText(username);
    }

//    private void setViews()
//    {
//        if (selectedAvatarUri != null)
//        {
//            Glide.with(this).load(selectedAvatarUri).circleCrop().into(imageViewAvatar);
//        } else {
//            imageViewAvatar.setImageResource(selectedAvatar);
//        }
//        textViewUsername.setText(username);
//    }

    private void showAvatarBottomSheet()
    {


        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_avatars, null);
        GridLayout grid = view.findViewById(R.id.gridAvatars);

// 將 dp 轉 px
        int padding = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 16, Resources.getSystem().getDisplayMetrics());

        int screenWidth = Resources.getSystem().getDisplayMetrics().widthPixels;

// 計算 avatarSize 和 margin
        float avatarSizeF = (screenWidth - 2f * padding) / 3.6f;
        int size = (int) avatarSizeF;
        int margin = (int) (avatarSizeF * 0.1f); // avatarSize * 10%

// 設定 GridLayout padding
        grid.setPadding(padding, padding, padding, padding);
        grid.setColumnCount(3);


        for (int i = 0; i < avatarIds.length; i++) {
            int id = avatarIds[i];
            ImageView avatar = new ImageView(this);
            avatar.setImageResource(id);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = size;
            params.height = size;
            params.setMargins(margin, margin, margin, margin);
            avatar.setLayoutParams(params);

            if (i == 0)
            {
                avatar.setOnClickListener(v -> {
                    dialog.dismiss();
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.setType("image/*");
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);


                    startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE);
                });
            }
            else
            {
                avatar.setOnClickListener(v -> {
                    selectedAvatar = id;  selectedAvatarUri=null;
                    imageViewAvatar.setImageResource(id);
                    dialog.dismiss();
                    uploadPreferenceData();
                });
            }
            grid.addView(avatar);
        }
        dialog.setContentView(view);
        dialog.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == RESULT_OK && data != null)
        {   selectedAvatarUri = null;
            selectedAvatar = 0;
            Uri sourceUri = data.getData();
            if (sourceUri != null) {
                File file = new File(getCacheDir(), "cropped_avatar.jpg");
                Uri destUri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);

                try {
                    final int takeFlags = data.getFlags() &
                            (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    getContentResolver().takePersistableUriPermission(sourceUri, takeFlags);
                } catch (SecurityException e) {
                    Log.w("MyTag", "權限失敗: " + e.getMessage());
                }

                Options options = new Options();
                options.setFreeStyleCropEnabled(false);
                options.setCircleDimmedLayer(true);
                options.setHideBottomControls(true);
                options.setToolbarColor(getColor(R.color.black));
                options.setStatusBarColor(getColor(R.color.white));
                options.setToolbarWidgetColor(getColor(R.color.white));
                options.setShowCropGrid(true);
                options.setCompressionQuality(90);
                options.setHideBottomControls(true);

                Intent cropIntent = UCrop.of(sourceUri, destUri)
                        .withAspectRatio(1, 1)
                        .withMaxResultSize(512, 512)
                        .withOptions(options)
                        .getIntent(this);


                cropIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                cropImageLauncher.launch(cropIntent);
            }
        }
    }

    private void uploadPreferenceData()
    {
        SharedPreferences sp = getSharedPreferences("user_data", MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();

        if (selectedAvatarUri != null)
        {
            editor.putString("avatar_uri", selectedAvatarUri.toString());
            editor.remove("avatar_id");
        } else
        {
            editor.putInt("avatar_id", selectedAvatar);
            editor.remove("avatar_uri");
        }
        editor.putString("username", username);
        editor.apply();
    }

    private void showNameDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_set_name, null);
        EditText editText = view.findViewById(R.id.editTextName);
        editText.setText(username);
        Button cancel = view.findViewById(R.id.buttonCancel);
        Button ok = view.findViewById(R.id.buttonOk);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(true)
                .create();

        cancel.setOnClickListener(v -> dialog.dismiss());

        ok.setOnClickListener(v -> {
            String name = editText.getText().toString().trim();
            if (name.length() <= 10) {
                username = name;
                textViewUsername.setText(username);
                uploadPreferenceData();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "名稱不能超過10個字元", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }
}
