package com.mahmoud.devtools;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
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
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.widget.ViewPager2;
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
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class Main extends AppCompatActivity {
    private ViewPager2 viewPager;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUIProgrammatically();
        setupViewPager();
        setupBottomNav();
    }

    private void buildUIProgrammatically() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        viewPager = new ViewPager2(this);
        viewPager.setId(View.generateViewId());
        viewPager.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(viewPager);

        bottomNav = new BottomNavigationView(this);
        bottomNav.setId(View.generateViewId());
        bottomNav.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        bottomNav.getMenu().add(0, 0, 0, "محولات");
        bottomNav.getMenu().add(0, 1, 1, "مولدات");
        bottomNav.getMenu().add(0, 2, 2, "شبكة");
        bottomNav.getMenu().add(0, 3, 3, "تشفير");
        bottomNav.getMenu().add(0, 4, 4, "أدوات");
        root.addView(bottomNav);

        setContentView(root);
    }

    private void setupViewPager() {
        viewPager.setAdapter(new ToolsPagerAdapter(getSupportFragmentManager(), getLifecycle()));
        viewPager.setOffscreenPageLimit(4);
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id >= 0 && id <= 4) {
                viewPager.setCurrentItem(id);
                return true;
            }
            return false;
        });
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                bottomNav.getMenu().getItem(position).setChecked(true);
            }
        });
    }

    // Custom ArrayAdapter that doesn't use system layouts
    private static class SimpleArrayAdapter extends ArrayAdapter<String> {
        private final android.content.Context ctx;
        private final String[] items;

        SimpleArrayAdapter(android.content.Context ctx, String[] items) {
            super(ctx, 0, items);
            this.ctx = ctx;
            this.items = items;
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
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
        public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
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

    private static LinearLayout createFragmentRoot(android.content.Context ctx) {
        ScrollView sv = new ScrollView(ctx);
        LinearLayout ll = new LinearLayout(ctx);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(32, 32, 32, 32);
        sv.addView(ll, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return ll;
    }

    private static TextView createLabel(android.content.Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(16);
        tv.setTextColor(0xFF000000);
        tv.setPadding(0, 16, 0, 8);
        return tv;
    }

    private static EditText createEditText(android.content.Context ctx, String hint) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setBackgroundColor(0xFFFFFFFF);
        et.setPadding(16, 16, 16, 16);
        et.setMinHeight(100);
        return et;
    }

    private static Spinner createSpinner(android.content.Context ctx, String[] items) {
        Spinner sp = new Spinner(ctx);
        sp.setAdapter(new SimpleArrayAdapter(ctx, items));
        return sp;
    }

    private static Button createButton(android.content.Context ctx, String text, View.OnClickListener listener) {
        Button btn = new Button(ctx);
        btn.setText(text);
        btn.setOnClickListener(listener);
        btn.setPadding(32, 16, 32, 16);
        return btn;
    }

    private static TextView createOutput(android.content.Context ctx) {
        TextView tv = new TextView(ctx);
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

    // JSON pretty print using Android's built-in org.json
    private static String prettyJson(String json) {
        try {
            Object parsed = new JSONTokener(json).nextValue();
            if (parsed instanceof JSONObject) {
                return ((JSONObject) parsed).toString(4);
            } else if (parsed instanceof JSONArray) {
                return ((JSONArray) parsed).toString(4);
            }
            return json;
        } catch (JSONException e) {
            return "JSON غير صالح: " + e.getMessage();
        }
    }

    // ========== Converters Fragment ==========
    public static class ConvertersFragment extends Fragment {
        private Spinner spinnerType;
        private EditText input;
        private TextView output;

        @Nullable
        @Override
        public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            android.content.Context ctx = getActivity();
            if (ctx == null) ctx = getContext();
            if (ctx == null) return new LinearLayout(getActivity());
            LinearLayout root = createFragmentRoot(ctx);

            String[] types = {"Base64 Encode", "Base64 Decode", "URL Encode", "URL Decode", "Hash MD5", "Hash SHA-1", "Hash SHA-256", "Hash SHA-512", "Hex to Text", "Text to Hex", "Binary to Text", "Text to Binary", "Unix Time to Date", "Date to Unix Time"};

            root.addView(createLabel(ctx, "نوع التحويل:"));
            spinnerType = createSpinner(ctx, types);
            root.addView(spinnerType);

            root.addView(createLabel(ctx, "المدخلات:"));
            input = createEditText(ctx, "أدخل النص...");
            root.addView(input);

            Button btn = createButton(ctx, "تحويل", v -> convert());
            root.addView(btn);

            root.addView(createLabel(ctx, "الناتج:"));
            output = createOutput(ctx);
            root.addView(output);

            return root;
        }

        private void convert() {
            String in = input.getText().toString();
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
            output.setText(result);
        }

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

    // ========== Generators Fragment ==========
    public static class GeneratorsFragment extends Fragment {
        private Spinner spinnerGen;
        private EditText inputParam;
        private TextView output;
        private final SecureRandom random = new SecureRandom();

        @Nullable
        @Override
        public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            android.content.Context ctx = getActivity();
            if (ctx == null) ctx = getContext();
            if (ctx == null) return new LinearLayout(getActivity());
            LinearLayout root = createFragmentRoot(ctx);

            String[] types = {"كلمة مرور عشوائية", "UUID", "رقم عشوائي", "سلسلة هكس عشوائية", "JWT سري (HS256)", "مفتاح AES-256"};

            root.addView(createLabel(ctx, "نوع المولد:"));
            spinnerGen = createSpinner(ctx, types);
            root.addView(spinnerGen);

            root.addView(createLabel(ctx, "المعامل (اختياري):"));
            inputParam = createEditText(ctx, "مثال: طول كلمة المرور، الحد الأقصى للرقم...");
            root.addView(inputParam);

            Button btn = createButton(ctx, "توليد", v -> generate());
            root.addView(btn);

            root.addView(createLabel(ctx, "الناتج:"));
            output = createOutput(ctx);
            root.addView(output);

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
                        result = String.valueOf(random.nextLong(max) + 1);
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
            output.setText(result);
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
    }

    // ========== Network Fragment ==========
    public static class NetworkFragment extends Fragment {
        private EditText inputHost;
        private TextView output;

        @Nullable
        @Override
        public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            android.content.Context ctx = getActivity();
            if (ctx == null) ctx = getContext();
            if (ctx == null) return new LinearLayout(getActivity());
            LinearLayout root = createFragmentRoot(ctx);

            root.addView(createLabel(ctx, "المضيف (IP أو نطاق):"));
            inputHost = createEditText(ctx, "مثال: google.com أو 8.8.8.8");
            root.addView(inputHost);

            LinearLayout btnRow = new LinearLayout(ctx);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setGravity(Gravity.CENTER);
            btnRow.setPadding(0, 16, 0, 16);

            Button btnPing = createButton(ctx, "Ping", v -> ping());
            Button btnDNS = createButton(ctx, "DNS Lookup", v -> dnsLookup());
            Button btnPort = createButton(ctx, "Port Scan", v -> portScan());
            btnRow.addView(btnPing);
            btnRow.addView(btnDNS);
            btnRow.addView(btnPort);
            root.addView(btnRow);

            root.addView(createLabel(ctx, "النتيجة:"));
            output = createOutput(ctx);
            root.addView(output);

            return root;
        }

        private void ping() {
            String host = inputHost.getText().toString().trim();
            if (host.isEmpty()) { toast("أدخل مضيف"); return; }
            output.setText("جاري ping...");
            new Thread(() -> {
                try {
                    Process p = Runtime.getRuntime().exec(new String[]{"ping", "-c", "4", host});
                    BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = r.readLine()) != null) sb.append(line).append("\n");
                    int exit = p.waitFor();
                    String res = sb.toString();
                    requireActivity().runOnUiThread(() -> output.setText(exit == 0 ? res : "فشل (كود " + exit + "):\n" + res));
                } catch (Exception e) {
                    requireActivity().runOnUiThread(() -> output.setText("خطأ: " + e.getMessage()));
                }
            }).start();
        }

        private void dnsLookup() {
            String host = inputHost.getText().toString().trim();
            if (host.isEmpty()) { toast("أدخل مضيف"); return; }
            output.setText("جاري DNS lookup...");
            new Thread(() -> {
                try {
                    InetAddress[] addrs = InetAddress.getAllByName(host);
                    StringBuilder sb = new StringBuilder();
                    for (InetAddress a : addrs) sb.append(a.getHostAddress()).append("\n");
                    requireActivity().runOnUiThread(() -> output.setText(sb.toString()));
                } catch (Exception e) {
                    requireActivity().runOnUiThread(() -> output.setText("خطأ: " + e.getMessage()));
                }
            }).start();
        }

        private void portScan() {
            String host = inputHost.getText().toString().trim();
            if (host.isEmpty()) { toast("أدخل مضيف"); return; }
            output.setText("جاري فحص المنافذ الشائعة...\n");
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
                requireActivity().runOnUiThread(() -> output.setText(res));
            }).start();
        }

        private void toast(String msg) {
            requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show());
        }
    }

    // ========== Crypto Fragment ==========
    public static class CryptoFragment extends Fragment {
        private Spinner spinnerMode;
        private EditText inputText, inputKey, inputIV;
        private TextView output;

        @Nullable
        @Override
        public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            android.content.Context ctx = getActivity();
            if (ctx == null) ctx = getContext();
            if (ctx == null) return new LinearLayout(getActivity());
            LinearLayout root = createFragmentRoot(ctx);

            String[] modes = {"AES Encrypt (CBC)", "AES Decrypt (CBC)", "JWT Decode (Header.Payload)", "Hash Verify (SHA-256)"};

            root.addView(createLabel(ctx, "الوضع:"));
            spinnerMode = createSpinner(ctx, modes);
            root.addView(spinnerMode);

            root.addView(createLabel(ctx, "النص:"));
            inputText = createEditText(ctx, "النص المراد تشفيره/فك تشفيره/فحصه");
            root.addView(inputText);

            root.addView(createLabel(ctx, "المفتاح (Base64):"));
            inputKey = createEditText(ctx, "مفتاح Base64 (32 بايت لـ AES-256)");
            root.addView(inputKey);

            root.addView(createLabel(ctx, "IV (Base64) - لـ AES فقط:"));
            inputIV = createEditText(ctx, "IV Base64 (16 بايت)");
            root.addView(inputIV);

            Button btn = createButton(ctx, "تنفيذ", v -> process());
            root.addView(btn);

            root.addView(createLabel(ctx, "النتيجة:"));
            output = createOutput(ctx);
            root.addView(output);

            return root;
        }

        private void process() {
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
            output.setText(result);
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

        private String hash(String s, String algo) throws NoSuchAlgorithmException {
            MessageDigest md = MessageDigest.getInstance(algo);
            byte[] digest = md.digest(s.getBytes(StandardCharsets.UTF_8));
            return String.format(Locale.US, "%0" + (digest.length * 2) + "x", new BigInteger(1, digest));
        }
    }

    // ========== Utils Fragment ==========
    public static class UtilsFragment extends Fragment {
        private Spinner spinnerUtil;
        private EditText input1, input2;
        private TextView output;

        @Nullable
        @Override
        public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            android.content.Context ctx = getActivity();
            if (ctx == null) ctx = getContext();
            if (ctx == null) return new LinearLayout(getActivity());
            LinearLayout root = createFragmentRoot(ctx);

            String[] utils = {"تنسيق JSON", "فحص Regex", "مقارنة نصوص", "ترميز ألوان (Hex/RGB)", "حساب إنتروبي", "توليد UUID v4"};

            root.addView(createLabel(ctx, "الأداة:"));
            spinnerUtil = createSpinner(ctx, utils);
            root.addView(spinnerUtil);

            root.addView(createLabel(ctx, "المدخلات 1:"));
            input1 = createEditText(ctx, "النص الأول / JSON / Regex pattern / Hex color...");
            root.addView(input1);

            root.addView(createLabel(ctx, "المدخلات 2 (اختياري):"));
            input2 = createEditText(ctx, "النص الثاني / replacement / RGB values...");
            root.addView(input2);

            Button btn = createButton(ctx, "تنفيذ", v -> runUtil());
            root.addView(btn);

            root.addView(createLabel(ctx, "النتيجة:"));
            output = createOutput(ctx);
            root.addView(output);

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
            output.setText(result);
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
    }
}