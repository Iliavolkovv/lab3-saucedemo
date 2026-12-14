package lab;

import org.testng.annotations.DataProvider;

public final class Users {
    @DataProvider(name = "accounts")
    public static Object[][] accounts() {
        return new Object[][] {
            {"standard_user", 10, "catalog"},
            {"locked_out_user", 10, "locked"},
            {"problem_user", 10, "images"},
            {"performance_glitch_user", 30, "catalog"}
        };
    }
}
