package net.vg.spelunkery.client.model;

/** The animation inputs the 26.x render state carries, rebuilt from the legacy setupAnim arguments. */
public final class LegacyAnimState {
    public final float walkAnimationPos;
    public final float walkAnimationSpeed;
    public final float ageInTicks;
    public final float yRot;
    public final float xRot;

    public LegacyAnimState(float walkAnimationPos, float walkAnimationSpeed, float ageInTicks, float yRot, float xRot) {
        this.walkAnimationPos = walkAnimationPos;
        this.walkAnimationSpeed = walkAnimationSpeed;
        this.ageInTicks = ageInTicks;
        this.yRot = yRot;
        this.xRot = xRot;
    }
}
