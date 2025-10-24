package stepDefinitions;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class ZigWheelsSteps {

    WebDriver driver;
    Actions act;
    JavascriptExecutor jse;
    List<String[]> excelData = new ArrayList<>();

    @Given("I launch ZigWheels website")
    public void launchWebsite() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get("https://www.zigwheels.com/");
        act = new Actions(driver);
        jse = (JavascriptExecutor) driver;
    }

    @When("I extract upcoming Hero bikes under 5 lakhs")
    public void extractBikes() throws InterruptedException {
        act.moveToElement(driver.findElement(By.xpath("//span[text()='NEW BIKES']"))).perform();
        Thread.sleep(3000);

        act.moveToElement(driver.findElement(By.xpath("//a[@title='Upcoming Bikes' and @data-track-label='nav-upcoming-bikes']"))).click().perform();

        jse.executeScript("window.scrollBy(0, 1000);");
        
        Thread.sleep(3000);
        driver.findElement(By.xpath("//a[@title='Upcoming Bikes Under 5 Lakhs']")).click();
        
        jse.executeScript("window.scrollBy(0, 1700);");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//div[normalize-space()='Hero Moto Corp']")).click();
        List<WebElement> bikes = driver.findElements(By.xpath("//ul[@id='modelList']/li[contains(@class,'modelItem')]"));
        for (WebElement el : bikes) {
            String name = el.findElement(By.xpath(".//a")).getText();
            String price = el.findElement(By.xpath(".//a/following-sibling::div")).getText();
            String launch = el.findElement(By.xpath(".//a/following-sibling::div[2]")).getText();
            excelData.add(new String[]{name, price, launch});
        }
    }

    @When("I extract used cars in Chennai")
    public void extractCars() throws InterruptedException {
        act.moveToElement(driver.findElement(By.xpath("//span[text()='MORE']"))).perform();
        Thread.sleep(3000);
        act.moveToElement(driver.findElement(By.xpath("//a[@title='Used Cars']"))).click().perform();
        driver.findElement(By.xpath("//a[@data-value='Chennai']")).click();
        jse.executeScript("window.scrollBy(0, 500);");

        List<WebElement> cars = driver.findElements(By.xpath("//ul[contains(@class, 'usedCarMakeModelList')]/li"));
        for (WebElement el : cars) {
            String label = el.findElement(By.xpath(".//label")).getText();
            excelData.add(new String[]{"Used Car", label});
        }
        Thread.sleep(2000);
    }

    
    @When("I attempt Apple login with invalid credentials")
    public void loginFacebook() throws InterruptedException {
        driver.navigate().to("https://www.zigwheels.com/");
        driver.findElement(By.xpath("//div[@id='des_lIcon']")).click();
        String parent = driver.getWindowHandle();
        Thread.sleep(3000);
        driver.findElement(By.id("appleSignIn")).click();
 
        for (String win : driver.getWindowHandles()) {
            if (!win.equals(parent)) driver.switchTo().window(win);
        }
 
        driver.findElement(By.id("account_name_text_field")).sendKeys("john@gmail.com");
        driver.findElement(By.id("sign-in")).click();
        Thread.sleep(3000);
        driver.findElement(By.id("password_text_field")).sendKeys("John@12345");
        driver.findElement(By.id("sign-in")).click();
 
        String error = driver.findElement(By.id("alertInfo")).getText();
        excelData.add(new String[]{"Login Error", error});
    }

    @Then("I write the extracted data to Excel")
    public void writeExcel() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("ZigWheels Data");

        int rowNum = 0;
        for (String[] rowData : excelData) {
            Row row = sheet.createRow(rowNum++);
            for (int i = 0; i < rowData.length; i++) {
                row.createCell(i).setCellValue(rowData[i]);
            }
        }

        try (FileOutputStream fileOut = new FileOutputStream(".//ZigWheels_Output.xlsx")) {
            workbook.write(fileOut);
        }
        catch(Exception e) {
        	e.printStackTrace();
        }
        workbook.close();
        driver.quit();
    }
}
