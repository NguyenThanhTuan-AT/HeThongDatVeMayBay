package util;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

/** Snapshot JSON duy nhất cho 6 danh sách. File JSON cũ chỉ dùng để nhập lần đầu. */
public final class FileIOUtil {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter().nullSafe()).create();
    private FileIOUtil() {}
    public static Path dataDir() { return Path.of(System.getProperty("flightdesk.data", "data")); }
    private static Path snapshot() { return dataDir().resolve("system.json"); }
    public static boolean hasSnapshot() { return Files.exists(snapshot()); }
    private static Path legacy(String name) throws IOException {
        Path dir = dataDir();
        if (!Files.isDirectory(dir)) return dir.resolve(name);
        try (var stream = Files.list(dir)) {
            var matches = stream.filter(p -> p.getFileName().toString().equalsIgnoreCase(name)).toList();
            if (matches.size() > 1) throw new IOException("Nhiều file cùng tên (khác hoa/thường): " + name);
            return matches.isEmpty() ? dir.resolve(name) : matches.get(0);
        }
    }
    public static boolean hasLegacy() {
        try { for (String n : List.of("chuyenbay.json","ve.json","hanhkhach.json","hang.json","maybay.json","taikhoan.json")) if (Files.exists(legacy(n))) return true; return false; }
        catch(IOException e) { throw new UncheckedIOException(e); }
    }
    public static <T> List<T> docTuFile(String name, Class<T> clazz) {
        try {
            var type = TypeToken.getParameterized(List.class, clazz).getType();
            List<T> list;
            if (hasSnapshot()) {
                try (Reader r = Files.newBufferedReader(snapshot(), StandardCharsets.UTF_8)) {
                    JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
                    if (root.get("schemaVersion").getAsInt() != 1 || !root.has(name)) throw new IOException("Snapshot không hợp lệ: " + name);
                    list = GSON.fromJson(root.get(name), type);
                }
            } else {
                Path p = legacy(name);
                if (!Files.exists(p)) { if (hasLegacy()) throw new IOException("Thiếu file dữ liệu: " + name); return new ArrayList<>(); }
                try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) { list = GSON.fromJson(r, type); }
            }
            if (list == null) throw new IOException("Danh sách JSON rỗng hoặc null: " + name);
            return list;
        } catch(IOException e) { throw new UncheckedIOException("Không thể đọc " + name, e); }
    }
    public static synchronized void saveSnapshot(Map<String, ?> lists) {
        JsonObject root = new JsonObject(); root.addProperty("schemaVersion", 1);
        lists.forEach((k,v) -> root.add(k, GSON.toJsonTree(v)));
        atomicWrite(snapshot(), GSON.toJson(root));
    }
    private static void atomicWrite(Path target, String text) {
        Path temp = null;
        try {
            Files.createDirectories(target.toAbsolutePath().getParent());
            temp = Files.createTempFile(target.toAbsolutePath().getParent(), ".flightdesk-", ".tmp");
            Files.writeString(temp, text, StandardCharsets.UTF_8);
            Files.move(temp, target.toAbsolutePath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch(IOException e) { throw new UncheckedIOException("Không thể lưu dữ liệu; file cũ không bị ghi đè nếu thay thế thất bại", e); }
        finally { if(temp != null) try { Files.deleteIfExists(temp); } catch(IOException ignored) {} }
    }
    // Tương thích với API của model cũ; không dùng cho thao tác nghiệp vụ nhiều danh sách.
    public static <T> void ghiVaoFile(String name, List<T> list) {
        if (hasSnapshot()) throw new IllegalStateException("Hãy lưu qua QuanLyChung để giữ toàn vẹn snapshot.");
        atomicWrite(dataDir().resolve(name), GSON.toJson(list));
    }
    public static <T> void suaDoiTuong(String name, T obj, Function<T,String> id) {
        @SuppressWarnings("unchecked") Class<T> clazz = (Class<T>) obj.getClass();
        List<T> list=docTuFile(name,clazz); list.replaceAll(x -> Objects.equals(id.apply(x), id.apply(obj)) ? obj : x); ghiVaoFile(name,list);
    }
    public static <T> void xoaDoiTuong(String name,String key,Function<T,String> id,Class<T> clazz) {
        List<T> list=docTuFile(name,clazz); list.removeIf(x -> Objects.equals(id.apply(x),key)); ghiVaoFile(name,list);
    }
}
