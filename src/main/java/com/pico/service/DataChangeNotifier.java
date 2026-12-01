package com.pico.service;

import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;

/**
 * Pusat notifikasi perubahan data agar seluruh jendela (Form) dapat
 * menyegarkan tampilannya secara real-time.
 *
 * Memisahkan mekanisme refresh dari UI konkret (SRP) sehingga Form cukup
 * mendaftarkan diri sebagai listener.
 */
public class DataChangeNotifier {

    private final List<Runnable> listeners = new ArrayList<>();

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
            SwingUtilities.invokeLater(r);
        }
    }
}
