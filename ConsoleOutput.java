public class ConsoleOutput implements GameOutput {
    @Override
    public void line(String text){
        System.out.println(text);
    }
    @Override
    public void result(String text){
        System.out.println("==> " + text);
    }
}
