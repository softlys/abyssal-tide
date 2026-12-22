package dev.softlys.abyssal_tide;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.*;

@Mod(AbyssalTide.ID)
@GameTestHolder(AbyssalTide.ID)
@PrefixGameTestTemplate(false)
public final class AbyssalTide {
    public static final String ID = "abyssal_tide";
    private static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS =
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final RegistryObject<net.minecraft.sounds.SoundEvent> SIGNAL =
        SOUNDS.register("signal", () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ID, "signal")));

    private static void signal(Entity source) {
        source.level().playSound(null, source.blockPosition(), SIGNAL.get(),
            net.minecraft.sounds.SoundSource.PLAYERS, .65f, 1f);
    }

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final RegistryObject<Item> TIDE_CALLER = ITEMS.register("tide_caller", () -> new Item(new Item.Properties()));
    static final RegistryObject<Item> ABYSSAL_PEARL = ITEMS.register("abyssal_pearl", () -> new Item(new Item.Properties().stacksTo(1)));

    public AbyssalTide(FMLJavaModLoadingContext context) {
        ITEMS.register(context.getModEventBus());
        SOUNDS.register(context.getModEventBus());
        MinecraftForge.EVENT_BUS.register(this);
    }

    static final String PHASE=ID+"_phase";
    static void sleep(Guardian boss){
        boss.getPersistentData().putInt(PHASE,1);
        boss.getPersistentData().putLong(ID+"_armed",boss.level().getGameTime()+100);
        boss.setNoAi(true);
        boss.setPersistenceRequired();
        boss.setCustomName(Component.literal("Lord of the Abyss"));
        boss.setCustomNameVisible(true);
        boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(120);
        boss.setHealth(120);
    }

    static boolean wake(Guardian boss){
        if(boss.getPersistentData().getInt(PHASE)!=1)return false;
        boss.setNoAi(false);
        signal(boss);
        boss.getPersistentData().putInt(PHASE,2);
        return true;
    }

    @SubscribeEvent
    public void invoke(PlayerInteractEvent.RightClickBlock e){
        if(!e.getItemStack().is(TIDE_CALLER.get()) || e.getFace()==null)return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        BlockPos pos=e.getPos().relative(e.getFace());
        ServerLevel world=p.serverLevel();
        if(!p.mayBuild() || !world.mayInteract(p,pos) || world.getDifficulty()==Difficulty.PEACEFUL)return;
        if(pos.getY()>=30 || !world.getBlockState(pos).is(Blocks.WATER) || !p.isUnderWater()){
            p.displayClientMessage(Component.literal("Dive below Y=30 and aim at a submerged surface."),true);
            return;
        }
        if(!world.getEntitiesOfClass(Guardian.class,p.getBoundingBox().inflate(24),
            b->b.getPersistentData().contains(PHASE)).isEmpty())return;
        Guardian boss=EntityType.GUARDIAN.create(world);
        if(boss==null)return;
        boss.moveTo(pos,0,0);
        if(!world.noCollision(boss))return;
        sleep(boss);
        if(world.addFreshEntity(boss) && !p.isCreative())e.getItemStack().shrink(1);
    }

    @SubscribeEvent
    public void interrupt(LivingHurtEvent e){
        if(e.getEntity() instanceof Guardian boss && e.getSource().getEntity() instanceof Player)wake(boss);
    }

    static boolean brace(boolean sneaking,boolean grounded,boolean inSight){
        return !inSight || (sneaking && grounded);
    }

    @SubscribeEvent
    public void tide(LivingEvent.LivingTickEvent e){
        if(!(e.getEntity() instanceof Guardian boss) || !(boss.level() instanceof ServerLevel w)
            || boss.tickCount%10!=0 || !boss.isAlive() || !boss.getPersistentData().contains(PHASE))return;
        var nearby=w.getEntitiesOfClass(ServerPlayer.class,boss.getBoundingBox().inflate(10),
            p->!p.isCreative() && !p.isSpectator() && p.isUnderWater() && p.distanceToSqr(boss)<=100);
        if(boss.getPersistentData().getInt(PHASE)==1){
            w.sendParticles(ParticleTypes.BUBBLE,boss.getX(),boss.getY()+.8,boss.getZ(),9,.25,.2,.25,.03);
            if(w.getGameTime()<boss.getPersistentData().getLong(ID+"_armed") ||
               nearby.stream().noneMatch(p->p.distanceToSqr(boss)<=25 && boss.hasLineOfSight(p))) return;
            wake(boss);
            for(Player p:nearby){
                if(brace(p.isShiftKeyDown(),p.onGround(),boss.hasLineOfSight(p)))continue;
                var v=p.position().subtract(boss.position()).normalize();
                p.push(v.x*1.3,.25,v.z*1.3);
                p.hurtMarked=true;
            }
            return;
        }
        for(Player p:nearby){
            if(brace(p.isShiftKeyDown(),p.onGround(),boss.hasLineOfSight(p))){
                if(p.isShiftKeyDown() && p.onGround() && boss.tickCount%40==0)
                    p.displayClientMessage(Component.literal("Anchored | Current blocked"),true);
                continue;
            }
            if(!p.hasEffect(MobEffects.WATER_BREATHING) && !p.hasEffect(MobEffects.CONDUIT_POWER))
                p.setAirSupply(Math.max(-19,p.getAirSupply()-10));
            var v=boss.position().subtract(p.position()).normalize();
            if(p.getDeltaMovement().y>.12)p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,400,1));
            p.push(v.x*.12,v.y*.06,v.z*.12);
            p.hurtMarked=true;
        }
    }

    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public void reward(LivingDeathEvent e){
        if(e.getEntity() instanceof Guardian g && !g.level().isClientSide && g.getPersistentData().contains(PHASE))
            g.spawnAtLocation(ABYSSAL_PEARL.get());
    }

    @SubscribeEvent
    public void pearl(TickEvent.PlayerTickEvent e){
        if(e.phase==TickEvent.Phase.END && e.player instanceof ServerPlayer p && p.tickCount%20==0
            && p.isUnderWater() && p.getOffhandItem().is(ABYSSAL_PEARL.get())){
            p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,60));
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,250));
        }
    }

    @GameTest(template = "empty")
    public static void ambushTransition(GameTestHelper test) {
        Guardian g=test.spawn(EntityType.GUARDIAN,2,1,2);
        sleep(g);
        test.assertTrue(g.getHealth()==120 && g.isNoAi(),"Invalid dormant guardian");
        test.assertTrue(wake(g) && !g.isNoAi() && !wake(g),"Ambush must happen once");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void earlyAttack(GameTestHelper test) {
        Guardian g=test.spawn(EntityType.GUARDIAN,2,1,2);
        sleep(g);
        var p=test.makeMockPlayer();
        MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(g,p.damageSources().playerAttack(p),1));
        test.assertTrue(!g.isNoAi(),"Direct attack did not awaken guardian");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void anchorAndCover(GameTestHelper test) {
        test.assertTrue(brace(true,true,true) && brace(false,false,false),"Seabed or cover ignored");
        test.assertTrue(!brace(true,false,true) && !brace(false,true,true),"Anchored while swimming or exposed");
        test.succeed();
    }
}
