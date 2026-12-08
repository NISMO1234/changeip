package com.example.changeip;

/** Format: host:port  or  host:port:user:pass */
public record ProxyEntry(String host, int port, String user, String pass) {
    public static ProxyEntry parse(String s) {
        try {
            String[] p = s.trim().split(":");
            if (p.length < 2) return null;
            int port = Integer.parseInt(p[1].trim());
            if (p.length >= 4) return new ProxyEntry(p[0].trim(), port, p[2], p[3]);
            return new ProxyEntry(p[0].trim(), port, null, null);
        } catch (Exception e) {
            return null;
        }
    }
    @Override public String toString() { return host + ":" + port; }
}
