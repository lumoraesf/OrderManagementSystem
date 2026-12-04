package com.shop.oms.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.shop.oms.model.Order;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** stores all orders in one local json file (fr8), using the gson library. */
public class JsonOrderRepository implements OrderRepository {

    // describes the type List<Order>, so gson knows what to build when reading the file
    private static final Type ORDER_LIST = new TypeToken<List<Order>>() { }.getType();

    // points to the json file where the orders are kept
    private final Path filePath;
    // converts orders to and from json, with indentation so the file is easy to read
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /** creates a repository that reads and writes the given file. */
    public JsonOrderRepository(Path filePath) {
        this.filePath = filePath;
    }

    /** returns the path of the orders file. */
    public Path getFilePath() {
        return filePath;
    }

    /**
     * reads every order from the file and returns an empty list when the file does not exist yet.
     * renames a damaged file to *.bak so it is not lost, then throws a StorageException.
     */
    @Override
    public List<Order> loadAll() throws StorageException {
        // treats a missing file as "no orders yet", not as an error
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            List<Order> orders = gson.fromJson(reader, ORDER_LIST);
            // returns an empty list when the file exists but is empty
            return orders == null ? new ArrayList<>() : new ArrayList<>(orders);
        } catch (JsonParseException e) {
            // keeps a copy of the damaged file before reporting the problem
            Path backup = backupDamagedFile();
            throw new StorageException("The orders file is damaged and could not be read. "
                    + "It was kept as " + backup.getFileName() + ". Starting with an empty list.", e);
        } catch (IOException e) {
            throw new StorageException("Could not read the orders file: " + e.getMessage(), e);
        }
    }

    /** writes all orders to a temporary file first and then replaces the real file, so a crash never leaves half a file. */
    @Override
    public void saveAll(List<Order> orders) throws StorageException {
        try {
            // creates the folder of the file if it does not exist yet
            Path folder = filePath.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            // writes everything to orders.json.tmp next to the real file
            Path temp = filePath.resolveSibling(filePath.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                gson.toJson(orders, ORDER_LIST, writer);
            }
            // replaces the real file in one step, falling back to a normal move if the system can't do it atomically
            try {
                Files.move(temp, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, filePath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new StorageException("Could not save the orders file: " + e.getMessage(), e);
        }
    }

    /** renames the damaged file to orders.json.bak and returns the new path. */
    private Path backupDamagedFile() {
        Path backup = filePath.resolveSibling(filePath.getFileName() + ".bak");
        try {
            Files.move(filePath, backup, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // leaves the original file where it is if even the rename fails
        }
        return backup;
    }
}
