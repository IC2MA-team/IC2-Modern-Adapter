package com.shipovskijkorp.ic2modernadapter.boat;

public enum BoatKind {
    RUBBER("rubber_boat", "rubber", "broken_rubber_boat", .35, 1),
    CARBON("carbon_boat", "carbon", "carbon_boat", .35, 1),
    ELECTRIC("electric_boat", "electric", "electric_boat", .7, .25);

    public final String id, texture, fallDrop;
    public final double speedLimit, unpoweredAcceleration;
    BoatKind(String id, String texture, String fallDrop, double speedLimit, double unpoweredAcceleration) {
        this.id=id; this.texture=texture; this.fallDrop=fallDrop;
        this.speedLimit=speedLimit; this.unpoweredAcceleration=unpoweredAcceleration;
    }
    public double acceleration(boolean powered) { return this==ELECTRIC && powered ? 1.5 : unpoweredAcceleration; }
    public boolean lavaSafe() { return this==ELECTRIC; }
    public static BoatKind find(String id) { for (var k:values()) if (k.id.equals(id)) return k; return null; }
}
