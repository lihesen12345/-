




import java.util.ArrayList;
import java.util.Collections;


public class DECK implements  Card_source{
private ArrayList<Card> cards=new ArrayList<>();
public DECK() {
    String[] cardname = {"H", "S", "C", "D"};
    String[] suitname = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
    for (String c : cardname) {
        for (String s: suitname) {
            cards.add(new Card(c,s));

        }


    }
}
    @Override
    public void shuffle() {
        Collections.shuffle(cards);
    }
    @Override
    public Card deal(){
    if(cards.size()==0){
        throw new IllegalStateException("牌堆已空");
    }
    return cards.remove(cards.size() -1);
    }
    @Override
    public int remaining(){
        return cards.size();
    }

}
