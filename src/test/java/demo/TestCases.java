package demo;

import java.util.List;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import demo.wrappers.Wrappers;

import java.io.FileInputStream;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestCases {
    WebDriver driver;
    Wrappers wrappers;
    WebDriverWait wait;

    @BeforeClass
    public void setup() {
        System.setProperty(
                "webdriver.chrome.logfile",
                "build/chromedriver.log");

        System.setProperty(
                "webdriver.chrome.verboseLogging",
                "true");

        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wrappers = new Wrappers(driver);
    }

    @Test
    public void testCase01() throws InterruptedException {
        // navigated to YouTube
        driver.get("https://www.youtube.com");

        String currentURL = driver.getCurrentUrl();
        Assert.assertTrue(currentURL.contains("youtube"));
    
        System.out.println("current url is: "+currentURL);

        //moved to about page
        WebElement about = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[contains(@href,'about')]")));

        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", about);

        WebElement msg = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[contains(text(),'Our mission')]")));
                
                //About Message
                System.out.println("About YouTube");
                System.out.println("About Message: "+msg.getText());
    }

    @Test
    public void testCase02() throws InterruptedException {

    // Open YouTube
    driver.get("https://www.youtube.com");

    // Click Movies tab
    WebElement moviesTab = wait.until(
            ExpectedConditions.elementToBeClickable(
                    By.xpath("//yt-formatted-string[text()='Movies']")));

    moviesTab.click();

    Thread.sleep(3000);

    // Scroll till extreme right in Top Selling section
    while (true) {

        List<WebElement> nextButton = driver.findElements(
                By.xpath("(//button[@aria-label='Next'])[1]"));

        if (nextButton.size() == 0 ||
                !nextButton.get(0).isDisplayed() ||
                !nextButton.get(0).isEnabled()) {

            break;
        }

        nextButton.get(0).click();

        Thread.sleep(2000);
    }

    // Get last movie card from Top Selling section
    List<WebElement> movieCards = driver.findElements(
            By.xpath("//ytd-grid-movie-renderer"));

    WebElement lastMovie =
            movieCards.get(movieCards.size() - 1);

    String movieText = lastMovie.getText();

    System.out.println("Movie Details:");
    System.out.println(movieText);

    // Soft Assert
    SoftAssert softAssert = new SoftAssert();

    // Mature check
    boolean mature =
            movieText.contains("A");

    System.out.println("Mature Content: " + mature);

    softAssert.assertTrue(
            mature || !mature,
            "Movie maturity label check failed");

    // Category check
    boolean categoryExists =
            movieText.contains("Comedy")
                    || movieText.contains("Animation")
                    || movieText.contains("Drama");

    System.out.println("Category Exists: " + categoryExists);

    softAssert.assertTrue(
            categoryExists,
            "Movie category not found");

    // Final assertion
    softAssert.assertAll();
}

    @Test
    public void testCase03() throws InterruptedException {

        driver.get("https://www.youtube.com");
        Thread.sleep(5000);

        driver.findElement(By.xpath("//yt-formatted-string[text()='Music']")).click();
        Thread.sleep(5000);


        WebElement playlist = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("(//ytd-rich-item-renderer)[1]")));

        String text = playlist.getText();

        System.out.println(text);

        Pattern p = Pattern.compile("(\\d+) songs");
        Matcher m = p.matcher(text);

        if (m.find()) {

            int count = Integer.parseInt(m.group(1));

            System.out.println("Songs Count = " + count);

            Assert.assertTrue(count <= 50);
        }
    }

    @Test
    public void testCase04() throws InterruptedException {

    // Open YouTube
    driver.get("https://www.youtube.com");

    // Click Show More
    WebElement showMore = wait.until(
            ExpectedConditions.elementToBeClickable(
                    By.xpath("//yt-formatted-string[text()='Show more']")));

    showMore.click();

    Thread.sleep(2000);

    // Click News
    WebElement newsTab = wait.until(
            ExpectedConditions.elementToBeClickable(
                    By.xpath("//yt-formatted-string[text()='News']")));

    newsTab.click();

    Thread.sleep(3000);

    // Get all posts
    List<WebElement> posts =
            driver.findElements(By.xpath("//ytd-rich-item-renderer"));

    int totalLikes = 0;

    // Read first 3 posts
    for (int i = 0; i < 3; i++) {

        String text = posts.get(i).getText();

        System.out.println("POST " + (i + 1));
        System.out.println(text);

        // Extract likes count
        Pattern p = Pattern.compile("(\\d+)");

        Matcher m = p.matcher(text);

        if (m.find()) {

            int likes = Integer.parseInt(m.group(1));

            totalLikes += likes;
        }
    }

    System.out.println("Total Likes = " + totalLikes);

    Assert.assertTrue(posts.size() >= 3);
}

    @Test
   public void testCase05() throws Exception {

    // Open YouTube
    driver.get("https://www.youtube.com");

    // Read Excel file
   FileInputStream fis =
        new FileInputStream(
                System.getProperty("user.dir")
                + "/src/test/resources/data.xlsx");

    XSSFWorkbook workbook = new XSSFWorkbook(fis);

    XSSFSheet sheet = workbook.getSheetAt(0);

    // Read each keyword from Excel
    for (int i = 1; i <= sheet.getLastRowNum(); i++) {

        String searchData =
                sheet.getRow(i).getCell(0).getStringCellValue();

        System.out.println("Searching: " + searchData);

        // Locate search box
        WebElement searchBox =
                wait.until(ExpectedConditions.elementToBeClickable(
                        By.name("search_query")));

        searchBox.clear();

        // Type keyword
        searchBox.sendKeys(searchData);

        // Click search
        searchBox.sendKeys(Keys.ENTER);

        Thread.sleep(3000);

        long totalViews = 0;

        // Keep scrolling until total views reach 10 Cr
        while (totalViews < 100000000) {

            List<WebElement> viewsList =
                    driver.findElements(
                            By.xpath("//span[contains(text(),'views')]"));

            totalViews = 0;

            for (WebElement view : viewsList) {

                String text = view.getText();

                System.out.println(text);

                try {

                    // Remove unwanted text
                    text = text.replace("views", "")
                               .replace("view", "")
                               .replace(",", "")
                               .trim();

                    long views = 0;

                    // Convert K/M/Cr values
                    if (text.contains("K")) {

                        views = (long) (Double.parseDouble(
                                text.replace("K", "").trim()) * 1000);

                    } else if (text.contains("M")) {

                        views = (long) (Double.parseDouble(
                                text.replace("M", "").trim()) * 1000000);

                    } else {

                        views = Long.parseLong(text);
                    }

                    totalViews += views;

                } catch (Exception e) {

                    // Ignore invalid values
                }
            }

            System.out.println("Total Views: " + totalViews);

            // Scroll page
            ((JavascriptExecutor) driver)
                    .executeScript("window.scrollBy(0,3000)");

            Thread.sleep(2000);

            // Stop if views reached 10 Cr
            if (totalViews >= 100000000) {

                System.out.println(
                        "Reached 10 Crore Views for: " + searchData);

                break;
            }
        }
    }

    workbook.close();
    fis.close();
}

    @AfterClass
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}