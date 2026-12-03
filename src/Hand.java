import java.util.ArrayList;

public class Hand {
    private ArrayList<Card> cards=new ArrayList<>();
    public void add(Card c) {
        cards.add(c);
    }
    public int getPoints() {
        int sum=0;
        int aces=0;
        for (Card c : cards) {
            sum+=c.getValue();
             if(c.isAce)  {
                 aces++;
             }
        }
        while(sum>21&&aces>0) {
            sum -=10;
            aces--;
        }
        return sum;
    }
    public boolean isBust(){
        return getPoints() > 21;
    }
    public Card getCard(int index) {
        return cards.get(index);
    }
    public String format() {
        StringBuilder s=new StringBuilder();
        for (int i=0;i<cards.size();i++) {
            if(i>0){
                s.append(" ");
            }
            s.append(cards.get(i));

        }
        return s.toString();

    }
    public int size() {
        return cards.size();
    }
}
