import java.util.Scanner;

public class HumanPlayer extends Player {
    private final Scanner sc;
    public HumanPlayer(Scanner sc) {
        super("你", new HumanStrategy());
        this.sc = sc;
    }





        @Override
        public boolean wantHit(int currentPoints) {
            while (true) {
                System.out.println("[h 要牌 / s 停牌] > ");
                String cmd = sc.nextLine().trim().toLowerCase();
                if (cmd.equals("h")) {
                    return true;
                }

                if (cmd.equals("s")) {
                    return false;
                }
                System.out.println("输入无效，请输入 h 或 s");


            }


        }
        private static class HumanStrategy implements PlayerStrategy {
        private final Scanner sc;
        public HumanStrategy() {
            this.sc = new Scanner(System.in);
        }
        @Override
        public boolean wantHit(int currentPoints) {
            while (true) {
                System.out.println("[h 要牌 / s 停牌] > ");
                String cmd = sc.nextLine().trim().toLowerCase();
                if (cmd.equals("h")) {
                    return true;

                }
                if (cmd.equals("s")) {
                    return false;
                }
                System.out.println("输入无效，请输入 h 或 s");
            }
        }
        }

    }