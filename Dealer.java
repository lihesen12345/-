public  class Dealer extends Player {
    public Dealer() {
        super("庄家",points -> points < 17);
    }
    @Override
    public boolean wantHit(int currentpoints){
        return currentpoints >= 17;
    }
}
