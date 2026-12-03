

public class Card {
    public boolean isAce;
    private  String cardName;//牌名
 private  String suitName;//点数
 public Card(String cardName, String suitName) {
     this.cardName = cardName;
     this.suitName = suitName;
     this.isAce = "A".equals(suitName);
 }
 public String getCardName() {
     return cardName;
 }
 public String getSuitName() {
     return suitName;
 }
 public boolean isValid() {
     return"A".equals(suitName);
 }
 public int getValue() {
        return switch (suitName) {
         case "A" -> 11;
         case "Q", "J", "K" -> 10;
         default -> Integer.parseInt(suitName);
     };
 }
 @Override
    public String toString() {
     return cardName + suitName;
 }
}
