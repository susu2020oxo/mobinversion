package com.mobinversion.inversion;

import com.mobinversion.ai.*;
import com.mobinversion.mixin.MobEntityAccessor;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.DefaultAttributeRegistry;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.*;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.Potions;
import net.minecraft.registry.entry.RegistryEntry;

public class MobInversionHandler {

    private static final String INIT_TAG = "mobinversion:initialized";
    private static final float MAX_GOLEM_WIDTH = 1.4f;
    private static final float MAX_GOLEM_HEIGHT = 2.7f;

    public interface InversionFlagAccess {
        boolean mobinversion$areGoalsApplied();
        void mobinversion$setGoalsApplied(boolean applied);
    }

    public static void applyInversion(MobEntity mob) {
        if (mob.getWorld().isClient) return;

        boolean firstInit = !mob.getCommandTags().contains(INIT_TAG);
        boolean applyGoals = true;
        if (mob instanceof InversionFlagAccess flagAccess) {
            if (flagAccess.mobinversion$areGoalsApplied()) {
                applyGoals = false;
            } else {
                flagAccess.mobinversion$setGoalsApplied(true);
            }
        }

        if (mob instanceof EnderDragonEntity) {
            applyAttributes(mob, 4.0, 0.0, 0.0, 0.05, 1.0, firstInit);
            return;
        }
        if (mob instanceof WardenEntity) {
            applyAttributes(mob, 4.0, 0.0, 0.0, 0.24, 1.2, firstInit);
            return;
        }
        if (mob instanceof WitherEntity) {
            applyAttributes(mob, 4.0, 0.0, 0.0, 0.20, 1.1, firstInit);
            return;
        }
        if (mob instanceof ElderGuardianEntity) {
            applyAttributes(mob, 4.0, 0.0, 0.0, 0.35, 1.2, firstInit);
            if (applyGoals) makePassiveFlee(mob);
            return;
        }

        if (mob instanceof ChickenEntity chicken) {
            float scale = cappedScale(chicken.getType(), 3.5f);
            applyAttributes(chicken, 200.0, 10.0, 0.6, scale, 1.2, firstInit);
            setAttr(chicken, EntityAttributes.FLYING_SPEED, 0.65);
            if (applyGoals) {
                MobEntityAccessor acc = (MobEntityAccessor) chicken;
                acc.setMoveControl(new FlightMoveControl(chicken, 20, true));
                acc.setNavigation(new BirdNavigation(chicken, chicken.getWorld()));

                GoalSelector goals = acc.getGoalSelector();
                GoalSelector targets = acc.getTargetSelector();
                goals.clear(g -> true);
                targets.clear(g -> true);

                goals.add(0, new SwimGoal(chicken));
                goals.add(1, new DragonBreathAttackGoal(chicken, 1.2, 60, 24.0f));
                goals.add(2, new FlyGoal(chicken, 1.0));
                goals.add(3, new LookAtEntityGoal(chicken, PlayerEntity.class, 12.0f));
                goals.add(4, new LookAroundGoal(chicken));

                targets.add(1, new RevengeGoal(chicken));
            }
            return;
        }

        if (mob instanceof SheepEntity sheep) {
            float scale = cappedScale(sheep.getType(), 1.6f);
            applyAttributes(sheep, 500.0, 30.0, 1.0, scale, 1.25, firstInit);
            if (applyGoals) {
                makeNeutralWarrior(sheep, true, false, false);
            }
            return;
        }

        if (mob instanceof PigEntity pig) {
            float scale = cappedScale(pig.getType(), 1.55f);
            applyAttributes(pig, 100.0, 15.0, 1.0, scale, 1.35, firstInit);
            if (applyGoals) {
                makeHostileWarrior(pig, false, false);
            }
            return;
        }

        if (mob instanceof CowEntity cow) {
            float scale = cappedScale(cow.getType(), 1.55f);
            applyAttributes(cow, 250.0, 20.0, 1.0, scale, 1.2, firstInit);
            if (applyGoals) {
                makeNeutralWarrior(cow, false, true, false);
            }
            return;
        }

        if (mob instanceof RabbitEntity rabbit) {
            float scale = cappedScale(rabbit.getType(), 3.0f);
            applyAttributes(rabbit, 80.0, 8.0, 0.5, scale, 1.25, firstInit);
            if (applyGoals) {
                MobEntityAccessor acc = (MobEntityAccessor) rabbit;
                GoalSelector goals = acc.getGoalSelector();
                GoalSelector targets = acc.getTargetSelector();
                goals.clear(g -> true);
                targets.clear(g -> true);

                goals.add(0, new SwimGoal(rabbit));
                goals.add(1, new PotionThrowGoal(rabbit, 45, 16.0f, Potions.STRONG_POISON, Potions.STRONG_HARMING, Potions.SLOWNESS));
                goals.add(2, new MeleeAttackGoal(rabbit, 1.25, true));
                goals.add(3, new WanderAroundFarGoal(rabbit, 1.0));
                goals.add(4, new LookAroundGoal(rabbit));

                targets.add(1, new RevengeGoal(rabbit));
            }
            return;
        }

        if (mob instanceof BatEntity bat) {
            float scale = cappedScale(bat.getType(), 2.4f);
            applyAttributes(bat, 150.0, 12.0, 0.8, scale, 1.3, firstInit);
            if (applyGoals) {
                MobEntityAccessor acc = (MobEntityAccessor) bat;
                acc.getGoalSelector().clear(g -> true);
                acc.getTargetSelector().clear(g -> true);
                acc.getGoalSelector().add(1, new BatAttackGoal(bat));
                acc.getTargetSelector().add(1, new ActiveTargetGoal<>(bat, PlayerEntity.class, true));
            }
            return;
        }

        if (mob instanceof IronGolemEntity golem) {
            applyAttributes(golem, 6.0, 0.0, 0.0, 0.26, 1.15, firstInit);
            if (applyGoals) makePassiveFlee(golem);
            return;
        }
        if (mob instanceof SnowGolemEntity snowGolem) {
            float scale = cappedScale(snowGolem.getType(), 1.4f);
            applyAttributes(snowGolem, 160.0, 16.0, 0.9, scale, 1.2, firstInit);
            if (applyGoals) makeNeutralWarrior(snowGolem, false, false, true);
            return;
        }

        double vanillaMaxHp = getVanillaMaxHealth(mob.getType());

        if (mob instanceof SilverfishEntity || mob instanceof EndermiteEntity) {
            float scale = cappedScale(mob.getType(), 3.2f);
            applyAttributes(mob, 120.0, 18.0, 0.85, scale, 1.35, firstInit);
            if (applyGoals) makeHostileWarrior(mob, true, false);
            return;
        }

        if (mob instanceof HostileEntity || mob instanceof SlimeEntity || mob instanceof GhastEntity || mob instanceof PhantomEntity) {
            double invertedHp = Math.max(4.0, Math.min(10.0, 160.0 / Math.max(8.0, vanillaMaxHp)));
            float smallScale = (float) Math.max(0.28, Math.min(0.65, 10.0 / Math.max(12.0, vanillaMaxHp)));
            applyAttributes(mob, invertedHp, 0.0, 0.0, smallScale, 1.25, firstInit);
            if (applyGoals) makePassiveFlee(mob);
        } else {
            double invertedHp = Math.min(350.0, Math.max(60.0, 1800.0 / Math.max(4.0, vanillaMaxHp)));
            double damage = Math.min(25.0, Math.max(8.0, 220.0 / Math.max(4.0, vanillaMaxHp)));
            double kbRes = vanillaMaxHp <= 12.0 ? 0.85 : 0.5;
            float desiredScale = vanillaMaxHp <= 10.0 ? 2.0f : 1.35f;
            float scale = cappedScale(mob.getType(), desiredScale);

            applyAttributes(mob, invertedHp, damage, kbRes, scale, 1.15, firstInit);
            if (applyGoals && mob instanceof PathAwareEntity pathMob) {
                boolean canThrowPotions = (mob instanceof SquidEntity || mob instanceof VillagerEntity || mob instanceof FoxEntity);
                makeNeutralWarrior(pathMob, false, false, canThrowPotions);
            }
        }
    }

