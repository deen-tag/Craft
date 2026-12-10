package com.rhalisscraft.game;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.Enumeration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mini serveur local (HTTP + WebSocket, sans aucune bibliothèque).
 * Le téléphone ouvre http://IP:PORT/ (page manette) puis se connecte en WebSocket sur /ws
 * et envoie des messages texte "m:<masque>" :
 * 1=gauche 2=droite 4=haut 8=bas 16=A(OK/turbo) 32=Start(pause)
 * 64=B(viser) 128=bloc precedent 256=bloc suivant
 * Dans l'autre sens, la TV envoie "mode:car" ou "mode:build" pour adapter la manette.
 * Java pur (pas de classes Android) pour pouvoir être testé sur un ordinateur.
 */
public class ControllerServer {

    public interface Listener {
        /** Masque de boutons combiné de tous les téléphones connectés. */
        void onMask(int mask);
        /** Nombre de téléphones connectés. */
        void onClients(int count);
    }

    private static final String GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
    private static final int MAX_CLIENTS = 4;
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private final byte[] page;
    private final int basePort;
    private final Listener listener;
    private final Map<Socket, Integer> masks = new ConcurrentHashMap<Socket, Integer>();
    private final Map<Socket, OutputStream> outs = new ConcurrentHashMap<Socket, OutputStream>();
    private volatile ServerSocket server;
    private volatile boolean running;
    private volatile int port = -1;
    private int lastMask = 0;
    private int lastClients = 0;

    public ControllerServer(byte[] pageHtml, int basePort, Listener listener) {
        this.page = pageHtml;
        this.basePort = basePort;
        this.listener = listener;
    }

    private volatile String lastMode = null;

    /** Envoie un message texte court (moins de 126 octets) a tous les telephones connectes. */
    public void broadcast(String msg) {
        final byte[] data = msg.getBytes(UTF8);
        if (data.length >= 126) return;
        if (msg.startsWith("mode:")) lastMode = msg;
        for (Map.Entry<Socket, OutputStream> e : outs.entrySet()) {
            try { sendFrame(e.getValue(), 1, data); } catch (IOException ignored) { }
        }
    }

    public int getPort() { return port; }

    /** URL à mettre dans le QR code, ou null s'il n'y a pas de réseau local. */
    public String getUrl() {
        String ip = findLanIp();
        if (ip == null || port < 0) return null;
        return "http://" + ip + ":" + port + "/";
    }

    public synchronized boolean start() {
        if (running) return true;
        ServerSocket ss = null;
        for (int p = basePort; p < basePort + 10 && ss == null; p++) {
            try {
                ServerSocket t = new ServerSocket();
                t.setReuseAddress(true);
                t.bind(new java.net.InetSocketAddress(p));
                ss = t;
                port = p;
            } catch (IOException e) {
                // port occupé : on essaie le suivant
            }
        }
        if (ss == null) return false;
        server = ss;
        running = true;
        final ServerSocket fss = ss;
        Thread t = new Thread(new Runnable() {
            @Override public void run() { acceptLoop(fss); }
        }, "rc-accept");
        t.setDaemon(true);
        t.start();
        return true;
    }

    public synchronized void stop() {
        running = false;
        try { if (server != null) server.close(); } catch (IOException ignored) { }
        server = null;
        for (Socket s : masks.keySet()) {
            try { s.close(); } catch (IOException ignored) { }
        }
        masks.clear();
        outs.clear();
        refresh();
    }

    private void acceptLoop(ServerSocket ss) {
        while (running) {
            try {
                final Socket s = ss.accept();
                s.setTcpNoDelay(true);
                s.setSoTimeout(0);
                Thread t = new Thread(new Runnable() {
                    @Override public void run() { handle(s); }
                }, "rc-client");
                t.setDaemon(true);
                t.start();
            } catch (IOException e) {
                if (!running) return;
            }
        }
    }

