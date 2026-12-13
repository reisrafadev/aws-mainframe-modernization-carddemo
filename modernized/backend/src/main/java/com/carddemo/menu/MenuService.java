package com.carddemo.menu;

import com.carddemo.common.BusinessException;
import com.carddemo.common.Cobol;
import com.carddemo.security.CurrentUser;
import java.util.List;
import org.springframework.stereotype.Service;

/** Ports of COMEN01C / COADM01C option handling with the option tables from COMEN02Y / COADM02Y. */
@Service
public class MenuService {

    /** COMEN02Y.cpy - CARDDEMO-MAIN-MENU-OPTIONS. */
    public static final List<MenuOption> MAIN_MENU = List.of(
            new MenuOption(1, "Account View", "COACTVWC", "CAVW", "U", true),
            new MenuOption(2, "Account Update", "COACTUPC", "CAUP", "U", true),
            new MenuOption(3, "Credit Card List", "COCRDLIC", "CCLI", "U", true),
            new MenuOption(4, "Credit Card View", "COCRDSLC", "CCDL", "U", true),
            new MenuOption(5, "Credit Card Update", "COCRDUPC", "CCUP", "U", true),
            new MenuOption(6, "Transaction List", "COTRN00C", "CT00", "U", true),
            new MenuOption(7, "Transaction View", "COTRN01C", "CT01", "U", true),
            new MenuOption(8, "Transaction Add", "COTRN02C", "CT02", "U", true),
            new MenuOption(9, "Transaction Reports", "CORPT00C", "CR00", "U", true),
            new MenuOption(10, "Bill Payment", "COBIL00C", "CB00", "U", true),
            new MenuOption(11, "Pending Authorization View", "COPAUS0C", "CPVS", "U", false));

    /** COADM02Y.cpy - CARDDEMO-ADMIN-MENU-OPTIONS. */
    public static final List<MenuOption> ADMIN_MENU = List.of(
            new MenuOption(1, "User List (Security)", "COUSR00C", "CU00", "A", true),
            new MenuOption(2, "User Add (Security)", "COUSR01C", "CU01", "A", true),
            new MenuOption(3, "User Update (Security)", "COUSR02C", "CU02", "A", true),
            new MenuOption(4, "User Delete (Security)", "COUSR03C", "CU03", "A", true),
            new MenuOption(5, "Transaction Type List/Update (Db2)", "COTRTLIC", "CTLI", "A", false),
            new MenuOption(6, "Transaction Type Maintenance (Db2)", "COTRTUPC", "CTTU", "A", false));

    public List<MenuOption> mainMenu() {
        return MAIN_MENU;
    }

    public List<MenuOption> adminMenu() {
        return ADMIN_MENU;
    }

    /** COMEN01C PROCESS-ENTER-KEY. */
    public MenuOption selectMain(String rawOption, CurrentUser user) {
        MenuOption option = resolve(rawOption, MAIN_MENU);
        if (!user.isAdmin() && "A".equals(option.userType())) {
            throw BusinessException.badRequest("No access - Admin Only option... ", "option");
        }
        if (!option.installed()) {
            throw BusinessException.badRequest("This option " + option.name() + " is not installed...", "option");
        }
        return option;
    }

    /** COADM01C PROCESS-ENTER-KEY. */
    public MenuOption selectAdmin(String rawOption) {
        MenuOption option = resolve(rawOption, ADMIN_MENU);
        if (!option.installed()) {
            throw BusinessException.badRequest("This option " + option.name() + " is not installed ...", "option");
        }
        return option;
    }

    /**
     * Right-justifies the 2 character OPTION field replacing spaces with zeroes, then rejects
     * non-numeric, zero or out-of-range values.
     */
    private MenuOption resolve(String rawOption, List<MenuOption> options) {
        String value = rawOption == null ? "" : rawOption.strip();
        if (value.length() > 2) {
            throw BusinessException.badRequest("Please enter a valid option number...", "option");
        }
        String normalized = ("00" + value).substring(value.length());
        if (!Cobol.isNumeric(normalized) || Integer.parseInt(normalized) == 0
                || Integer.parseInt(normalized) > options.size()) {
            throw BusinessException.badRequest("Please enter a valid option number...", "option");
        }
        return options.get(Integer.parseInt(normalized) - 1);
    }
}
