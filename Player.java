public abstract class Player {
    private final String name;
    private Hand hand=new Hand();
    private PlayerStrategy strategy;


    public Player(String name,PlayerStrategy strategy) {
        this.name = name;

        this.strategy = strategy;

    }
    public void addCard(Card card) {
        hand.add(card);
    }
    public int getPoints() {
        return hand.getPoints();
    }
    public boolean isBust() {
        return hand.isBust();
    }

    public String formatHand() {
        return hand.format();
    }
    public String getName() {
        return name;
    }
    public boolean wantHit() {
        return  strategy.wantHit(getPoints());
    }


    public abstract boolean wantHit(int currentPoints);
}
