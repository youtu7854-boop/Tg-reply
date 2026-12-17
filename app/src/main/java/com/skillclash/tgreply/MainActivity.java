package com.skillclash.tgreply;

import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {
    private static final String RULES =
        "Hi = only a greeting\n"
      + "withdrawal = withdrawal not received\n"
      + "idpass = room id or password not received\n"
      + "Match = wants refund but gave no match number and no username\n"
      + "game = asks which screenshot to send\n"
      + "Kill = kill reward missing\n"
      + "Winning = winning prize missing\n"
      + "Upi = coins not added after payment\n"
      + "Payment = paid just now, not showing yet\n"
      + "Redeem = redeem code delay\n"
      + "Cancel = wants to cancel a match\n"
      + "Change = wants to change game name\n"
      + "refer = refer code question\n"
      + "Time = joined late or missed slot\n"
      + "link = asks for social links\n"
      + "Pro = problem is not clear\n"
      + "Important: answer WT if the customer sent a match number or app "
      + "username. A game ID or 'my id' alone is not WT.\n"
      + "Important: if the customer asks for a refund and gave no match "
      + "number or username, answer Match, even if they blame the host.";

    private TextView status;
    private EditText key, model, rules, pinned, max;
    private SharedPreferences prefs;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("s", MODE_PRIVATE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(30, 80, 30, 30);

        status = new TextView(this);
        status.setTextSize(20);
        box.addView(status);
        key = field(box, "Gemini API key", prefs.getString("key", ""));
        model = field(box, "Model", prefs.getString("model", "gemini-flash-latest"));
        pinned = field(box, "Pinned नाम (हर line में एक)",
                prefs.getString("pinned", ""));
        max = field(box, "कितनी chats (0 = STOP तक)", prefs.getString("max", "2"));

        button(box, "Permission ON", () ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        button(box, "TEST (कुछ नहीं भेजेगा)", () -> {
            if (ready())
                ScanService.instance.testLater(text(key), text(model), text(rules));
        });
        button(box, "START (सच में भेजेगा)", () -> {
            if (!ready()) return;
            int n;
            try { n = Integer.parseInt(text(max)); }
            catch (NumberFormatException e) { n = 2; }
            ScanService.instance.autoLater(text(key), text(model), text(rules),
                    text(pinned), n);
        });
        button(box, "STOP", () -> {
            ScanService.running = false;
            say("STOP");
        });
        button(box, "Screen info copy", () -> {
            ClipboardManager c = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            c.setPrimaryClip(ClipData.newPlainText("scan", ScanService.tree));
            say("Copy हो गया");
        });

        rules = field(box, "Shortcut = कब भेजना है", prefs.getString("rules", RULES));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
    }

    private boolean ready() {
        save();
        if (ScanService.instance == null) {
            say("पहले Permission ON करें");
            return false;
        }
        say("8 sec में Telegram खोलें");
        return true;
    }

    @Override protected void onResume() {
        super.onResume();
        status.setText(ScanService.result);
    }

    @Override protected void onPause() {
        super.onPause();
        save();
    }

    private void save() {
        prefs.edit().putString("key", text(key)).putString("model", text(model))
            .putString("rules", text(rules)).putString("pinned", text(pinned))
            .putString("max", text(max)).apply();
    }

    private String text(EditText e) { return e.getText().toString().trim(); }

    private EditText field(LinearLayout box, String hint, String value) {
        TextView label = new TextView(this);
        label.setText(hint);
        box.addView(label);
        EditText e = new EditText(this);
        e.setText(value);
        box.addView(e);
        return e;
    }

    private void button(LinearLayout box, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(v -> action.run());
        box.addView(b);
    }

    private void say(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
