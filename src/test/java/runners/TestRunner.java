package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.DataProvider;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"steps", "base"},
        plugin = {
                "pretty",
                "html:target/cucumber-reports.html",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }

    @AfterSuite
    public void executeJMeterCLI() {
        System.out.println("=====================================================");
        System.out.println("UI & API COMPLETE. INITIATING JMETER NON-GUI MODE...");
        System.out.println("=====================================================");

        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

            String jmxPath = "src\\test\\resources\\jmeter\\LoadTest.jmx";
            String jtlPath = "target\\jmeter_results_" + timestamp + ".jtl";
            String htmlReportDir = "target\\HTML_Dashboard_" + timestamp;

            String jmeterPath = "C:\\Users\\CHANDAN KUMAR\\Downloads\\apache-jmeter-5.6.3\\bin\\jmeter.bat";

            String command = String.format("\"%s\" -n -t %s -l %s -e -o %s",
                    jmeterPath, jmxPath, jtlPath, htmlReportDir);

            System.out.println("Executing Command: " + command);

            ProcessBuilder processBuilder = new ProcessBuilder("cmd.exe", "/c", command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            int exitCode = process.waitFor();

            System.out.println("=====================================================");

            if (exitCode == 0) {
                System.out.println("✅ JMeter executed successfully");
                System.out.println("HTML Report: " + htmlReportDir);
                System.out.println("JTL File: " + jtlPath);
            } else {
                System.out.println("❌ JMeter execution failed. Check logs above.");
            }

            System.out.println("=====================================================");

        } catch (Exception e) {
            System.err.println("Failed to execute JMeter: " + e.getMessage());
        }
    }
}