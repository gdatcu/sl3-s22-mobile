package ro.hapifyme.mobile.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.OutputType;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public abstract class BaseMobileTest {

    // Valori implicite pentru rulare locală – le suprascriem cu -Dappium.url / -Dapp.path
    private static final String APPIUM_URL =
            System.getProperty("appium.url", "http://127.0.0.1:4723");
    private static final String APK_PATH =
            System.getProperty("app.path", "apps/hapifyMe-v1.0.0-build2.apk");

    // Aceleași credențiale ca la testele API (variabile de mediu, niciodată în cod!)
    protected static final String USER = System.getenv("HAPIFY_USER");
    protected static final String PASS = System.getenv("HAPIFY_PASS");

    protected AndroidDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void startSession() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName("Android Emulator")
                .setApp(Path.of(APK_PATH).toAbsolutePath().toString())
                .setAutoGrantPermissions(true)               // fără pop-up-uri de permisiuni
                .setAppWaitDuration(Duration.ofSeconds(60))  // emulatorul din CI pornește aplicația mai greu
                .setNewCommandTimeout(Duration.ofSeconds(120))
                .setAdbExecTimeout(Duration.ofSeconds(60));
        // noReset = false (implicit): datele aplicației se șterg la fiecare sesiune,
        // deci fiecare test pornește delogat, de pe ecranul de Login.

        driver = new AndroidDriver(URI.create(APPIUM_URL).toURL(), options);
    }

    @AfterMethod(alwaysRun = true)
    public void stopSession(ITestResult result) throws IOException {
        if (driver == null) {
            return;
        }
        if (result.getStatus() == ITestResult.FAILURE) {
            Path dir = Path.of("target", "screenshots");
            Files.createDirectories(dir);
            Files.write(dir.resolve(result.getName() + ".png"),
                    driver.getScreenshotAs(OutputType.BYTES));
        }
        driver.quit();
    }
}
