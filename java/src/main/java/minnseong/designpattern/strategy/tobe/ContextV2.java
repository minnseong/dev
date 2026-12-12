package minnseong.designpattern.strategy.tobe;

public class ContextV2 {

    public void blueLight(Strategy strategy) {
        strategy.blueLight();
    }

    public void redLight(Strategy strategy) {
        strategy.redLight();
    }
}
