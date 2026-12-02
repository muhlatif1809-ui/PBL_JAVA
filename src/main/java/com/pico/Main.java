package com.pico;

import com.pico.config.DatabaseConfig;
import com.pico.repository.MenuRepository;
import com.pico.repository.PesananRepository;
import com.pico.repository.ProfileRepository;
import com.pico.repository.StandRepository;
import com.pico.repository.impl.InMemoryMenuRepository;
import com.pico.repository.impl.InMemoryPesananRepository;
import com.pico.repository.impl.InMemoryProfileRepository;
import com.pico.repository.impl.InMemoryStandRepository;
import com.pico.repository.impl.JdbcMenuRepository;
import com.pico.repository.impl.JdbcPesananRepository;
import com.pico.repository.impl.JdbcProfileRepository;
import com.pico.repository.impl.JdbcStandRepository;
import com.pico.service.AuthService;
import com.pico.service.DataChangeNotifier;
import com.pico.service.MenuService;
import com.pico.service.PesananService;
import com.pico.ui.AppContext;
import com.pico.ui.FormLoginDaftar;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi PICO.
 *
 * Composition root: seluruh dependensi (repository -> service -> context)
 * dirangkai di sini, sehingga kelas lain cukup bergantung pada abstraksi.
 */
public class Main {

    public static void main(String[] args) {
        AppContext ctx = buildDatabaseContext();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Gunakan LookAndFeel default jika gagal
            }
            new FormLoginDaftar(ctx).setVisible(true);
        });
    }

    /** Mode default: tanpa database, memakai data in-memory (data hilang saat keluar). */
    public static AppContext buildInMemoryContext() {
        ProfileRepository profileRepo = new InMemoryProfileRepository();
        StandRepository standRepo = new InMemoryStandRepository();
        MenuRepository menuRepo = new InMemoryMenuRepository(standRepo);
        PesananRepository pesananRepo = new InMemoryPesananRepository();
        return wire(profileRepo, standRepo, menuRepo, pesananRepo);
    }

    /**
     * Mode database PostgreSQL. Aktifkan setelah database db_pico siap:
     * ganti pemanggilan buildInMemoryContext() di main menjadi buildDatabaseContext().
     */
    public static AppContext buildDatabaseContext() {
        DatabaseConfig config = new DatabaseConfig();
        ProfileRepository profileRepo = new JdbcProfileRepository(config);
        StandRepository standRepo = new JdbcStandRepository(config);
        MenuRepository menuRepo = new JdbcMenuRepository(config);
        PesananRepository pesananRepo = new JdbcPesananRepository(config);
        return wire(profileRepo, standRepo, menuRepo, pesananRepo);
    }

    private static AppContext wire(ProfileRepository profileRepo, StandRepository standRepo,
                                   MenuRepository menuRepo, PesananRepository pesananRepo) {
        DataChangeNotifier notifier = new DataChangeNotifier(SwingUtilities::invokeLater);
        AuthService authService = new AuthService(profileRepo, notifier);
        MenuService menuService = new MenuService(menuRepo, standRepo, notifier);
        PesananService pesananService = new PesananService(pesananRepo, menuRepo, standRepo, notifier);
        return new AppContext(authService, menuService, pesananService, notifier);
    }
}
