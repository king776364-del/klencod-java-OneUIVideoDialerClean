package com.example.oneuidialer;

import android.Manifest;
import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.speech.tts.TextToSpeech;
import android.telecom.TelecomManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    public static final String PREFS_NAME = "OneUIDialerPrefs";
    public static final String KEY_VIDEO_URI = "video_uri";
    public static final String KEY_ANNOUNCE_CALLER = "announce_caller";

    private static final int REQ_PICK_VIDEO = 201;
    private static final int REQ_DEFAULT_DIALER = 202;
    private static final int REQ_PERMISSIONS = 101;

    private View layoutHomeScreen;
    private View layoutKeypadPanel;
    private View layoutSettingsScreen;
    private View layoutDrawerMenu;

    private Button btnNavKeypad;
    private Button btnNavHome;

    private TextView tvDialedDisplay;
    private TextView tvSelectedVideo;
    private TextView tvSectionTitle;
    private Switch switchAnnounceCaller;
    private EditText etSearch;
    private ListView lvContacts;

    private final List<String> allContactsDisplay = new ArrayList<>();
    private final List<String> allContactsNumbers = new ArrayList<>();
    private final List<String> filteredDisplay = new ArrayList<>();
    private final List<String> filteredNumbers = new ArrayList<>();
    private ArrayAdapter<String> contactsAdapter;

    private TextToSpeech tts;
    private boolean ttsReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        layoutHomeScreen = findViewById(R.id.layoutHomeScreen);
        layoutKeypadPanel = findViewById(R.id.layoutKeypadPanel);
        layoutSettingsScreen = findViewById(R.id.layoutSettingsScreen);
        layoutDrawerMenu = findViewById(R.id.layoutDrawerMenu);

        btnNavKeypad = findViewById(R.id.btnNavKeypad);
        btnNavHome = findViewById(R.id.btnNavHome);

        tvDialedDisplay = findViewById(R.id.tvDialedDisplay);
        tvSelectedVideo = findViewById(R.id.tvSelectedVideo);
        tvSectionTitle = findViewById(R.id.tvSectionTitle);
        switchAnnounceCaller = findViewById(R.id.switchAnnounceCaller);
        etSearch = findViewById(R.id.etSearch);
        lvContacts = findViewById(R.id.lvContacts);

        Button btnOpenDrawer = findViewById(R.id.btnOpenDrawer);
        Button btnCloseDrawer = findViewById(R.id.btnCloseDrawer);
        Button btnDrawerContacts = findViewById(R.id.btnDrawerContacts);
        Button btnDrawerSettings = findViewById(R.id.btnDrawerSettings);
        Button btnBackFromSettings = findViewById(R.id.btnBackFromSettings);
        Button btnShowContacts = findViewById(R.id.btnShowContacts);

        Button btnSetDefaultDialer = findViewById(R.id.btnSetDefaultDialer);
        Button btnPickVideo = findViewById(R.id.btnPickVideo);
        Button btnTestVoice = findViewById(R.id.btnTestVoice);

        Button btnBackspace = findViewById(R.id.btnBackspace);
        Button btnMakeCall = findViewById(R.id.btnMakeCall);

        contactsAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, filteredDisplay);
        lvContacts.setAdapter(contactsAdapter);

        requestNeededPermissions();
        initTts();

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedVideo = prefs.getString(KEY_VIDEO_URI, null);
        if (savedVideo != null) {
            tvSelectedVideo.setText("الفيديو المحدد:\n" + savedVideo);
        }

        boolean announceEnabled = prefs.getBoolean(KEY_ANNOUNCE_CALLER, true);
        switchAnnounceCaller.setChecked(announceEnabled);
        switchAnnounceCaller.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean(KEY_ANNOUNCE_CALLER, isChecked).apply());

        btnNavHome.setOnClickListener(v -> showHomeView());
        btnNavKeypad.setOnClickListener(v -> toggleKeypadView());

        btnOpenDrawer.setOnClickListener(v ->
                layoutDrawerMenu.setVisibility(
                        layoutDrawerMenu.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));
        btnCloseDrawer.setOnClickListener(v -> layoutDrawerMenu.setVisibility(View.GONE));

        btnDrawerContacts.setOnClickListener(v -> {
            layoutDrawerMenu.setVisibility(View.GONE);
            showHomeView();
            loadContacts();
        });

        btnDrawerSettings.setOnClickListener(v -> {
            layoutDrawerMenu.setVisibility(View.GONE);
            showSettingsView();
        });

        btnBackFromSettings.setOnClickListener(v -> showHomeView());
        btnSetDefaultDialer.setOnClickListener(v -> requestDefaultDialer());

        btnPickVideo.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            Integer.parseInt($0)