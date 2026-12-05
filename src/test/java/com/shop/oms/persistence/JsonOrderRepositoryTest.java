package com.shop.oms.persistence;

import com.shop.oms.model.Order;
import com.shop.oms.model.OrderLine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** tests saving and loading the json file (fr8, nfr4). */
class JsonOrderRepositoryTest {

    // gives every test its own empty temporary folder, deleted afterwards by junit
    @TempDir
    Path tempDir;

    /** checks that orders saved to the file are loaded back with the same data. */
    @Test
    @DisplayName("Orders saved to the JSON file are loaded back unchanged")
    void saveAndLoadRoundTrip() throws Exception {
        Path file = tempDir.resolve("orders.json");
        JsonOrderRepository repository = new JsonOrderRepository(file);
        Order order = new Order("1001", "Ana Silva");
        order.addLine(new OrderLine("Laptop", new BigDecimal("899.99"), 1));
        order.addLine(new OrderLine("Mouse", new BigDecimal("19.99"), 3));

        // saves with one repository and reads with a new one, as after a restart
        repository.saveAll(List.of(order));
        List<Order> loaded = new JsonOrderRepository(file).loadAll();

        assertEquals(1, loaded.size());
        assertEquals("Ana Silva", loaded.get(0).getCustomerName());
        assertEquals(2, loaded.get(0).getLines().size());
        assertEquals(new BigDecimal("959.96"), loaded.get(0).getTotal());
    }

    /** checks that a missing file gives an empty list instead of an error. */
    @Test
    @DisplayName("A missing file means an empty list, not an error")
    void missingFileGivesEmptyList() throws Exception {
        assertTrue(new JsonOrderRepository(tempDir.resolve("none.json")).loadAll().isEmpty());
    }

    /** checks that a damaged file gives a clear error and is kept as a .bak file. */
    @Test
    @DisplayName("A damaged file gives a clear error and is kept as .bak")
    void damagedFileIsBackedUp() throws Exception {
        // writes text that is not valid json
        Path file = tempDir.resolve("orders.json");
        Files.writeString(file, "{ this is not valid json ");

        StorageException e = assertThrows(StorageException.class,
                () -> new JsonOrderRepository(file).loadAll());

        assertTrue(e.getMessage().contains("damaged"));
        assertTrue(Files.exists(tempDir.resolve("orders.json.bak")));
    }
}
