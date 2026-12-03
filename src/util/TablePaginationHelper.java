package util;
import java.util.List;
public final class TablePaginationHelper {
    private TablePaginationHelper() {}
    public static int totalPages(int size, int pageSize) {
        if (size < 0 || pageSize < 1) throw new IllegalArgumentException("Invalid page size");
        return Math.max(1, (int)((size + (long)pageSize - 1) / pageSize));
    }
    public static int clamp(int page, int total) { return Math.max(1, Math.min(page,total)); }
    public static <T> List<T> page(List<T> rows,int page,int pageSize) {
        int start=(clamp(page,totalPages(rows.size(),pageSize))-1)*pageSize;
        return rows.subList(start, (int)Math.min(start+(long)pageSize,rows.size()));
    }
}
