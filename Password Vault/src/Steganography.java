import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Steganography {

    // Hide 'data' inside 'image' and save as PNG.
    public static void hide(byte[] data, BufferedImage image, File output) throws Exception {
        long capacity = (long) image.getWidth() * image.getHeight() * 3;
        int totalBits = 32 + data.length * 8;
        if (totalBits > capacity)
            throw new IllegalArgumentException("Image too small for the data");

        int[] bits = new int[totalBits];
        for (int i = 0; i < 32; i++)
            bits[i] = (data.length >> (31 - i)) & 1;
        for (int i = 0; i < data.length; i++)
            for (int j = 0; j < 8; j++)
                bits[32 + i * 8 + j] = (data[i] >> (7 - j)) & 1;

        int bitIndex = 0;
        for (int y = 0; y < image.getHeight() && bitIndex < totalBits; y++) {
            for (int x = 0; x < image.getWidth() && bitIndex < totalBits; x++) {
                int rgb = image.getRGB(x, y);
                int a = (rgb >> 24) & 0xFF;
                int[] ch = { (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF };
                for (int i = 0; i < 3 && bitIndex < totalBits; i++) {
                    ch[i] = (ch[i] & 0xFE) | bits[bitIndex];
                    bitIndex++;
                }
                image.setRGB(x, y, (a << 24) | (ch[0] << 16) | (ch[1] << 8) | ch[2]);
            }
        }
        ImageIO.write(image, "png", output);
    }

    public static byte[] extract(BufferedImage image) {
        int length = bitsToInt(readBits(image, 0, 32));
        long capacity = ((long) image.getWidth() * image.getHeight() * 3 - 32) / 8;
        if (length < 0 || length > capacity)
            throw new IllegalArgumentException("No hidden data in this image");
        int[] dataBits = readBits(image, 32, length * 8);
        byte[] data = new byte[length];
        for (int i = 0; i < length; i++) {
            int b = 0;
            for (int j = 0; j < 8; j++) b = (b << 1) | dataBits[i * 8 + j];
            data[i] = (byte) b;
        }
        return data;
    }

    private static int[] readBits(BufferedImage image, int start, int count) {
        int[] bits = new int[count];
        int w = image.getWidth();
        for (int k = 0; k < count; k++) {
            int idx = start + k, pixel = idx / 3, ch = idx % 3;
            int rgb = image.getRGB(pixel % w, pixel / w);
            int value = (ch == 0) ? (rgb >> 16) & 0xFF : (ch == 1) ? (rgb >> 8) & 0xFF : rgb & 0xFF;
            bits[k] = value & 1;
        }
        return bits;
    }

    private static int bitsToInt(int[] bits) {
        int v = 0;
        for (int b : bits) v = (v << 1) | b;
        return v;
    }
}