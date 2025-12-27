package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

public class Main {

    static WebDriver driver;
    static WebDriverWait wait;

    public static void main(String[] args) {

        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            aksesWebsite();

            // ===== MODUL AUTENTIKASI =====
            negativeLoginTest();
            positiveLoginTest();

            // ===== MODUL PRODUK (KATALOG PRODUK) =====
            pilihProduk();

            // ===== MODUL KERANJANG BELANJA =====
            addToCart();
            lihatCart();

            // ===== MODUL PEMBELIAN (CHECKOUT) =====
            checkout();
            konfirmasi();
            cekCartKosong();

            // ===== PENGUJIAN NEGATIF (BUG) =====
            bugCheckoutTanpaLogin();

        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        } finally {
            delay(3);
            driver.quit();
            System.out.println("[INFO] Automation selesai");
        }
    }

    // ================= HELPER =================
    static void delay(int detik) {
        try {
            Thread.sleep(detik * 1000L);
        } catch (InterruptedException ignored) {}
    }

    // AKSES WEBSITE
    static void aksesWebsite() {
        driver.get("https://www.demoblaze.com/");
        wait.until(ExpectedConditions.elementToBeClickable(By.id("login2")));
        delay(2);
        System.out.println("[INFO] Website terbuka");
    }

    // MODUL AUTENTIKASI
    static void negativeLoginTest() {
        driver.findElement(By.id("login2")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginusername")));

        driver.findElement(By.id("loginusername")).sendKeys("user_salah");
        delay(1);
        driver.findElement(By.id("loginpassword")).sendKeys("password_salah");
        delay(1);

        driver.findElement(By.xpath("//button[text()='Log in']")).click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        System.out.println("[NEGATIVE LOGIN] " + alert.getText());
        delay(2);
        alert.accept();

        driver.findElement(By.xpath("//div[@id='logInModal']//button[text()='Close']")).click();
        delay(1);
    }

    static void positiveLoginTest() {
        driver.findElement(By.id("login2")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginusername")));

        driver.findElement(By.id("loginusername")).clear();
        driver.findElement(By.id("loginpassword")).clear();

        driver.findElement(By.id("loginusername")).sendKeys("divaramdani");
        delay(1);
        driver.findElement(By.id("loginpassword")).sendKeys("112233");

        driver.findElement(By.xpath("//button[text()='Log in']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logout2")));
        delay(2);
        System.out.println("[INFO] Login berhasil");
    }

    // MODUL PRODUK (KATALOG PRODUK)
    static void pilihProduk() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.linkText("Samsung galaxy s6"))).click();
        delay(2);
        System.out.println("[INFO] Produk dipilih");
    }

    // MODUL KERANJANG BELANJA
    static void addToCart() {
        driver.findElement(By.linkText("Add to cart")).click();
        wait.until(ExpectedConditions.alertIsPresent()).accept();
        delay(2);
        System.out.println("[INFO] Produk ditambahkan ke keranjang");
    }

    static void lihatCart() {
        driver.findElement(By.id("cartur")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("totalp")));
        delay(2);
        System.out.println("[INFO] Masuk halaman keranjang");
    }

    // MODUL PEMBELIAN (CHECKOUT)
    static void checkout() {
        driver.findElement(By.xpath("//button[text()='Place Order']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name")));

        driver.findElement(By.id("name")).sendKeys("Diva Ramdani");
        driver.findElement(By.id("country")).sendKeys("Indonesia");
        driver.findElement(By.id("city")).sendKeys("Cilacap");
        driver.findElement(By.id("card")).sendKeys("123456789");
        driver.findElement(By.id("month")).sendKeys("12");
        driver.findElement(By.id("year")).sendKeys("2026");

        driver.findElement(By.xpath("//button[text()='Purchase']")).click();
        delay(10);
        System.out.println("[INFO] Proses checkout dilakukan");
    }

    static void konfirmasi() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[text()='OK']"))).click();
        delay(10);
        System.out.println("[INFO] Pembelian dikonfirmasi");
    }

    static void cekCartKosong() {
        driver.get("https://www.demoblaze.com/cart.html");
        delay(10);

        String total = driver.findElement(By.id("totalp")).getText();
        if (total.isEmpty() || total.equals("0")) {
            System.out.println("[PASS] Keranjang kosong setelah checkout");
        } else {
            System.out.println("[BUG] Keranjang tidak kosong setelah checkout ❌");
        }
    }

    // PENGUJIAN NEGATIF (BUG)
    static void bugCheckoutTanpaLogin() {
        System.out.println("\n=== BUG-001: Checkout tanpa login ===");

        try {
            driver.findElement(By.id("logout2")).click();
            wait.until(ExpectedConditions.elementToBeClickable(By.id("login2")));
            delay(2);
        } catch (Exception ignored) {}

        driver.get("https://www.demoblaze.com/");
        delay(2);

        driver.findElement(By.linkText("Samsung galaxy s6")).click();
        delay(2);

        driver.findElement(By.linkText("Add to cart")).click();
        wait.until(ExpectedConditions.alertIsPresent()).accept();
        delay(2);

        driver.findElement(By.id("cartur")).click();
        delay(2);

        driver.findElement(By.xpath("//button[text()='Place Order']")).click();
        delay(2);

        if (driver.findElement(By.id("orderModal")).isDisplayed()) {
            System.out.println("[BUG-001 TERDETEKSI] Checkout bisa diakses tanpa login ❌");
        } else {
            System.out.println("[PASS] Checkout diblokir tanpa login");
        }
    }
}
