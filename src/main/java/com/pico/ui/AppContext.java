package com.pico.ui;

import com.pico.service.AuthService;
import com.pico.service.DataChangeNotifier;
import com.pico.service.MenuService;
import com.pico.service.PesananService;

/**
 * Wadah dependensi (composition root untuk UI) yang membawa seluruh service
 * ke setiap Form. Form tidak lagi mengakses penyimpanan global statis,
 * melainkan service yang disuntikkan lewat context (Dependency Inversion).
 */
public class AppContext {

    private final AuthService authService;
    private final MenuService menuService;
    private final PesananService pesananService;
    private final DataChangeNotifier notifier;

    public AppContext(AuthService authService, MenuService menuService,
                      PesananService pesananService, DataChangeNotifier notifier) {
        this.authService = authService;
        this.menuService = menuService;
        this.pesananService = pesananService;
        this.notifier = notifier;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public MenuService getMenuService() {
        return menuService;
    }

    public PesananService getPesananService() {
        return pesananService;
    }

    public DataChangeNotifier getNotifier() {
        return notifier;
    }
}
