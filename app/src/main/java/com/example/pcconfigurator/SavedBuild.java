package com.example.pcconfigurator;

public class SavedBuild {
    public final long id;
    public final String name;
    public final Component cpu, gpu;
    public final int psu;

    public SavedBuild(long id, String name, Component cpu, Component gpu, int psu) {
        this.id = id;
        this.name = name;
        this.cpu = cpu;
        this.gpu = gpu;
        this.psu = psu;
    }
}
