package com.comp2042;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public final class Score {

    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final IntegerProperty totalScore = new SimpleIntegerProperty(0);

    public IntegerProperty scoreProperty() {
        return score;
    }

    public IntegerProperty totalScoreProperty() {
        return totalScore;
    }

    public void add(int i){
        score.setValue(score.getValue() + i);
        totalScore.setValue(totalScore.getValue() + i);
    }

    public int getTotalScore() {
        return totalScore.get();
    }

    public void reset() {
        score.setValue(0);
        totalScore.setValue(0);
    }
}