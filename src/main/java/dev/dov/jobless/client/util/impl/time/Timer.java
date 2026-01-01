package dev.dov.jobless.client.util.impl.time;

public class Timer {

    private long lastMs;

    public boolean delay(float ms){
        return getElapsedTime() >=ms;
    }

    public void reset(){
        lastMs = System.currentTimeMillis();
    }

    public float getElapsedTime(){
        return System.currentTimeMillis() - this.lastMs;
    }

    public Timer(){
        reset();
    }
}
