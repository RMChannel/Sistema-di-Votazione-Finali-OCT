package com.oct.votazionev3.Model.Battle;

public class BattleMode {
    private static boolean mode=false;

    public static boolean isFinal() {
        return mode;
    }

    public static void changeMode() {
        mode=!mode;
    }
}
