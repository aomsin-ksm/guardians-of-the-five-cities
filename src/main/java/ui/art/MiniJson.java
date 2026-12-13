package ui.art;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ตัวอ่าน JSON ขนาดเล็ก (พอสำหรับไฟล์ข้อมูลของเกม: objects, anim, towers, enemy json)
 * ผลลัพธ์: Map (object), List (array), Double (ตัวเลข), String, Boolean หรือ null
 */
public final class MiniJson {

    private final String s;
    private int i;

    private MiniJson(String s) { this.s = s; }

    /**
     * อ่านข้อความ JSON
     *
     * @param text ข้อความ JSON
     * @return ข้อมูลที่อ่านได้ (Map, List, String, Number, Boolean หรือ {@code null})
     */
    public static Object parse(String text) {
        MiniJson p = new MiniJson(text);
        Object v = p.value();
        p.skip();
        if (p.i != p.s.length()) throw new IllegalArgumentException("extra text at " + p.i);
        return v;
    }

    /**
     * แปลงค่าที่อ่านได้เป็นออบเจกต์ JSON
     *
     * @param o ค่าที่ได้จาก {@link #parse}
     * @return ออบเจกต์ JSON
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> object(Object o) { return (Map<String, Object>) o; }

    /**
     * แปลงค่าที่อ่านได้เป็นอาร์เรย์ JSON
     *
     * @param o ค่าที่ได้จาก {@link #parse}
     * @return รายการค่า
     */
    @SuppressWarnings("unchecked")
    public static List<Object> array(Object o) { return (List<Object>) o; }

    /**
     * แปลงค่าที่อ่านได้เป็นตัวเลข
     *
     * @param o ค่าที่ได้จาก {@link #parse}
     * @return ตัวเลข หรือ {@code NaN} ถ้าไม่ใช่ตัวเลข
     */
    public static double num(Object o) { return o instanceof Number n ? n.doubleValue() : Double.NaN; }

    // ------------------------------------------------------------ parser

    private void skip() {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
    }

    private Object value() {
        skip();
        char c = s.charAt(i);
        if (c == '{') return obj();
        if (c == '[') return arr();
        if (c == '"') return str();
        if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
        if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
        if (s.startsWith("null", i)) { i += 4; return null; }
        return number();
    }

    private Map<String, Object> obj() {
        Map<String, Object> m = new LinkedHashMap<>();
        i++;
        skip();
        if (s.charAt(i) == '}') { i++; return m; }
        while (true) {
            skip();
            String k = str();
            skip();
            i++;                       // ':'
            m.put(k, value());
            skip();
            char c = s.charAt(i++);
            if (c == '}') return m;
        }
    }

    private List<Object> arr() {
        List<Object> l = new ArrayList<>();
        i++;
        skip();
        if (s.charAt(i) == ']') { i++; return l; }
        while (true) {
            l.add(value());
            skip();
            char c = s.charAt(i++);
            if (c == ']') return l;
        }
    }

    private String str() {
        StringBuilder b = new StringBuilder();
        i++;                           // opening quote
        while (true) {
            char c = s.charAt(i++);
            if (c == '"') return b.toString();
            if (c == '\\') {
                char e = s.charAt(i++);
                switch (e) {
                    case 'n' -> b.append('\n');
                    case 't' -> b.append('\t');
                    case 'u' -> { b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                    default -> b.append(e);
                }
            } else {
                b.append(c);
            }
        }
    }

    private Double number() {
        int st = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        return Double.valueOf(s.substring(st, i));
    }
}