    private static void makeNeutralWarrior(PathAwareEntity mob, boolean sonicBoom, boolean breakBlocks, boolean throwPotions) {
        MobEntityAccessor acc = (MobEntityAccessor) mob;
        GoalSelector goals = acc.getGoalSelector();
        GoalSelector targets = acc.getTargetSelector();
        goals.clear(g -> true);
        targets.clear(g -> true);

        int prio = 0;
        goals.add(prio++, new SwimGoal(mob));
        if (sonicBoom) goals.add(prio++, new SonicBoomGoal(mob, 80, 18.0f, 12.0f));
        if (throwPotions) goals.add(prio++, new PotionThrowGoal(mob, 55, 14.0f, Potions.POISON, Potions.WEAKNESS));
        if (breakBlocks) goals.add(prio++, new BreakBlockChargeGoal(mob));
        goals.add(prio++, new MeleeAttackGoal(mob, 1.25, true));
        goals.add(prio++, new WanderAroundFarGoal(mob, 1.0));
        goals.add(prio++, new LookAtEntityGoal(mob, PlayerEntity.class, 10.0f));
        goals.add(prio, new LookAroundGoal(mob));

        targets.add(1, new RevengeGoal(mob));
    }

    private static void makeHostileWarrior(MobEntity mob, boolean breakBlocks, boolean throwPotions) {
        if (!(mob instanceof PathAwareEntity pathMob)) return;
        MobEntityAccessor acc = (MobEntityAccessor) pathMob;
        GoalSelector goals = acc.getGoalSelector();
        GoalSelector targets = acc.getTargetSelector();
        goals.clear(g -> true);
        targets.clear(g -> true);

        int prio = 0;
        goals.add(prio++, new SwimGoal(pathMob));
        if (throwPotions) goals.add(prio++, new PotionThrowGoal(pathMob, 50, 15.0f, Potions.STRONG_HARMING, Potions.POISON));
        if (breakBlocks) goals.add(prio++, new BreakBlockChargeGoal(pathMob));
        goals.add(prio++, new MeleeAttackGoal(pathMob, 1.3, true));
        goals.add(prio++, new WanderAroundFarGoal(pathMob, 1.0));
        goals.add(prio, new LookAroundGoal(pathMob));

        targets.add(1, new RevengeGoal(pathMob));
        targets.add(2, new ActiveTargetGoal<>(pathMob, PlayerEntity.class, true));
    }

