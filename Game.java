import java.util.Scanner;

public class Game {
    private Card_source deck;
    private Player player;
    private Dealer dealer;
    private GameOutput output= new ConsoleOutput();
    private Scanner input = new Scanner(System.in);
    private int win =0;
    private int lose=0;
    private int draw=0;
    public static void main(String[] args) {new Game().start();}
    public void start()
    {
        output.line("===== 21 点游戏 =====");
        output.line("规则：点数尽量接近 21 但不爆；庄家 17 点停牌。 ");
        while (true)
        {
            round();
            output.line("");
            output.line("战绩：赢 " + win + "  输 " + lose + "  平 " + draw);
            output.line("再来一局？(y/n)");
            String again = input.nextLine().trim().toLowerCase();
            if(!again.equals("y") ){
                break;
            }
        }
        output.line("游戏结束，谢谢游玩！");

    }
    private void round()
    {
        deck =new DECK();

        dealer = new Dealer();
        player=new HumanPlayer(input);
        deck.shuffle();
        for(int i=0;i<2;i++){
            player.addCard(deck.deal());
            dealer.addCard(deck.deal());

        }
        output.line("");
        output.line("--- 新的一局 ---");
        output.line("你的牌:"+ player.formatHand()+"(" + player.getPoints()+"点）");
        output.line("庄家明牌：" + dealer.formatHand());
        playerTurn();
        if(!player.isBust()){
           dealerTurn();
        }
        result();
    }
    private void playerTurn()
    {
        while(true){
            if(player.getPoints()>=21){
                break;
            }
            output.line("你的牌："+ player.formatHand()+"("+player.getPoints()+"点");
            if(!player.wantHit()){
                break;
            }
            Card c =deck.deal();
            player.addCard(c);
            output.line("你抽到"+ c +"，当前"+ player.formatHand());
            if(player.isBust()){
                output.line("爆牌了！");
                break;
            }
        }
    }
    private void dealerTurn()
    {
        while(dealer.wantHit()){
            dealer.addCard(deck.deal());
        }
        output.line("庄家牌：" + dealer.formatHand()+"("+dealer.getPoints()+"点)");
    }
    private void result()
    {
        if (player.isBust()) {
            lose++;
            output.result("你爆牌了，这局输了");
        } else if (dealer.isBust()) {
            win++;
            output.result("庄家爆牌，这局你赢了");
        } else if (player.getPoints() > dealer.getPoints()) {
            win++;
            output.result("你赢了");
        } else if (player.getPoints() < dealer.getPoints()) {
            lose++;
            output.result("你输了");
        } else {
            draw++;
            output.result("平局");
        }
    }
}
