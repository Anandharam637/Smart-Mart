package com.smartsupermarket.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BarcodeGenerator {

    private static final String[] CODE128_PATTERNS = {
            "212222", "222122", "222221", "121223", "121322", "131222", "122213", "122312", "132212", "221213",
            "221312", "231212", "112232", "122132", "122231", "113222", "123122", "123221", "223211", "221132",
            "221231", "213212", "223112", "312131", "311222", "321122", "321221", "312212", "322112", "322211",
            "212123", "212321", "232121", "111323", "131123", "131321", "112313", "132113", "132311", "211313",
            "231113", "231311", "112133", "112331", "132131", "113123", "113321", "133121", "313121", "211331",
            "231131", "213113", "213311", "213131", "311123", "311321", "331121", "312113", "312311", "332111",
            "314111", "221411", "431111", "111224", "111422", "121124", "121421", "141122", "141221", "112214",
            "112412", "122114", "122411", "142112", "142211", "241211", "221114", "413111", "241112", "134111",
            "111242", "121142", "121241", "114212", "124112", "124211", "411212", "421112", "421211", "212141",
            "214121", "412121", "111143", "111341", "131141", "114113", "114311", "411113", "411311", "113141",
            "114131", "311141", "411131", "211412", "211214", "211232", "2331112"
    };

    public static class ProductInfo {
        public String barcode;
        public String name;
        public String category;
        public String brand;
        public String price;

        public ProductInfo(String barcode, String name, String category, String brand, String price) {
            this.barcode = barcode;
            this.name = name;
            this.category = category;
            this.brand = brand;
            this.price = price;
        }
    }

    public static List<Integer> getBarWidths(String text) {
        String clean = text != null ? text.trim() : "";
        int startB = 104;
        int stop = 106;

        List<Integer> codes = new ArrayList<>();
        codes.add(startB);
        int checksum = startB;

        for (int i = 0; i < clean.length(); i++) {
            int val = clean.charAt(i) - 32;
            if (val < 0 || val > 95) val = 0;
            codes.add(val);
            checksum += val * (i + 1);
        }

        codes.add(checksum % 103);
        codes.add(stop);

        StringBuilder sb = new StringBuilder();
        for (int c : codes) {
            sb.append(CODE128_PATTERNS[c]);
        }

        List<Integer> widths = new ArrayList<>();
        for (int i = 0; i < sb.length(); i++) {
            widths.add(Character.getNumericValue(sb.charAt(i)));
        }
        return widths;
    }

    public static BufferedImage generateBarcodeImage(String barcode, int scale, int height) {
        List<Integer> widths = getBarWidths(barcode);
        int totalUnits = 20; // 10 units quiet zone each side
        for (int w : widths) totalUnits += w;

        int imgWidth = totalUnits * scale;
        int imgHeight = height + 40; // extra space for text

        BufferedImage img = new BufferedImage(imgWidth, imgHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // White background
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, imgWidth, imgHeight);

        // Draw bars
        int x = 10 * scale;
        boolean isBar = true;
        g.setColor(Color.BLACK);

        for (int w : widths) {
            int barWidth = w * scale;
            if (isBar) {
                g.fillRect(x, 10, barWidth, height);
            }
            x += barWidth;
            isBar = !isBar;
        }

        // Draw text below barcode
        g.setColor(new Color(15, 23, 42));
        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(barcode);
        int textX = (imgWidth - textWidth) / 2;
        int textY = height + 30;
        g.drawString(barcode, textX, textY);

        g.dispose();
        return img;
    }

    public static BufferedImage generateShelfTag(ProductInfo p) {
        int width = 480;
        int height = 280;

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Background & Card Border
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        // Rounded Outer Border
        g.setColor(new Color(226, 232, 240));
        g.fillRoundRect(8, 8, width - 16, height - 16, 16, 16);
        g.setColor(Color.WHITE);
        g.fillRoundRect(10, 10, width - 20, height - 20, 14, 14);

        // Header Banner
        g.setColor(new Color(15, 23, 42));
        g.fillRoundRect(10, 10, width - 20, 42, 14, 14);
        g.fillRect(10, 30, width - 20, 22);

        g.setColor(new Color(248, 250, 252));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("🛒 SMART SUPERMARKET", 24, 34);

        g.setColor(new Color(148, 163, 184));
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        String catTag = p.category.toUpperCase();
        FontMetrics fmHead = g.getFontMetrics();
        g.drawString(catTag, width - fmHead.stringWidth(catTag) - 24, 34);

        // Product Name
        g.setColor(new Color(15, 23, 42));
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        String dispName = p.name.length() > 32 ? p.name.substring(0, 30) + "..." : p.name;
        g.drawString(dispName, 24, 80);

        // Brand
        g.setColor(new Color(79, 70, 229));
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("Brand: " + p.brand, 24, 102);

        // Price Badge (Right)
        g.setColor(new Color(240, 253, 244));
        g.fillRoundRect(width - 150, 62, 126, 52, 10, 10);
        g.setColor(new Color(34, 197, 94));
        g.drawRoundRect(width - 150, 62, 126, 52, 10, 10);

        g.setColor(new Color(21, 128, 61));
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        g.drawString("RETAIL PRICE", width - 138, 78);

        g.setColor(new Color(15, 23, 42));
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.drawString(p.price, width - 138, 104);

        // Barcode
        BufferedImage barcodeImg = generateBarcodeImage(p.barcode, 2, 70);
        int bcX = (width - barcodeImg.getWidth()) / 2;
        int bcY = 135;
        g.drawImage(barcodeImg, bcX, bcY, null);

        // Outer Border
        g.setColor(new Color(15, 23, 42));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(8, 8, width - 16, height - 16, 16, 16);

        g.dispose();
        return img;
    }

    public static void main(String[] args) {
        String outputDirPath = "d:/supermarket/barcodes";
        String artifactDirPath = "C:/Users/Anandharam/.gemini/antigravity-ide/brain/9ecaf32e-8cc6-48a1-bd12-05b860885542";

        File outDir = new File(outputDirPath);
        if (!outDir.exists()) outDir.mkdirs();

        File artDir = new File(artifactDirPath);
        if (!artDir.exists()) artDir.mkdirs();

        List<ProductInfo> products = List.of(
                // Newly Added Products
                new ProductInfo("8901030010066", "Organic Almond Milk 1L", "Dairy & Eggs", "AlmondBreeze", "Rs. 330.65"),
                new ProductInfo("8901030010073", "Greek Feta Cheese in Brine 200g", "Dairy & Eggs", "Dodoni", "Rs. 361.25"),
                new ProductInfo("8901030020058", "Gluten-Free Artisan Bagel 4pk", "Bakery & Bread", "Schar", "Rs. 391.00"),
                new ProductInfo("8901030020065", "Brioche Burger Buns 4pk", "Bakery & Bread", "StPierre", "Rs. 272.00"),
                new ProductInfo("8901030030064", "Matcha Green Tea Latte 250ml", "Beverages", "ItoEn", "Rs. 318.75"),
                new ProductInfo("8901030030071", "Sparkling Pomegranate Juice 750ml", "Beverages", "POM", "Rs. 424.15"),
                new ProductInfo("8901030040056", "Black Truffle Kettle Crisps 125g", "Snacks & Confectionery", "Torres", "Rs. 361.25"),
                new ProductInfo("8901030040063", "Salted Caramel Fudge Bites 150g", "Snacks & Confectionery", "Thorntons", "Rs. 322.15"),
                new ProductInfo("8901030050062", "Virgin Cold Pressed Coconut Oil 500ml", "Staples & Groceries", "Biona", "Rs. 594.15"),
                new ProductInfo("8901030050079", "Organic Himalayan Pink Salt 500g", "Staples & Groceries", "SilkRoute", "Rs. 254.15"),
                new ProductInfo("8901030060054", "Moroccan Argan Oil Conditioner 350ml", "Personal Care", "OGX", "Rs. 578.00"),
                new ProductInfo("8901030060061", "Activated Charcoal Deep Face Wash 150ml", "Personal Care", "Garnier", "Rs. 381.65"),
                new ProductInfo("8901030070053", "Eco-Friendly Bamboo Kitchen Towels 2pk", "Household & Cleaning", "CheekyPanda", "Rs. 296.65"),
                new ProductInfo("8901030080045", "Acai Berry Superfood Bowl 300g", "Frozen Foods", "Sambazon", "Rs. 466.65"),
                new ProductInfo("8901030080052", "Wild Caught Alaskan Salmon Fillets 400g", "Frozen Foods", "OceanSea", "Rs. 849.15"),

                // Core Baseline Popular Products
                new ProductInfo("8901030010011", "Farm Fresh Whole Milk 1L", "Dairy & Eggs", "DairyFresh", "Rs. 212.50"),
                new ProductInfo("8901030010059", "Organic Free Range Eggs 12pk", "Dairy & Eggs", "HappyHens", "Rs. 357.00"),
                new ProductInfo("8901030020010", "Artisan Sourdough Loaf 600g", "Bakery & Bread", "BakersPride", "Rs. 272.00"),
                new ProductInfo("8901030030019", "Roasted Arabica Ground Coffee 250g", "Beverages", "Lavazza", "Rs. 594.15"),
                new ProductInfo("8901030030057", "Original Cola Can 330ml 6pk", "Beverages", "CocaCola", "Rs. 357.00"),
                new ProductInfo("8901030040018", "Sea Salt & Vinegar Potato Crisps 150g", "Snacks & Confectionery", "Walkers", "Rs. 211.65"),
                new ProductInfo("8901030040025", "Belgian Dark Chocolate 70% 100g", "Snacks & Confectionery", "Lindt", "Rs. 279.65"),
                new ProductInfo("8901030050017", "Extra Virgin Olive Oil 750ml", "Staples & Groceries", "FilippoBerio", "Rs. 764.15"),
                new ProductInfo("8901030050024", "Royal Basmati Rice 5kg", "Staples & Groceries", "Daawat", "Rs. 977.50"),
                new ProductInfo("8901030060016", "Moisturizing Cream Soap Bar 4x100g", "Personal Care", "Dove", "Rs. 339.15"),
                new ProductInfo("8901030070015", "All-in-One Liquid Laundry Detergent 2L", "Household & Cleaning", "Ariel", "Rs. 764.15"),
                new ProductInfo("8901030080021", "Vanilla Bean Luxury Ice Cream 500ml", "Frozen Foods", "HaagenDazs", "Rs. 466.65")
        );

        for (ProductInfo p : products) {
            try {
                // 1. Standalone Barcode
                BufferedImage bcImg = generateBarcodeImage(p.barcode, 3, 90);
                File bcFile = new File(outDir, "barcode_" + p.barcode + ".png");
                File bcArtFile = new File(artDir, "barcode_" + p.barcode + ".png");
                ImageIO.write(bcImg, "png", bcFile);
                ImageIO.write(bcImg, "png", bcArtFile);

                // 2. Shelf Tag Card
                BufferedImage tagImg = generateShelfTag(p);
                File tagFile = new File(outDir, "tag_" + p.barcode + ".png");
                File tagArtFile = new File(artDir, "tag_" + p.barcode + ".png");
                ImageIO.write(tagImg, "png", tagFile);
                ImageIO.write(tagImg, "png", tagArtFile);

                System.out.println("Generated: " + bcFile.getName() + " & " + tagFile.getName());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        System.out.println("All barcode images generated successfully!");
    }
}
