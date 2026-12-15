package com.laplace.roguelike.entity;

public class Mimic extends Enemy {
    private boolean isHidden;

    public Mimic(int level, int hp,int atk, int def){
        super("Mimic", level, hp, atk, def);
        this.isHidden=true;
    }

    public boolean isHidden() {
        return isHidden;
    }

    @Override
    public int attack(Entity target) {
        if (isHidden) {
            System.out.println("The chest suddenly moves... IT'S A MIMIC!");
            int damage = target.receiveDamage(getAtk(), true);
            this.isHidden=false;
            return damage;
        }else{
            return super.attack(target);
        }
    }

}
