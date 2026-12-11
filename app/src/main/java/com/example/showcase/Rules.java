package com.example.showcase;

import java.net.URI;
import java.net.URISyntaxException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

final class Rules {
    static final int MAX_NAME = 100;
    static final String NO_MATCH = "No open loan matches that name. Check the name used at checkout and try again, or ask an administrator.";

    private Rules() {
    }

    static String checkName(String label, String trimmed) {
        if (trimmed.isEmpty()) return "Enter " + label + ".";
        if (trimmed.length() > MAX_NAME) return "Keep " + label + " to " + MAX_NAME + " characters or fewer.";
        return null;
    }

    static String borrowError(int code, String item) {
        if (code == 409) {
            return (item.isEmpty() ? "Out of stock." : item + " is out of stock.")
                    + " Tap Back to change your picks, or check back after one is returned.";
        }
        if (code == 400) return "Enter both your name and your teacher's name.";
        if (code == 404) return "An item you picked can't be borrowed anymore. Ask an administrator.";
        return "Something went wrong (error " + code + "). Try again, or ask an administrator.";
    }

    static String returnError(int code) {
        if (code == 404) return "That loan was already returned or can't be found. Tap Find my loans to check again.";
        if (code == 400) return "Select your loan, then confirm the return.";
        return "Something went wrong (error " + code + "). Try again, or ask an administrator.";
    }

    static String serverUrl(String current, String input) {
        String s = input.trim();
        try {
            if (!s.contains("://")) {
                URI cur = new URI(current);
                if (!s.contains(":") && cur.getPort() != -1) s += ":" + cur.getPort();
                s = cur.getScheme() + "://" + s;
            }
            URI u = new URI(s);
            String path = u.getPath() == null ? "" : u.getPath();
            boolean ok = ("http".equals(u.getScheme()) || "https".equals(u.getScheme()))
                    && u.getHost() != null && u.getUserInfo() == null
                    && u.getQuery() == null && u.getFragment() == null
                    && (path.isEmpty() || path.equals("/"));
            return ok ? s.replaceAll("/+$", "") : null;
        } catch (URISyntaxException e) {
            return null;
        }
    }

    static int stepQuantity(int current, int delta, int stock) {
        return Math.max(1, Math.min(stock, current + delta));
    }

    static String units(int quantity, String item) {
        return quantity > 1 ? quantity + " × " + item : item;
    }

    static String duePreview(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, days);
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.US);
        return "Due back " + sdf.format(cal.getTime()) + " (" + days + " days)";
    }

    static String date(String iso) {
        try {
            SimpleDateFormat isoSdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date d = isoSdf.parse(iso);
            SimpleDateFormat outSdf = new SimpleDateFormat("MMM d, yyyy", Locale.US);
            return d != null ? outSdf.format(d) : iso;
        } catch (Exception e) {
            return iso;
        }
    }
}