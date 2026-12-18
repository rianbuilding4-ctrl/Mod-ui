package id.sinecam.mixin;

import id.sinecam.Config;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private float xRot;
    @Shadow private float yRot;
    @Shadow private Quaternionf rotation;
    @Shadow private Vec3 position;

    @Shadow protected abstract void setRotation(float yRot, float xRot);
    @Shadow protected abstract void setPosition(double x, double y, double z);

    private float sc$shake, sc$minVy, sc$drop;
    private int sc$hurt;
    private long sc$last;
    private float sc$dip, sc$dipVel, sc$fall;
    private boolean sc$ground = true;
    private float sc$yaw, sc$pitch, sc$roll, sc$walk, sc$phase, sc$prevYaw, sc$look;
    private double sc$time;
    private Object sc$view;

    private static final float RAD = 0.017453292f;

    // Di versi 1.21.11 target-nya Camera.setup(...) (yarn: update). Kalau 26.4 mengganti
    // namanya, tambahkan nama baru di sini.
    @Inject(method = "setup", at = @At("TAIL"))
    private void sc$apply(CallbackInfo ci) {
        Config c = Config.I;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (!c.aktif || p == null) return;

        long now = System.nanoTime();
        float dt = (now - sc$last) / 1.0E9f;
        sc$last = now;

        CameraType view = mc.options.getCameraType();
        if (view != sc$view) {
            sc$view = view;
            dt = 1.0f;
        }
        if (dt > 0.25f) {
            sc$roll = 0f;
            sc$look = 0f;
            sc$yaw = yRot;
            sc$pitch = xRot;
            sc$prevYaw = yRot;
            dt = 0f;
        }
        sc$time += dt;

        float k = 1.0f - (float) Math.exp(-Math.max(1.0f, c.kehalusan) * dt);
        float dyaw = Mth.wrapDegrees(yRot - sc$yaw);
        sc$yaw += dyaw * k;
        sc$pitch += (xRot - sc$pitch) * k;

        if (!view.isFirstPerson()) {
            float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            Vec3 eye = p.getEyePosition(pt);
            double dist = position.distanceTo(eye);
            sc$prevYaw = yRot;
            setRotation(sc$yaw, sc$pitch);
            float yr = sc$yaw * RAD;
            float xr = sc$pitch * RAD;
            setPosition(
                    eye.x + (float) Math.sin(yr) * (float) Math.cos(xr) * dist,
                    eye.y + (float) Math.sin(xr) * dist,
                    eye.z - (float) Math.cos(yr) * (float) Math.cos(xr) * dist);
            return;
        }

        float yawVel = dt > 0f ? Mth.wrapDegrees(yRot - sc$prevYaw) / dt : 0f;
        sc$prevYaw = yRot;

        Vec3 vel = p.getDeltaMovement();
        float pyaw = p.getYRot() * RAD;
        float side = (float) (vel.x * (float) Math.cos(pyaw) + vel.z * (float) Math.sin(pyaw));
        float speed = p.onGround() ? (float) Math.min(1.0, vel.horizontalDistance() / 0.28) : 0f;
        float rate = 1.0f - (float) Math.exp(-5.0f * dt);

        sc$walk += (speed - sc$walk) * rate;
        sc$phase += dt * (p.isSprinting() ? 8.5f : 6.8f) * Math.min(1.0f, sc$walk * 3.0f);

        boolean g = p.onGround();
        if (g && !sc$ground) {
            sc$dipVel -= Math.min(1.8f, sc$fall * 2.5f);
        }
        sc$fall = g ? 0f : (float) Math.max(0.0, -vel.y);
        sc$ground = g;

        float h = Math.min(dt, 0.03f);
        sc$dipVel += (-120.0f * sc$dip - 18.0f * sc$dipVel) * h;
        sc$dip += sc$dipVel * h;

        float rollTarget = Mth.clamp(yawVel * 0.15f - side * 10.0f, -15.0f, 15.0f) * c.miring;
        sc$roll += (rollTarget - sc$roll) * rate;
        sc$look += (Mth.clamp(yawVel * 0.12f, -12.0f, 12.0f) * c.menoleh - sc$look) * rate;

        double t = sc$time;
        float sy = (float) (Math.sin(t * 0.9) * 0.55 + Math.sin(t * 2.3 + 1.7) * 0.2) * c.goyangTangan;
        float sp = (float) (Math.sin(t * 1.2 + 0.6) * 0.45 + Math.sin(t * 2.9) * 0.15) * c.goyangTangan;
        float sr = (float) (Math.sin(t * 0.7 + 2.1) * 0.6) * c.goyangTangan;

        float by = (float) Math.sin(sc$phase * 0.5f) * 0.35f * sc$walk * c.goyangJalan;
        float bp = (float) Math.sin(sc$phase * 2.0f) * 0.25f * sc$walk * c.goyangJalan;

        if (p.hurtTime > sc$hurt) sc$shake = 1.0f;
        sc$hurt = p.hurtTime;

        if (!p.onGround()) {
            sc$minVy = Math.min(sc$minVy, (float) vel.y);
        } else {
            if (sc$minVy < -0.3f) {
                sc$shake = Math.max(sc$shake, Math.min(1.0f, -sc$minVy));
            }
            sc$minVy = 0f;
        }
        sc$shake = Math.max(0f, sc$shake - dt * 2.0f);

        float amp = (sc$shake * sc$shake * 3.0f + (p.isSprinting() ? 0.25f * sc$walk : 0f)) * c.getaran;
        sy += (float) Math.sin(t * 37.0) * amp;
        sp += (float) Math.sin(t * 43.0 + 1.0) * amp;
        sr += (float) Math.sin(t * 31.0 + 2.0) * amp;

        float dropTarget = (!p.onGround() && !p.getAbilities().flying && !p.isFallFlying())
                ? Mth.clamp((float) (-vel.y - 0.4) / 1.2f, 0f, 1f) : 0f;
        sc$drop += (dropTarget - sc$drop) * rate;
        sp += sc$drop * (6.0f + (float) Math.sin(t * 29.0) * 1.2f * c.getaran);
        sr += sc$drop * (float) Math.sin(t * 23.0) * 2.0f * c.getaran;

        setRotation(sc$yaw + sc$look + sy + by,
                Mth.clamp(sc$pitch + sp + bp, -90.0f, 90.0f));

        if (mc.options.getCameraType().isFirstPerson()) {
            float bobY = ((float) Math.cos(sc$phase * 2.0f) * 0.07f * sc$walk + sc$dip) * c.naikTurun;
            float bobX = (float) Math.sin(sc$phase) * 0.04f * sc$walk * c.naikTurun;
            float yawRad = sc$yaw * RAD;
            setPosition(
                    position.x - (float) Math.cos(yawRad) * bobX,
                    position.y + bobY,
                    position.z - (float) Math.sin(yawRad) * bobX);
        }

        float bobRoll = (float) Math.sin(sc$phase) * 0.5f * sc$walk * c.naikTurun;
        rotation.rotateZ(-(sc$roll + bobRoll + sr) * RAD);
    }
}
