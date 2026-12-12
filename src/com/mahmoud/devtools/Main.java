package com.mahmoud.devtools;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class Main extends AppCompatActivity {
    private LinearLayout[] screens = new LinearLayout[5];
    private BottomNavigationView bottomNav;

    // Converters UI
    private Spinner spinnerType;
    private EditText inputConverter;
    private TextView outputConverter;

    // Generators UI
    private Spinner spinnerGen;
    private EditText inputParam;
    private TextView outputGenerator;

    // Network UI
    private EditText inputHost;
    private TextView outputNetwork;

    // Crypto UI
    private Spinner spinnerMode;
    private EditText inputText, inputKey, inputIV;
    private TextView outputCrypto;

    // Utils UI
    private Spinner spinnerUtil;
    private EditText input1, input2;
    private TextView outputUtils;

    private final SecureRandom random = new SecureRandom();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUI();
        setupBottomNav();
        showScreen(0);
    }

    private void buildUI() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Container for screens
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(container);

        // Build 5 screens
        screens[0] = buildConvertersScreen();
        screens[1] = buildGeneratorsScreen();
        screens[2] = buildNetworkScreen();
        screens[3] = buildCryptoScreen();
        screens[4] = buildUtilsScreen();

        for (LinearLayout screen : screens) {
            container.addView(screen);
            screen.setVisibility(View.GONE);
        }

        // Bottom Navigation
        bottomNav = new BottomNavigationView(this);
        bottomNav.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        bottomNav.getMenu().add(0, 0, 0, "محولات");
        bottomNav.getMenu().add(0, 1, 1, "مولدات");
        bottomNav.getMenu().add(0, 2, 2, "شبكة");
        bottomNav.getMenu().add(0, 3, 3, "تشفير");
        bottomNav.getMenu().add(0, 4, 4, "أدوات");
        root.addView(bottomNav);

        setContentView(root);
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            showScreen(item.getItemId());
            return true;
        });
    }

    private void showScreen(int index) {
        for (int i = 0; i < screens.length; i++) {
            screens[i].setVisibility(i == index ? View.VISIBLE : View.GONE);
        }
    }

    // Custom ArrayAdapter without system layouts
    private static class SimpleArrayAdapter extends ArrayAdapter<String> {
        private final android.content.Context ctx;
        private final String[] items;

        SimpleArrayAdapter(android.content.Context ctx, String[] items) {
            super(ctx, 0, items);
            this.ctx = ctx;
            this.items = items;
        }

        @Override
        public View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
            TextView tv = (TextView) convertView;
            if (tv == null) {
                tv = new TextView(ctx);
                tv.setPadding(32, 24, 32, 24);
                tv.setTextSize(16);
                tv.setTextColor(0xFF000000);
                tv.setGravity(Gravity.CENTER_VERTICAL);
            }
            tv.setText(items[position]);
            return tv;
        }

        @Override
        public View getDropDownView(int position, android.view.View convertView, android.view.ViewGroup parent) {
            TextView tv = (TextView) convertView;
            if (tv == null) {
                tv = new TextView(ctx);
                tv.setPadding(32, 24, 32, 24);
                tv.setTextSize(16);
                tv.setTextColor(0xFF000000);
                tv.setBackgroundColor(0xFFFFFFFF);
                tv.setGravity(Gravity.CENTER_VERTICAL);
            }
            tv.setText(items[position]);
            return tv;
        }
    }

    private LinearLayout buildScreenRoot() {
        ScrollView sv = new ScrollView(this);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(32, 32, 32, 32);
        sv.addView(ll, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return ll;
    }

    private TextView createLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(16);
        tv.setTextColor(0xFF000000);
        tv.setPadding(0, 16, 0, 8);
        return tv;
    }

    private EditText createEditText(String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setBackgroundColor(0xFFFFFFFF);
        et.setPadding(16, 16, 16, 16);
        et.setMinHeight(100);
        return et;
    }

    private Spinner createSpinner(String[] items) {
        Spinner sp = new Spinner(this);
        sp.setAdapter(new SimpleArrayAdapter(this, items));
        return sp;
    }

    private Button createButton(String text, View.OnClickListener listener) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setOnClickListener(listener);
        btn.setPadding(32, 16, 32, 16);
        return btn;
    }

    private TextView createOutput() {
        TextView tv = new TextView(this);
        tv.setText("النتيجة ستظهر هنا...");
        tv.setTextSize(14);
        tv.setTextColor(0xFF333333);
        tv.setBackgroundColor(0xFFF5F5F5);
        tv.setPadding(16, 16, 16, 16);
        tv.setMinHeight(120);
        return tv;
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private String prettyJson(String json) {
        try {
            Object parsed = new JSONTokener(json).nextValue();
            if (parsed instanceof JSONObject) return ((JSONObject) parsed).toString(4);
            if (parsed instanceof JSONArray) return ((JSONArray) parsed).toString(4);
            return json;
        } catch (JSONException e) {
            return "JSON غير صالح: " + e.getMessage();
        }
    }

    // Java 8 compatible random long in range
    private long randomLong(long max) {
        return Math.abs(random.nextLong()) % max;
    }

    // ========== Screen 0: Converters ==========
    private LinearLayout buildConvertersScreen() {
        LinearLayout root = buildScreenRoot();

        String[] types = {"Base64 Encode", "Base64 Decode", "URL Encode", "URL Decode", "Hash MD5", "Hash SHA-1", "Hash SHA-256", "Hash SHA-512", "Hex to Text", "Text to Hex", "Binary to Text", "Text to Binary", "Unix Time to Date", "Date to Unix Time"};

        root.addView(createLabel("نوع التحويل:"));
        spinnerType = createSpinner(types);
        root.addView(spinnerType);

        root.addView(createLabel("المدخلات:"));
        inputConverter = createEditText("أدخل النص...");
        root.addView(inputConverter);

        root.addView(createButton("تحويل", v -> convert()));

        root.addView(createLabel("الناتج:"));
        outputConverter = createOutput();
        root.addView(outputConverter);

        return root;
    }

    private void convert() {
        String in = inputConverter.getText().toString();
        String type = spinnerType.getSelectedItem().toString();
        String result = "";
        try {
            switch (type) {
                case "Base64 Encode": result = Base64.getEncoder().encodeToString(in.getBytes(StandardCharsets.UTF_8)); break;
                case "Base64 Decode": result = new String(Base64.getDecoder().decode(in), StandardCharsets.UTF_8); break;
                case "URL Encode": result = java.net.URLEncoder.encode(in, "UTF-8"); break;
                case "URL Decode": result = java.net.URLDecoder.decode(in, "UTF-8"); break;
                case "Hash MD5": result = hash(in, "MD5"); break;
                case "Hash SHA-1": result = hash(in, "SHA-1"); break;
                case "Hash SHA-256": result = hash(in, "SHA-256"); break;
                case "Hash SHA-512": result = hash(in, "SHA-512"); break;
                case "Hex to Text": result = hexToText(in); break;
                case "Text to Hex": result = textToHex(in); break;
                case "Binary to Text": result = binaryToText(in); break;
                case "Text to Binary": result = textToBinary(in); break;
                case "Unix Time to Date": result = unixToDate(in); break;
                case "Date to Unix Time": result = dateToUnix(in); break;
            }
        } catch (Exception e) {
            result = "خطأ: " + e.getMessage();
        }
        outputConverter.setText(result);
    }

    // ========== Screen 1: Generators ==========
    private LinearLayout buildGeneratorsScreen() {
        LinearLayout root = buildScreenRoot();

        String[] types = {"كلمة مرور عشوائية", "UUID", "رقم عشوائي", "سلسلة هكس عشوائية", "JWT سري (HS256)", "مفتاح AES-256"};

        root.addView(createLabel("نوع المولد:"));
        spinnerGen = createSpinner(types);
        root.addView(spinnerGen);

        root.addView(createLabel("المعامل (اختياري):"));
        inputParam = createEditText("مثال: طول كلمة المرور، الحد الأقصى للرقم...");
        root.addView(inputParam);

        root.addView(createButton("توليد", v -> generate()));

        root.addView(createLabel("الناتج:"));
        outputGenerator = createOutput();
        root.addView(outputGenerator);

        return root;
    }

    private void generate() {
        String type = spinnerGen.getSelectedItem().toString();
        String param = inputParam.getText().toString();
        String result = "";
        try {
            switch (type) {
                case "كلمة مرور عشوائية":
                    int len = param.isEmpty() ? 16 : Integer.parseInt(param);
                    result = randomPassword(len);
                    break;
                case "UUID":
                    result = java.util.UUID.randomUUID().toString();
                    break;
                case "رقم عشوائي":
                    long max = param.isEmpty() ? 1000000 : Long.parseLong(param);
                    result = String.valueOf(randomLong(max) + 1);
                    break;
                case "سلسلة هكس عشوائية":
                    int blen = param.isEmpty() ? 32 : Integer.parseInt(param);
                    result = randomHex(blen);
                    break;
                case "JWT سري (HS256)":
                    result = generateJWTSecret();
                    break;
                case "مفتاح AES-256":
                    result = Base64.getEncoder().encodeToString(generateAESKey().getEncoded());
                    break;
            }
        } catch (Exception e) {
            result = "خطأ: " + e.getMessage();
        }
        outputGenerator.setText(result);
    }

    private String randomPassword(int len) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) sb.append(chars.charAt(random.nextInt(chars.length())));
        return sb.toString();
    }

    private String randomHex(int bytes) {
        byte[] b = new byte[bytes];
        random.nextBytes(b);
        StringBuilder sb = new StringBuilder();
        for (byte v : b) sb.append(String.format("%02x", v));
        return sb.toString();
    }

    private String generateJWTSecret() {
        byte[] key = new byte[32];
        random.nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

    private SecretKey generateAESKey() throws Exception {
        KeyGenerator kg = KeyGenerator.getInstance("AES");
        kg.init(256, random);
        return kg.generateKey();
    }

    // ========== Screen 2: Network ==========
    private LinearLayout buildNetworkScreen() {
        LinearLayout root = buildScreenRoot();

        root.addView(createLabel("المضيف (IP أو نطاق):"));
        inputHost = createEditText("مثال: google.com أو 8.8.8.8");
        root.addView(inputHost);

        LinearLayout btnRow = new LinearLayout(Main.this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER);
        btnRow.setPadding(0, 16, 0, 16);

        btnRow.addView(createButton("Ping", v -> ping()));
        btnRow.addView(createButton("DNS Lookup", v -> dnsLookup()));
        btnRow.addView(createButton("Port Scan", v -> portScan()));
        root.addView(btnRow);

        root.addView(createLabel("النتيجة:"));
        outputNetwork = createOutput();
        root.addView(outputNetwork);

        return root;
    }

    private void ping() {
        String host = inputHost.getText().toString().trim();
        if (host.isEmpty()) { toast("أدخل مضيف"); return; }
        outputNetwork.setText("جاري ping...");
        new Thread(() -> {
            try {
                Process p = Runtime.getRuntime().exec(new String[]{"ping", "-c", "4", host});
                BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line).append("\n");
                int exit = p.waitFor();
                String res = sb.toString();
                Main.this.runOnUiThread(() -> outputNetwork.setText(exit == 0 ? res : "فشل (كود " + exit + "):\n" + res));
            } catch (Exception e) {
                Main.this.runOnUiThread(() -> outputNetwork.setText("خطأ: " + e.getMessage()));
            }
        }).start();
    }

    private void dnsLookup() {
        String host = inputHost.getText().toString().trim();
        if (host.isEmpty()) { toast("أدخل مضيف"); return; }
        outputNetwork.setText("جاري DNS lookup...");
        new Thread(() -> {
            try {
                InetAddress[] addrs = InetAddress.getAllByName(host);
                StringBuilder sb = new StringBuilder();
                for (InetAddress a : addrs) sb.append(a.getHostAddress()).append("\n");
                Main.this.runOnUiThread(() -> outputNetwork.setText(sb.toString()));
            } catch (Exception e) {
                Main.this.runOnUiThread(() -> outputNetwork.setText("خطأ: " + e.getMessage()));
            }
        }).start();
    }

    private void portScan() {
        String host = inputHost.getText().toString().trim();
        if (host.isEmpty()) { toast("أدخل مضيف"); return; }
        outputNetwork.setText("جاري فحص المنافذ الشائعة...\n");
        new Thread(() -> {
            int[] commonPorts = {21,22,23,25,53,80,110,139,143,443,445,993,995,1433,3306,3389,5432,5900,8080,8443};
            StringBuilder sb = new StringBuilder();
            for (int port : commonPorts) {
                try (Socket s = new Socket()) {
                    s.connect(new InetSocketAddress(host, port), 1000);
                    sb.append("منفذ ").append(port).append(" مفتوح\n");
                } catch (Exception ignored) {}
            }
            String res = sb.length() > 0 ? sb.toString() : "لا توجد منافذ مفتوحة من القائمة الشائعة";
            Main.this.runOnUiThread(() -> outputNetwork.setText(res));
        }).start();
    }

    // ========== Screen 3: Crypto ==========
    private LinearLayout buildCryptoScreen() {
        LinearLayout root = buildScreenRoot();

        String[] modes = {"AES Encrypt (CBC)", "AES Decrypt (CBC)", "JWT Decode (Header.Payload)", "Hash Verify (SHA-256)"};

        root.addView(createLabel("الوضع:"));
        spinnerMode = createSpinner(modes);
        root.addView(spinnerMode);

        root.addView(createLabel("النص:"));
        inputText = createEditText("النص المراد تشفيره/فك تشفيره/فحصه");
        root.addView(inputText);

        root.addView(createLabel("المفتاح (Base64):"));
        inputKey = createEditText("مفتاح Base64 (32 بايت لـ AES-256)");
        root.addView(inputKey);

        root.addView(createLabel("IV (Base64) - لـ AES فقط:"));
        inputIV = createEditText("IV Base64 (16 بايت)");
        root.addView(inputIV);

        root.addView(createButton("تنفيذ", v -> processCrypto()));

        root.addView(createLabel("النتيجة:"));
        outputCrypto = createOutput();
        root.addView(outputCrypto);

        return root;
    }

    private void processCrypto() {
        String mode = spinnerMode.getSelectedItem().toString();
        String text = inputText.getText().toString();
        String keyB64 = inputKey.getText().toString();
        String ivB64 = inputIV.getText().toString();
        String result = "";
        try {
            switch (mode) {
                case "AES Encrypt (CBC)":
                    if (keyB64.isEmpty() || ivB64.isEmpty()) { result = "مفتاح و IV مطلوبان (Base64)"; break; }
                    result = aesEncrypt(text, keyB64, ivB64);
                    break;
                case "AES Decrypt (CBC)":
                    if (keyB64.isEmpty() || ivB64.isEmpty()) { result = "مفتاح و IV مطلوبان (Base64)"; break; }
                    result = aesDecrypt(text, keyB64, ivB64);
                    break;
                case "JWT Decode (Header.Payload)":
                    result = decodeJWT(text);
                    break;
                case "Hash Verify (SHA-256)":
                    String computed = hash(text, "SHA-256");
                    if (keyB64.isEmpty()) {
                        result = "SHA-256: " + computed;
                    } else {
                        result = "مطابقة: " + computed.equalsIgnoreCase(keyB64) + "\nمحسوب: " + computed + "\nمقدم: " + keyB64;
                    }
                    break;
            }
        } catch (Exception e) {
            result = "خطأ: " + e.getMessage();
        }
        outputCrypto.setText(result);
    }

    private String aesEncrypt(String plain, String keyB64, String ivB64) throws Exception {
        SecretKeySpec key = new SecretKeySpec(Base64.getDecoder().decode(keyB64), "AES");
        IvParameterSpec iv = new IvParameterSpec(Base64.getDecoder().decode(ivB64));
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, iv);
        byte[] enc = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(enc);
    }

    private String aesDecrypt(String encB64, String keyB64, String ivB64) throws Exception {
        SecretKeySpec key = new SecretKeySpec(Base64.getDecoder().decode(keyB64), "AES");
        IvParameterSpec iv = new IvParameterSpec(Base64.getDecoder().decode(ivB64));
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, iv);
        byte[] dec = cipher.doFinal(Base64.getDecoder().decode(encB64));
        return new String(dec, StandardCharsets.UTF_8);
    }

    private String decodeJWT(String jwt) {
        String[] parts = jwt.split("\\.");
        if (parts.length < 2) return "JWT غير صالح";
        try {
            String header = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            return "Header:\n" + prettyJson(header) + "\n\nPayload:\n" + prettyJson(payload);
        } catch (Exception e) {
            return "فشل فك الترميز: " + e.getMessage();
        }
    }

    // ========== Screen 4: Utils ==========
    private LinearLayout buildUtilsScreen() {
        LinearLayout root = buildScreenRoot();

        String[] utils = {"تنسيق JSON", "فحص Regex", "مقارنة نصوص", "ترميز ألوان (Hex/RGB)", "حساب إنتروبي", "توليد UUID v4"};

        root.addView(createLabel("الأداة:"));
        spinnerUtil = createSpinner(utils);
        root.addView(spinnerUtil);

        root.addView(createLabel("المدخلات 1:"));
        input1 = createEditText("النص الأول / JSON / Regex pattern / Hex color...");
        root.addView(input1);

        root.addView(createLabel("المدخلات 2 (اختياري):"));
        input2 = createEditText("النص الثاني / replacement / RGB values...");
        root.addView(input2);

        root.addView(createButton("تنفيذ", v -> runUtil()));

        root.addView(createLabel("النتيجة:"));
        outputUtils = createOutput();
        root.addView(outputUtils);

        return root;
    }

    private void runUtil() {
        String util = spinnerUtil.getSelectedItem().toString();
        String in1 = input1.getText().toString();
        String in2 = input2.getText().toString();
        String result = "";
        try {
            switch (util) {
                case "تنسيق JSON":
                    result = prettyJson(in1);
                    break;
                case "فحص Regex":
                    Pattern p = Pattern.compile(in2);
                    Matcher m = p.matcher(in1);
                    StringBuilder sb = new StringBuilder();
                    while (m.find()) sb.append("مطابقة: ").append(m.group()).append(" [").append(m.start()).append("-").append(m.end()).append("]\n");
                    result = sb.length() > 0 ? sb.toString() : "لا توجد مطابقات";
                    break;
                case "مقارنة نصوص":
                    result = diff(in1, in2);
                    break;
                case "ترميز ألوان (Hex/RGB)":
                    result = colorConvert(in1);
                    break;
                case "حساب إنتروبي":
                    result = "إنتروبي: " + entropy(in1) + " بت/حرف";
                    break;
                case "توليد UUID v4":
                    result = java.util.UUID.randomUUID().toString();
                    break;
            }
        } catch (Exception e) {
            result = "خطأ: " + e.getMessage();
        }
        outputUtils.setText(result);
    }

    private String diff(String a, String b) {
        String[] linesA = a.split("\n");
        String[] linesB = b.split("\n");
        StringBuilder sb = new StringBuilder();
        int max = Math.max(linesA.length, linesB.length);
        for (int i = 0; i < max; i++) {
            String la = i < linesA.length ? linesA[i] : "";
            String lb = i < linesB.length ? linesB[i] : "";
            if (!la.equals(lb)) {
                sb.append("- ").append(la).append("\n+ ").append(lb).append("\n");
            }
        }
        return sb.length() > 0 ? sb.toString() : "النصان متطابقان";
    }

    private String colorConvert(String input) {
        input = input.trim().replace("#", "");
        if (input.length() == 6) {
            int r = Integer.parseInt(input.substring(0,2), 16);
            int g = Integer.parseInt(input.substring(2,4), 16);
            int b = Integer.parseInt(input.substring(4,6), 16);
            return "RGB: (" + r + ", " + g + ", " + b + ")\nHex: #" + input.toUpperCase();
        } else if (input.matches("\\d+\\s*,\\s*\\d+\\s*,\\s*\\d+")) {
            String[] rgb = input.split("\\s*,\\s*");
            int r = Integer.parseInt(rgb[0]);
            int g = Integer.parseInt(rgb[1]);
            int b = Integer.parseInt(rgb[2]);
            return "Hex: #" + String.format("%02X%02X%02X", r, g, b) + "\nRGB: (" + r + ", " + g + ", " + b + ")";
        }
        return "أدخل Hex (#RRGGBB) أو RGB (r, g, b)";
    }

    private double entropy(String s) {
        if (s.isEmpty()) return 0;
        int[] freq = new int[256];
        for (byte b : s.getBytes(StandardCharsets.UTF_8)) freq[b & 0xFF]++;
        double ent = 0;
        for (int f : freq) if (f > 0) {
            double p = (double) f / s.length();
            ent -= p * (Math.log(p) / Math.log(2));
        }
        return Math.round(ent * 100.0) / 100.0;
    }

    // Shared helpers
    private String hash(String s, String algo) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance(algo);
        byte[] digest = md.digest(s.getBytes(StandardCharsets.UTF_8));
        return String.format(Locale.US, "%0" + (digest.length * 2) + "x", new BigInteger(1, digest));
    }

    private String hexToText(String hex) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hex.length(); i += 2) {
            sb.append((char) Integer.parseInt(hex.substring(i, i + 2), 16));
        }
        return sb.toString();
    }

    private String textToHex(String s) {
        StringBuilder sb = new StringBuilder();
        for (byte b : s.getBytes(StandardCharsets.UTF_8)) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private String binaryToText(String bin) {
        StringBuilder sb = new StringBuilder();
        String[] parts = bin.split("\\s+");
        for (String p : parts) {
            if (!p.isEmpty()) sb.append((char) Integer.parseInt(p, 2));
        }
        return sb.toString();
    }

    private String textToBinary(String s) {
        StringBuilder sb = new StringBuilder();
        for (byte b : s.getBytes(StandardCharsets.UTF_8)) {
            sb.append(String.format("%8s", Integer.toBinaryString(b & 0xFF)).replace(' ', '0')).append(" ");
        }
        return sb.toString().trim();
    }

    private String unixToDate(String unix) {
        try {
            long ts = Long.parseLong(unix) * 1000;
            return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new java.util.Date(ts));
        } catch (Exception e) {
            return "تنسيق غير صحيح";
        }
    }

    private String dateToUnix(String date) {
        try {
            java.util.Date d = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(date);
            return String.valueOf(d.getTime() / 1000);
        } catch (Exception e) {
            return "تنسيق غير صحيح (yyyy-MM-dd HH:mm:ss)";
        }
    }
}