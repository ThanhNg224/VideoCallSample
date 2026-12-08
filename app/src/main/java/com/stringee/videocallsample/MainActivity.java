package com.stringee.videocallsample;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult;
import androidx.appcompat.app.AlertDialog.Builder;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LifecycleObserver;

import com.stringee.StringeeClient;
import com.stringee.call.StringeeCall;
import com.stringee.call.StringeeCall2;
import com.stringee.exception.StringeeError;
import com.stringee.listener.StatusListener;
import com.stringee.listener.StringeeConnectionListener;

import org.json.JSONObject;
@SuppressLint("SetTextI18n")
public class MainActivity extends AppCompatActivity implements LifecycleObserver {
    private StringeeClient client;

    private TextView tvUserId;
    private Button btnMakeCall;
    private Button btnSandboxLogin;
    private boolean connected;

    private ActivityResultLauncher<Intent> launcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tvUserId = findViewById(R.id.tv_userid);
        EditText etTo = findViewById(R.id.et_to);

        btnMakeCall = findViewById(R.id.btn_make_call);
        btnSandboxLogin = findViewById(R.id.btn_sandbox_login);
        updateConnectionState(false);
        btnSandboxLogin.setOnClickListener(view -> promptForSandboxToken());
        btnMakeCall.setOnClickListener(view -> {
            String destination = etTo.getText().toString().trim();
            if (!connected || client == null || destination.isEmpty()) {
                etTo.setError(getString(R.string.error_sandbox_destination));
                return;
            }
            Intent intent = new Intent(MainActivity.this, OutgoingCallActivity.class);
            intent.putExtra("from", client.getUserId());
            intent.putExtra("to", destination);
            launcher.launch(intent);
        });

        // register data call back
        launcher = registerForActivityResult(new StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == AppCompatActivity.RESULT_CANCELED)
                        if (result.getData() != null) {
                            if (result.getData().getAction() != null && result.getData().getAction().equals("open_app_setting")) {
                                Builder builder = new Builder(this);
                                builder.setTitle(R.string.app_name);
                                builder.setMessage("Permissions must be granted for the call");
                                builder.setPositiveButton("Ok", (dialogInterface, id) -> dialogInterface.cancel());
                                builder.setNegativeButton("Settings", (dialogInterface, id) -> {
                                    dialogInterface.cancel();
                                    // open app setting
                                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                                    intent.setData(uri);
                                    startActivity(intent);
                                });
                                builder.create().show();
                            }
                        }
                });

    }

    private void updateConnectionState(boolean isConnected) {
        connected = isConnected;
        btnMakeCall.setEnabled(isConnected);
        btnSandboxLogin.setEnabled(!isConnected);
    }

    private void promptForSandboxToken() {
        EditText tokenInput = new EditText(this);
        tokenInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        tokenInput.setSaveEnabled(false);
        tokenInput.setHint(R.string.hint_sandbox_token);
        Builder dialog = new Builder(this)
                .setTitle(R.string.btn_sandbox_login)
                .setView(tokenInput)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null);
        androidx.appcompat.app.AlertDialog prompt = dialog.create();
        prompt.setOnDismissListener(ignored -> tokenInput.setText(""));
        prompt.setOnShowListener(ignored -> prompt.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String token = tokenInput.getText().toString().trim();
                    if (token.isEmpty()) {
                        tokenInput.setError(getString(R.string.hint_sandbox_token));
                        return;
                    }
                    prompt.dismiss();
                    btnSandboxLogin.setEnabled(false);
                    findViewById(R.id.progress_bar).setVisibility(View.VISIBLE);
                    connectStringee(token);
                }));
        prompt.show();
    }

    private void connectStringee(String token) {
        if (client == null) {
            client = new StringeeClient(getApplicationContext());
            ((MyApp) getApplication()).setClient(client);  
            client.setConnectionListener(new StringeeConnectionListener() {
                @Override
                public void onConnectionConnected(final StringeeClient stringeeClient, boolean isReconnecting) {
                    runOnUiThread(() -> {
                        ProgressBar progressBar = findViewById(R.id.progress_bar);
                        progressBar.setVisibility(View.GONE);

                        tvUserId.setText("Connected as: " + stringeeClient.getUserId());
                        updateConnectionState(true);
                    });
                }

                @Override
                public void onConnectionDisconnected(StringeeClient stringeeClient, boolean isReconnecting) {
                    runOnUiThread(() -> {
                        ProgressBar progressBar = findViewById(R.id.progress_bar);
                        progressBar.setVisibility(View.GONE);

                        tvUserId.setText("Disconnected");
                        updateConnectionState(false);
                    });
                }

                @Override
                public void onIncomingCall(final StringeeCall stringeeCall) {
                }

                @Override
                public void onIncomingCall2(StringeeCall2 stringeeCall2) {
                    Log.d("DEBUG_INCOMING", "isInCall = " + Common.isInCall);

                    runOnUiThread(() -> {
                        if (Common.isInCall) {
                            stringeeCall2.reject(new StatusListener() {
                                @Override
                                public void onSuccess() {

                                }
                            });
                        } else {
                            Common.callMap.put(stringeeCall2.getCallId(), stringeeCall2);
                            Log.d("DEBUG_CALLMAP", "Put callId into map: " + stringeeCall2.getCallId());

                            Intent intent = new Intent(MainActivity.this, IncomingCallActivity.class);
                            intent.putExtra("call_id", stringeeCall2.getCallId());
                            startActivity(intent);
                        }
                    });
                }

                @Override
                public void onConnectionError(StringeeClient stringeeClient, final StringeeError stringeeError) {
                    runOnUiThread(() -> {
                        ProgressBar progressBar = findViewById(R.id.progress_bar);
                        progressBar.setVisibility(View.GONE);

                        tvUserId.setText(R.string.error_sandbox_authentication);
                        updateConnectionState(false);
                    });
                }

                @Override
                public void onRequestNewToken(StringeeClient stringeeClient) {
                    runOnUiThread(() -> {
                        findViewById(R.id.progress_bar).setVisibility(View.GONE);
                        tvUserId.setText(R.string.error_sandbox_token_expired);
                        updateConnectionState(false);
                    });
                }

                @Override
                public void onCustomMessage(String from, JSONObject msg) {
                }

                @Override
                public void onTopicMessage(String from, JSONObject msg) {

                }
            });
        }
        client.connect(token);
    }
}
