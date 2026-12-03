package util;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TablePaginationHelperTest {
    @Test void emptyAndOutOfBounds() {
        assertEquals(1,TablePaginationHelper.totalPages(0,20));
        assertTrue(TablePaginationHelper.page(List.of(),10,20).isEmpty());
        assertEquals(List.of(3),TablePaginationHelper.page(List.of(1,2,3),99,2));
        assertEquals(List.of(1,2),TablePaginationHelper.page(List.of(1,2,3),0,2));
    }
}