    // ---------- HTTP ----------
    private static String readHeaders(InputStream in) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        int state = 0, b;
        while ((b = in.read()) != -1) {
            bo.write(b);
            if (bo.size() > 8192) throw new IOException("headers too large");
            if (b == '\r' && (state == 0 || state == 2)) state++;
            else if (b == '\n' && (state == 1 || state == 3)) state++;
            else state = 0;
            if (state == 4) break;
        }
        if (b == -1) return null;
        return new String(bo.toByteArray(), UTF8);
    }

    private static String header(String all, String name) {
        String[] lines = all.split("\r\n");
        String low = name.toLowerCase();
        for (int i = 1; i < lines.length; i++) {
            int c = lines[i].indexOf(':');
            if (c > 0 && lines[i].substring(0, c).trim().toLowerCase().equals(low)) {
                return lines[i].substring(c + 1).trim();
            }
        }
        return null;
    }

    private void handle(Socket s) {
        try {
            InputStream in = s.getInputStream();
            OutputStream out = s.getOutputStream();
            String req = readHeaders(in);
            if (req == null) { s.close(); return; }
            String first = req.substring(0, req.indexOf("\r\n") < 0 ? req.length() : req.indexOf("\r\n"));
            String[] parts = first.split(" ");
            String path = parts.length > 1 ? parts[1] : "/";
            int q = path.indexOf('?');
            if (q >= 0) path = path.substring(0, q);
            String upgrade = header(req, "Upgrade");
            String key = header(req, "Sec-WebSocket-Key");
            if (upgrade != null && upgrade.equalsIgnoreCase("websocket") && key != null && path.equals("/ws")) {
                if (masks.size() >= MAX_CLIENTS) { respond(out, 503, "text/plain", "full".getBytes(UTF8)); s.close(); return; }
                websocket(s, in, out, key);
            } else if (path.equals("/") || path.equals("/index.html")) {
                respond(out, 200, "text/html; charset=utf-8", page);
                s.close();
            } else if (path.equals("/favicon.ico")) {
                respond(out, 204, "text/plain", new byte[0]);
                s.close();
            } else {
                respond(out, 404, "text/plain", "404".getBytes(UTF8));
                s.close();
            }
        } catch (IOException e) {
            try { s.close(); } catch (IOException ignored) { }
        }
    }

    private static void respond(OutputStream out, int code, String type, byte[] body) throws IOException {
        String status = code == 200 ? "OK" : code == 204 ? "No Content" : code == 404 ? "Not Found" : "Service Unavailable";
        String head = "HTTP/1.1 " + code + " " + status + "\r\n"
                + "Content-Type: " + type + "\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Cache-Control: no-store\r\n"
                + "Connection: close\r\n\r\n";
        out.write(head.getBytes(UTF8));
        out.write(body);
        out.flush();
    }

    // ---------- WebSocket ----------
    private void websocket(Socket s, InputStream in, OutputStream out, String key) throws IOException {
        String accept;
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-1");
            accept = base64(sha.digest((key + GUID).getBytes(UTF8)));
        } catch (Exception e) { s.close(); return; }
        String head = "HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
                + "Sec-WebSocket-Accept: " + accept + "\r\n\r\n";
        out.write(head.getBytes(UTF8));
        out.flush();
        masks.put(s, 0);
        outs.put(s, out);
        refresh();
        sendFrame(out, 1, "hello".getBytes(UTF8));
        if (lastMode != null) sendFrame(out, 1, lastMode.getBytes(UTF8));
        try {
            while (running) {
                int b0 = in.read();
                if (b0 < 0) break;
                int b1 = in.read();
                if (b1 < 0) break;
                int op = b0 & 0x0F;
                boolean masked = (b1 & 0x80) != 0;
                long len = b1 & 0x7F;
                if (len == 126) { len = (in.read() << 8) | in.read(); }
                else if (len == 127) { len = 0; for (int i = 0; i < 8; i++) len = (len << 8) | in.read(); }
                if (len > 4096) break; // nos messages sont minuscules
                byte[] mk = new byte[4];
                if (masked) readFully(in, mk, 4);
                byte[] data = new byte[(int) len];
                readFully(in, data, (int) len);
                if (masked) for (int i = 0; i < data.length; i++) data[i] ^= mk[i & 3];
                if (op == 8) break;
                else if (op == 9) sendFrame(out, 10, data);
                else if (op == 1) {
                    String m = new String(data, UTF8);
                    if (m.startsWith("m:")) {
                        try { masks.put(s, Integer.parseInt(m.substring(2).trim()) & 1023); } catch (NumberFormatException ignored) { }
                        refresh();
                    }
                }
            }
        } catch (IOException ignored) {
        } finally {
            masks.remove(s);
            outs.remove(s);
            try { s.close(); } catch (IOException ignored) { }
            refresh();
        }
    }

    private static void readFully(InputStream in, byte[] buf, int n) throws IOException {
        int got = 0;
        while (got < n) {
            int r = in.read(buf, got, n - got);
            if (r < 0) throw new IOException("eof");
            got += r;
        }
    }

    private static void sendFrame(OutputStream out, int opcode, byte[] data) throws IOException {
        synchronized (out) {
            out.write(0x80 | opcode);
            out.write(data.length);   // < 126 : usage interne uniquement
            out.write(data);
            out.flush();
        }
    }

    private synchronized void refresh() {
        int m = 0;
        for (Integer v : masks.values()) m |= v;
        int n = masks.size();
        if (m != lastMask) { lastMask = m; listener.onMask(m); }
        if (n != lastClients) { lastClients = n; listener.onClients(n); }
    }

    // ---------- outils ----------
    static String base64(byte[] d) {
        final String A = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < d.length; i += 3) {
            int b = (d[i] & 255) << 16 | (i + 1 < d.length ? (d[i + 1] & 255) << 8 : 0) | (i + 2 < d.length ? d[i + 2] & 255 : 0);
            sb.append(A.charAt((b >> 18) & 63)).append(A.charAt((b >> 12) & 63));
            sb.append(i + 1 < d.length ? A.charAt((b >> 6) & 63) : '=');
            sb.append(i + 2 < d.length ? A.charAt(b & 63) : '=');
        }
        return sb.toString();
    }

    public static String findLanIp() {
        try {
            String best = null;
            Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
            while (en != null && en.hasMoreElements()) {
                NetworkInterface ni = en.nextElement();
                if (!ni.isUp() || ni.isLoopback()) continue;
                Enumeration<InetAddress> ad = ni.getInetAddresses();
                while (ad.hasMoreElements()) {
                    InetAddress a = ad.nextElement();
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) {
                        String n = ni.getName();
                        if (n != null && (n.startsWith("wlan") || n.startsWith("eth"))) return a.getHostAddress();
                        if (best == null) best = a.getHostAddress();
                    }
                }
            }
            return best;
        } catch (Exception e) {
            return null;
        }
    }
}
