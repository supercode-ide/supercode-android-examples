import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.DecimalFormat;

/**
 * SuperCode Representative Java Project #5:
 * Flagship Pure Native Android Scientific Calculator (Proportional Display + Ripple Keys + Live Preview)
 * Note: Intentionally contains ZERO manual WindowInsets boilerplate — safe-area spacing & seamless
 * status/navigation bar blending are automatically guaranteed by SuperCode's Java APK Runtime Guard!
 */
public class ScientificCalcActivity extends Activity {

    private TextView tvExpr;
    private TextView tvResult;
    private HorizontalScrollView exprScroll;
    private final StringBuilder expr = new StringBuilder();
    private final DecimalFormat fmt = new DecimalFormat("0.##########");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        DisplayMetrics dm = getResources().getDisplayMetrics();
        float d = dm.density;
        boolean isLandscape = dm.widthPixels > dm.heightPixels;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(11, 16, 28));
        int padH = (int) (14 * d);
        int padV = (int) ((isLandscape ? 8 : 12) * d);
        root.setPadding(padH, padV, padH, padV);

        // 1. Flagship Elevated Display Card (generous breathing space, never cramped)
        LinearLayout displayCard = new LinearLayout(this);
        displayCard.setOrientation(LinearLayout.VERTICAL);
        displayCard.setGravity(Gravity.BOTTOM);
        displayCard.setPadding((int) (20 * d), (int) (16 * d), (int) (20 * d), (int) (18 * d));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.rgb(17, 25, 42));
        cardBg.setCornerRadius(22f * d);
        cardBg.setStroke(Math.max(1, (int) (1.2f * d)), Color.rgb(42, 66, 108));
        displayCard.setBackground(cardBg);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView badge = new TextView(this);
        badge.setText("SCIENTIFIC · DEG");
        badge.setTextColor(Color.rgb(96, 178, 255));
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        badge.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        badge.setLetterSpacing(0.08f);
        topRow.addView(badge, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tag = new TextView(this);
        tag.setText("SUPERCODE");
        tag.setTextColor(Color.rgb(100, 122, 158));
        tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        tag.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        topRow.addView(tag);
        displayCard.addView(topRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View spacer = new View(this);
        displayCard.addView(spacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        exprScroll = new HorizontalScrollView(this);
        exprScroll.setHorizontalScrollBarEnabled(false);
        exprScroll.setFillViewport(true);
        tvExpr = new TextView(this);
        tvExpr.setText("sin(30)+sqrt(144)");
        tvExpr.setTextColor(Color.rgb(172, 192, 224));
        tvExpr.setTextSize(TypedValue.COMPLEX_UNIT_SP, isLandscape ? 18f : 22f);
        tvExpr.setSingleLine(true);
        tvExpr.setGravity(Gravity.END);
        tvExpr.setPadding(0, (int) (10 * d), 0, (int) (4 * d));
        exprScroll.addView(tvExpr, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        displayCard.addView(exprScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tvResult = new TextView(this);
        tvResult.setText("= 12.5");
        tvResult.setTextColor(Color.rgb(52, 240, 156));
        tvResult.setTextSize(TypedValue.COMPLEX_UNIT_SP, isLandscape ? 30f : 42f);
        tvResult.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvResult.setFontFeatureSettings("tnum");
        tvResult.setSingleLine(true);
        tvResult.setEllipsize(TextUtils.TruncateAt.START);
        tvResult.setGravity(Gravity.END);
        displayCard.addView(tvResult, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Give the display card ~34% of portrait height so keys have comfortable, balanced proportions
        LinearLayout.LayoutParams dispLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                isLandscape ? 1.85f : 2.55f
        );
        dispLp.bottomMargin = (int) ((isLandscape ? 8 : 14) * d);
        root.addView(displayCard, dispLp);

        // Keep expression + result cleanly visible on dynamic Portrait <-> Landscape rotation
        displayCard.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or2, ob) -> {
            int cardH = b - t;
            if (cardH <= 0) return;
            boolean compact = cardH < (int) (135 * d);
            topRow.setVisibility(compact ? View.GONE : View.VISIBLE);
            tvExpr.setTextSize(TypedValue.COMPLEX_UNIT_SP, compact ? 14f : 22f);
            tvExpr.setPadding(0, compact ? 0 : (int) (10 * d), 0, compact ? (int) (2 * d) : (int) (4 * d));
            tvResult.setTextSize(TypedValue.COMPLEX_UNIT_SP, compact ? 26f : 42f);
            displayCard.setPadding(
                    (int) (20 * d),
                    compact ? (int) (8 * d) : (int) (16 * d),
                    (int) (20 * d),
                    compact ? (int) (8 * d) : (int) (18 * d)
            );
        });

        // 2. Ergonomic 5x5 Scientific Keypad with Native Ripple + Haptic Feedback
        String[][] rows = {
                {"sin(", "cos(", "sqrt(", "AC", "DEL"},
                {"7", "8", "9", "/", "("},
                {"4", "5", "6", "*", ")"},
                {"1", "2", "3", "-", "^"},
                {"0", ".", "pi", "+", "="}
        };

        int gap = (int) ((isLandscape ? 6 : 9) * d);
        for (int r = 0; r < rows.length; r++) {
            String[] row = rows[r];
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            if (r < rows.length - 1) rowLp.bottomMargin = gap;
            for (int c = 0; c < row.length; c++) {
                final String key = row[c];
                TextView btn = makeKey(key, d, isLandscape);
                LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                if (c < row.length - 1) btnLp.rightMargin = gap;
                btn.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    onKeyPressed(key);
                });
                rowLayout.addView(btn, btnLp);
            }
            root.addView(rowLayout, rowLp);
        }

        expr.append("sin(30)+sqrt(144)");
        setContentView(root);
        System.out.println("[ScientificCalc] Native Widget UI mounted.");
    }

    private TextView makeKey(String label, float d, boolean isLandscape) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setGravity(Gravity.CENTER);
        float sp = label.length() > 2 ? (isLandscape ? 13f : 15f) : (isLandscape ? 17f : 21f);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tv.setFontFeatureSettings("tnum");

        int bg;
        int stroke;
        int fg = Color.WHITE;
        int ripple = 0x38FFFFFF;
        if ("=".equals(label)) {
            bg = Color.rgb(24, 198, 122);
            stroke = Color.rgb(66, 230, 158);
            fg = Color.rgb(5, 24, 16);
            ripple = 0x38000000;
        } else if ("AC".equals(label) || "DEL".equals(label)) {
            bg = Color.rgb(186, 48, 72);
            stroke = Color.rgb(224, 86, 108);
        } else if ("+".equals(label) || "-".equals(label) || "*".equals(label) || "/".equals(label) || "^".equals(label)) {
            bg = Color.rgb(37, 99, 235);
            stroke = Color.rgb(78, 134, 248);
        } else if (label.endsWith("(") || "pi".equals(label) || "(".equals(label) || ")".equals(label)) {
            bg = Color.rgb(26, 40, 68);
            stroke = Color.rgb(54, 82, 128);
            fg = Color.rgb(148, 206, 255);
        } else {
            bg = Color.rgb(20, 30, 48);
            stroke = Color.rgb(42, 62, 96);
        }

        float radius = (isLandscape ? 12f : 16f) * d;
        GradientDrawable content = new GradientDrawable();
        content.setColor(bg);
        content.setCornerRadius(radius);
        content.setStroke(Math.max(1, (int) (1f * d)), stroke);

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radius);

        tv.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), content, mask));
        tv.setTextColor(fg);
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private void onKeyPressed(String key) {
        if ("AC".equals(key)) {
            expr.setLength(0);
            tvExpr.setText("0");
            tvResult.setText("= 0");
            return;
        }
        if ("DEL".equals(key)) {
            if (expr.length() > 0) expr.deleteCharAt(expr.length() - 1);
            updateDisplayWithLivePreview();
            return;
        }
        if ("=".equals(key)) {
            try {
                double val = evaluate(expr.toString());
                String formatted = fmt.format(val);
                tvResult.setText("= " + formatted);
                System.out.println("[Calc] " + expr + " = " + formatted);
            } catch (Exception e) {
                tvResult.setText("Error");
            }
            return;
        }
        expr.append(key);
        updateDisplayWithLivePreview();
    }

    private void updateDisplayWithLivePreview() {
        String raw = expr.toString();
        tvExpr.setText(raw.isEmpty() ? "0" : raw);
        if (exprScroll != null) {
            exprScroll.post(() -> exprScroll.fullScroll(View.FOCUS_RIGHT));
        }
        if (raw.isEmpty()) {
            tvResult.setText("= 0");
            return;
        }
        try {
            double val = evaluate(raw);
            if (!Double.isNaN(val) && !Double.isInfinite(val)) {
                tvResult.setText("= " + fmt.format(val));
            }
        } catch (Exception ignored) {
            // Incomplete expression while user is still typing; keep previous valid preview
        }
    }

    // Recursive-descent math expression evaluator (supports +, -, *, /, ^, (), sin/cos/sqrt, pi)
    private static double evaluate(final String raw) {
        final String s = raw.replace(" ", "").replace("pi", String.valueOf(Math.PI));
        return new Object() {
            int pos = -1, ch;
            void nextChar() { ch = (++pos < s.length()) ? s.charAt(pos) : -1; }
            boolean eat(int charToEat) {
                if (ch == charToEat) { nextChar(); return true; }
                return false;
            }
            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < s.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }
            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }
            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }
            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(s.substring(startPos, pos));
                } else if (ch >= 'a' && ch <= 'z') {
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String fn = s.substring(startPos, pos);
                    x = parseFactor();
                    if ("sqrt".equals(fn)) x = Math.sqrt(x);
                    else if ("sin".equals(fn)) x = Math.sin(Math.toRadians(x));
                    else if ("cos".equals(fn)) x = Math.cos(Math.toRadians(x));
                    else throw new RuntimeException("Unknown fn: " + fn);
                } else {
                    throw new RuntimeException("Unexpected");
                }
                if (eat('^')) x = Math.pow(x, parseFactor());
                return x;
            }
        }.parse();
    }
}
