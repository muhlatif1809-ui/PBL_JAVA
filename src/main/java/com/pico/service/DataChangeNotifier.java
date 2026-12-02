package com.pico.service;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Pusat notifikasi perubahan data agar seluruh jendela (Form) dapat
 * menyegarkan tampilannya secara real-time.
 *
 * Memenuhi SRP & DIP: tidak mengimpor pustaka UI (Swing) secara langsung;
 * mekanisme dispatch thread UI disuntikkan dari luar (Main).
 */
public class DataChangeNotifier {

    private final List<Runnable> listeners = new ArrayList<>();
    private final Consumer<Runnable> dispatcher;

    public DataChangeNotifier() {
        this(Runnable::run);
    }

    public DataChangeNotifier(Consumer<Runnable> dispatcher) {
        this.dispatcher = dispatcher == null ? Runnable::run : dispatcher;
    }

    public void addChangeListener(Runnable listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeChangeListener(Runnable listener) {
        listeners.remove(listener);
    }

    public void notifyChange() {
        List<Runnable> snapshot = new ArrayList<>(listeners);
        for (Runnable r : snapshot) {
            dispatcher.accept(r);
        }
    }
}
