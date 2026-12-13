package com.shipovskijkorp.ic2modernadapter.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** A translucent blue mote rising above an active chargepad. */
public final class ChargepadParticle extends TextureSheetParticle {
    private ChargepadParticle(ClientLevel level,double x,double y,double z,SpriteSet sprites){
        super(level,x,y,z);
        lifetime=60;gravity=0;hasPhysics=false;xd=0;yd=.02;zd=0;
        setColor(.2f,.2f,1f);setAlpha(.6f);quadSize*=random.nextFloat()*.6f+.5f;
        pickSprite(sprites);
    }
    @Override public void tick(){xo=x;yo=y;zo=z;if(age++>=lifetime){remove();return;}move(0,.02,0);}
    @Override public ParticleRenderType getRenderType(){return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;}
    public static final class Provider implements ParticleProvider<SimpleParticleType>{
        private final SpriteSet sprites;
        public Provider(SpriteSet sprites){this.sprites=sprites;}
        @Override public Particle createParticle(SimpleParticleType type,ClientLevel level,double x,double y,double z,double vx,double vy,double vz){return new ChargepadParticle(level,x,y,z,sprites);}
    }
}
