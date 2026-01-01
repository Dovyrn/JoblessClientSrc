package dev.dov.jobless.client.util.impl.useful;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Pair<F,S>{
    F first;
    S second;
    
    public Pair(F first, S second){
        this.first  = first;
        this.second = second;
    }
}
