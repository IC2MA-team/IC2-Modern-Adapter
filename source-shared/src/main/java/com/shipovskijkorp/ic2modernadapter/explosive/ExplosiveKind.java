package com.shipovskijkorp.ic2modernadapter.explosive;

public enum ExplosiveKind {
    ITNT("itnt",60,.9F), NUKE("nuke",300,.05F);
    public final String id;
    public final int fuse;
    public final float dropRate;
    ExplosiveKind(String id,int fuse,float dropRate) { this.id=id;this.fuse=fuse;this.dropRate=dropRate; }
    /** Only industrial TNT primes when a player removes the placed block. */
    public boolean primesOnRemoval() { return this == ITNT; }
    public static ExplosiveKind find(String id) { for(var kind:values()) if(kind.id.equals(id)) return kind; return null; }
}
