package hooks;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.cucumber.java.*;

public class ExtentReportHooks {

    private static ExtentReports extent;
    private static ExtentTest featureTest;
    private static ExtentTest scenarioTest;

    @BeforeAll
    public static void setupReport() {
        ExtentSparkReporter spark = new ExtentSparkReporter("target/ExtentReport.html");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        scenarioTest = extent.createTest(scenario.getName());
    }

    @AfterStep
    public void afterStep(Scenario scenario) {
        if (scenario.isFailed()) {
            scenarioTest.fail("Step failed");
        } else {
            scenarioTest.pass("Step passed");
        }
    }

    @AfterAll
    public static void tearDownReport() {
        extent.flush();
    }
}
