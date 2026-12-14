package com.example.pcconfigurator;

public class Component {
    public final long id;
    public final String type, brand, name;
    public final int watts, minimum;

    public Component(long id, String type, String brand, String name, int watts, int minimum) {
        this.id = id;
        this.type = type;
        this.brand = brand;
        this.name = name;
        this.watts = watts;
        this.minimum = minimum;
    }
}
