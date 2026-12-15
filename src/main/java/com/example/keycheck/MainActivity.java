package com.example.keycheck;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    private static final int C_BG = Color.parseColor("#111318");
    private static final int C_CARD = Color.parseColor("#1A1D25");
    private static final int C_INPUT = Color.parseColor("#0E1015");
    private static final int C_TXT = Color.parseColor("#E6E8EE");
    private static final int C_HINT = Color.parseColor("#9AA3B2");
    private static final int C_ACCENT = Color.parseColor("#3B82F6");
    private static final int C_OK = Color.parseColor("#4ADE80");
    private static final int C_ERR = Color.parseColor("#F87171");

    private Spinner providerSpinner;
    private EditText keyInput;
    private EditText baseInput;
    private LinearLayout baseBox;
    private CheckBox rememberBox;
    private Button checkBtn;
    private TextView resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(C_BG);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        root.setPadding(p, p, p, p);

        TextView title = new TextView(this);
        title.setText("API Key 检测");
        title.setTextSize(22);
        title.setTextColor(C_TXT);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(C_CARD);
        int cp = dp(14);
        card.setPadding(cp, cp, cp, cp);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(16);
        root.addView(card, cardLp);

        card.addView(makeLabel("平台"));
        providerSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"DeepSeek", "火山方舟（Ark）", "自定义（OpenAI 兼容）"}) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(C_TXT);
                tv.setTextSize(15);
                return tv;
            }
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(C_TXT);
                tv.setTextSize(15);
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        providerSpinner.setAdapter(adapter);
        providerSpinner.setBackgroundColor(C_INPUT);
        card.addView(providerSpinner);

        card.addView(makeLabel("API Key"));
        keyInput = new EditText(this);
        keyInput.setHint("粘贴 API Key");
        keyInput.setHintTextColor(C_HINT);
        keyInput.setTextColor(C_TXT);
        keyInput.setTextSize(15);
        keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        keyInput.setSingleLine(true);
        keyInput.setBackgroundColor(C_INPUT);
        int ip = dp(10);
        keyInput.setPadding(ip, ip, ip, ip);
        card.addView(keyInput);

        baseBox = new LinearLayout(this);
        baseBox.setOrientation(LinearLayout.VERTICAL);
        baseBox.addView(makeLabel("Base URL"));
        baseInput = new EditText(this);
        baseInput.setHint("https://api.example.com/v1");
        baseInput.setHintTextColor(C_HINT);
        baseInput.setTextColor(C_TXT);
        baseInput.setTextSize(15);
        baseInput.setSingleLine(true);
        baseInput.setBackgroundColor(C_INPUT);
        baseInput.setPadding(ip, ip, ip, ip);
        baseBox.addView(baseInput);
        baseBox.setVisibility(View.GONE);
        card.addView(baseBox);

        rememberBox = new CheckBox(this);
        rememberBox.setText("记住 Key（只存在本机）");
        rememberBox.setTextColor(C_HINT);
        rememberBox.setTextSize(13);
        rememberBox.setChecked(true);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(12);
        card.addView(rememberBox, rlp);

        checkBtn = new Button(this);
        checkBtn.setText("开始检测");
        checkBtn.setTextColor(Color.WHITE);
        checkBtn.setTextSize(16);
        checkBtn.setBackgroundColor(C_ACCENT);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(14);
        card.addView(checkBtn, blp);

        resultText = new TextView(this);
        resultText.setTextColor(C_TXT);
        resultText.setTextSize(14);
        resultText.setTextIsSelectable(true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(12);
        card.addView(resultText, tlp);

        scroll.addView(root);
        setContentView(scroll);

        providerSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                baseBox.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        SharedPreferences sp = getSharedPreferences("prefs", MODE_PRIVATE);
        providerSpinner.setSelection(sp.getInt("provider", 0));
        baseInput.setText(sp.getString("base", ""));
        keyInput.setText(sp.getString("key", ""));

        checkBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int pos = providerSpinner.getSelectedItemPosition();
                final String key = keyInput.getText().toString().trim();
                if (key.isEmpty()) {
                    resultText.setTextColor(C_ERR);
                    resultText.setText("请先填 API Key");
                    return;
                }
                SharedPreferences sp = getSharedPreferences("prefs", MODE_PRIVATE);
                SharedPreferences.Editor ed = sp.edit();
                ed.putInt("provider", pos);
                ed.putString("base", baseInput.getText().toString().trim());
                if (rememberBox.isChecked()) ed.putString("key", key);
                else ed.remove("key");
                ed.apply();

                checkBtn.setEnabled(false);
                resultText.setTextColor(C_HINT);
                resultText.setText("检测中…");
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (pos == 0) checkDeepSeek(key);
                            else if (pos == 1) checkArk(key);
                            else checkOpenAI(baseInput.getText().toString().trim(), key);
                        } catch (Exception ex) {
                            showResult("请求失败：" + ex.getMessage(), C_ERR, null);
                        } finally {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() { checkBtn.setEnabled(true); }
                            });
                        }
                    }
                }).start();
            }
        });
    }

    private TextView makeLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(C_HINT);
        tv.setTextSize(13);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        tv.setLayoutParams(lp);
        return tv;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void showResult(final String msg, final int color, final String raw) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                resultText.setTextColor(color);
                resultText.setText(raw == null || raw.isEmpty() ? msg : msg + "\n\n原始返回：\n" + raw);
            }
        });
    }

    private void checkDeepSeek(String key) throws Exception {
        HttpResp r = request("https://api.deepseek.com/user/balance", "GET", key, null);
        JSONObject j = parseJson(r.body);
        if (r.code == 200) {
            StringBuilder sb = new StringBuilder("✅ Key 有效\n");
            if (j != null) {
                JSONArray arr = j.optJSONArray("balance_infos");
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.optJSONObject(i);
                        if (o != null) {
                            sb.append("余额 ").append(o.optString("currency")).append(" ")
                                    .append(o.optString("total_balance")).append("\n");
                        }
                    }
                }
                sb.append("是否可用：").append(j.optBoolean("is_available") ? "是" : "否");
            }
            showResult(sb.toString(), C_OK, r.body);
        } else if (r.code == 401) {
            showResult("❌ Key 无效（401 未授权）", C_ERR, r.body);
        } else {
            showResult("❌ 请求失败 HTTP " + r.code, C_ERR, r.body);
        }
    }

    private void checkArk(String key) throws Exception {
        String body = "{\"model\":\"key-check-probe\",\"messages\":[{\"role\":\"user\",\"content\":\"hi\"}],\"max_tokens\":1}";
        HttpResp r = request("https://ark.cn-beijing.volces.com/api/v3/chat/completions", "POST", key, body);
        JSONObject j = parseJson(r.body);
        String code = "";
        if (j != null && j.optJSONObject("error") != null) {
            code = j.optJSONObject("error").optString("code");
        }
        if (r.code == 401 || code.toLowerCase().contains("auth")) {
            showResult("❌ Key 无效（401）", C_ERR, r.body);
        } else if (r.code == 200) {
            showResult("✅ Key 有效", C_OK, r.body);
        } else if (r.code == 400 || r.code == 404) {
            showResult("✅ Key 有效（鉴权通过；返回 " + r.code + " 只是测试用的模型名不存在）\n方舟余额请到控制台 → 费用中心查看", C_OK, r.body);
        } else {
            showResult("❌ HTTP " + r.code + " " + code, C_ERR, r.body);
        }
    }

    private void checkOpenAI(String base, String key) throws Exception {
        if (base.isEmpty()) {
            showResult("请填 Base URL", C_ERR, null);
            return;
        }
        String u = base;
        while (u.endsWith("/")) u = u.substring(0, u.length() - 1);
        HttpResp r = request(u + "/models", "GET", key, null);
        if (r.code >= 200 && r.code < 300) {
            JSONObject j = parseJson(r.body);
            int n = -1;
            if (j != null && j.optJSONArray("data") != null) n = j.optJSONArray("data").length();
            showResult("✅ Key 有效，模型数：" + (n >= 0 ? n : "?"), C_OK, r.body);
        } else if (r.code == 401) {
            showResult("❌ Key 无效（401）", C_ERR, r.body);
        } else {
            showResult("❌ HTTP " + r.code, C_ERR, r.body);
        }
    }

    private JSONObject parseJson(String s) {
        try { return new JSONObject(s); } catch (Exception e) { return null; }
    }

    private static class HttpResp {
        int code;
        String body;
        HttpResp(int code, String body) { this.code = code; this.body = body; }
    }

    private HttpResp request(String url, String method, String key, String jsonBody) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);
        conn.setRequestMethod(method);
        conn.setRequestProperty("Authorization", "Bearer " + key);
        if (jsonBody != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            OutputStream os = conn.getOutputStream();
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            os.close();
        }
        int code = conn.getResponseCode();
        InputStream is = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        if (is != null) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
            is.close();
        }
        String body = new String(bos.toByteArray(), StandardCharsets.UTF_8);
        conn.disconnect();
        return new HttpResp(code, body);
    }
                  }