    private static void makePassiveFlee(MobEntity mob) {
        MobEntityAccessor acc = (MobEntityAccessor) mob;
        GoalSelector goals = acc.getGoalSelector();
        GoalSelector targets = acc.getTargetSelector();
        goals.clear(g -> true);
        targets.clear(g -> true);

        if (mob instanceof PathAwareEntity pathMob) {
            goals.add(0, new SwimGoal(pathMob));
            goals.add(1, new FleeEntityGoal<>(pathMob, PlayerEntity.class, 14.0f, 1.35, 1.55));
            goals.add(2, new WanderAroundFarGoal(pathMob, 1.0));
            goals.add(3, new LookAroundGoal(pathMob));
        } else {
            goals.add(1, new GenericFleeGoal(mob, 14.0f, 1.35));
        }
    }

    private static void applyAttributes(MobEntity mob, double maxHp, double attackDamage, double knockbackRes, double scale, double speedMultiplier, boolean firstInit) {
        setAttr(mob, EntityAttributes.MAX_HEALTH, maxHp);
        setAttr(mob, EntityAttributes.ATTACK_DAMAGE, attackDamage);
        setAttr(mob, EntityAttributes.KNOCKBACK_RESISTANCE, knockbackRes);
        setAttr(mob, EntityAttributes.SCALE, scale);

        EntityAttributeInstance speedAttr = mob.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
        if (speedAttr != null && firstInit) {
            speedAttr.setBaseValue(speedAttr.getBaseValue() * speedMultiplier);
        }

        EntityAttributeInstance followAttr = mob.getAttributeInstance(EntityAttributes.FOLLOW_RANGE);
        if (followAttr != null && followAttr.getBaseValue() < 24.0) {
            followAttr.setBaseValue(24.0);
        }

        if (firstInit) {
            mob.addCommandTag(INIT_TAG);
            mob.setHealth((float) maxHp);
        } else if (mob.getHealth() > maxHp) {
            mob.setHealth((float) maxHp);
        }
    }

    private static void setAttr(MobEntity mob, RegistryEntry<EntityAttribute> attr, double value) {
        EntityAttributeInstance instance = mob.getAttributeInstance(attr);
        if (instance != null) instance.setBaseValue(value);
    }

    private static float cappedScale(EntityType<?> type, float desiredScale) {
        EntityDimensions dims = type.getDimensions();
        float maxW = MAX_GOLEM_WIDTH / Math.max(0.1f, dims.width());
        float maxH = MAX_GOLEM_HEIGHT / Math.max(0.1f, dims.height());
        return Math.min(desiredScale, Math.min(maxW, maxH));
    }

    @SuppressWarnings("unchecked")
    private static double getVanillaMaxHealth(EntityType<?> type) {
        try {
            DefaultAttributeContainer container = DefaultAttributeRegistry.get((EntityType<? extends LivingEntity>) type);
            return container.getValue(EntityAttributes.MAX_HEALTH);
        } catch (Exception e) {
            return 20.0;
        }
    }
}