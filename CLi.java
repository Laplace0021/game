public class CLi {
    public static void main(String[] args) throws InterruptedException {
        String[] frames = {"|", "/", "-", "\\"};
        for (int i = 0; i < 100; i++) {
            System.out.print("\rLoading... " + frames[i % frames.length]);
            Thread.sleep(100); // 10 frames per second
        }
        System.out.println("\rDone!          ");
    }
}
